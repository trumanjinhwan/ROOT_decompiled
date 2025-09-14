/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.session.model.ValidSessionType
 *  com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData$OpType
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.uaf;

import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.session.model.ValidSessionType;
import com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.uaf.UafServerService;
import com.pentasecurity.isignplus.uaf.UafService;
import com.pentasecurity.isignplus.uaf.model.UafRequestAuthResultVO;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Locale;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UafAuthenticationService {
    private static final Logger log = LoggerFactory.getLogger(UafAuthenticationService.class);
    @Autowired
    private UafService uafService;
    @Autowired
    private UserService userService;
    @Autowired
    private UafServerService uafServerService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionService sessionService;

    public UafRequestAuthResultVO requestAuthentication(String userId, String sessionId, Long agentId, String clientIp) {
        UafRequestAuthResultVO result = new UafRequestAuthResultVO();
        String resultCode = "";
        String resultMessage = "";
        String requestId = "";
        String code = "";
        String userName = "";
        LogCode logCode = LogCode.USER_LOG_UAF_AUTH_REQUEST_SUCCESS;
        String logDetail = "";
        try {
            SessionVO sessionVO;
            if (StringUtils.isEmpty((CharSequence)userId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_LOGIN_USER_ID_EMPTY, new String[0]);
            }
            if (StringUtils.isNotEmpty((CharSequence)sessionId) && (sessionVO = this.sessionService.findSessionBySessionId(sessionId)) != null && StringUtils.isNotEmpty((CharSequence)sessionVO.getUserId()) && ValidSessionType.VALID.getType().equals(sessionVO.getValidSession()) && !userId.equals(sessionVO.getUserId())) {
                throw new ISignPlusException(ISignPlusErrorCode.DIFFERENT_ID_FROM_AUTH, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            UserVO userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
            }
            userName = userVO.getNameKor();
            requestId = this.uafService.generatorRequestId();
            boolean useAuthCode = this.configService.getBoolean(ISignPlusConfigKey.FIDO_UAF_AUTH_CODE_TRANSACTION_B);
            log.debug("useAuthCode : " + useAuthCode);
            if (useAuthCode) {
                code = this.uafService.createPushCode(userId, requestId);
            }
            this.uafServerService.pushUaf(UafPushRequestData.OpType.Auth, userId, requestId, code, UafAuthTypeVO.Auth_General);
            resultCode = ISignPlusErrorCode.UAF_SERVER_AUTH_PUSH_SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            if (e.getLogCode() != null) {
                logDetail = MessageUtil.get((Integer)e.getLogCode());
            }
            logCode = LogCode.USER_LOG_UAF_AUTH_REQUEST_FAIL;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.UAF_SERVER_AUTH_PUSH_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_UAF_AUTH_REQUEST_FAIL;
            logDetail = e.getMessage();
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setAgentServiceId(agentId);
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        result.setCode(code);
        result.setRequestId(requestId);
        result.setResultCode(resultCode);
        result.setResultMessage(resultMessage);
        return result;
    }
}
