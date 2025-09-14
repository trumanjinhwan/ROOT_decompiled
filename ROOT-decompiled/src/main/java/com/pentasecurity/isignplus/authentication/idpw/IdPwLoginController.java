/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.authentication.model.CommonAuthenticationResponseVO
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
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
 */
package com.pentasecurity.isignplus.authentication.idpw;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.idpw.IdPwLoginService;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.CommonAuthenticationResponseVO;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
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

@Controller
@RequestMapping(value={"/authentication/idpw"})
public class IdPwLoginController {
    private static final Logger log = LoggerFactory.getLogger(IdPwLoginController.class);
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private IdPwLoginService loginService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionHelpService sessionHelpService;
    @Autowired
    private AgentService agentService;

    @RequestMapping(value={"/idPwLogin.html"})
    public String idPwLoginPage(@RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="useOauth", required=false) Long useOauth, Model model, HttpServletRequest request) {
        int databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        if (useOauth != 0L) {
            boolean useNaver = this.configService.getBoolean(ISignPlusConfigKey.OAUTH_NAVER_USE_B);
            boolean useKakao = this.configService.getBoolean(ISignPlusConfigKey.OAUTH_KAKAO_USE_B);
            boolean useGoogle = this.configService.getBoolean(ISignPlusConfigKey.OAUTH_GOOGLE_USE_B);
            boolean useFacebook = this.configService.getBoolean(ISignPlusConfigKey.OAUTH_FACEBOOK_USE_B);
            boolean useWhale = this.configService.getBoolean(ISignPlusConfigKey.OAUTH_WHALE_USE_B);
            model.addAttribute("useNaver", (Object)useNaver);
            model.addAttribute("useKakao", (Object)useKakao);
            model.addAttribute("useGoogle", (Object)useGoogle);
            model.addAttribute("useFacebook", (Object)useFacebook);
            model.addAttribute("useWhale", (Object)useWhale);
        }
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("useOauth", (Object)useOauth);
        model.addAttribute("databaseMode", (Object)databaseMode);
        return "authentication/idpw/idPwLogin";
    }

    @RequestMapping(value={"/loginProcess"}, method={RequestMethod.POST})
    public String idPwLoginProcess(HttpServletRequest request, HttpSession session, Model model, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="id", required=false) String id, @RequestParam(value="pw", required=false) String pw, @RequestHeader(value="User-Agent", required=false) String userAgent) {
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
        log.debug("id : " + id);
        log.debug("userAgent : " + userAgent);
        log.debug("sessionId : " + sessionId);
        try {
            agentVO = this.agentService.findAgent(agentId, true);
            clientIp = Utility.getClientIP((HttpServletRequest)request);
            deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
            log.debug("clientIP : " + clientIp);
            log.debug("deviceName : " + deviceName);
            if (agentVO.getAuthType().equals("ssl")) {
                agentVO.setAuthType("idpw");
            }
            LoginVO loginVO = new LoginVO(agentId.longValue(), AuthenticationType.IDPW, clientIp, deviceName, sessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
            loginVO.setUserId(id);
            loginVO.setUserPw(pw);
            secureToken = this.loginService.loginProcess(loginVO);
            log.debug("secureToken : " + secureToken);
            sessionId = loginVO.getSessionId();
            String authorizedAuthTypes = loginVO.getAuthorizedAuthTypes();
            returnUrl = this.agentService.getReturnUrlAfterAuthSuccess(agentVO, AuthenticationType.IDPW, authorizedAuthTypes);
            log.debug("returnUrl : " + returnUrl);
            if (loginVO.isNotifyChangePassword()) {
                resultCode = ISignPlusErrorCode.NOTIFY_PASSWORD_CHANGE.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            } else {
                resultCode = ISignPlusErrorCode.SUCCESS.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            }
            isToken = "Y";
            reTry = "N";
            method = "checkToken";
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IDPW);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IDPW);
        }
        String externalPasswordChangePageUrl = this.passwordService.getPasswordChangePageUrl();
        this.sessionHelpService.setPageMovePermission(returnUrl);
        CommonAuthenticationResponseVO responseResult = new CommonAuthenticationResponseVO();
        responseResult.setResultCode(resultCode);
        responseResult.setSecureToken(secureToken);
        responseResult.setSecureSessionId(sessionId);
        responseResult.setResultMessage(resultMessage);
        responseResult.setReturnUrl(returnUrl);
        responseResult.setIsToken(isToken);
        responseResult.setReTry(reTry);
        log.debug("resultResponse : " + responseResult);
        model.addAttribute("resultCode", (Object)resultCode);
        model.addAttribute("resultMessage", (Object)resultMessage);
        model.addAttribute("secureToken", (Object)secureToken);
        model.addAttribute("secureSessionId", (Object)sessionId);
        model.addAttribute("returnUrl", (Object)returnUrl);
        model.addAttribute("userId", (Object)id);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("externalPasswordChangePageUrl", (Object)externalPasswordChangePageUrl);
        model.addAttribute("isToken", (Object)isToken);
        model.addAttribute("reTry", (Object)reTry);
        model.addAttribute("method", (Object)method);
        return "authentication/send";
    }
}
