/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model;

import java.io.Serializable;

public class EEWinPasswordRequest
implements Serializable {
    private static final long serialVersionUID = -2267213152557343407L;
    private String command = "";
    private String eeWinId = "";
    private String secureSessionId = "";
    private String clientIP = "";
    private String issacwebdata = "";

    public String getCommand() {
        return this.command;
    }

    public String getEeWinId() {
        return this.eeWinId;
    }

    public String getSecureSessionId() {
        return this.secureSessionId;
    }

    public String getClientIP() {
        return this.clientIP;
    }

    public String getIssacwebdata() {
        return this.issacwebdata;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public void setEeWinId(String eeWinId) {
        this.eeWinId = eeWinId;
    }

    public void setSecureSessionId(String secureSessionId) {
        this.secureSessionId = secureSessionId;
    }

    public void setClientIP(String clientIP) {
        this.clientIP = clientIP;
    }

    public void setIssacwebdata(String issacwebdata) {
        this.issacwebdata = issacwebdata;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinPasswordRequest)) {
            return false;
        }
        EEWinPasswordRequest other = (EEWinPasswordRequest)o;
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
        String this$issacwebdata = this.getIssacwebdata();
        String other$issacwebdata = other.getIssacwebdata();
        return !(this$issacwebdata == null ? other$issacwebdata != null : !this$issacwebdata.equals(other$issacwebdata));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinPasswordRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $command = this.getCommand();
        result = result * 59 + ($command == null ? 43 : $command.hashCode());
        String $eeWinId = this.getEeWinId();
        result = result * 59 + ($eeWinId == null ? 43 : $eeWinId.hashCode());
        String $secureSessionId = this.getSecureSessionId();
        result = result * 59 + ($secureSessionId == null ? 43 : $secureSessionId.hashCode());
        String $clientIP = this.getClientIP();
        result = result * 59 + ($clientIP == null ? 43 : $clientIP.hashCode());
        String $issacwebdata = this.getIssacwebdata();
        result = result * 59 + ($issacwebdata == null ? 43 : $issacwebdata.hashCode());
        return result;
    }

    public String toString() {
        return "EEWinPasswordRequest(command=" + this.getCommand() + ", eeWinId=" + this.getEeWinId() + ", secureSessionId=" + this.getSecureSessionId() + ", clientIP=" + this.getClientIP() + ", issacwebdata=" + this.getIssacwebdata() + ")";
    }
}
