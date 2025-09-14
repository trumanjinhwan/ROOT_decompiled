/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.http.HttpSession
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.logout;

import com.pentasecurity.isignplus.session.SessionService;
import javax.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LogoutService {
    private static final Logger log = LoggerFactory.getLogger(LogoutService.class);
    @Autowired
    private SessionService sessionService;

    public void logout(HttpSession session) {
        this.removeLoginInfo(session);
        this.invalidateSession(session);
    }

    private void invalidateSession(HttpSession session) {
        session.invalidate();
    }

    private void removeLoginInfo(HttpSession session) {
        String sessionId = session.getId();
        this.sessionService.deleteSessionBySessionId(sessionId);
    }

    public void logout(HttpSession session, String secureSessionId, String userId) {
        this.sessionService.deleteSession(secureSessionId, userId);
        session.invalidate();
    }
}
