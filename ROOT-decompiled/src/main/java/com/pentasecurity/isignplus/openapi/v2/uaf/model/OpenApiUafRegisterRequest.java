/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.uaf.model;

import java.io.Serializable;

public class OpenApiUafRegisterRequest
implements Serializable {
    private String userId;
    private String userPassword;
    private String resultId;

    public String getUserId() {
        return this.userId;
    }

    public String getUserPassword() {
        return this.userPassword;
    }

    public String getResultId() {
        return this.resultId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }

    public void setResultId(String resultId) {
        this.resultId = resultId;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiUafRegisterRequest)) {
            return false;
        }
        OpenApiUafRegisterRequest other = (OpenApiUafRegisterRequest)o;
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
        if (this$userPassword == null ? other$userPassword != null : !this$userPassword.equals(other$userPassword)) {
            return false;
        }
        String this$resultId = this.getResultId();
        String other$resultId = other.getResultId();
        return !(this$resultId == null ? other$resultId != null : !this$resultId.equals(other$resultId));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiUafRegisterRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $userPassword = this.getUserPassword();
        result = result * 59 + ($userPassword == null ? 43 : $userPassword.hashCode());
        String $resultId = this.getResultId();
        result = result * 59 + ($resultId == null ? 43 : $resultId.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiUafRegisterRequest(userId=" + this.getUserId() + ", userPassword=" + this.getUserPassword() + ", resultId=" + this.getResultId() + ")";
    }
}
