/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.http.HttpServletRequest
 *  lotus.domino.NotesException
 *  lotus.domino.NotesFactory
 *  lotus.domino.Session
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.pentasecurity.isignplus.notes.v1;

import com.pentasecurity.isignplus.notes.v1.LtpaToken;
import javax.servlet.http.HttpServletRequest;
import lotus.domino.NotesException;
import lotus.domino.NotesFactory;
import lotus.domino.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DominoBridge {
    private static final Logger log = LoggerFactory.getLogger(DominoBridge.class);
    public Session dominoSession;
    public String dominoErrorText;
    public int dominoErrorID;

    public void openDominoSession(HttpServletRequest http, String dominoServer) {
        LtpaToken ltpaToken = new LtpaToken(http);
        try {
            String token = ltpaToken.getTokenString();
            if (token != null) {
                this.dominoSession = NotesFactory.createSession((String)dominoServer, (Object)token);
            }
        }
        catch (NotesException exception) {
            this.dominoErrorText = exception.text;
            this.dominoErrorID = exception.id;
            switch (this.dominoErrorID) {
                case 4612: {
                    log.debug("NotesException - " + this.dominoErrorID + " " + this.dominoErrorText);
                    break;
                }
                case 4488: {
                    log.debug("This user is not authorized to open DIIOP connections with the Domino server.  Check your DIIOP configuration.  NotesException - " + this.dominoErrorID + " " + this.dominoErrorText);
                    break;
                }
                case 4457: {
                    log.debug("Unable to open a DIIOP connection with " + this.dominoSession + ".  Make sure the DIIOP and HTTP tasks are running on the Domino server, and that ports are open.  NotesException - " + this.dominoErrorID + " " + this.dominoErrorText + ".");
                    break;
                }
                default: {
                    log.debug("NotesException - " + this.dominoErrorID + " " + this.dominoErrorText);
                    break;
                }
            }
        }
        catch (Exception exception) {
            log.debug("Exception:" + exception.toString());
        }
    }

    public void openDominoSession(String dominoServer, String username, String password) {
        try {
            this.dominoSession = NotesFactory.createSession((String)dominoServer, (String)username, (String)password);
        }
        catch (NotesException e) {
            this.dominoErrorText = e.text;
            this.dominoErrorID = e.id;
            switch (this.dominoErrorID) {
                case 4486: {
                    log.debug("Invalid password.");
                    break;
                }
                case 4487: {
                    log.debug("Invalid password.");
                    break;
                }
                case 4488: {
                    log.debug("Access denied.");
                    System.out.println("This user, " + username + ", is not authorized to open DIIOP connections with the Domino server.  Check your DIIOP configuration.  NotesException - " + this.dominoErrorID + " " + this.dominoErrorText);
                    break;
                }
                case 4457: {
                    log.debug("Unable to open a DIIOP connection with " + this.dominoSession + ".  Make sure the DIIOP and HTTP tasks are running on the Domino server, and that ports are open.  NotesException - " + this.dominoErrorID + " " + this.dominoErrorText + ".");
                    System.out.println();
                    break;
                }
                default: {
                    log.debug("NotesException - " + this.dominoErrorID + " " + this.dominoErrorText);
                    break;
                }
            }
        }
        catch (Exception exception) {
            log.debug("Exception:" + exception.toString());
        }
    }

    public void closeDominoSession() {
        try {
            this.dominoSession.recycle();
        }
        catch (NotesException exception) {
            log.debug("NotesException:" + exception.toString());
        }
        catch (Exception exception) {
            log.debug("Exception:" + exception.toString());
        }
    }

    public boolean isDominoSessionAvailable() {
        if (this.dominoSession == null) {
            return false;
        }
        return this.dominoSession.isValid();
    }
}
