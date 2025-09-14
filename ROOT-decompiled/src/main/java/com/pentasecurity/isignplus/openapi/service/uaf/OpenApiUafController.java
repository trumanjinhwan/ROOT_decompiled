/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPreRequestData$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafPreResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafUserStatus
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  com.pentasecurity.isignplus.token.TokenHelpService
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.service.uaf;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPreRequestData;
import com.pentasecurity.isignplus.core.uaf.model.UafPreResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafUserStatus;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonRequest;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonResponse;
import com.pentasecurity.isignplus.session.SessionHelpService;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.token.TokenHelpService;
import com.pentasecurity.isignplus.uaf.UafServerService;
import com.pentasecurity.isignplus.uaf.UafService;
import com.pentasecurity.isignplus.user.UserService;
import java.util.HashMap;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/uaf"})
public class OpenApiUafController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiUafController.class);
    @Autowired
    private UafService uafService;
    @Autowired
    private TokenHelpService tokenHelpService;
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
    @Autowired
    private SessionHelpService sessionHelpService;
    @Autowired
    private AgentService agentService;

    @ResponseBody
    @RequestMapping(value={"/registrationRequest"}, method={RequestMethod.POST})
    public OpenApiCommonResponse registrationRequest(HttpServletRequest request, HttpSession session, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody OpenApiCommonRequest registrationRequest) {
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> resultData = new HashMap<String, String>();
        String command = "";
        String resultCode = "";
        String resultMessage = "";
        String userId = "";
        String userName = "";
        String clientIp = "";
        Long serviceId = 0L;
        LogCode logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_SUCCESS;
        String logDetail = "";
        try {
            boolean useOpenApi;
            command = registrationRequest.getCommand();
            serviceId = registrationRequest.getServiceId();
            String secureSessionId = registrationRequest.getSecureSessionId();
            String secureToken = registrationRequest.getSecureToken();
            clientIp = registrationRequest.getClientIp();
            log.debug("command : " + command);
            log.debug("serviceId : " + serviceId);
            log.debug("secureSessionId : " + secureSessionId);
            log.debug("clientIp : " + clientIp);
            if (StringUtils.isEmpty((CharSequence)clientIp)) {
                clientIp = Utility.getClientIP((HttpServletRequest)request);
                log.debug("HttpServletRequest clientIp : " + clientIp);
            }
            if (!(useOpenApi = this.configService.getBoolean(ISignPlusConfigKey.AUTHENTICATION_SERVER_OPENAPI_CONFIG_B))) {
                throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_DO_NOT_USE, LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)secureSessionId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_SECURE_SESSION_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)secureToken)) {
                throw new ISignPlusException(ISignPlusErrorCode.TOKEN_NOTHING, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (serviceId == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_SERVICE_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            SessionVO sessionVO = this.sessionService.findSessionBySessionId(secureSessionId);
            if (sessionVO == null) {
                int sessionTimeoutMin = this.configService.getInt(ISignPlusConfigKey.SESSION_MANAGE_SESSION_TIME_OUT_N);
                this.sessionHelpService.invalidateSession(sessionTimeoutMin);
                throw new ISignPlusException(ISignPlusErrorCode.TOKEN_SESSIONID_VERIFY_FAIL.getValue(), LogCode.USER_LOG_LOGIN_SESSIONID_VERIFY_FAIL.getLogCode(), new String[0]);
            }
            userId = sessionVO.getUserId();
            UserVO userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
            }
            userName = userVO.getNameKor();
            AgentVO agentVO = this.agentService.findAgent(serviceId, false);
            this.tokenHelpService.authorizeToken(sessionVO, agentVO, secureToken, secureSessionId, clientIp, true);
            UafUserStatus regStatus = this.uafServerService.getUafUserStatus(userId);
            if (UafUserStatus.UAF_REGISTRATION_REQUIRED.equals((Object)regStatus) || UafUserStatus.UAF_REGISTRATION_COMPLETED.equals((Object)regStatus)) {
                this.uafServerService.removeUafDevice(userId);
                UserLogDataVO userLogDataVO = new UserLogDataVO();
                userLogDataVO.setUserId(userId);
                userLogDataVO.setUserName(userName);
                userLogDataVO.setDttm(Utility.now());
                userLogDataVO.setAgentServiceId(serviceId);
                userLogDataVO.setUserIp(clientIp);
                userLogDataVO.setLogCode(LogCode.USER_LOG_UAF_REMOVE_DEVICE_SUCCESS.getLogCode());
                userLogDataVO.setDetail(MessageUtil.get((Integer)LogCode.USER_LOG_UAF_DEVICE_REMOVE.getLogCode()));
                this.loggerService.insertUserLog(userLogDataVO);
            }
            String requestId = this.uafService.generatorRequestId();
            UafDeviceRegResponseVO uafDeviceRegResponseVO = this.uafServerService.requestUafDeviceReg(userId, requestId);
            resultData.put("uri", uafDeviceRegResponseVO.getUri());
            resultData.put("authCode", uafDeviceRegResponseVO.getAuthCode());
            resultData.put("requestId", requestId);
            resultCode = ISignPlusErrorCode.UAF_SERVER_DEVICE_REG_REQUEST_SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_DEVICE_REGISTRATION.getLogCode());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            if (e.getLogCode() != null) {
                logDetail = MessageUtil.get((Integer)e.getLogCode());
            }
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_FAIL;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.UAF_REGISTER_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_FAIL;
            logDetail = e.getMessage();
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setAgentServiceId(serviceId);
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        response.setCommand(command);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultData(resultData);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/deregistrationRequest"}, method={RequestMethod.POST})
    public OpenApiCommonResponse deregistrationRequest(HttpServletRequest request, HttpSession session, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody OpenApiCommonRequest registrationRequest) {
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> resultData = new HashMap<String, String>();
        String command = "";
        String resultCode = "";
        String resultMessage = "";
        String userId = "";
        String userName = "";
        String clientIp = "";
        Long serviceId = 0L;
        LogCode logCode = LogCode.USER_LOG_UAF_REMOVE_REQUEST_SUCCESS;
        String logDetail = "";
        try {
            boolean useOpenApi;
            command = registrationRequest.getCommand();
            serviceId = registrationRequest.getServiceId();
            String secureSessionId = registrationRequest.getSecureSessionId();
            String secureToken = registrationRequest.getSecureToken();
            clientIp = registrationRequest.getClientIp();
            log.debug("command : " + command);
            log.debug("serviceId : " + serviceId);
            log.debug("secureSessionId : " + secureSessionId);
            log.debug("clientIp : " + clientIp);
            if (StringUtils.isEmpty((CharSequence)clientIp)) {
                clientIp = Utility.getClientIP((HttpServletRequest)request);
                log.debug("HttpServletRequest clientIp : " + clientIp);
            }
            if (!(useOpenApi = this.configService.getBoolean(ISignPlusConfigKey.AUTHENTICATION_SERVER_OPENAPI_CONFIG_B))) {
                throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_DO_NOT_USE, LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)secureSessionId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_SECURE_SESSION_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)secureToken)) {
                throw new ISignPlusException(ISignPlusErrorCode.TOKEN_NOTHING, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (serviceId == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_SERVICE_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            SessionVO sessionVO = this.sessionService.findSessionBySessionId(secureSessionId);
            if (sessionVO == null) {
                int sessionTimeoutMin = this.configService.getInt(ISignPlusConfigKey.SESSION_MANAGE_SESSION_TIME_OUT_N);
                this.sessionHelpService.invalidateSession(sessionTimeoutMin);
                throw new ISignPlusException(ISignPlusErrorCode.TOKEN_SESSIONID_VERIFY_FAIL.getValue(), LogCode.USER_LOG_LOGIN_SESSIONID_VERIFY_FAIL.getLogCode(), new String[0]);
            }
            userId = sessionVO.getUserId();
            UserVO userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
            }
            userName = userVO.getNameKor();
            AgentVO agentVO = this.agentService.findAgent(serviceId, false);
            this.tokenHelpService.authorizeToken(sessionVO, agentVO, secureToken, secureSessionId, clientIp, true);
            String requestId = this.uafService.generatorRequestId();
            UafPreResponseVO uafPreResponseVO = this.uafServerService.requestPreUaf(UafPreRequestData.OpType.Dereg, userId, requestId);
            resultData.put("requestId", requestId);
            resultData.put("uri", uafPreResponseVO.getServerUri());
            resultCode = ISignPlusErrorCode.UAF_SERVER_UAF_DEREG_REQUEST_SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_FIDO_REMOVE.getLogCode());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            if (e.getLogCode() != null) {
                logDetail = MessageUtil.get((Integer)e.getLogCode());
            }
            logCode = LogCode.USER_LOG_UAF_REMOVE_REQUEST_FAIL;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.UAF_REGISTER_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_UAF_REMOVE_REQUEST_FAIL;
            logDetail = e.getMessage();
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setAgentServiceId(serviceId);
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        response.setCommand("uafDeregistrationRequest");
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultData(resultData);
        return response;
    }
}
