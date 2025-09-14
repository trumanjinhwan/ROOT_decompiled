/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.web.multipart.MultipartFile
 */
package com.pentasecurity.isignplus.saml.model;

import java.io.Serializable;
import org.springframework.web.multipart.MultipartFile;

public class SamlSpIdpVO
implements Serializable {
    private static final long serialVersionUID = 5468539747713420961L;
    private Long sid;
    private String entityId = "";
    private String loginService;
    private String logoutService;
    private String useIdpw;
    private String usePki;
    private String useIat;
    private String publicKeyValue;
    private MultipartFile certificate;

    public Long getSid() {
        return this.sid;
    }

    public String getEntityId() {
        return this.entityId;
    }

    public String getLoginService() {
        return this.loginService;
    }

    public String getLogoutService() {
        return this.logoutService;
    }

    public String getUseIdpw() {
        return this.useIdpw;
    }

    public String getUsePki() {
        return this.usePki;
    }

    public String getUseIat() {
        return this.useIat;
    }

    public String getPublicKeyValue() {
        return this.publicKeyValue;
    }

    public MultipartFile getCertificate() {
        return this.certificate;
    }

    public void setSid(Long sid) {
        this.sid = sid;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public void setLoginService(String loginService) {
        this.loginService = loginService;
    }

    public void setLogoutService(String logoutService) {
        this.logoutService = logoutService;
    }

    public void setUseIdpw(String useIdpw) {
        this.useIdpw = useIdpw;
    }

    public void setUsePki(String usePki) {
        this.usePki = usePki;
    }

    public void setUseIat(String useIat) {
        this.useIat = useIat;
    }

    public void setPublicKeyValue(String publicKeyValue) {
        this.publicKeyValue = publicKeyValue;
    }

    public void setCertificate(MultipartFile certificate) {
        this.certificate = certificate;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SamlSpIdpVO)) {
            return false;
        }
        SamlSpIdpVO other = (SamlSpIdpVO)o;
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
        String this$loginService = this.getLoginService();
        String other$loginService = other.getLoginService();
        if (this$loginService == null ? other$loginService != null : !this$loginService.equals(other$loginService)) {
            return false;
        }
        String this$logoutService = this.getLogoutService();
        String other$logoutService = other.getLogoutService();
        if (this$logoutService == null ? other$logoutService != null : !this$logoutService.equals(other$logoutService)) {
            return false;
        }
        String this$useIdpw = this.getUseIdpw();
        String other$useIdpw = other.getUseIdpw();
        if (this$useIdpw == null ? other$useIdpw != null : !this$useIdpw.equals(other$useIdpw)) {
            return false;
        }
        String this$usePki = this.getUsePki();
        String other$usePki = other.getUsePki();
        if (this$usePki == null ? other$usePki != null : !this$usePki.equals(other$usePki)) {
            return false;
        }
        String this$useIat = this.getUseIat();
        String other$useIat = other.getUseIat();
        if (this$useIat == null ? other$useIat != null : !this$useIat.equals(other$useIat)) {
            return false;
        }
        String this$publicKeyValue = this.getPublicKeyValue();
        String other$publicKeyValue = other.getPublicKeyValue();
        if (this$publicKeyValue == null ? other$publicKeyValue != null : !this$publicKeyValue.equals(other$publicKeyValue)) {
            return false;
        }
        MultipartFile this$certificate = this.getCertificate();
        MultipartFile other$certificate = other.getCertificate();
        return !(this$certificate == null ? other$certificate != null : !this$certificate.equals(other$certificate));
    }

    protected boolean canEqual(Object other) {
        return other instanceof SamlSpIdpVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $sid = this.getSid();
        result = result * 59 + ($sid == null ? 43 : ((Object)$sid).hashCode());
        String $entityId = this.getEntityId();
        result = result * 59 + ($entityId == null ? 43 : $entityId.hashCode());
        String $loginService = this.getLoginService();
        result = result * 59 + ($loginService == null ? 43 : $loginService.hashCode());
        String $logoutService = this.getLogoutService();
        result = result * 59 + ($logoutService == null ? 43 : $logoutService.hashCode());
        String $useIdpw = this.getUseIdpw();
        result = result * 59 + ($useIdpw == null ? 43 : $useIdpw.hashCode());
        String $usePki = this.getUsePki();
        result = result * 59 + ($usePki == null ? 43 : $usePki.hashCode());
        String $useIat = this.getUseIat();
        result = result * 59 + ($useIat == null ? 43 : $useIat.hashCode());
        String $publicKeyValue = this.getPublicKeyValue();
        result = result * 59 + ($publicKeyValue == null ? 43 : $publicKeyValue.hashCode());
        MultipartFile $certificate = this.getCertificate();
        result = result * 59 + ($certificate == null ? 43 : $certificate.hashCode());
        return result;
    }

    public String toString() {
        return "SamlSpIdpVO(sid=" + this.getSid() + ", entityId=" + this.getEntityId() + ", loginService=" + this.getLoginService() + ", logoutService=" + this.getLogoutService() + ", useIdpw=" + this.getUseIdpw() + ", usePki=" + this.getUsePki() + ", useIat=" + this.getUseIat() + ", publicKeyValue=" + this.getPublicKeyValue() + ", certificate=" + this.getCertificate() + ")";
    }
}
