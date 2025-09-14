/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.token.model;

import java.io.Serializable;

public class OpenApiTokenIssueRequest
implements Serializable {
    private static final long serialVersionUID = -8571478747190228712L;
    private String secureSessionId;
    private String userId;
    private String agentServiceId;
    private String clientIp;

    public String getSecureSessionId() {
        return this.secureSessionId;
    }

    public String getUserId() {
        return this.userId;
    }

    public String getAgentServiceId() {
        return this.agentServiceId;
    }

    public String getClientIp() {
        return this.clientIp;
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
        if (!(o instanceof OpenApiTokenIssueRequest)) {
            return false;
        }
        OpenApiTokenIssueRequest other = (OpenApiTokenIssueRequest)o;
        if (!other.canEqual(this)) {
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
        String this$agentServiceId = this.getAgentServiceId();
        String other$agentServiceId = other.getAgentServiceId();
        if (this$agentServiceId == null ? other$agentServiceId != null : !this$agentServiceId.equals(other$agentServiceId)) {
            return false;
        }
        String this$clientIp = this.getClientIp();
        String other$clientIp = other.getClientIp();
        return !(this$clientIp == null ? other$clientIp != null : !this$clientIp.equals(other$clientIp));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiTokenIssueRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $secureSessionId = this.getSecureSessionId();
        result = result * 59 + ($secureSessionId == null ? 43 : $secureSessionId.hashCode());
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $agentServiceId = this.getAgentServiceId();
        result = result * 59 + ($agentServiceId == null ? 43 : $agentServiceId.hashCode());
        String $clientIp = this.getClientIp();
        result = result * 59 + ($clientIp == null ? 43 : $clientIp.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiTokenIssueRequest(secureSessionId=" + this.getSecureSessionId() + ", userId=" + this.getUserId() + ", agentServiceId=" + this.getAgentServiceId() + ", clientIp=" + this.getClientIp() + ")";
    }
}
