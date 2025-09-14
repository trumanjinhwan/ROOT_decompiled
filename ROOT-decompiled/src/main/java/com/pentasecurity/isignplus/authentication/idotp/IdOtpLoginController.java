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
 *  com.pentasecurity.isignplus.core.common.model.CommonResponseVO
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.authentication.idotp;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.otp.OtpLoginService;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.model.CommonResponseVO;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.idotp.IdOtpRegisterService;
import com.pentasecurity.isignplus.idotp.model.IdOtpGenerateServerKeyResponseVO;
import com.pentasecurity.isignplus.idotp.model.IdOtpRegistResponseVO;
import com.pentasecurity.isignplus.otp.OtpService;
import com.pentasecurity.isignplus.password.PasswordService;
import com.pentasecurity.isignplus.session.SessionHelpService;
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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/authentication/idotp"})
public class IdOtpLoginController {
    private static final Logger log = LoggerFactory.getLogger(IdOtpLoginController.class);
    @Autowired
    private AgentService agentService;
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private IdOtpRegisterService idOtpRegisterService;
    @Autowired
    private SessionHelpService sessionHelpService;
    @Autowired
    private OtpLoginService otpLoginService;
    @Autowired
    private OtpService otpService;

    @RequestMapping(value={"/idOtpLogin.html"})
    public String loginPage(@RequestParam(value="agentId", required=false) Long agentId, Model model) {
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("isExternal", (Object)(!((Object)((Object)this.otpLoginService)).getClass().getSimpleName().equals("OtpLoginService") ? 1 : 0));
        return "authentication/idotp/idOtpLogin";
    }

    @RequestMapping(value={"/idOtpRegister.html"})
    public String idOtpRegisterPage(@RequestParam(value="agentId", required=false) Long agentId, Model model) {
        model.addAttribute("agentId", (Object)agentId);
        return "authentication/idotp/idOtpRegister";
    }

    @RequestMapping(value={"/loginProcess"}, method={RequestMethod.POST})
    public String idOtpLoginProcess(HttpServletRequest request, HttpSession session, Model model, @RequestParam(value="agentId", required=false) Long agentServiceId, @RequestParam(value="id", required=false) String userId, @RequestParam(value="otp", required=false) String otpNumber, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        String sessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        AgentVO agentVO = new AgentVO();
        String secureToken = "";
        String returnUrl = "";
        String resultCode = "";
        String resultMessage = "";
        LoginVO loginVO = null;
        String isToken = "";
        String reTry = "";
        String method = "";
        log.debug("agentServiceId : " + agentServiceId + ", sessionId : " + sessionId + ", deviceName : " + deviceName + ", clientIp : " + clientIp + ", userId : " + userId + ", otpNumber : " + otpNumber);
        try {
            agentVO = this.agentService.findAgent(agentServiceId, false);
            loginVO = new LoginVO(agentServiceId.longValue(), AuthenticationType.IDOTP, clientIp, deviceName, sessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
            loginVO.setUserId(userId);
            loginVO.setOtpNumber(otpNumber);
            secureToken = this.otpLoginService.loginProcess(loginVO);
            this.otpService.loginPostProcess(loginVO);
            returnUrl = this.agentService.getReturnUrlAfterAuthSuccess(agentVO, AuthenticationType.IDOTP, loginVO.getAuthorizedAuthTypes());
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            isToken = "Y";
            reTry = "N";
            method = "checkToken";
        }
        catch (Exception e) {
            log.debug(e.getMessage(), (Throwable)e);
            if (e instanceof ISignPlusException) {
                ISignPlusException ipe = (ISignPlusException)e;
                resultCode = ipe.getErrorCode();
                resultMessage = MessageUtil.get((String)resultCode, (String[])ipe.getArgs(), (Locale)LocaleContextHolder.getLocale());
            } else {
                resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            }
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IDOTP);
        }
        this.sessionHelpService.setPageMovePermission(returnUrl);
        model.addAttribute("resultCode", (Object)resultCode);
        model.addAttribute("resultMessage", (Object)resultMessage);
        model.addAttribute("secureToken", (Object)secureToken);
        model.addAttribute("secureSessionId", (Object)(loginVO == null || loginVO.getSessionId().isEmpty() ? sessionId : loginVO.getSessionId()));
        model.addAttribute("returnUrl", (Object)returnUrl);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentServiceId);
        model.addAttribute("isToken", (Object)isToken);
        model.addAttribute("reTry", (Object)reTry);
        model.addAttribute("method", (Object)method);
        log.debug("model : " + model);
        return "authentication/send";
    }

    @ResponseBody
    @RequestMapping(value={"/registerProcess"}, method={RequestMethod.POST})
    public IdOtpRegistResponseVO registerProcess(HttpSession session, @RequestParam(value="serverKey") String serverKey, @RequestParam(value="clientKey") String clientKey, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="userId") String userId, HttpServletRequest request) {
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        return this.idOtpRegisterService.registerOtp(serverKey, clientKey, agentId, userId, clientIp);
    }

    @ResponseBody
    @RequestMapping(value={"/generateServerKey"}, method={RequestMethod.POST})
    public IdOtpGenerateServerKeyResponseVO generateServerKey(@RequestParam(value="userId") String userId, @RequestParam(value="userPw") String userPw) {
        IdOtpGenerateServerKeyResponseVO responseVO = new IdOtpGenerateServerKeyResponseVO();
        try {
            this.passwordService.verifyLogin(userId, userPw);
            responseVO = this.idOtpRegisterService.generateServerKey(userId, userPw);
        }
        catch (ISignPlusException issacEx) {
            String errorCode = issacEx.getErrorCode();
            if (errorCode.equals("210002")) {
                responseVO = this.idOtpRegisterService.generateServerKey(userId, userPw);
            } else {
                log.error(issacEx.getMessage(), (Throwable)issacEx);
                responseVO.setResultCode(issacEx.getErrorCode());
                responseVO.setResultMessage(MessageUtil.get((String)issacEx.getErrorCode(), null, (Locale)LocaleContextHolder.getLocale()));
                responseVO.setServerKey("");
            }
        }
        catch (Exception e) {
            log.error(e.getMessage(), (Throwable)e);
            responseVO.setResultCode(ISignPlusErrorCode.OTP_FAIL_GENERATE_SERVER_KEY.getValue());
            responseVO.setResultMessage(MessageUtil.get((String)ISignPlusErrorCode.OTP_FAIL_GENERATE_SERVER_KEY.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
            responseVO.setServerKey("");
        }
        return responseVO;
    }

    @ResponseBody
    @RequestMapping(value={"/verifyOtpNumber"}, method={RequestMethod.POST})
    public CommonResponseVO verifyOtpNumber(@RequestParam(value="serverKey") String serverKey, @RequestParam(value="clientKey") String clientKey, @RequestParam(value="otpNumber") String otpNumber) {
        return this.idOtpRegisterService.verifyOtpNumber(serverKey, clientKey, otpNumber);
    }
}
