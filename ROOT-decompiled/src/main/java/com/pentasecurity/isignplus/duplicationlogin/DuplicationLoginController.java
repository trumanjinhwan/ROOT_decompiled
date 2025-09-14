/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.authentication.model.CommonAuthenticationResponseVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.session.model.ValidSessionType
 *  javax.servlet.http.HttpServletRequest
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 */
package com.pentasecurity.isignplus.duplicationlogin;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.CommonAuthenticationResponseVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.session.model.ValidSessionType;
import com.pentasecurity.isignplus.duplicationlogin.DuplicationLoginHelpService;
import com.pentasecurity.isignplus.session.SessionHelpService;
import com.pentasecurity.isignplus.session.SessionService;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DuplicationLoginController {
    private static final Logger log = LoggerFactory.getLogger(DuplicationLoginController.class);
    @Autowired
    private DuplicationLoginHelpService duplicationLoginHelpService;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private SessionHelpService sessionHelpService;
    @Autowired
    private AgentService agentService;

    public DuplicationLoginController() {
        log.debug("load DuplicationLoginController");
    }

    @RequestMapping(value={"/duplicationLoginProcess"})
    public String duplicationLoginProcess(@RequestHeader(value="User-Agent", required=false) String userAgent, @RequestParam(value="isLogin", required=false) String isLogin, Model model, HttpServletRequest request) {
        String deviceName = "";
        String clientIp = "";
        String returnUrl = "";
        String resultCode = "";
        String resultMessage = "";
        String secureToken = "";
        String sessionId = "";
        String userId = "";
        Long agentId = 0L;
        try {
            clientIp = Utility.getClientIP((HttpServletRequest)request);
            deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
            log.debug("isLogin : " + isLogin);
            log.debug("clientIP : " + clientIp);
            log.debug("deviceName : " + deviceName);
            sessionId = this.sessionHelpService.getSecureSessionId();
            if (StringUtils.isEmpty((CharSequence)sessionId)) {
                sessionId = request.getSession().getId();
            }
            log.debug("secureToken : " + secureToken);
            SessionVO sessionVO = this.sessionService.findSessionBySessionId(sessionId);
            if (sessionVO == null || !ValidSessionType.TEMPORARY.getType().equals(sessionVO.getValidSession())) {
                throw new ISignPlusException(ISignPlusErrorCode.WRONG_REQUEST.getValue(), new String[0]);
            }
            agentId = sessionVO.getAgentServiceId();
            userId = sessionVO.getUserId();
            if (!"true".equals(isLogin)) {
                this.duplicationLoginHelpService.duplicationLoginCancelProcess(sessionVO, clientIp);
                return "redirect:/login.html?agentId=" + agentId;
            }
            AgentVO agentVO = this.agentService.findAgent(agentId, true);
            AuthenticationType authType = null;
            authType = agentVO.getAgentServiceFactor() == 1 ? agentVO.getFirstAuthenticationType() : agentVO.getSecoundAuthenticationType();
            this.duplicationLoginHelpService.duplicationLoginProcess(sessionVO, authType, clientIp);
            returnUrl = agentVO.getAuthorizationUrl();
            log.debug("returnUrl : " + returnUrl);
            this.sessionHelpService.setPageMovePermission(returnUrl);
            secureToken = sessionVO.getToken();
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        CommonAuthenticationResponseVO responseResult = new CommonAuthenticationResponseVO();
        responseResult.setResultCode(resultCode);
        responseResult.setSecureToken(secureToken);
        responseResult.setSecureSessionId(sessionId);
        responseResult.setResultMessage(resultMessage);
        responseResult.setReturnUrl(returnUrl);
        log.debug("resultResponse : " + responseResult);
        model.addAttribute("resultCode", (Object)resultCode);
        model.addAttribute("resultMessage", (Object)resultMessage);
        model.addAttribute("secureToken", (Object)secureToken);
        model.addAttribute("secureSessionId", (Object)sessionId);
        model.addAttribute("returnUrl", (Object)returnUrl);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        return "authentication/send";
    }
}
