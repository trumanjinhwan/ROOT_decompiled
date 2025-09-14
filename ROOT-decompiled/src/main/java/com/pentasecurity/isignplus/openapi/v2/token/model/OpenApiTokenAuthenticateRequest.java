/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.token.model;

import java.io.Serializable;

public class OpenApiTokenAuthenticateRequest
implements Serializable {
    private static final long serialVersionUID = -8571478747190228712L;
    private String secureToken;
    private String secureSessionId;
    private String userId;
    private String agentServiceId;
    private String clientIp;

    public long getAgentServiceId() {
        return Long.parseLong(this.agentServiceId);
    }

    public String getSecureToken() {
        return this.secureToken;
    }

    public String getSecureSessionId() {
        return this.secureSessionId;
    }

    public String getUserId() {
        return this.userId;
    }

    public String getClientIp() {
        return this.clientIp;
    }

    public void setSecureToken(String secureToken) {
        this.secureToken = secureToken;
    }

    public void setSecureSessionId(String secureSessionId) {
        this.secureSessionId = secureSessionId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setAgentServiceId(String agentServiceId) {
        this.agentServiceId = agentServiceId;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiTokenAuthenticateRequest)) {
            return false;
        }
        OpenApiTokenAuthenticateRequest other = (OpenApiTokenAuthenticateRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$secureToken = this.getSecureToken();
        String other$secureToken = other.getSecureToken();
        if (this$secureToken == null ? other$secureToken != null : !this$secureToken.equals(other$secureToken)) {
            return false;
        }
        String this$secureSessionId = this.getSecureSessionId();
        String other$secureSessionId = other.getSecureSessionId();
        if (this$secureSessionId == null ? other$secureSessionId != null : !this$secureSessionId.equals(other$secureSessionId)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        if (this.getAgentServiceId() != other.getAgentServiceId()) {
            return false;
        }
        String this$clientIp = this.getClientIp();
        String other$clientIp = other.getClientIp();
        return !(this$clientIp == null ? other$clientIp != null : !this$clientIp.equals(other$clientIp));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiTokenAuthenticateRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $secureToken = this.getSecureToken();
        result = result * 59 + ($secureToken == null ? 43 : $secureToken.hashCode());
        String $secureSessionId = this.getSecureSessionId();
        result = result * 59 + ($secureSessionId == null ? 43 : $secureSessionId.hashCode());
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        long $agentServiceId = this.getAgentServiceId();
        result = result * 59 + (int)($agentServiceId >>> 32 ^ $agentServiceId);
        String $clientIp = this.getClientIp();
        result = result * 59 + ($clientIp == null ? 43 : $clientIp.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiTokenAuthenticateRequest(secureToken=" + this.getSecureToken() + ", secureSessionId=" + this.getSecureSessionId() + ", userId=" + this.getUserId() + ", agentServiceId=" + this.getAgentServiceId() + ", clientIp=" + this.getClientIp() + ")";
    }
}
