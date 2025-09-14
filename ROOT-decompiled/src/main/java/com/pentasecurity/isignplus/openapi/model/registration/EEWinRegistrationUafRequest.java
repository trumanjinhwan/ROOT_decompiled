/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model.registration;

import java.io.Serializable;

public class EEWinRegistrationUafRequest
implements Serializable {
    private static final long serialVersionUID = 6158068829308455447L;
    private String userId = "";
    private String userPw = "";

    public String getUserId() {
        return this.userId;
    }

    public String getUserPw() {
        return this.userPw;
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
        if (!(o instanceof EEWinRegistrationUafRequest)) {
            return false;
        }
        EEWinRegistrationUafRequest other = (EEWinRegistrationUafRequest)o;
        if (!other.canEqual(this)) {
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
        return other instanceof EEWinRegistrationUafRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $userPw = this.getUserPw();
        result = result * 59 + ($userPw == null ? 43 : $userPw.hashCode());
        return result;
    }

    public String toString() {
        return "EEWinRegistrationUafRequest(userId=" + this.getUserId() + ", userPw=" + this.getUserPw() + ")";
    }
}
