/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model;

import java.io.Serializable;

public class EEWinInfoRequest
implements Serializable {
    private static final long serialVersionUID = 8614349755229163115L;
    private String command = "";
    private String eeWinId = "";
    private String clientIP = "";
    private String version = "";
    private String userId = "";

    public String getCommand() {
        return this.command;
    }

    public String getEeWinId() {
        return this.eeWinId;
    }

    public String getClientIP() {
        return this.clientIP;
    }

    public String getVersion() {
        return this.version;
    }

    public String getUserId() {
        return this.userId;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public void setEeWinId(String eeWinId) {
        this.eeWinId = eeWinId;
    }

    public void setClientIP(String clientIP) {
        this.clientIP = clientIP;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinInfoRequest)) {
            return false;
        }
        EEWinInfoRequest other = (EEWinInfoRequest)o;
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
        String this$clientIP = this.getClientIP();
        String other$clientIP = other.getClientIP();
        if (this$clientIP == null ? other$clientIP != null : !this$clientIP.equals(other$clientIP)) {
            return false;
        }
        String this$version = this.getVersion();
        String other$version = other.getVersion();
        if (this$version == null ? other$version != null : !this$version.equals(other$version)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        return !(this$userId == null ? other$userId != null : !this$userId.equals(other$userId));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinInfoRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $command = this.getCommand();
        result = result * 59 + ($command == null ? 43 : $command.hashCode());
        String $eeWinId = this.getEeWinId();
        result = result * 59 + ($eeWinId == null ? 43 : $eeWinId.hashCode());
        String $clientIP = this.getClientIP();
        result = result * 59 + ($clientIP == null ? 43 : $clientIP.hashCode());
        String $version = this.getVersion();
        result = result * 59 + ($version == null ? 43 : $version.hashCode());
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        return result;
    }

    public String toString() {
        return "EEWinInfoRequest(command=" + this.getCommand() + ", eeWinId=" + this.getEeWinId() + ", clientIP=" + this.getClientIP() + ", version=" + this.getVersion() + ", userId=" + this.getUserId() + ")";
    }
}
