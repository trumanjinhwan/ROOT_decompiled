/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.saml.model;

import java.io.Serializable;

public class SamlSpSpVO
implements Serializable {
    private static final long serialVersionUID = -2339826111772121342L;
    private Long sid;
    private String entityId;
    private String domainName = "";
    private String assertionConsumerService;
    private String providerName;
    private String relayStateUrl = "";
    private String logoutUrl = "";

    public Long getSid() {
        return this.sid;
    }

    public String getEntityId() {
        return this.entityId;
    }

    public String getDomainName() {
        return this.domainName;
    }

    public String getAssertionConsumerService() {
        return this.assertionConsumerService;
    }

    public String getProviderName() {
        return this.providerName;
    }

    public String getRelayStateUrl() {
        return this.relayStateUrl;
    }

    public String getLogoutUrl() {
        return this.logoutUrl;
    }

    public void setSid(Long sid) {
        this.sid = sid;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public void setDomainName(String domainName) {
        this.domainName = domainName;
    }

    public void setAssertionConsumerService(String assertionConsumerService) {
        this.assertionConsumerService = assertionConsumerService;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public void setRelayStateUrl(String relayStateUrl) {
        this.relayStateUrl = relayStateUrl;
    }

    public void setLogoutUrl(String logoutUrl) {
        this.logoutUrl = logoutUrl;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SamlSpSpVO)) {
            return false;
        }
        SamlSpSpVO other = (SamlSpSpVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$sid = this.getSid();
        Long other$sid = other.getSid();
        if (this$sid == null ? other$sid != null : !((Object)this$sid).equals(other$sid)) {
            return false;
        }
        String this$entityId = this.getEntityId();
        String other$entityId = other.getEntityId();
        if (this$entityId == null ? other$entityId != null : !this$entityId.equals(other$entityId)) {
            return false;
        }
        String this$domainName = this.getDomainName();
        String other$domainName = other.getDomainName();
        if (this$domainName == null ? other$domainName != null : !this$domainName.equals(other$domainName)) {
            return false;
        }
        String this$assertionConsumerService = this.getAssertionConsumerService();
        String other$assertionConsumerService = other.getAssertionConsumerService();
        if (this$assertionConsumerService == null ? other$assertionConsumerService != null : !this$assertionConsumerService.equals(other$assertionConsumerService)) {
            return false;
        }
        String this$providerName = this.getProviderName();
        String other$providerName = other.getProviderName();
        if (this$providerName == null ? other$providerName != null : !this$providerName.equals(other$providerName)) {
            return false;
        }
        String this$relayStateUrl = this.getRelayStateUrl();
        String other$relayStateUrl = other.getRelayStateUrl();
        if (this$relayStateUrl == null ? other$relayStateUrl != null : !this$relayStateUrl.equals(other$relayStateUrl)) {
            return false;
        }
        String this$logoutUrl = this.getLogoutUrl();
        String other$logoutUrl = other.getLogoutUrl();
        return !(this$logoutUrl == null ? other$logoutUrl != null : !this$logoutUrl.equals(other$logoutUrl));
    }

    protected boolean canEqual(Object other) {
        return other instanceof SamlSpSpVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $sid = this.getSid();
        result = result * 59 + ($sid == null ? 43 : ((Object)$sid).hashCode());
        String $entityId = this.getEntityId();
        result = result * 59 + ($entityId == null ? 43 : $entityId.hashCode());
        String $domainName = this.getDomainName();
        result = result * 59 + ($domainName == null ? 43 : $domainName.hashCode());
        String $assertionConsumerService = this.getAssertionConsumerService();
        result = result * 59 + ($assertionConsumerService == null ? 43 : $assertionConsumerService.hashCode());
        String $providerName = this.getProviderName();
        result = result * 59 + ($providerName == null ? 43 : $providerName.hashCode());
        String $relayStateUrl = this.getRelayStateUrl();
        result = result * 59 + ($relayStateUrl == null ? 43 : $relayStateUrl.hashCode());
        String $logoutUrl = this.getLogoutUrl();
        result = result * 59 + ($logoutUrl == null ? 43 : $logoutUrl.hashCode());
        return result;
    }

    public String toString() {
        return "SamlSpSpVO(sid=" + this.getSid() + ", entityId=" + this.getEntityId() + ", domainName=" + this.getDomainName() + ", assertionConsumerService=" + this.getAssertionConsumerService() + ", providerName=" + this.getProviderName() + ", relayStateUrl=" + this.getRelayStateUrl() + ", logoutUrl=" + this.getLogoutUrl() + ")";
    }
}
