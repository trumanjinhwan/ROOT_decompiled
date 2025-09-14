/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.http.Cookie
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  lotus.domino.NotesException
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.pentasecurity.isignplus.notes.v1;

import com.pentasecurity.isignplus.notes.v1.DominoBridge;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lotus.domino.NotesException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LtpaToken {
    private static final Logger log = LoggerFactory.getLogger(LtpaToken.class);
    public HttpServletRequest request;
    private String token;
    public String dominoErrorText;
    public int dominoErrorID;
    public static final String cookieNameLtpaToken = "LtpaToken";

    public LtpaToken(HttpServletRequest request) {
        this.request = request;
        this.token = this.getCookieValue(cookieNameLtpaToken);
    }

    public LtpaToken(String dominoServer, String username, String password) {
        if (username.equals("")) {
            this.dominoErrorID = 4487;
            this.dominoErrorText = "Invalid user name/password";
            return;
        }
        if (password.equals("")) {
            this.dominoErrorID = 4486;
            this.dominoErrorText = "Invalid user name/password";
            return;
        }
        DominoBridge dominoBridge = new DominoBridge();
        dominoBridge.openDominoSession(dominoServer, username, password);
        if (dominoBridge.isDominoSessionAvailable()) {
            try {
                this.token = dominoBridge.dominoSession.getSessionToken();
            }
            catch (NotesException exception) {
                log.debug("NotesException:" + exception.toString());
                throw new RuntimeException(exception);
            }
            dominoBridge.closeDominoSession();
        } else {
            this.dominoErrorID = dominoBridge.dominoErrorID;
            this.dominoErrorText = dominoBridge.dominoErrorText;
            log.debug("dominoErrorID:" + this.dominoErrorID);
            log.debug("dominoErrorText:" + this.dominoErrorText);
        }
    }

    private String getCookieValue(String cookieName) {
        Cookie[] cookies = null;
        try {
            cookies = this.request.getCookies();
            if (cookies != null) {
                for (int iCookieCounter = 0; iCookieCounter < cookies.length; ++iCookieCounter) {
                    if (!cookies[iCookieCounter].getName().toLowerCase().equals(cookieName.toLowerCase())) continue;
                    return cookies[iCookieCounter].getValue();
                }
            }
            return null;
        }
        catch (Exception exception) {
            log.debug("Exception:" + exception.toString());
            return null;
        }
    }

    public boolean setCookie(HttpServletResponse response, String ltpaTokenCookieDomain) {
        if (this.token == null) {
            return false;
        }
        Cookie cookie = new Cookie(cookieNameLtpaToken, this.token);
        cookie.setDomain(ltpaTokenCookieDomain);
        cookie.setPath("/");
        response.addCookie(cookie);
        return true;
    }

    public String getTokenString() {
        return this.token;
    }

    public boolean isValid() {
        if (this.token == null) {
            return false;
        }
        return !this.token.equals("");
    }
}
