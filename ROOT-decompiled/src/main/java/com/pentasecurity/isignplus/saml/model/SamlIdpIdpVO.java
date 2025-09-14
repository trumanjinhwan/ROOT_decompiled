/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.saml.model;

import java.io.Serializable;
import java.security.PrivateKey;
import java.security.PublicKey;

public class SamlIdpIdpVO
implements Serializable {
    private static final long serialVersionUID = -6935287863312294523L;
    private Long sid;
    private String entityId = "";
    private String domainName = "";
    private String spLogoutBatchUse = "";
    private String spLogoutBatchDelayTime = "";
    private String privateKeyValue = "";
    private String publicKeyValue = "";
    private PrivateKey privateKey;
    private PublicKey publicKey;
    private String keyAlgorithm = "";
    private String factor = "";
    private String authType = "";
    private String authType2 = "";
    private Boolean useIssacweb = false;

    public Long getSid() {
        return this.sid;
    }

    public String getEntityId() {
        return this.entityId;
    }

    public String getDomainName() {
        return this.domainName;
    }

    public String getSpLogoutBatchUse() {
        return this.spLogoutBatchUse;
    }

    public String getSpLogoutBatchDelayTime() {
        return this.spLogoutBatchDelayTime;
    }

    public String getPrivateKeyValue() {
        return this.privateKeyValue;
    }

    public String getPublicKeyValue() {
        return this.publicKeyValue;
    }

    public PrivateKey getPrivateKey() {
        return this.privateKey;
    }

    public PublicKey getPublicKey() {
        return this.publicKey;
    }

    public String getKeyAlgorithm() {
        return this.keyAlgorithm;
    }

    public String getFactor() {
        return this.factor;
    }

    public String getAuthType() {
        return this.authType;
    }

    public String getAuthType2() {
        return this.authType2;
    }

    public Boolean getUseIssacweb() {
        return this.useIssacweb;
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

    public void setSpLogoutBatchUse(String spLogoutBatchUse) {
        this.spLogoutBatchUse = spLogoutBatchUse;
    }

    public void setSpLogoutBatchDelayTime(String spLogoutBatchDelayTime) {
        this.spLogoutBatchDelayTime = spLogoutBatchDelayTime;
    }

    public void setPrivateKeyValue(String privateKeyValue) {
        this.privateKeyValue = privateKeyValue;
    }

    public void setPublicKeyValue(String publicKeyValue) {
        this.publicKeyValue = publicKeyValue;
    }

    public void setPrivateKey(PrivateKey privateKey) {
        this.privateKey = privateKey;
    }

    public void setPublicKey(PublicKey publicKey) {
        this.publicKey = publicKey;
    }

    public void setKeyAlgorithm(String keyAlgorithm) {
        this.keyAlgorithm = keyAlgorithm;
    }

    public void setFactor(String factor) {
        this.factor = factor;
    }

    public void setAuthType(String authType) {
        this.authType = authType;
    }

    public void setAuthType2(String authType2) {
        this.authType2 = authType2;
    }

    public void setUseIssacweb(Boolean useIssacweb) {
        this.useIssacweb = useIssacweb;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SamlIdpIdpVO)) {
            return false;
        }
        SamlIdpIdpVO other = (SamlIdpIdpVO)o;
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
        String this$spLogoutBatchUse = this.getSpLogoutBatchUse();
        String other$spLogoutBatchUse = other.getSpLogoutBatchUse();
        if (this$spLogoutBatchUse == null ? other$spLogoutBatchUse != null : !this$spLogoutBatchUse.equals(other$spLogoutBatchUse)) {
            return false;
        }
        String this$spLogoutBatchDelayTime = this.getSpLogoutBatchDelayTime();
        String other$spLogoutBatchDelayTime = other.getSpLogoutBatchDelayTime();
        if (this$spLogoutBatchDelayTime == null ? other$spLogoutBatchDelayTime != null : !this$spLogoutBatchDelayTime.equals(other$spLogoutBatchDelayTime)) {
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
        PrivateKey this$privateKey = this.getPrivateKey();
        PrivateKey other$privateKey = other.getPrivateKey();
        if (this$privateKey == null ? other$privateKey != null : !this$privateKey.equals(other$privateKey)) {
            return false;
        }
        PublicKey this$publicKey = this.getPublicKey();
        PublicKey other$publicKey = other.getPublicKey();
        if (this$publicKey == null ? other$publicKey != null : !this$publicKey.equals(other$publicKey)) {
            return false;
        }
        String this$keyAlgorithm = this.getKeyAlgorithm();
        String other$keyAlgorithm = other.getKeyAlgorithm();
        if (this$keyAlgorithm == null ? other$keyAlgorithm != null : !this$keyAlgorithm.equals(other$keyAlgorithm)) {
            return false;
        }
        String this$factor = this.getFactor();
        String other$factor = other.getFactor();
        if (this$factor == null ? other$factor != null : !this$factor.equals(other$factor)) {
            return false;
        }
        String this$authType = this.getAuthType();
        String other$authType = other.getAuthType();
        if (this$authType == null ? other$authType != null : !this$authType.equals(other$authType)) {
            return false;
        }
        String this$authType2 = this.getAuthType2();
        String other$authType2 = other.getAuthType2();
        if (this$authType2 == null ? other$authType2 != null : !this$authType2.equals(other$authType2)) {
            return false;
        }
        Boolean this$useIssacweb = this.getUseIssacweb();
        Boolean other$useIssacweb = other.getUseIssacweb();
        return !(this$useIssacweb == null ? other$useIssacweb != null : !((Object)this$useIssacweb).equals(other$useIssacweb));
    }

    protected boolean canEqual(Object other) {
        return other instanceof SamlIdpIdpVO;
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
        String $spLogoutBatchUse = this.getSpLogoutBatchUse();
        result = result * 59 + ($spLogoutBatchUse == null ? 43 : $spLogoutBatchUse.hashCode());
        String $spLogoutBatchDelayTime = this.getSpLogoutBatchDelayTime();
        result = result * 59 + ($spLogoutBatchDelayTime == null ? 43 : $spLogoutBatchDelayTime.hashCode());
        String $privateKeyValue = this.getPrivateKeyValue();
        result = result * 59 + ($privateKeyValue == null ? 43 : $privateKeyValue.hashCode());
        String $publicKeyValue = this.getPublicKeyValue();
        result = result * 59 + ($publicKeyValue == null ? 43 : $publicKeyValue.hashCode());
        PrivateKey $privateKey = this.getPrivateKey();
        result = result * 59 + ($privateKey == null ? 43 : $privateKey.hashCode());
        PublicKey $publicKey = this.getPublicKey();
        result = result * 59 + ($publicKey == null ? 43 : $publicKey.hashCode());
        String $keyAlgorithm = this.getKeyAlgorithm();
        result = result * 59 + ($keyAlgorithm == null ? 43 : $keyAlgorithm.hashCode());
        String $factor = this.getFactor();
        result = result * 59 + ($factor == null ? 43 : $factor.hashCode());
        String $authType = this.getAuthType();
        result = result * 59 + ($authType == null ? 43 : $authType.hashCode());
        String $authType2 = this.getAuthType2();
        result = result * 59 + ($authType2 == null ? 43 : $authType2.hashCode());
        Boolean $useIssacweb = this.getUseIssacweb();
        result = result * 59 + ($useIssacweb == null ? 43 : ((Object)$useIssacweb).hashCode());
        return result;
    }

    public String toString() {
        return "SamlIdpIdpVO(sid=" + this.getSid() + ", entityId=" + this.getEntityId() + ", domainName=" + this.getDomainName() + ", spLogoutBatchUse=" + this.getSpLogoutBatchUse() + ", spLogoutBatchDelayTime=" + this.getSpLogoutBatchDelayTime() + ", privateKeyValue=" + this.getPrivateKeyValue() + ", publicKeyValue=" + this.getPublicKeyValue() + ", privateKey=" + this.getPrivateKey() + ", publicKey=" + this.getPublicKey() + ", keyAlgorithm=" + this.getKeyAlgorithm() + ", factor=" + this.getFactor() + ", authType=" + this.getAuthType() + ", authType2=" + this.getAuthType2() + ", useIssacweb=" + this.getUseIssacweb() + ")";
    }
}
