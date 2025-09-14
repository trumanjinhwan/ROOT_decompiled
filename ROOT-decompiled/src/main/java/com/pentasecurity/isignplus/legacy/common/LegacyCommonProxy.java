/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.LoginController
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.token.model.TokenAuthorizationVO
 *  com.pentasecurity.isignplus.token.TokenContoller
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  javax.servlet.http.HttpSession
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.ui.Model
 */
package com.pentasecurity.isignplus.legacy.common;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.LoginController;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.token.model.TokenAuthorizationVO;
import com.pentasecurity.isignplus.legacy.common.model.LegacyAgentCommonVO;
import com.pentasecurity.isignplus.openapi.service.checkserver.OpenApiCheckServerController;
import com.pentasecurity.isignplus.openapi.service.checkserver.model.OpenApiCheckServerResponse;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.token.TokenContoller;
import java.util.HashMap;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

@Service
public class LegacyCommonProxy {
    private static final Logger log = LoggerFactory.getLogger(LegacyCommonProxy.class);
    @Autowired
    private OpenApiCheckServerController openApiCheckServerController;
    @Autowired
    private AgentService agentService;
    @Autowired
    private LoginController loginController;
    @Autowired
    private TokenContoller tokenContoller;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private ConfigService configService;

    public String checkAuthService(HttpServletRequest request) {
        String resultParam = "";
        OpenApiCheckServerResponse checkServerResponseParam = this.openApiCheckServerController.getServerStatus();
        log.debug("server status result : " + checkServerResponseParam.resultCode);
        if (checkServerResponseParam.resultCode.equals("000000")) {
            String agentId = request.getParameter("ssid");
            AgentVO agentVO = this.agentService.findAgent(Long.parseLong(agentId), true);
            String authMethod = agentVO.getAuthType();
            String useIsignPage = "";
            useIsignPage = agentVO.getUseIsignPage() == 1 ? "Y" : "N";
            resultParam = authMethod + ":" + useIsignPage;
        }
        log.debug("checkAuthService result Param : " + resultParam);
        return resultParam;
    }

    public String legacyCheckSsoLogon(HttpServletRequest request, Model model, HttpSession session) {
        String result = "";
        String userAgent = request.getHeader("User-Agent");
        String agentId = request.getParameter("ssid");
        String secureSessionId = request.getParameter("secureSessionId");
        log.debug("legacyCheckSsoLogon Method param [userAgent] : " + userAgent);
        log.debug("legacyCheckSsoLogon Method param [agentId] : " + agentId);
        log.debug("legacyCheckSsoLogon Method param [secureSessionId] : " + secureSessionId);
        try {
            String loginResult = this.loginController.integrationLoginPage(userAgent, Long.valueOf(agentId), secureSessionId, model, request, session);
            log.debug("integrationLoginPage Result String : " + loginResult);
            if (loginResult.equals("authentication/send")) {
                result = "0";
            } else if (loginResult.equals("token/loadToken")) {
                String secureToken = "";
                SessionVO sessionVO = this.sessionService.findSessionBySessionId(secureSessionId);
                if (!sessionVO.getToken().isEmpty()) {
                    secureToken = sessionVO.getToken();
                }
                log.debug("tokenCheckForCSMode Method param [secureToken] : " + secureToken);
                String tokenCheckResult = this.tokenContoller.tokenCheckForCSMode(secureToken, secureSessionId, Long.valueOf(agentId), request, session, model);
                if (tokenCheckResult.equals("authentication/send")) {
                    result = "0";
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        log.debug("legacyCheckSsoLogon result : " + result);
        return result;
    }

    public String legacyTokenVerify(LegacyAgentCommonVO legacyAgentCommonVO, HttpServletRequest request, HttpServletResponse response, HttpSession session) {
        if (legacyAgentCommonVO.getRequestData().equals("*")) {
            legacyAgentCommonVO.setRequestData("");
        }
        TokenAuthorizationVO tokenAuthorizationVO = this.tokenContoller.tokenVerify(legacyAgentCommonVO.getSecureToken(), legacyAgentCommonVO.getSecureSessionId(), legacyAgentCommonVO.getAgentId(), legacyAgentCommonVO.getClientIp(), legacyAgentCommonVO.getRequestData(), request, response, session);
        String legacyTokenVerifyResult = "";
        String userRquestData = "";
        log.debug("tokenVerify result Code : " + tokenAuthorizationVO.getResultCode());
        if (tokenAuthorizationVO.getResultCode().equals("000000")) {
            HashMap userInfoLIst = tokenAuthorizationVO.getUser();
            for (String key : userInfoLIst.keySet()) {
                String changeKeyName = "";
                changeKeyName = key.equals("id") ? "ID" : (key.equals("nameKor") ? "NAME_KOR" : (key.equals("nameEng") ? "NAME_ENG" : (key.equals("nameChn") ? "NAME_CHN" : (key.equals("lastLoginDate") ? "LAST_LOGIN_TIME" : key))));
                userRquestData = userRquestData + "&" + changeKeyName + "=" + (String)userInfoLIst.get(key);
            }
            String replaceToken = "";
            replaceToken = legacyAgentCommonVO.isCsMode() ? tokenAuthorizationVO.getSecureToken() : tokenAuthorizationVO.getSecureToken().replace("=", "*");
            legacyTokenVerifyResult = "SUCCESS_CODE=1&timeOut=" + this.configService.get(ISignPlusConfigKey.SESSION_MANAGE_SESSION_TIME_OUT_N.toString()) + "&secureToken=" + replaceToken + "&secureSessionId=" + legacyAgentCommonVO.getSecureSessionId() + "&reTry=N&method=checkToken" + userRquestData;
        } else {
            legacyTokenVerifyResult = tokenAuthorizationVO.getResultCode().equals("310012") || tokenAuthorizationVO.getResultCode().equals("310013") ? "SUCCESS_CODE=3&errMsg=" + tokenAuthorizationVO.getResultMessage() : "SUCCESS_CODE=2&errMsg=" + tokenAuthorizationVO.getResultMessage();
        }
        log.debug("legacyTokenVerify result : " + legacyTokenVerifyResult);
        return legacyTokenVerifyResult;
    }
}
