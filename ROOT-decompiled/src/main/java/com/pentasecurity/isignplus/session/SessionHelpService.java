/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.http.HttpSession
 *  org.springframework.stereotype.Service
 *  org.springframework.web.context.request.RequestContextHolder
 *  org.springframework.web.context.request.ServletRequestAttributes
 */
package com.pentasecurity.isignplus.session;

import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class SessionHelpService {
    private static final String PAGE_MOVE_PERMISSION = "PAGE_MOVE_PERMISSION";
    private static final String SECURE_SESSION_ID = "SECURE_SESSION_ID";

    public SessionHelpService() {
        System.out.println("load SessionHelpService");
    }

    public void setPageMovePermission(String permission) {
        RequestContextHolder.getRequestAttributes().setAttribute(PAGE_MOVE_PERMISSION, (Object)permission, 1);
    }

    public String getPageMovePermission() {
        Object permissionOjb = RequestContextHolder.getRequestAttributes().getAttribute(PAGE_MOVE_PERMISSION, 1);
        String permission = permissionOjb == null ? "" : (String)permissionOjb;
        return permission;
    }

    public void removePageMovePermission() {
        RequestContextHolder.getRequestAttributes().removeAttribute(PAGE_MOVE_PERMISSION, 1);
    }

    public void setSecureSessionId(String secureSessionId) {
        RequestContextHolder.getRequestAttributes().setAttribute(SECURE_SESSION_ID, (Object)secureSessionId, 1);
    }

    public String getSecureSessionId() {
        Object secureSessionIdObj = RequestContextHolder.getRequestAttributes().getAttribute(SECURE_SESSION_ID, 1);
        String secureSessionId = secureSessionIdObj == null ? "" : (String)secureSessionIdObj;
        return secureSessionId;
    }

    public void removeSecureSessionId() {
        RequestContextHolder.getRequestAttributes().removeAttribute(SECURE_SESSION_ID, 1);
    }

    public void invalidateSession(int sessionTimeoutMin) {
        ServletRequestAttributes attr = (ServletRequestAttributes)RequestContextHolder.currentRequestAttributes();
        HttpSession session = attr.getRequest().getSession();
        String samlRequest = (String)session.getAttribute("SAMLRequest");
        String relayState = (String)session.getAttribute("RelayState");
        session.invalidate();
        HttpSession newSession = attr.getRequest().getSession();
        newSession.setAttribute("SAMLRequest", (Object)samlRequest);
        newSession.setAttribute("RelayState", (Object)relayState);
        newSession.setMaxInactiveInterval(sessionTimeoutMin * 60);
    }

    public String getSessionId() {
        return RequestContextHolder.getRequestAttributes().getSessionId();
    }
}
