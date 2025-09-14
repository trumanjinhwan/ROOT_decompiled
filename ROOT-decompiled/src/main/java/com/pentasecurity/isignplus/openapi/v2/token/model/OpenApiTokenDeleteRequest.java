/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.token.model;

import java.io.Serializable;

public class OpenApiTokenDeleteRequest
implements Serializable {
    private static final long serialVersionUID = -3407207655458712666L;
    private String secureSessionId;
    private String secureToken;
    private String userId;

    public String getSecureSessionId() {
        return this.secureSessionId;
    }

    public String getSecureToken() {
        return this.secureToken;
    }

    public String getUserId() {
        return this.userId;
    }

    public void setSecureSessionId(String secureSessionId) {
        this.secureSessionId = secureSessionId;
    }

    public void setSecureToken(String secureToken) {
        this.secureToken = secureToken;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiTokenDeleteRequest)) {
            return false;
        }
        OpenApiTokenDeleteRequest other = (OpenApiTokenDeleteRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$secureSessionId = this.getSecureSessionId();
        String other$secureSessionId = other.getSecureSessionId();
        if (this$secureSessionId == null ? other$secureSessionId != null : !this$secureSessionId.equals(other$secureSessionId)) {
            return false;
        }
        String this$secureToken = this.getSecureToken();
        String other$secureToken = other.getSecureToken();
        if (this$secureToken == null ? other$secureToken != null : !this$secureToken.equals(other$secureToken)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        return !(this$userId == null ? other$userId != null : !this$userId.equals(other$userId));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiTokenDeleteRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $secureSessionId = this.getSecureSessionId();
        result = result * 59 + ($secureSessionId == null ? 43 : $secureSessionId.hashCode());
        String $secureToken = this.getSecureToken();
        result = result * 59 + ($secureToken == null ? 43 : $secureToken.hashCode());
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiTokenDeleteRequest(secureSessionId=" + this.getSecureSessionId() + ", secureToken=" + this.getSecureToken() + ", userId=" + this.getUserId() + ")";
    }
}
