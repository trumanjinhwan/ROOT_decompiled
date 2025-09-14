/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model;

import java.io.Serializable;

public class EEWinTokenAuthorizationRequest
implements Serializable {
    private static final long serialVersionUID = 8369962566067323353L;
    private String command;
    private String eeWinId;
    private String secureToken;
    private String secureSessionId;
    private String clientIP;

    public String getCommand() {
        return this.command;
    }

    public String getEeWinId() {
        return this.eeWinId;
    }

    public String getSecureToken() {
        return this.secureToken;
    }

    public String getSecureSessionId() {
        return this.secureSessionId;
    }

    public String getClientIP() {
        return this.clientIP;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public void setEeWinId(String eeWinId) {
        this.eeWinId = eeWinId;
    }

    public void setSecureToken(String secureToken) {
        this.secureToken = secureToken;
    }

    public void setSecureSessionId(String secureSessionId) {
        this.secureSessionId = secureSessionId;
    }

    public void setClientIP(String clientIP) {
        this.clientIP = clientIP;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinTokenAuthorizationRequest)) {
            return false;
        }
        EEWinTokenAuthorizationRequest other = (EEWinTokenAuthorizationRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$command = this.getCommand();
        String other$command = other.getCommand();
        if (this$command == null ? other$command != null : !this$command.equals(other$command)) {
            return false;
        }
        String this$eeWinId = this.getEeWinId();
        String other$eeWinId = other.getEeWinId();
        if (this$eeWinId == null ? other$eeWinId != null : !this$eeWinId.equals(other$eeWinId)) {
            return false;
        }
        String this$secureToken = this.getSecureToken();
        String other$secureToken = other.getSecureToken();
        if (this$secureToken == null ? other$secureToken != null : !this$secureToken.equals(other$secureToken)) {
            return false;
        }
        String this$secureSessionId = this.getSecureSessionId();
        String other$secureSessionId = other.getSecureSessionId();
        if (this$secureSessionId == null ? other$secureSessionId != null : !this$secureSessionId.equals(other$secureSessionId)) {
            return false;
        }
        String this$clientIP = this.getClientIP();
        String other$clientIP = other.getClientIP();
        return !(this$clientIP == null ? other$clientIP != null : !this$clientIP.equals(other$clientIP));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinTokenAuthorizationRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $command = this.getCommand();
        result = result * 59 + ($command == null ? 43 : $command.hashCode());
        String $eeWinId = this.getEeWinId();
        result = result * 59 + ($eeWinId == null ? 43 : $eeWinId.hashCode());
        String $secureToken = this.getSecureToken();
        result = result * 59 + ($secureToken == null ? 43 : $secureToken.hashCode());
        String $secureSessionId = this.getSecureSessionId();
        result = result * 59 + ($secureSessionId == null ? 43 : $secureSessionId.hashCode());
        String $clientIP = this.getClientIP();
        result = result * 59 + ($clientIP == null ? 43 : $clientIP.hashCode());
        return result;
    }

    public String toString() {
        return "EEWinTokenAuthorizationRequest(command=" + this.getCommand() + ", eeWinId=" + this.getEeWinId() + ", secureToken=" + this.getSecureToken() + ", secureSessionId=" + this.getSecureSessionId() + ", clientIP=" + this.getClientIP() + ")";
    }
}
