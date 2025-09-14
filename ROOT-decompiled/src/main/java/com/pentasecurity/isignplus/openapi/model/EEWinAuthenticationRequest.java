/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model;

import java.io.Serializable;
import java.util.Map;

public class EEWinAuthenticationRequest
implements Serializable {
    private static final long serialVersionUID = -8251965392219914471L;
    private String command = "";
    private String eeWinId = "";
    private String authenticationId = "";
    private String secureSessionId = "";
    private String clientIP = "";
    private String isDuplicationLoginPass = "";
    private Map<String, String> requestData;

    public String getCommand() {
        return this.command;
    }

    public String getEeWinId() {
        return this.eeWinId;
    }

    public String getAuthenticationId() {
        return this.authenticationId;
    }

    public String getSecureSessionId() {
        return this.secureSessionId;
    }

    public String getClientIP() {
        return this.clientIP;
    }

    public String getIsDuplicationLoginPass() {
        return this.isDuplicationLoginPass;
    }

    public Map<String, String> getRequestData() {
        return this.requestData;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public void setEeWinId(String eeWinId) {
        this.eeWinId = eeWinId;
    }

    public void setAuthenticationId(String authenticationId) {
        this.authenticationId = authenticationId;
    }

    public void setSecureSessionId(String secureSessionId) {
        this.secureSessionId = secureSessionId;
    }

    public void setClientIP(String clientIP) {
        this.clientIP = clientIP;
    }

    public void setIsDuplicationLoginPass(String isDuplicationLoginPass) {
        this.isDuplicationLoginPass = isDuplicationLoginPass;
    }

    public void setRequestData(Map<String, String> requestData) {
        this.requestData = requestData;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinAuthenticationRequest)) {
            return false;
        }
        EEWinAuthenticationRequest other = (EEWinAuthenticationRequest)o;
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
        String this$authenticationId = this.getAuthenticationId();
        String other$authenticationId = other.getAuthenticationId();
        if (this$authenticationId == null ? other$authenticationId != null : !this$authenticationId.equals(other$authenticationId)) {
            return false;
        }
        String this$secureSessionId = this.getSecureSessionId();
        String other$secureSessionId = other.getSecureSessionId();
        if (this$secureSessionId == null ? other$secureSessionId != null : !this$secureSessionId.equals(other$secureSessionId)) {
            return false;
        }
        String this$clientIP = this.getClientIP();
        String other$clientIP = other.getClientIP();
        if (this$clientIP == null ? other$clientIP != null : !this$clientIP.equals(other$clientIP)) {
            return false;
        }
        String this$isDuplicationLoginPass = this.getIsDuplicationLoginPass();
        String other$isDuplicationLoginPass = other.getIsDuplicationLoginPass();
        if (this$isDuplicationLoginPass == null ? other$isDuplicationLoginPass != null : !this$isDuplicationLoginPass.equals(other$isDuplicationLoginPass)) {
            return false;
        }
        Map<String, String> this$requestData = this.getRequestData();
        Map<String, String> other$requestData = other.getRequestData();
        return !(this$requestData == null ? other$requestData != null : !((Object)this$requestData).equals(other$requestData));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinAuthenticationRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $command = this.getCommand();
        result = result * 59 + ($command == null ? 43 : $command.hashCode());
        String $eeWinId = this.getEeWinId();
        result = result * 59 + ($eeWinId == null ? 43 : $eeWinId.hashCode());
        String $authenticationId = this.getAuthenticationId();
        result = result * 59 + ($authenticationId == null ? 43 : $authenticationId.hashCode());
        String $secureSessionId = this.getSecureSessionId();
        result = result * 59 + ($secureSessionId == null ? 43 : $secureSessionId.hashCode());
        String $clientIP = this.getClientIP();
        result = result * 59 + ($clientIP == null ? 43 : $clientIP.hashCode());
        String $isDuplicationLoginPass = this.getIsDuplicationLoginPass();
        result = result * 59 + ($isDuplicationLoginPass == null ? 43 : $isDuplicationLoginPass.hashCode());
        Map<String, String> $requestData = this.getRequestData();
        result = result * 59 + ($requestData == null ? 43 : ((Object)$requestData).hashCode());
        return result;
    }

    public String toString() {
        return "EEWinAuthenticationRequest(command=" + this.getCommand() + ", eeWinId=" + this.getEeWinId() + ", authenticationId=" + this.getAuthenticationId() + ", secureSessionId=" + this.getSecureSessionId() + ", clientIP=" + this.getClientIP() + ", isDuplicationLoginPass=" + this.getIsDuplicationLoginPass() + ", requestData=" + this.getRequestData() + ")";
    }
}
