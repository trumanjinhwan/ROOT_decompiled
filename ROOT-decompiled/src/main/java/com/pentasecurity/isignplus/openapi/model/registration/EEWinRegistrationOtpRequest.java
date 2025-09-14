/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model.registration;

import java.io.Serializable;

public class EEWinRegistrationOtpRequest
implements Serializable {
    private static final long serialVersionUID = -246014469084092794L;
    private String serverKey = "";
    private String clientKey = "";
    private String userId = "";
    private String userPw = "";

    public String getServerKey() {
        return this.serverKey;
    }

    public String getClientKey() {
        return this.clientKey;
    }

    public String getUserId() {
        return this.userId;
    }

    public String getUserPw() {
        return this.userPw;
    }

    public void setServerKey(String serverKey) {
        this.serverKey = serverKey;
    }

    public void setClientKey(String clientKey) {
        this.clientKey = clientKey;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUserPw(String userPw) {
        this.userPw = userPw;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinRegistrationOtpRequest)) {
            return false;
        }
        EEWinRegistrationOtpRequest other = (EEWinRegistrationOtpRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$serverKey = this.getServerKey();
        String other$serverKey = other.getServerKey();
        if (this$serverKey == null ? other$serverKey != null : !this$serverKey.equals(other$serverKey)) {
            return false;
        }
        String this$clientKey = this.getClientKey();
        String other$clientKey = other.getClientKey();
        if (this$clientKey == null ? other$clientKey != null : !this$clientKey.equals(other$clientKey)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        String this$userPw = this.getUserPw();
        String other$userPw = other.getUserPw();
        return !(this$userPw == null ? other$userPw != null : !this$userPw.equals(other$userPw));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinRegistrationOtpRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $serverKey = this.getServerKey();
        result = result * 59 + ($serverKey == null ? 43 : $serverKey.hashCode());
        String $clientKey = this.getClientKey();
        result = result * 59 + ($clientKey == null ? 43 : $clientKey.hashCode());
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $userPw = this.getUserPw();
        result = result * 59 + ($userPw == null ? 43 : $userPw.hashCode());
        return result;
    }

    public String toString() {
        return "EEWinRegistrationOtpRequest(serverKey=" + this.getServerKey() + ", clientKey=" + this.getClientKey() + ", userId=" + this.getUserId() + ", userPw=" + this.getUserPw() + ")";
    }
}
