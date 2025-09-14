/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.http.HttpServletRequest
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 */
package com.pentasecurity.isignplus.oauth;

import com.pentasecurity.isignplus.oauth.component.OAuth20;
import com.pentasecurity.isignplus.oauth.component.OAuthServerFactory;
import com.pentasecurity.isignplus.oauth.model.OAuthCallback;
import com.pentasecurity.isignplus.oauth.model.OAuthLogin;
import com.pentasecurity.isignplus.oauth.service.OAuthLoginService;
import com.pentasecurity.isignplus.session.SessionHelpService;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping(value={"authentication/oauth2"})
public class OAuthLoginController {
    private static final Logger log = LoggerFactory.getLogger(OAuthLoginController.class);
    private final OAuthServerFactory oAuthServerFactory;
    private final SessionHelpService sessionHelpService;
    private final OAuthLoginService oAuthLoginService;

    @Autowired
    public OAuthLoginController(OAuthServerFactory oAuthServerFactory, SessionHelpService sessionHelpService, OAuthLoginService oAuthLoginService) {
        this.oAuthServerFactory = oAuthServerFactory;
        this.sessionHelpService = sessionHelpService;
        this.oAuthLoginService = oAuthLoginService;
    }

    @RequestMapping(value={"/{site}/authentication"})
    public String redirectLoginPage(@PathVariable(value="site") String site, @RequestParam(value="agentId", required=false) Long agentId) {
        OAuth20 oAuth20 = this.oAuthServerFactory.createOAuth20(site);
        return "redirect:" + oAuth20.createOAuthService(agentId).getAuthorizationUrl();
    }

    @RequestMapping(value={"/{site}/callback"})
    public String callBack(@RequestHeader(value="User-Agent", required=false) String userAgent, @RequestParam(value="code", required=false) String code, @RequestParam(value="state", required=false) String state, @RequestParam(value="agentId", required=false) Long agentId, @PathVariable(value="site") String site, HttpServletRequest request, Model model) {
        if (code == null || code.isEmpty()) {
            return "redirect:/login.html?agentId=" + agentId;
        }
        OAuthCallback oAuthCallback = new OAuthCallback();
        oAuthCallback.setAgentId(agentId);
        oAuthCallback.setCode(code);
        oAuthCallback.setUserAgent(userAgent);
        oAuthCallback.setSite(site);
        OAuthLogin.Response response = this.oAuthLoginService.oAuthLoginProcess(oAuthCallback, request);
        if (response.checkError()) {
            return response.getErrorUri();
        }
        this.sessionHelpService.setPageMovePermission(response.getReturnUrl());
        model.addAttribute("resultCode", (Object)response.getResultCode());
        model.addAttribute("resultMessage", (Object)response.getResultMessage());
        model.addAttribute("returnUrl", (Object)response.getReturnUrl());
        model.addAttribute("userId", (Object)response.getId());
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("secureToken", (Object)response.getSecureToken());
        model.addAttribute("secureSessionId", (Object)response.getSecureSessionId());
        model.addAttribute("isToken", (Object)response.getIsToken());
        model.addAttribute("reTry", (Object)response.getReTry());
        model.addAttribute("method", (Object)response.getMethod());
        return "authentication/send";
    }
}
