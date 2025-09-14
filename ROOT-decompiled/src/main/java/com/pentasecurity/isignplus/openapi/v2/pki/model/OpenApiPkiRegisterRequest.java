/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.pki.model;

import java.io.Serializable;

public class OpenApiPkiRegisterRequest
implements Serializable {
    private static final long serialVersionUID = -8571478747190228712L;
    private String userId;
    private String userCert;

    public String getUserId() {
        return this.userId;
    }

    public String getUserCert() {
        return this.userCert;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUserCert(String userCert) {
        this.userCert = userCert;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiPkiRegisterRequest)) {
            return false;
        }
        OpenApiPkiRegisterRequest other = (OpenApiPkiRegisterRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        String this$userCert = this.getUserCert();
        String other$userCert = other.getUserCert();
        return !(this$userCert == null ? other$userCert != null : !this$userCert.equals(other$userCert));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiPkiRegisterRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $userCert = this.getUserCert();
        result = result * 59 + ($userCert == null ? 43 : $userCert.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiPkiRegisterRequest(userId=" + this.getUserId() + ", userCert=" + this.getUserCert() + ")";
    }
}
