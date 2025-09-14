/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.uaf.model;

import java.io.Serializable;

public class OpenApiUafUnregisterRequest
implements Serializable {
    private String userId;
    private String userPassword;

    public String getUserId() {
        return this.userId;
    }

    public String getUserPassword() {
        return this.userPassword;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiUafUnregisterRequest)) {
            return false;
        }
        OpenApiUafUnregisterRequest other = (OpenApiUafUnregisterRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        String this$userPassword = this.getUserPassword();
        String other$userPassword = other.getUserPassword();
        return !(this$userPassword == null ? other$userPassword != null : !this$userPassword.equals(other$userPassword));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiUafUnregisterRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $userPassword = this.getUserPassword();
        result = result * 59 + ($userPassword == null ? 43 : $userPassword.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiUafUnregisterRequest(userId=" + this.getUserId() + ", userPassword=" + this.getUserPassword() + ")";
    }
}
