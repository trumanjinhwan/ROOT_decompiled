/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.legacy.common.model;

import java.io.Serializable;

public class LegacyAgentCommonVO
implements Serializable {
    private static final long serialVersionUID = 1L;
    private String secureToken;
    private String secureSessionId;
    private Long agentId;
    private String clientIp;
    private String requestData;
    private boolean optionalTokenUpdate;
    private boolean csMode;

    public String getSecureToken() {
        return this.secureToken;
    }

    public String getSecureSessionId() {
        return this.secureSessionId;
    }

    public Long getAgentId() {
        return this.agentId;
    }

    public String getClientIp() {
        return this.clientIp;
    }

    public String getRequestData() {
        return this.requestData;
    }

    public boolean isOptionalTokenUpdate() {
        return this.optionalTokenUpdate;
    }

    public boolean isCsMode() {
        return this.csMode;
    }

    public void setSecureToken(String secureToken) {
        this.secureToken = secureToken;
    }

    public void setSecureSessionId(String secureSessionId) {
        this.secureSessionId = secureSessionId;
    }

    public void setAgentId(Long agentId) {
        this.agentId = agentId;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public void setRequestData(String requestData) {
        this.requestData = requestData;
    }

    public void setOptionalTokenUpdate(boolean optionalTokenUpdate) {
        this.optionalTokenUpdate = optionalTokenUpdate;
    }

    public void setCsMode(boolean csMode) {
        this.csMode = csMode;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof LegacyAgentCommonVO)) {
            return false;
        }
        LegacyAgentCommonVO other = (LegacyAgentCommonVO)o;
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
        Long this$agentId = this.getAgentId();
        Long other$agentId = other.getAgentId();
        if (this$agentId == null ? other$agentId != null : !((Object)this$agentId).equals(other$agentId)) {
            return false;
        }
        String this$clientIp = this.getClientIp();
        String other$clientIp = other.getClientIp();
        if (this$clientIp == null ? other$clientIp != null : !this$clientIp.equals(other$clientIp)) {
            return false;
        }
        String this$requestData = this.getRequestData();
        String other$requestData = other.getRequestData();
        if (this$requestData == null ? other$requestData != null : !this$requestData.equals(other$requestData)) {
            return false;
        }
        if (this.isOptionalTokenUpdate() != other.isOptionalTokenUpdate()) {
            return false;
        }
        return this.isCsMode() == other.isCsMode();
    }

    protected boolean canEqual(Object other) {
        return other instanceof LegacyAgentCommonVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $secureToken = this.getSecureToken();
        result = result * 59 + ($secureToken == null ? 43 : $secureToken.hashCode());
        String $secureSessionId = this.getSecureSessionId();
        result = result * 59 + ($secureSessionId == null ? 43 : $secureSessionId.hashCode());
        Long $agentId = this.getAgentId();
        result = result * 59 + ($agentId == null ? 43 : ((Object)$agentId).hashCode());
        String $clientIp = this.getClientIp();
        result = result * 59 + ($clientIp == null ? 43 : $clientIp.hashCode());
        String $requestData = this.getRequestData();
        result = result * 59 + ($requestData == null ? 43 : $requestData.hashCode());
        result = result * 59 + (this.isOptionalTokenUpdate() ? 79 : 97);
        result = result * 59 + (this.isCsMode() ? 79 : 97);
        return result;
    }

    public String toString() {
        return "LegacyAgentCommonVO(secureToken=" + this.getSecureToken() + ", secureSessionId=" + this.getSecureSessionId() + ", agentId=" + this.getAgentId() + ", clientIp=" + this.getClientIp() + ", requestData=" + this.getRequestData() + ", optionalTokenUpdate=" + this.isOptionalTokenUpdate() + ", csMode=" + this.isCsMode() + ")";
    }
}
