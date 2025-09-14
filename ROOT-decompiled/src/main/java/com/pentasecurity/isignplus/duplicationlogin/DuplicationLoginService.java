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
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.duplicationlogin;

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
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.session.SessionService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DuplicationLoginService {
    private static final Logger log = LoggerFactory.getLogger(DuplicationLoginService.class);
    private static final int LAST_USER_ALLOW = 1;
    private static final int LAST_USER_BLOCK = 2;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionService sessionService;

    public void check(String userId, String sessionId, boolean isSSO, boolean isBlockFirstUser) throws ISignPlusException {
        boolean duplicationServiceUse = this.configService.getBoolean(ISignPlusConfigKey.DUPLICATION_SERVICE_USE_B);
        int duplicationServiceMode = this.configService.getInt(ISignPlusConfigKey.DUPLICATION_SERVICE_MODE_N);
        if (duplicationServiceUse) {
            SessionVO firstSession;
            List<SessionVO> sessionList = this.sessionService.findValidSessionListByUserId(userId);
            if (1 == duplicationServiceMode) {
                SessionVO firstSession2;
                if (isSSO || isBlockFirstUser) {
                    for (SessionVO session : sessionList) {
                        if (session.getSessionId().equals(sessionId)) continue;
                        session.setValidSession(ValidSessionType.INVALID.getType());
                        session.setAuthorizedAuthTypes("");
                        this.sessionService.saveSession(session);
                        UserLogDataVO userLogDataVO = new UserLogDataVO();
                        userLogDataVO.setUserId(userId);
                        userLogDataVO.setDttm(Utility.now());
                        userLogDataVO.setAgentServiceId(Long.valueOf(session.getAgentServiceId()));
                        userLogDataVO.setUserIp(session.getIp());
                        userLogDataVO.setLogCode(LogCode.USER_LOG_LOGOUT_SUCCESS.getLogCode());
                        userLogDataVO.setDetail(MessageUtil.get((Integer)LogCode.USER_LOG_LOGOUT_DUPLICATION_LOGIN.getLogCode()));
                        this.loggerService.insertUserLog(userLogDataVO);
                    }
                } else if (sessionList != null && sessionList.size() > 0 && !(firstSession2 = sessionList.get(0)).getSessionId().equals(sessionId)) {
                    throw new ISignPlusException(ISignPlusErrorCode.DUPLICATION_LOGIN_LAST_USER_LOGIN_WARN.getValue(), LogCode.USER_LOG_LOGIN_ASK_DUPLICATION_LOGIN.getLogCode(), new String[]{firstSession2.getIp()});
                }
            } else if (2 == duplicationServiceMode && sessionList != null && sessionList.size() > 0 && !(firstSession = sessionList.get(0)).getSessionId().equals(sessionId)) {
                SessionVO sessionVO = this.sessionService.findSession(sessionId, userId);
                if (sessionVO != null) {
                    this.sessionService.deleteSession(sessionId, sessionId);
                    UserLogDataVO userLogDataVO = new UserLogDataVO();
                    userLogDataVO.setUserId(userId);
                    userLogDataVO.setDttm(Utility.now());
                    userLogDataVO.setAgentServiceId(Long.valueOf(sessionVO.getAgentServiceId()));
                    userLogDataVO.setUserIp(sessionVO.getIp());
                    userLogDataVO.setLogCode(LogCode.USER_LOG_LOGOUT_SUCCESS.getLogCode());
                    userLogDataVO.setDetail(MessageUtil.get((Integer)LogCode.USER_LOG_LOGOUT_DUPLICATION_LOGIN.getLogCode()));
                    this.loggerService.insertUserLog(userLogDataVO);
                }
                if (isSSO) {
                    throw new ISignPlusException(ISignPlusErrorCode.TOKEN_DUPLICATIONLOGIN_VERIFY_FAIL.getValue(), LogCode.USER_LOG_LOGIN_DUPLICATION_LOGIN.getLogCode(), new String[0]);
                }
                throw new ISignPlusException(ISignPlusErrorCode.DUPLICATION_LOGIN_LAST_USER_LOGIN_FAIL.getValue(), LogCode.USER_LOG_LOGIN_DUPLICATION_LOGIN.getLogCode(), new String[0]);
            }
        }
    }
}
