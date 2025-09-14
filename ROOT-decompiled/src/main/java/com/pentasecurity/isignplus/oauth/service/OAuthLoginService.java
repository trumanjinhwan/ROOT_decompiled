/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.core.exceptions.OAuthException
 *  com.github.scribejava.core.model.Response
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.LoginTemplate
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  javax.servlet.http.HttpServletRequest
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.oauth.service;

import com.github.scribejava.core.exceptions.OAuthException;
import com.github.scribejava.core.model.Response;
import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.LoginTemplate;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.oauth.component.OAuth20;
import com.pentasecurity.isignplus.oauth.component.OAuthServerFactory;
import com.pentasecurity.isignplus.oauth.model.OAuthCallback;
import com.pentasecurity.isignplus.oauth.model.OAuthLogin;
import com.pentasecurity.isignplus.oauth.model.OAuthToken;
import com.pentasecurity.isignplus.oauth.model.OAuthUser;
import com.pentasecurity.isignplus.oauth.service.OAuthTokenService;
import com.pentasecurity.isignplus.oauth.service.OAuthUserService;
import com.pentasecurity.isignplus.session.SessionHelpService;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class OAuthLoginService
extends LoginTemplate {
    private static final Logger log = LoggerFactory.getLogger(OAuthLoginService.class);
    private final AgentService agentService;
    private final OAuthTokenService oAuthTokenService;
    private final SessionHelpService sessionHelpService;
    private final OAuthServerFactory oAuthServerFactory;
    private final OAuthUserService oAuthUserService;
    private final LoggerService loggerService;

    @Autowired
    public OAuthLoginService(AgentService agentService, OAuthTokenService oAuthTokenService, SessionHelpService sessionHelpService, OAuthServerFactory oAuthServerFactory, OAuthUserService oAuthUserService, LoggerService loggerService) {
        this.agentService = agentService;
        this.oAuthTokenService = oAuthTokenService;
        this.sessionHelpService = sessionHelpService;
        this.oAuthServerFactory = oAuthServerFactory;
        this.oAuthUserService = oAuthUserService;
        this.loggerService = loggerService;
    }

    public OAuthLogin.Response oAuthLoginProcess(OAuthCallback oAuthCallback, HttpServletRequest request) {
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String type = AuthenticationType.OAUTH.getType();
        String id = "";
        String returnUrl = "";
        String resultCode = "";
        String resultMessage = "";
        String userAgent = oAuthCallback.getUserAgent();
        String site = oAuthCallback.getSite();
        String code = oAuthCallback.getCode();
        Long agentId = oAuthCallback.getAgentId();
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        AgentVO agentVO = new AgentVO();
        OAuthLogin.Response response = new OAuthLogin.Response();
        try {
            OAuth20 oAuth20 = this.oAuthServerFactory.createOAuth20(site);
            OAuthToken.Request tokenRequest = new OAuthToken.Request();
            tokenRequest.setAgentId(agentId);
            tokenRequest.setCode(code);
            Response tokenResponse = this.oAuthTokenService.requestToken(oAuth20, tokenRequest, request);
            OAuthUser.Save oAuthUserSave = new OAuthUser.Save();
            oAuthUserSave.setResponse(tokenResponse);
            oAuthUserSave.setSite(site);
            oAuthUserSave.setType(type);
            id = this.oAuthUserService.saveOAuthUser(oAuth20, oAuthUserSave, request);
            agentVO = this.agentService.findAgent(agentId, true);
            OAuthLogin.Request oAuthLogin = new OAuthLogin.Request();
            oAuthLogin.setIp(clientIp);
            oAuthLogin.setAgentId(agentId);
            oAuthLogin.setUserAgent(userAgent);
            oAuthLogin.setId(id);
            response = this.ssoLogin(oAuthLogin, agentVO, request);
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IDPW);
            response.setResultCode(resultCode);
            response.setResultMessage(resultMessage);
            response.setReturnUrl(returnUrl);
        }
        catch (OAuthException e) {
            userLogDataVO.setUserId(site);
            userLogDataVO.setUserName(type);
            userLogDataVO.setDttm(Utility.now());
            userLogDataVO.setAgentServiceId(agentId);
            userLogDataVO.setUserIp(clientIp);
            userLogDataVO.setLogCode(LogCode.USER_LOG_LOGIN_FAIL.getLogCode());
            userLogDataVO.setDetail(e.getMessage());
            this.loggerService.insertUserLog(userLogDataVO);
            response.setErrorUri("forward:/error.html?agentId=" + agentId);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IDPW);
            response.setResultCode(resultCode);
            response.setResultMessage(resultMessage);
            response.setReturnUrl(returnUrl);
        }
        return response;
    }

    private OAuthLogin.Response ssoLogin(OAuthLogin.Request oAuthLogin, AgentVO agentVO, HttpServletRequest request) {
        String sessionId = this.sessionHelpService.getSecureSessionId();
        String clientIp = oAuthLogin.getIp();
        String userAgent = oAuthLogin.getUserAgent();
        String id = oAuthLogin.getId();
        Long agentId = oAuthLogin.getAgentId();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        LoginVO loginVO = new LoginVO(agentId.longValue(), AuthenticationType.IDPW, clientIp, deviceName, sessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
        loginVO.setUserId(id);
        String secureToken = this.loginProcess(loginVO);
        log.debug("secureToken : " + secureToken);
        sessionId = loginVO.getSessionId();
        String authorizedAuthTypes = loginVO.getAuthorizedAuthTypes();
        String returnUrl = this.agentService.getReturnUrlAfterAuthSuccess(agentVO, AuthenticationType.IDPW, authorizedAuthTypes);
        log.debug("returnUrl : " + returnUrl);
        String resultCode = ISignPlusErrorCode.SUCCESS.getValue();
        String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        OAuthLogin.Response response = new OAuthLogin.Response();
        response.setId(id);
        response.setReturnUrl(returnUrl);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setSecureToken(secureToken);
        response.setSecureSessionId(sessionId);
        response.setIsToken("Y");
        response.setReTry("N");
        response.setMethod("checkToken");
        log.debug("resultResponse : " + (Object)((Object)response));
        return response;
    }

    public void verifyUserAccount(LoginVO loginVO) {
    }
}
