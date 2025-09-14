/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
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
package com.pentasecurity.isignplus.authentication.iat.authentication.app;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.iat.IatService;
import com.pentasecurity.isignplus.authentication.iat.authentication.app.IatAppLoginService;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAppGetAuthResult;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.iat.IatAuthenticationType;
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
@RequestMapping(value={"/authentication/iat/app"})
public class IatAppLoginController {
    private static final Logger log = LoggerFactory.getLogger(IatAppLoginController.class);
    @Autowired
    private IatAppLoginService iatAppLoginService;
    @Autowired
    private SessionHelpService sessionHelpService;
    @Autowired
    private AgentService agentService;
    @Autowired
    private IatService iatService;

    @RequestMapping(value={"/loginProcess"}, method={RequestMethod.POST, RequestMethod.GET})
    public String loginProcess(HttpServletRequest request, Model model, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="requestId", required=false) String requestId, @RequestParam(value="clientIp", required=false) String paramClientIp, @RequestParam(value="userAgent", required=false) String paramUserAgent, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        log.debug("agentId : " + agentId);
        log.debug("userId : " + userId);
        log.debug("userAgent : " + userAgent);
        log.debug("requestId : " + requestId);
        String sessionId = this.sessionHelpService.getSecureSessionId();
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        String secureToken = "";
        String returnUrl = "";
        String resultCode = "";
        String resultMessage = "";
        String isToken = "";
        String reTry = "";
        String method = "";
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        log.debug("sessionId : " + sessionId);
        log.debug("clientIp : " + clientIp);
        log.debug("deviceName : " + deviceName);
        AgentVO agentVO = new AgentVO();
        try {
            agentVO = this.agentService.findAgent(agentId, true);
            if (agentVO.isIsignPage(AuthenticationType.IAT) || StringUtil.isEmpty((CharSequence)paramClientIp)) {
                clientIp = Utility.getClientIP((HttpServletRequest)request);
                deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
            } else {
                clientIp = paramClientIp;
                deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)paramUserAgent));
            }
            LoginVO loginVO = new LoginVO(agentId.longValue(), AuthenticationType.IAT, clientIp, deviceName, sessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
            loginVO.setUserId(userId);
            loginVO.setRequestId(requestId);
            secureToken = this.iatAppLoginService.loginProcess(loginVO);
            log.debug("secureToken : " + secureToken);
            sessionId = loginVO.getSessionId();
            String authorizedAuthTypes = loginVO.getAuthorizedAuthTypes();
            returnUrl = this.agentService.getReturnUrlAfterAuthSuccess(agentVO, AuthenticationType.IAT, authorizedAuthTypes);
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
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
        }
        this.sessionHelpService.setPageMovePermission(returnUrl);
        model.addAttribute("resultCode", (Object)resultCode);
        model.addAttribute("resultMessage", (Object)resultMessage);
        model.addAttribute("secureToken", (Object)secureToken);
        model.addAttribute("secureSessionId", (Object)sessionId);
        model.addAttribute("returnUrl", (Object)returnUrl);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("isToken", (Object)isToken);
        model.addAttribute("reTry", (Object)reTry);
        model.addAttribute("method", (Object)method);
        model.addAttribute("authenticationType", (Object)IatAuthenticationType.APP.name());
        return "authentication/send";
    }

    @ResponseBody
    @RequestMapping(value={"/getAuthenticationResult"}, method={RequestMethod.POST})
    public IatAppGetAuthResult getAuthenticationResult(HttpServletRequest request, HttpSession session, @RequestParam(value="requestId", required=false) String requestId, Model model) {
        return this.iatService.getAppAuthenticateResult(requestId);
    }
}
