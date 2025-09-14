/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.uaf.model;

public class OpenApiUafAuthenticateRequest {
    private String userId;
    private String uafAuthType;
    private String resultId;

    public String getUserId() {
        return this.userId;
    }

    public String getUafAuthType() {
        return this.uafAuthType;
    }

    public String getResultId() {
        return this.resultId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUafAuthType(String uafAuthType) {
        this.uafAuthType = uafAuthType;
    }

    public void setResultId(String resultId) {
        this.resultId = resultId;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiUafAuthenticateRequest)) {
            return false;
        }
        OpenApiUafAuthenticateRequest other = (OpenApiUafAuthenticateRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        String this$uafAuthType = this.getUafAuthType();
        String other$uafAuthType = other.getUafAuthType();
        if (this$uafAuthType == null ? other$uafAuthType != null : !this$uafAuthType.equals(other$uafAuthType)) {
            return false;
        }
        String this$resultId = this.getResultId();
        String other$resultId = other.getResultId();
        return !(this$resultId == null ? other$resultId != null : !this$resultId.equals(other$resultId));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiUafAuthenticateRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $uafAuthType = this.getUafAuthType();
        result = result * 59 + ($uafAuthType == null ? 43 : $uafAuthType.hashCode());
        String $resultId = this.getResultId();
        result = result * 59 + ($resultId == null ? 43 : $resultId.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiUafAuthenticateRequest(userId=" + this.getUserId() + ", uafAuthType=" + this.getUafAuthType() + ", resultId=" + this.getResultId() + ")";
    }
}
