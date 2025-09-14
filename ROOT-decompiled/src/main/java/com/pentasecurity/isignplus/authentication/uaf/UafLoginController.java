/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.session.model.ValidSessionType
 *  com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafUserStatus
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.ModelAttribute
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.ResponseBody
 *  org.springframework.web.servlet.mvc.support.RedirectAttributes
 */
package com.pentasecurity.isignplus.authentication.uaf;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.uaf.UafLoginService;
import com.pentasecurity.isignplus.authentication.uaf.UafUserService;
import com.pentasecurity.isignplus.authentication.uaf.model.UafLoginResponseVO;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.session.model.ValidSessionType;
import com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO;
import com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData;
import com.pentasecurity.isignplus.core.uaf.model.UafResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafUserStatus;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.session.SessionHelpService;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.uaf.UafAuthenticationService;
import com.pentasecurity.isignplus.uaf.UafServerService;
import com.pentasecurity.isignplus.uaf.UafService;
import com.pentasecurity.isignplus.uaf.model.UafRequestAuthResultVO;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping(value={"/authentication/uaf"})
public class UafLoginController {
    private static final Logger log = LoggerFactory.getLogger(UafLoginController.class);
    @Autowired
    private UafService uafService;
    @Autowired
    private UafAuthenticationService uafAuthenticationService;
    @Autowired
    private UafUserService uafUserService;
    @Autowired
    private UafLoginService loginService;
    @Autowired
    private UserService userService;
    @Autowired
    private UafServerService uafServerService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private SessionHelpService sessionHelpService;
    @Autowired
    private AgentService agentService;

    @RequestMapping(value={"/uafLogin.html"})
    public String uafLoginPage(@RequestParam(value="agentId", required=false) Long agentId, @ModelAttribute(value="userId") String userId, @ModelAttribute(value="requestId") String requestId, @ModelAttribute(value="code") String code, Model model, HttpServletRequest request) {
        log.debug("agentId : " + agentId);
        log.debug("userId : " + userId);
        log.debug("requestId : " + requestId);
        log.debug("code : " + code);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("requestId", (Object)requestId);
        model.addAttribute("code", (Object)code);
        return "authentication/uaf/uafLogin";
    }

    @RequestMapping(value={"/uafRegister.html"})
    public String uafRegisterPage(@RequestParam(value="agentId", required=false) Long agentId, Model model, HttpServletRequest request) {
        model.addAttribute("agentId", (Object)agentId);
        return "authentication/uaf/uafRegister";
    }

    @ResponseBody
    @RequestMapping(value={"/requestUafReg"}, method={RequestMethod.POST})
    public UafResponseVO requestUafReg(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="id", required=false) String id, @RequestParam(value="pw", required=false) String pw, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        String logDetail;
        LogCode logCode;
        String clientIp;
        String requestId;
        String userName;
        String resultMessage;
        String resultCode;
        UafResponseVO response;
        block11: {
            response = new UafResponseVO();
            resultCode = "";
            resultMessage = "";
            userName = "";
            requestId = "";
            clientIp = Utility.getClientIP((HttpServletRequest)request);
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_SUCCESS;
            logDetail = "";
            String secureSessionId = this.sessionHelpService.getSecureSessionId();
            if (StringUtils.isEmpty((CharSequence)secureSessionId)) {
                secureSessionId = session.getId();
            }
            try {
                if (StringUtils.isEmpty((CharSequence)id)) {
                    throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
                }
                if (StringUtils.isEmpty((CharSequence)pw)) {
                    throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
                }
                SessionVO sessionVO = this.sessionService.findSessionBySessionId(secureSessionId);
                if (sessionVO != null && StringUtils.isNotEmpty((CharSequence)sessionVO.getUserId()) && ValidSessionType.VALID.getType().equals(sessionVO.getValidSession()) && !id.equals(sessionVO.getUserId())) {
                    throw new ISignPlusException(ISignPlusErrorCode.DIFFERENT_ID_FROM_AUTH, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
                }
                UserVO userVO = this.uafUserService.verifyUser(id, pw);
                if (userVO == null) {
                    throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
                }
                userName = userVO.getNameKor();
                UafUserStatus regStatus = this.uafServerService.getUafUserStatus(id);
                if (UafUserStatus.DEVICE_REGISTRATION_REQUIRED.equals((Object)regStatus)) {
                    requestId = this.uafService.generatorRequestId();
                    UafDeviceRegResponseVO uafDeviceRegResponseVO = this.uafServerService.requestUafDeviceReg(id, requestId);
                    response.setAuthCode(uafDeviceRegResponseVO.getAuthCode());
                    response.setQrCode(uafDeviceRegResponseVO.getQrCode());
                    response.setUri(uafDeviceRegResponseVO.getUri());
                    resultCode = ISignPlusErrorCode.UAF_SERVER_DEVICE_REG_REQUEST_SUCCESS.getValue();
                    resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_DEVICE_REGISTRATION.getLogCode());
                    break block11;
                }
                if (UafUserStatus.UAF_REGISTRATION_REQUIRED.equals((Object)regStatus)) {
                    requestId = this.uafService.generatorRequestId();
                    this.uafServerService.pushUaf(UafPushRequestData.OpType.Reg, id, requestId, "", UafAuthTypeVO.Auth_General);
                    resultCode = ISignPlusErrorCode.UAF_SERVER_UAF_REG_REQUEST_SUCCESS.getValue();
                    resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_FIDO_REGISTRATION.getLogCode());
                    break block11;
                }
                throw new ISignPlusException(ISignPlusErrorCode.UAF_REGISTERED_USER_FAIL, LogCode.USER_LOG_UAF_EXIST, new String[0]);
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
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(id);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setAgentServiceId(agentId);
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        response.setRequestId(requestId);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/getUafRegResult"}, method={RequestMethod.POST})
    public UafResponseVO getUafRegResult(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="id", required=false) String id, @RequestParam(value="requestId", required=false) String requestId, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        UafResponseVO response = new UafResponseVO();
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        LogCode logCode = LogCode.USER_LOG_UAF_REGISTRATION_CHECK_SUCCESS;
        String logDetail = "";
        String secureSessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)secureSessionId)) {
            secureSessionId = session.getId();
        }
        try {
            UserVO userVO = this.userService.findUserById(id);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
            }
            userName = userVO.getNameKor();
            this.uafServerService.getUafResult(UafResultResponseVO.OpType.UAF_REG, id, requestId);
            resultCode = ISignPlusErrorCode.UAF_SERVER_RESULT_REG_COMPLETE.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_REGISTRATION.getLogCode());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_CHECK_FAIL;
            if (e.getLogCode() != null) {
                logDetail = MessageUtil.get((Integer)e.getLogCode());
            }
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.UAF_REGISTER_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_CHECK_FAIL;
            logDetail = e.getMessage();
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(id);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setAgentServiceId(agentId);
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }

    @RequestMapping(value={"/requestUafAuth"}, method={RequestMethod.POST})
    public String requestUafAuth(HttpServletRequest request, HttpSession session, Model model, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="id", required=false) String userId, @RequestHeader(value="User-Agent", required=false) String userAgent, RedirectAttributes redirectAttributes) {
        UafRequestAuthResultVO result = new UafRequestAuthResultVO();
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String resultCode = "";
        String resultMessage = "";
        String sessionId = this.sessionHelpService.getSecureSessionId();
        AgentVO agentVO = new AgentVO();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        log.debug("agentId : " + agentId);
        log.debug("userId : " + userId);
        log.debug("userAgent : " + userAgent);
        log.debug("sessionId : " + sessionId);
        log.debug("clientIP : " + clientIp);
        log.debug("deviceName : " + deviceName);
        try {
            result = this.uafAuthenticationService.requestAuthentication(userId, sessionId, agentId, clientIp);
            log.debug("result : " + result);
            resultCode = result.getResultCode();
            resultMessage = result.getResultMessage();
            agentVO = this.agentService.findAgent(agentId, true);
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.UAF_SERVER_AUTH_PUSH_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        String returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.UAF);
        if (ISignPlusErrorCode.UAF_SERVER_AUTH_PUSH_SUCCESS.getValue().equals(resultCode)) {
            this.sessionHelpService.setPageMovePermission(returnUrl);
            redirectAttributes.addFlashAttribute("agentId", (Object)agentId);
            redirectAttributes.addFlashAttribute("userId", (Object)userId);
            redirectAttributes.addFlashAttribute("code", (Object)result.getCode());
            redirectAttributes.addFlashAttribute("requestId", (Object)result.getRequestId());
            return "redirect:" + returnUrl;
        }
        model.addAttribute("resultCode", (Object)resultCode);
        model.addAttribute("resultMessage", (Object)resultMessage);
        model.addAttribute("returnUrl", (Object)returnUrl);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        return "authentication/send";
    }

    @RequestMapping(value={"/loginProcess"}, method={RequestMethod.POST})
    public String idPwLoginProcess(HttpServletRequest request, HttpSession session, Model model, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="id", required=false) String userId, @RequestParam(value="requestId", required=false) String requestId, @RequestParam(value="code", required=false) String code, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        String deviceName = "";
        String clientIp = "";
        String returnUrl = "";
        String resultCode = "";
        String resultMessage = "";
        String secureToken = "";
        String sessionId = this.sessionHelpService.getSecureSessionId();
        String isToken = "";
        String reTry = "";
        String method = "";
        AgentVO agentVO = new AgentVO();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        log.debug("agentId : " + agentId);
        log.debug("userId : " + userId);
        log.debug("requestId : " + requestId);
        log.debug("userAgent : " + userAgent);
        log.debug("sessionId : " + sessionId);
        try {
            if (StringUtils.isEmpty((CharSequence)userId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            agentVO = this.agentService.findAgent(agentId, true);
            clientIp = Utility.getClientIP((HttpServletRequest)request);
            deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
            log.debug("clientIP : " + clientIp);
            log.debug("deviceName : " + deviceName);
            LoginVO loginVO = new LoginVO(agentId.longValue(), AuthenticationType.UAF, clientIp, deviceName, sessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
            loginVO.setUserId(userId);
            loginVO.setRequestId(requestId);
            secureToken = this.loginService.loginProcess(loginVO);
            log.debug("secureToken : " + secureToken);
            sessionId = loginVO.getSessionId();
            String authorizedAuthTypes = loginVO.getAuthorizedAuthTypes();
            returnUrl = this.agentService.getReturnUrlAfterAuthSuccess(agentVO, AuthenticationType.UAF, authorizedAuthTypes);
            log.debug("returnUrl : " + returnUrl);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            isToken = "Y";
            reTry = "N";
            method = "checkToken";
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.UAF);
            if (!ISignPlusErrorCode.UAF_SERVER_AUTH_RESULT_PROCEEDING.getValue().equals(resultCode)) {
                code = "";
                requestId = "";
            }
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.UAF);
            code = "";
            requestId = "";
        }
        this.sessionHelpService.setPageMovePermission(returnUrl);
        UafLoginResponseVO responseResult = new UafLoginResponseVO();
        responseResult.setResultCode(resultCode);
        responseResult.setSecureToken(secureToken);
        responseResult.setSecureSessionId(sessionId);
        responseResult.setResultMessage(resultMessage);
        responseResult.setReturnUrl(returnUrl);
        responseResult.setIsToken(isToken);
        log.debug("resultResponse : " + responseResult);
        model.addAttribute("resultCode", (Object)resultCode);
        model.addAttribute("resultMessage", (Object)resultMessage);
        model.addAttribute("secureToken", (Object)secureToken);
        model.addAttribute("secureSessionId", (Object)sessionId);
        model.addAttribute("returnUrl", (Object)returnUrl);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("code", (Object)code);
        model.addAttribute("requestId", (Object)requestId);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("isToken", (Object)isToken);
        model.addAttribute("reTry", (Object)reTry);
        model.addAttribute("method", (Object)method);
        return "authentication/send";
    }

    @ResponseBody
    @RequestMapping(value={"/getUafDeregResult"}, method={RequestMethod.POST})
    public UafResponseVO getUafDeregResult(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="id", required=false) String id, @RequestParam(value="requestId", required=false) String requestId, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        UafResponseVO response = new UafResponseVO();
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        LogCode logCode = LogCode.USER_LOG_UAF_REMOVE_CHECK_SUCCESS;
        String logDetail = "";
        String secureSessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)secureSessionId)) {
            secureSessionId = session.getId();
        }
        try {
            UserVO userVO = this.userService.findUserById(id);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
            }
            userName = userVO.getNameKor();
            this.uafServerService.getUafResult(UafResultResponseVO.OpType.UAF_DEREG, id, requestId);
            resultCode = ISignPlusErrorCode.UAF_SERVER_RESULT_DEREG_COMPLETE.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_REMOVE.getLogCode());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            logCode = LogCode.USER_LOG_UAF_REMOVE_CHECK_FAIL;
            if (e.getLogCode() != null) {
                logDetail = MessageUtil.get((Integer)e.getLogCode());
            }
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.UAF_SERVER_RESULT_DEREG_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_UAF_REMOVE_CHECK_FAIL;
            logDetail = e.getMessage();
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(id);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setAgentServiceId(agentId);
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }
}
