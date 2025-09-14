/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.saml.model;

import java.io.Serializable;

public class SamlAuthnRequestVO
implements Serializable {
    private static final long serialVersionUID = -1079414244705094608L;
    String authnId;
    String issueInstant;
    String providerName;
    String acsUrl;
    String entityId;

    public String getAuthnId() {
        return this.authnId;
    }

    public String getIssueInstant() {
        return this.issueInstant;
    }

    public String getProviderName() {
        return this.providerName;
    }

    public String getAcsUrl() {
        return this.acsUrl;
    }

    public String getEntityId() {
        return this.entityId;
    }

    public void setAuthnId(String authnId) {
        this.authnId = authnId;
    }

    public void setIssueInstant(String issueInstant) {
        this.issueInstant = issueInstant;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public void setAcsUrl(String acsUrl) {
        this.acsUrl = acsUrl;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SamlAuthnRequestVO)) {
            return false;
        }
        SamlAuthnRequestVO other = (SamlAuthnRequestVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$authnId = this.getAuthnId();
        String other$authnId = other.getAuthnId();
        if (this$authnId == null ? other$authnId != null : !this$authnId.equals(other$authnId)) {
            return false;
        }
        String this$issueInstant = this.getIssueInstant();
        String other$issueInstant = other.getIssueInstant();
        if (this$issueInstant == null ? other$issueInstant != null : !this$issueInstant.equals(other$issueInstant)) {
            return false;
        }
        String this$providerName = this.getProviderName();
        String other$providerName = other.getProviderName();
        if (this$providerName == null ? other$providerName != null : !this$providerName.equals(other$providerName)) {
            return false;
        }
        String this$acsUrl = this.getAcsUrl();
        String other$acsUrl = other.getAcsUrl();
        if (this$acsUrl == null ? other$acsUrl != null : !this$acsUrl.equals(other$acsUrl)) {
            return false;
        }
        String this$entityId = this.getEntityId();
        String other$entityId = other.getEntityId();
        return !(this$entityId == null ? other$entityId != null : !this$entityId.equals(other$entityId));
    }

    protected boolean canEqual(Object other) {
        return other instanceof SamlAuthnRequestVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $authnId = this.getAuthnId();
        result = result * 59 + ($authnId == null ? 43 : $authnId.hashCode());
        String $issueInstant = this.getIssueInstant();
        result = result * 59 + ($issueInstant == null ? 43 : $issueInstant.hashCode());
        String $providerName = this.getProviderName();
        result = result * 59 + ($providerName == null ? 43 : $providerName.hashCode());
        String $acsUrl = this.getAcsUrl();
        result = result * 59 + ($acsUrl == null ? 43 : $acsUrl.hashCode());
        String $entityId = this.getEntityId();
        result = result * 59 + ($entityId == null ? 43 : $entityId.hashCode());
        return result;
    }

    public String toString() {
        return "SamlAuthnRequestVO(authnId=" + this.getAuthnId() + ", issueInstant=" + this.getIssueInstant() + ", providerName=" + this.getProviderName() + ", acsUrl=" + this.getAcsUrl() + ", entityId=" + this.getEntityId() + ")";
    }
}
