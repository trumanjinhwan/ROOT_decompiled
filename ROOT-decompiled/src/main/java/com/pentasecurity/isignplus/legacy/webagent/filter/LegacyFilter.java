/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  javax.servlet.Filter
 *  javax.servlet.FilterChain
 *  javax.servlet.FilterConfig
 *  javax.servlet.RequestDispatcher
 *  javax.servlet.ServletException
 *  javax.servlet.ServletRequest
 *  javax.servlet.ServletResponse
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  javax.servlet.http.HttpSession
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Component
 */
package com.pentasecurity.isignplus.legacy.webagent.filter;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LegacyFilter
implements Filter {
    private static final Logger log = LoggerFactory.getLogger(LegacyFilter.class);
    private final AgentService agentService;

    public LegacyFilter(AgentService agentService) {
        this.agentService = agentService;
    }

    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest)req;
        HttpServletResponse response = (HttpServletResponse)res;
        String requestURI = request.getRequestURI();
        log.debug("Legacy agent filter => Request URL : " + requestURI);
        if (requestURI.startsWith("/isignplus/index.jsp")) {
            String agentId = request.getParameter("ssid");
            HttpSession Session = ((HttpServletRequest)req).getSession();
            String LoginUrl = "/login.html?&agentId=" + agentId + "&secureSessionId=" + Session.getId();
            req.getRequestDispatcher(LoginUrl).forward(req, res);
            return;
        }
        if (requestURI.startsWith("/isignplus/logout.jsp")) {
            String LogoutUrl = "/logout.html?agentId=" + request.getParameter("ssid");
            req.getRequestDispatcher(LogoutUrl).forward(req, res);
            return;
        }
        if (requestURI.startsWith("/LoginServlet")) {
            String method = request.getParameter("method");
            String agentId = request.getParameter("ssid");
            log.debug("Legacy agent filter => Request URL [LoginServlet] method : " + method + ", agentId : " + agentId);
            if (method.equals("updateSecureToken")) {
                if (this.isWebAgent(request)) {
                    String forwardUrl = "/token/saveToken.html?agentId=" + agentId + "&legacyAgent=true";
                    log.debug("method name : " + method + ", forwardUrl Url : " + forwardUrl);
                    RequestDispatcher rd = request.getRequestDispatcher(forwardUrl);
                    rd.forward((ServletRequest)request, (ServletResponse)response);
                    return;
                }
            } else if (method.equals("idpwForm")) {
                if (this.isWebAgent(request)) {
                    try {
                        AuthenticationType authMethod = this.getAgentService(agentId).getFirstAuthenticationType();
                        String redirectUrl = authMethod.getUrl() + "?agentId=" + agentId;
                        log.debug("method name : " + method + ", redirect Url : " + redirectUrl);
                        response.sendRedirect(redirectUrl);
                        return;
                    }
                    catch (Exception e) {
                        log.debug("agent ID Empty", (Throwable)e);
                    }
                }
            } else if (method.equals("idpwProcess") || method.equals("idpwProcessEx")) {
                if (this.isWebAgent(request)) {
                    String forwardUrl = "";
                    String issacWebData = request.getParameter("issacweb_data");
                    forwardUrl = !issacWebData.isEmpty() ? "/authentication/issacweb/loginProcess?agentId=" + agentId + "&issacwebData=" + request.getParameter("issacweb_data") + "&legacyAgent=true" : "/authentication/idpw/loginProcess?agentId=" + agentId + "&legacyAgent=true";
                    log.debug("method name : " + method + ", forwardUrl Url : " + forwardUrl);
                    RequestDispatcher rd = request.getRequestDispatcher(forwardUrl);
                    rd.forward((ServletRequest)request, (ServletResponse)response);
                    return;
                }
            } else if (method.equals("pkiProcess") && this.isWebAgent(request)) {
                String forwardUrl = "/authentication/pki/loginProcess?agentId=" + agentId;
                log.debug("method name : " + method + ", forwardUrl Url : " + forwardUrl);
                RequestDispatcher rd = request.getRequestDispatcher(forwardUrl);
                rd.forward((ServletRequest)request, (ServletResponse)response);
                return;
            }
        }
        chain.doFilter(req, res);
    }

    public void destroy() {
    }

    public void init(FilterConfig fc) throws ServletException {
    }

    private AgentVO getAgentService(String agentId) throws Exception {
        log.debug("getAgentService, agentId : " + agentId + ", length = " + agentId.length() + ", isEmpty = " + agentId.isEmpty());
        if (agentId.isEmpty()) {
            throw new Exception("agent ID Empty");
        }
        return this.agentService.findAgent(Long.parseLong(agentId), true);
    }

    private boolean isWebAgent(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        return !userAgent.equals("CS-Agent");
    }
}
