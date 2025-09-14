/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.role.model;

import java.io.Serializable;

public class RoleParamVO
implements Serializable {
    private static final long serialVersionUID = -6509491334255714772L;
    private String userId;
    private long agentServiceId;

    public String getUserId() {
        return this.userId;
    }

    public long getAgentServiceId() {
        return this.agentServiceId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setAgentServiceId(long agentServiceId) {
        this.agentServiceId = agentServiceId;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof RoleParamVO)) {
            return false;
        }
        RoleParamVO other = (RoleParamVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        return this.getAgentServiceId() == other.getAgentServiceId();
    }

    protected boolean canEqual(Object other) {
        return other instanceof RoleParamVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        long $agentServiceId = this.getAgentServiceId();
        result = result * 59 + (int)($agentServiceId >>> 32 ^ $agentServiceId);
        return result;
    }

    public String toString() {
        return "RoleParamVO(userId=" + this.getUserId() + ", agentServiceId=" + this.getAgentServiceId() + ")";
    }
}
