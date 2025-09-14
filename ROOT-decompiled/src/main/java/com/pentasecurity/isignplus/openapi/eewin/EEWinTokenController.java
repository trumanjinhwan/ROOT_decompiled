/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.token.model.TokenVO
 *  com.pentasecurity.isignplus.token.TokenHelpService
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.eewin;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.token.model.TokenVO;
import com.pentasecurity.isignplus.eewin.EEWinService;
import com.pentasecurity.isignplus.eewin.model.EEWinInfo;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.model.EEWinTokenAuthorizationRequest;
import com.pentasecurity.isignplus.openapi.model.EEWinTokenAuthorizationResponse;
import com.pentasecurity.isignplus.session.SessionHelpService;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.token.TokenHelpService;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/eewin/token"})
public class EEWinTokenController {
    private static final Logger log = LoggerFactory.getLogger(EEWinTokenController.class);
    @Autowired
    private EEWinService eeWinService;
    @Autowired
    private TokenHelpService tokenHelpService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private SessionHelpService sessionHelpService;
    @Autowired
    private AgentService agentService;

    @RequestMapping(value={"/authorization"}, method={RequestMethod.POST})
    @ResponseBody
    public EEWinTokenAuthorizationResponse tokenVerify(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody EEWinTokenAuthorizationRequest tokenAuthorizationRequest, HttpServletRequest request, HttpServletResponse response, HttpSession session) {
        String command = tokenAuthorizationRequest.getCommand();
        String secureToken = tokenAuthorizationRequest.getSecureToken();
        String secureSessionId = tokenAuthorizationRequest.getSecureSessionId();
        String clientIp = tokenAuthorizationRequest.getClientIP();
        String eeWinId = tokenAuthorizationRequest.getEeWinId();
        Long agentId = -1L;
        log.debug("command : " + command);
        log.debug("secureToken : " + secureToken);
        log.debug("secureSessionId : " + secureSessionId);
        log.debug("clientIP : " + clientIp);
        log.debug("eeWinId : " + eeWinId);
        EEWinTokenAuthorizationResponse tokenAuthorizationResponse = new EEWinTokenAuthorizationResponse();
        tokenAuthorizationResponse.setCommand(command);
        String userId = "";
        try {
            boolean eeWinLicense = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_B);
            log.debug("eeWinLicense : " + eeWinLicense);
            if (!eeWinLicense) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_LICENSE.getValue(), LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY.getLogCode(), new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)command)) {
                throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_INVALID_COMMAND.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)clientIp)) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_CLIENT_IP.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            if (!"tokenVerify".equalsIgnoreCase(command) && !"tokenUpdate".equalsIgnoreCase(command)) {
                throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_INVALID_COMMAND.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)eeWinId)) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NO_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            EEWinInfo eeWinInfo = this.eeWinService.findEEWinInfo(eeWinId);
            if (eeWinInfo == null) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            SessionVO sessionVO = this.sessionService.findSessionBySessionId(secureSessionId);
            if (sessionVO == null) {
                int sessionTimeoutMin = this.configService.getInt(ISignPlusConfigKey.SESSION_MANAGE_SESSION_TIME_OUT_N);
                this.sessionHelpService.invalidateSession(sessionTimeoutMin);
                throw new ISignPlusException(ISignPlusErrorCode.TOKEN_SESSIONID_VERIFY_FAIL.getValue(), LogCode.USER_LOG_LOGIN_SESSIONID_VERIFY_FAIL.getLogCode(), new String[0]);
            }
            userId = sessionVO.getUserId();
            AgentVO agentVO = this.agentService.findAgent(agentId, false);
            boolean remakeToken = this.tokenHelpService.checkUpdateToken(sessionVO.getUpdateDttm());
            TokenVO decryptionTokenVO = this.tokenHelpService.authorizeToken(sessionVO, agentVO, secureToken, secureSessionId, clientIp, remakeToken);
            String newToken = "";
            String detailLog = "";
            if ("tokenVerify".equalsIgnoreCase(command)) {
                newToken = this.tokenHelpService.remakeTokenUpdateSession(decryptionTokenVO, sessionVO, userId, clientIp, agentId, remakeToken);
                detailLog = MessageUtil.get((Integer)LogCode.USER_LOG_LOGIN_TOKEN_RENEWAL_SUCCESS.getLogCode());
                this.loggerService.insertUserLog(LogCode.USER_LOG_LOGIN_SUCCESS, detailLog, userId, "", agentId, clientIp);
            } else if ("tokenUpdate".equalsIgnoreCase(command)) {
                newToken = this.tokenHelpService.createTokenAndSaveSession(decryptionTokenVO, sessionVO, userId, clientIp, agentId);
                detailLog = MessageUtil.get((Integer)LogCode.USER_LOG_LOGIN_SSO_SUCCESS.getLogCode());
            } else {
                throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_INVALID_COMMAND.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            int userSessionTimeoutMin = this.configService.getInt(ISignPlusConfigKey.SESSION_MANAGE_SESSION_TIME_OUT_N);
            int tokenUpdateInterval = userSessionTimeoutMin - 1;
            tokenAuthorizationResponse.setSecureToken(newToken);
            tokenAuthorizationResponse.setResultCode(ISignPlusErrorCode.SUCCESS.getValue());
            tokenAuthorizationResponse.setResultMessage(MessageUtil.get((String)ISignPlusErrorCode.SUCCESS.getValue(), null, (Locale)Locale.KOREA));
            tokenAuthorizationResponse.setResultEnMessage(MessageUtil.get((String)ISignPlusErrorCode.SUCCESS.getValue(), null, (Locale)Locale.US));
            tokenAuthorizationResponse.setTokenUpdateInterval(String.valueOf(tokenUpdateInterval));
        }
        catch (ISignPlusException e) {
            log.error("ISignPlusException : " + e.getCode());
            if (ISignPlusErrorCode.TOKEN_DUPLICATIONLOGIN_VERIFY_FAIL.getValue().equals(e.getErrorCode())) {
                session.invalidate();
            }
            this.tokenHelpService.insertFailLog(e.getLogCode(), userId, agentId, clientIp);
            tokenAuthorizationResponse.setResultCode(e.getErrorCode());
            tokenAuthorizationResponse.setResultMessage(MessageUtil.get((String)e.getErrorCode(), null, (Locale)Locale.KOREA));
            tokenAuthorizationResponse.setResultEnMessage(MessageUtil.get((String)e.getErrorCode(), null, (Locale)Locale.US));
        }
        catch (Exception e) {
            log.error("Exception : " + e.getMessage());
            e.printStackTrace();
            this.loggerService.insertUserLog(LogCode.USER_LOG_LOGIN_FAIL, e.getMessage(), userId, "", agentId, clientIp);
            tokenAuthorizationResponse.setResultCode(ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue());
            tokenAuthorizationResponse.setResultMessage(MessageUtil.get((ISignPlusErrorCode)ISignPlusErrorCode.INTERNAL_SERVER_ERROR, null, (Locale)Locale.KOREA));
            tokenAuthorizationResponse.setResultEnMessage(MessageUtil.get((ISignPlusErrorCode)ISignPlusErrorCode.INTERNAL_SERVER_ERROR, null, (Locale)Locale.US));
        }
        return tokenAuthorizationResponse;
    }
}
