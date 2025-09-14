/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.saml.model;

import java.io.Serializable;

public class SamlIdpSpVO
implements Serializable {
    private static final long serialVersionUID = -4209710024304401615L;
    private Long sid;
    private String entityId;
    private String providerName;
    private String assertionConsumerService;
    private String logoutService;
    private String description = "";
    private String privateKeyValue;
    private String publicKeyValue;
    private String domainName;

    public Long getSid() {
        return this.sid;
    }

    public String getEntityId() {
        return this.entityId;
    }

    public String getProviderName() {
        return this.providerName;
    }

    public String getAssertionConsumerService() {
        return this.assertionConsumerService;
    }

    public String getLogoutService() {
        return this.logoutService;
    }

    public String getDescription() {
        return this.description;
    }

    public String getPrivateKeyValue() {
        return this.privateKeyValue;
    }

    public String getPublicKeyValue() {
        return this.publicKeyValue;
    }

    public String getDomainName() {
        return this.domainName;
    }

    public void setSid(Long sid) {
        this.sid = sid;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public void setAssertionConsumerService(String assertionConsumerService) {
        this.assertionConsumerService = assertionConsumerService;
    }

    public void setLogoutService(String logoutService) {
        this.logoutService = logoutService;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrivateKeyValue(String privateKeyValue) {
        this.privateKeyValue = privateKeyValue;
    }

    public void setPublicKeyValue(String publicKeyValue) {
        this.publicKeyValue = publicKeyValue;
    }

    public void setDomainName(String domainName) {
        this.domainName = domainName;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SamlIdpSpVO)) {
            return false;
        }
        SamlIdpSpVO other = (SamlIdpSpVO)o;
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
        String this$providerName = this.getProviderName();
        String other$providerName = other.getProviderName();
        if (this$providerName == null ? other$providerName != null : !this$providerName.equals(other$providerName)) {
            return false;
        }
        String this$assertionConsumerService = this.getAssertionConsumerService();
        String other$assertionConsumerService = other.getAssertionConsumerService();
        if (this$assertionConsumerService == null ? other$assertionConsumerService != null : !this$assertionConsumerService.equals(other$assertionConsumerService)) {
            return false;
        }
        String this$logoutService = this.getLogoutService();
        String other$logoutService = other.getLogoutService();
        if (this$logoutService == null ? other$logoutService != null : !this$logoutService.equals(other$logoutService)) {
            return false;
        }
        String this$description = this.getDescription();
        String other$description = other.getDescription();
        if (this$description == null ? other$description != null : !this$description.equals(other$description)) {
            return false;
        }
        String this$privateKeyValue = this.getPrivateKeyValue();
        String other$privateKeyValue = other.getPrivateKeyValue();
        if (this$privateKeyValue == null ? other$privateKeyValue != null : !this$privateKeyValue.equals(other$privateKeyValue)) {
            return false;
        }
        String this$publicKeyValue = this.getPublicKeyValue();
        String other$publicKeyValue = other.getPublicKeyValue();
        if (this$publicKeyValue == null ? other$publicKeyValue != null : !this$publicKeyValue.equals(other$publicKeyValue)) {
            return false;
        }
        String this$domainName = this.getDomainName();
        String other$domainName = other.getDomainName();
        return !(this$domainName == null ? other$domainName != null : !this$domainName.equals(other$domainName));
    }

    protected boolean canEqual(Object other) {
        return other instanceof SamlIdpSpVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $sid = this.getSid();
        result = result * 59 + ($sid == null ? 43 : ((Object)$sid).hashCode());
        String $entityId = this.getEntityId();
        result = result * 59 + ($entityId == null ? 43 : $entityId.hashCode());
        String $providerName = this.getProviderName();
        result = result * 59 + ($providerName == null ? 43 : $providerName.hashCode());
        String $assertionConsumerService = this.getAssertionConsumerService();
        result = result * 59 + ($assertionConsumerService == null ? 43 : $assertionConsumerService.hashCode());
        String $logoutService = this.getLogoutService();
        result = result * 59 + ($logoutService == null ? 43 : $logoutService.hashCode());
        String $description = this.getDescription();
        result = result * 59 + ($description == null ? 43 : $description.hashCode());
        String $privateKeyValue = this.getPrivateKeyValue();
        result = result * 59 + ($privateKeyValue == null ? 43 : $privateKeyValue.hashCode());
        String $publicKeyValue = this.getPublicKeyValue();
        result = result * 59 + ($publicKeyValue == null ? 43 : $publicKeyValue.hashCode());
        String $domainName = this.getDomainName();
        result = result * 59 + ($domainName == null ? 43 : $domainName.hashCode());
        return result;
    }

    public String toString() {
        return "SamlIdpSpVO(sid=" + this.getSid() + ", entityId=" + this.getEntityId() + ", providerName=" + this.getProviderName() + ", assertionConsumerService=" + this.getAssertionConsumerService() + ", logoutService=" + this.getLogoutService() + ", description=" + this.getDescription() + ", privateKeyValue=" + this.getPrivateKeyValue() + ", publicKeyValue=" + this.getPublicKeyValue() + ", domainName=" + this.getDomainName() + ")";
    }
}
