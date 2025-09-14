/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  javax.servlet.http.HttpServletRequest
 *  org.aspectj.lang.JoinPoint
 *  org.aspectj.lang.annotation.Aspect
 *  org.aspectj.lang.annotation.Before
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 */
package com.pentasecurity.isignplus.aspect;

import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.session.SessionService;
import javax.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class CheckSsoLoginAspect {
    private static final Logger log = LoggerFactory.getLogger(CheckSsoLoginAspect.class);
    private final SessionService sessionService;
    private final ConfigService configService;

    @Autowired
    CheckSsoLoginAspect(SessionService sessionService, ConfigService configService) {
        this.sessionService = sessionService;
        this.configService = configService;
    }

    @Before(value="execution(* com.pentasecurity.isignplus.sap.controller.SapController.sapExecute(..))")
    public void checkSsoLogin(JoinPoint joinPoint) {
        HttpServletRequest request = null;
        for (Object obj : joinPoint.getArgs()) {
            if (!(obj instanceof HttpServletRequest)) continue;
            request = (HttpServletRequest)obj;
        }
        try {
            String session = "";
            boolean csMode = this.configService.getBoolean(ISignPlusConfigKey.CS_CONFIG_B);
            if (csMode) {
                session = request.getParameter("secureSessionId");
                if (StringUtil.isEmpty((CharSequence)session)) {
                    request.setAttribute("ssoLogged", (Object)false);
                    return;
                }
            } else {
                session = request.getSession().getId();
            }
            if (session != null && !session.isEmpty() && !this.checkSeesion(session)) {
                log.debug("checkSsoLogin Session is empty or null");
                request.setAttribute("ssoLogged", (Object)false);
                return;
            }
        }
        catch (Exception e) {
            log.debug("checkSsoLogin Exception : " + e);
            request.setAttribute("ssoLogged", (Object)false);
            return;
        }
        request.setAttribute("ssoLogged", (Object)true);
    }

    private boolean checkSeesion(String secureSessionId) {
        try {
            SessionVO sessionVO = this.sessionService.findSessionBySessionId(secureSessionId);
            if (sessionVO == null) {
                log.debug("SessionVO is null");
                return false;
            }
            if (sessionVO.getToken() == null || sessionVO.getToken().isEmpty()) {
                log.debug("Token is null");
                return false;
            }
        }
        catch (Exception e) {
            log.debug("checkSeesion Exception : " + e);
            return false;
        }
        return true;
    }
}
