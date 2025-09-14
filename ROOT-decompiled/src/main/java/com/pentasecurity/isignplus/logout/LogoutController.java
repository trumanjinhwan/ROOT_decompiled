/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  javax.servlet.http.Cookie
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 */
package com.pentasecurity.isignplus.logout;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.logout.LogoutService;
import com.pentasecurity.isignplus.session.SessionHelpService;
import com.pentasecurity.isignplus.session.SessionService;
import java.util.List;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LogoutController {
    private static final Logger log = LoggerFactory.getLogger(LogoutController.class);
    @Autowired
    private LogoutService logoutService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private SessionHelpService sessionHelpService;
    @Autowired
    private AgentService agentService;

    @RequestMapping(value={"/logout"})
    public String logout(@RequestHeader(value="User-Agent", required=false) String userAgent, @RequestParam(value="agentId", required=false) Long agentId, HttpServletRequest request, HttpServletResponse response, HttpSession session, Model model) {
        String sessionId;
        String afterLogoutUrl;
        log.debug("agentId : " + agentId);
        if (agentId == null) {
            AgentVO agentVO = this.agentService.findDefaultAgent();
            log.debug("default Agent ID : " + agentVO.getSid());
            agentId = agentVO.getSid();
        }
        if (StringUtil.isEmpty((CharSequence)(afterLogoutUrl = this.agentService.findAfterLogoutUrl(agentId)))) {
            afterLogoutUrl = "/login.html";
        }
        if (StringUtils.isEmpty((CharSequence)(sessionId = this.sessionHelpService.getSecureSessionId()))) {
            sessionId = session.getId();
        }
        boolean csMode = this.configService.getBoolean(ISignPlusConfigKey.CS_CONFIG_B);
        String userId = this.sessionService.findUserIdBySessionId(sessionId);
        boolean totalLogout = this.configService.getBoolean(ISignPlusConfigKey.LOGOUT_URL_PAGE_USE_B);
        this.sessionHelpService.removeSecureSessionId();
        if (StringUtils.isNotEmpty((CharSequence)userId)) {
            if (csMode) {
                if (userAgent.toLowerCase().indexOf("isignplus_hybrid".toLowerCase()) != -1) {
                    this.logoutService.logout(session, sessionId, userId);
                } else if (userAgent.toLowerCase().indexOf("Android".toLowerCase()) != -1 || userAgent.toLowerCase().indexOf("iPhone".toLowerCase()) != -1 || userAgent.toLowerCase().indexOf("iPad".toLowerCase()) != -1) {
                    this.logoutService.logout(session);
                } else {
                    this.logoutService.logout(session, sessionId, userId);
                }
            } else {
                this.logoutService.logout(session);
            }
            UserLogDataVO userLogDataVO = new UserLogDataVO();
            userLogDataVO.setUserId(userId);
            userLogDataVO.setDttm(Utility.now());
            userLogDataVO.setAgentServiceId(agentId);
            userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
            userLogDataVO.setLogCode(LogCode.USER_LOG_LOGOUT_SUCCESS.getLogCode());
            userLogDataVO.setDetail(MessageUtil.get((Integer)LogCode.USER_LOG_LOGOUT_USER.getLogCode()));
            this.loggerService.insertUserLog(userLogDataVO);
        }
        if (this.configService.getBoolean(ISignPlusConfigKey.NOTES_CONFIG_B)) {
            String domain = request.getServerName();
            domain = domain.substring(domain.indexOf(".") + 1);
            String notesCookie = this.configService.get(ISignPlusConfigKey.NOTES_COOKIE_NAME_T);
            int notesMode = this.configService.getInt(ISignPlusConfigKey.NOTES_MODE_N);
            int notesVersion = this.configService.getInt(ISignPlusConfigKey.NOTES_VERSION_N);
            if (notesMode != 1) {
                if (notesCookie == null || notesCookie.isEmpty()) {
                    notesCookie = notesVersion == 1 ? "LtpaToken" : "LtpaToken2";
                }
            } else {
                notesCookie = "LtpaToken";
            }
            Cookie LtpaToken = new Cookie(notesCookie, null);
            LtpaToken.setMaxAge(0);
            LtpaToken.setDomain(domain);
            response.addCookie(LtpaToken);
        }
        if (totalLogout) {
            int delayTime = this.configService.getInt(ISignPlusConfigKey.LOGOUT_URL_PAGE_DELAY_TIME_N) * 1000;
            List<String> logoutUrlList = this.agentService.findLogoutUrlList();
            model.addAttribute("delayTime", (Object)delayTime);
            model.addAttribute("logoutUrlList", logoutUrlList);
        }
        String whiteList = this.configService.get(ISignPlusConfigKey.DAMO_WA_WHITE_LIST_T);
        model.addAttribute("whiteList", (Object)whiteList);
        model.addAttribute("totalLogout", (Object)totalLogout);
        model.addAttribute("userAgent", (Object)userAgent);
        model.addAttribute("csMode", (Object)csMode);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("afterLogoutUrl", (Object)afterLogoutUrl);
        return "authentication/logout";
    }
}
