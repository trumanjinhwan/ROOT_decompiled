/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  javax.servlet.http.HttpSession
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.legacy.common;

import com.pentasecurity.isignplus.legacy.common.LegacyCommonProxy;
import com.pentasecurity.isignplus.legacy.common.model.LegacyAgentCommonVO;
import com.pentasecurity.isignplus.legacy.csagent.LegacyCsAgentProxy;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class LegacyCommonContrllor {
    private static final Logger log = LoggerFactory.getLogger(LegacyCommonContrllor.class);
    @Autowired
    private LegacyCommonProxy legacyCommonProxy;
    @Autowired
    private LegacyCsAgentProxy legacyCsAgentProxy;

    @ResponseBody
    @RequestMapping(value={"/LoginServlet"})
    public String loginServlet(HttpServletRequest request, HttpServletResponse response, Model model, HttpSession session) {
        String result = "";
        String method = request.getParameter("method");
        log.debug("LoginServlet method : " + method);
        if (method.equals("checkLogin") || method.equals("idpwForm")) {
            result = this.legacyCommonProxy.checkAuthService(request);
        } else if (method.equals("idpwProcess")) {
            String issacWebData = request.getParameter("issacweb_data");
            if (!issacWebData.isEmpty()) {
                result = this.legacyCsAgentProxy.legacyCsAgentLogin(request);
            }
        } else if (method.equals("updateSecureToken")) {
            LegacyAgentCommonVO legacyAgentCommonVO = new LegacyAgentCommonVO();
            legacyAgentCommonVO.setSecureToken(request.getParameter("secureToken").replace("*", "="));
            legacyAgentCommonVO.setSecureSessionId(request.getParameter("secureSessionId"));
            legacyAgentCommonVO.setAgentId(Long.valueOf(request.getParameter("ssid")));
            legacyAgentCommonVO.setClientIp("");
            legacyAgentCommonVO.setRequestData("");
            legacyAgentCommonVO.setOptionalTokenUpdate(true);
            legacyAgentCommonVO.setCsMode(true);
            log.debug("loginServlet RequestParam [SecureToken] : " + legacyAgentCommonVO.getSecureToken());
            log.debug("loginServlet RequestParam [SecureSessionId] : " + legacyAgentCommonVO.getSecureSessionId());
            log.debug("loginServlet RequestParam [agentId] : " + legacyAgentCommonVO.getAgentId());
            log.debug("loginServlet RequestParam [clientIp] : " + legacyAgentCommonVO.getClientIp());
            log.debug("loginServlet RequestParam [requestData] : " + legacyAgentCommonVO.getRequestData());
            log.debug("loginServlet RequestParam [optionalTokenUpdate] : " + legacyAgentCommonVO.isOptionalTokenUpdate());
            log.debug("loginServlet RequestParam [csMode] : " + legacyAgentCommonVO.isCsMode());
            result = this.legacyCommonProxy.legacyTokenVerify(legacyAgentCommonVO, request, response, session);
        } else if (method.equals("checkLogon")) {
            result = this.legacyCommonProxy.legacyCheckSsoLogon(request, model, session);
        } else if (method.equals("logout")) {
            result = this.legacyCsAgentProxy.legacyCsAgentLogout(request);
        }
        return result;
    }

    @ResponseBody
    @RequestMapping(value={"/authorization"}, produces={"text/plain; charset=EUC-KR"})
    public String authorization(@RequestParam(value="secureToken", required=false) String secureToken, @RequestParam(value="secureSessionId", required=false) String secureSessionId, @RequestParam(value="ssid", required=false) Long agentId, @RequestParam(value="clientIP", required=false) String clientIp, @RequestParam(value="REQUEST_DATA", required=false) String requestData, @RequestParam(value="optionalTokenUpdate", required=false, defaultValue="true") boolean optionalTokenUpdate, HttpServletRequest request, HttpServletResponse response, HttpSession session) {
        LegacyAgentCommonVO legacyAgentCommonVO = new LegacyAgentCommonVO();
        legacyAgentCommonVO.setSecureToken(secureToken.replace("*", "="));
        legacyAgentCommonVO.setSecureSessionId(secureSessionId);
        legacyAgentCommonVO.setAgentId(agentId);
        legacyAgentCommonVO.setClientIp(clientIp);
        legacyAgentCommonVO.setRequestData(requestData);
        legacyAgentCommonVO.setOptionalTokenUpdate(optionalTokenUpdate);
        String userAgent = request.getHeader("User-Agent");
        if (userAgent != null && userAgent.equals("CS-Agent")) {
            legacyAgentCommonVO.setCsMode(true);
        } else {
            legacyAgentCommonVO.setCsMode(false);
        }
        log.debug("authorization RequestParam [SecureToken] : " + legacyAgentCommonVO.getSecureToken());
        log.debug("authorization RequestParam [SecureSessionId] : " + legacyAgentCommonVO.getSecureSessionId());
        log.debug("authorization RequestParam [agentId] : " + legacyAgentCommonVO.getAgentId());
        log.debug("authorization RequestParam [clientIp] : " + legacyAgentCommonVO.getClientIp());
        log.debug("authorization RequestParam [requestData] : " + legacyAgentCommonVO.getRequestData());
        log.debug("authorization RequestParam [optionalTokenUpdate] : " + legacyAgentCommonVO.isOptionalTokenUpdate());
        log.debug("authorization RequestParam [csMode] : " + legacyAgentCommonVO.isCsMode());
        return this.legacyCommonProxy.legacyTokenVerify(legacyAgentCommonVO, request, response, session);
    }
}
