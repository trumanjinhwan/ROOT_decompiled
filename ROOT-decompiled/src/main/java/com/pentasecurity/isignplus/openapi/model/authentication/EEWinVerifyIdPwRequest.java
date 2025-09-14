/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model.authentication;

import java.io.Serializable;

public class EEWinVerifyIdPwRequest
implements Serializable {
    private static final long serialVersionUID = -1867477028225255568L;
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
        if (!(o instanceof EEWinVerifyIdPwRequest)) {
            return false;
        }
        EEWinVerifyIdPwRequest other = (EEWinVerifyIdPwRequest)o;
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
        return other instanceof EEWinVerifyIdPwRequest;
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
        return "EEWinVerifyIdPwRequest(userId=" + this.getUserId() + ", userPw=" + this.getUserPw() + ")";
    }
}
