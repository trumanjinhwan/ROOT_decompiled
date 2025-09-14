/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.eewin.model;

import java.io.Serializable;
import java.util.Date;

public class EEWinInfo
implements Serializable {
    private static final long serialVersionUID = 8614349755229163115L;
    private String eeWinId = "";
    private String clientIP = "";
    private String version = "";
    private String lastLoginUserId = "";
    private Date lastLoginDttm;
    private Date createDttm;

    public String getEeWinId() {
        return this.eeWinId;
    }

    public String getClientIP() {
        return this.clientIP;
    }

    public String getVersion() {
        return this.version;
    }

    public String getLastLoginUserId() {
        return this.lastLoginUserId;
    }

    public Date getLastLoginDttm() {
        return this.lastLoginDttm;
    }

    public Date getCreateDttm() {
        return this.createDttm;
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

    public void setLastLoginUserId(String lastLoginUserId) {
        this.lastLoginUserId = lastLoginUserId;
    }

    public void setLastLoginDttm(Date lastLoginDttm) {
        this.lastLoginDttm = lastLoginDttm;
    }

    public void setCreateDttm(Date createDttm) {
        this.createDttm = createDttm;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinInfo)) {
            return false;
        }
        EEWinInfo other = (EEWinInfo)o;
        if (!other.canEqual(this)) {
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
        String this$lastLoginUserId = this.getLastLoginUserId();
        String other$lastLoginUserId = other.getLastLoginUserId();
        if (this$lastLoginUserId == null ? other$lastLoginUserId != null : !this$lastLoginUserId.equals(other$lastLoginUserId)) {
            return false;
        }
        Date this$lastLoginDttm = this.getLastLoginDttm();
        Date other$lastLoginDttm = other.getLastLoginDttm();
        if (this$lastLoginDttm == null ? other$lastLoginDttm != null : !((Object)this$lastLoginDttm).equals(other$lastLoginDttm)) {
            return false;
        }
        Date this$createDttm = this.getCreateDttm();
        Date other$createDttm = other.getCreateDttm();
        return !(this$createDttm == null ? other$createDttm != null : !((Object)this$createDttm).equals(other$createDttm));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinInfo;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $eeWinId = this.getEeWinId();
        result = result * 59 + ($eeWinId == null ? 43 : $eeWinId.hashCode());
        String $clientIP = this.getClientIP();
        result = result * 59 + ($clientIP == null ? 43 : $clientIP.hashCode());
        String $version = this.getVersion();
        result = result * 59 + ($version == null ? 43 : $version.hashCode());
        String $lastLoginUserId = this.getLastLoginUserId();
        result = result * 59 + ($lastLoginUserId == null ? 43 : $lastLoginUserId.hashCode());
        Date $lastLoginDttm = this.getLastLoginDttm();
        result = result * 59 + ($lastLoginDttm == null ? 43 : ((Object)$lastLoginDttm).hashCode());
        Date $createDttm = this.getCreateDttm();
        result = result * 59 + ($createDttm == null ? 43 : ((Object)$createDttm).hashCode());
        return result;
    }

    public String toString() {
        return "EEWinInfo(eeWinId=" + this.getEeWinId() + ", clientIP=" + this.getClientIP() + ", version=" + this.getVersion() + ", lastLoginUserId=" + this.getLastLoginUserId() + ", lastLoginDttm=" + this.getLastLoginDttm() + ", createDttm=" + this.getCreateDttm() + ")";
    }
}
