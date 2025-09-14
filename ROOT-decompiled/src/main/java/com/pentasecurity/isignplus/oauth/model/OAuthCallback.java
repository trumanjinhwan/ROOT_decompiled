/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.oauth.model;

public class OAuthCallback {
    private Long agentId;
    private String userAgent;
    private String code;
    private String site;

    public Long getAgentId() {
        return this.agentId;
    }

    public String getUserAgent() {
        return this.userAgent;
    }

    public String getCode() {
        return this.code;
    }

    public String getSite() {
        return this.site;
    }

    public void setAgentId(Long agentId) {
        this.agentId = agentId;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setSite(String site) {
        this.site = site;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OAuthCallback)) {
            return false;
        }
        OAuthCallback other = (OAuthCallback)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$agentId = this.getAgentId();
        Long other$agentId = other.getAgentId();
        if (this$agentId == null ? other$agentId != null : !((Object)this$agentId).equals(other$agentId)) {
            return false;
        }
        String this$userAgent = this.getUserAgent();
        String other$userAgent = other.getUserAgent();
        if (this$userAgent == null ? other$userAgent != null : !this$userAgent.equals(other$userAgent)) {
            return false;
        }
        String this$code = this.getCode();
        String other$code = other.getCode();
        if (this$code == null ? other$code != null : !this$code.equals(other$code)) {
            return false;
        }
        String this$site = this.getSite();
        String other$site = other.getSite();
        return !(this$site == null ? other$site != null : !this$site.equals(other$site));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OAuthCallback;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $agentId = this.getAgentId();
        result = result * 59 + ($agentId == null ? 43 : ((Object)$agentId).hashCode());
        String $userAgent = this.getUserAgent();
        result = result * 59 + ($userAgent == null ? 43 : $userAgent.hashCode());
        String $code = this.getCode();
        result = result * 59 + ($code == null ? 43 : $code.hashCode());
        String $site = this.getSite();
        result = result * 59 + ($site == null ? 43 : $site.hashCode());
        return result;
    }

    public String toString() {
        return "OAuthCallback(agentId=" + this.getAgentId() + ", userAgent=" + this.getUserAgent() + ", code=" + this.getCode() + ", site=" + this.getSite() + ")";
    }
}
