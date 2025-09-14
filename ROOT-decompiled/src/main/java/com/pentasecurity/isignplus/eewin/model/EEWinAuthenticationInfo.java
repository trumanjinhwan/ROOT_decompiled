/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.eewin.model;

import java.io.Serializable;

public class EEWinAuthenticationInfo
implements Serializable {
    private static final long serialVersionUID = 3946766211823612788L;
    private Long authenticationId;
    private String authenticationType;
    private String authenticationType1 = "";
    private String authenticationType2 = "";
    private int factor;
    private boolean isEmergencyLogin = false;

    public Long getAuthenticationId() {
        return this.authenticationId;
    }

    public String getAuthenticationType() {
        return this.authenticationType;
    }

    public String getAuthenticationType1() {
        return this.authenticationType1;
    }

    public String getAuthenticationType2() {
        return this.authenticationType2;
    }

    public int getFactor() {
        return this.factor;
    }

    public boolean isEmergencyLogin() {
        return this.isEmergencyLogin;
    }

    public void setAuthenticationId(Long authenticationId) {
        this.authenticationId = authenticationId;
    }

    public void setAuthenticationType(String authenticationType) {
        this.authenticationType = authenticationType;
    }

    public void setAuthenticationType1(String authenticationType1) {
        this.authenticationType1 = authenticationType1;
    }

    public void setAuthenticationType2(String authenticationType2) {
        this.authenticationType2 = authenticationType2;
    }

    public void setFactor(int factor) {
        this.factor = factor;
    }

    public void setEmergencyLogin(boolean isEmergencyLogin) {
        this.isEmergencyLogin = isEmergencyLogin;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinAuthenticationInfo)) {
            return false;
        }
        EEWinAuthenticationInfo other = (EEWinAuthenticationInfo)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$authenticationId = this.getAuthenticationId();
        Long other$authenticationId = other.getAuthenticationId();
        if (this$authenticationId == null ? other$authenticationId != null : !((Object)this$authenticationId).equals(other$authenticationId)) {
            return false;
        }
        String this$authenticationType = this.getAuthenticationType();
        String other$authenticationType = other.getAuthenticationType();
        if (this$authenticationType == null ? other$authenticationType != null : !this$authenticationType.equals(other$authenticationType)) {
            return false;
        }
        String this$authenticationType1 = this.getAuthenticationType1();
        String other$authenticationType1 = other.getAuthenticationType1();
        if (this$authenticationType1 == null ? other$authenticationType1 != null : !this$authenticationType1.equals(other$authenticationType1)) {
            return false;
        }
        String this$authenticationType2 = this.getAuthenticationType2();
        String other$authenticationType2 = other.getAuthenticationType2();
        if (this$authenticationType2 == null ? other$authenticationType2 != null : !this$authenticationType2.equals(other$authenticationType2)) {
            return false;
        }
        if (this.getFactor() != other.getFactor()) {
            return false;
        }
        return this.isEmergencyLogin() == other.isEmergencyLogin();
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinAuthenticationInfo;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $authenticationId = this.getAuthenticationId();
        result = result * 59 + ($authenticationId == null ? 43 : ((Object)$authenticationId).hashCode());
        String $authenticationType = this.getAuthenticationType();
        result = result * 59 + ($authenticationType == null ? 43 : $authenticationType.hashCode());
        String $authenticationType1 = this.getAuthenticationType1();
        result = result * 59 + ($authenticationType1 == null ? 43 : $authenticationType1.hashCode());
        String $authenticationType2 = this.getAuthenticationType2();
        result = result * 59 + ($authenticationType2 == null ? 43 : $authenticationType2.hashCode());
        result = result * 59 + this.getFactor();
        result = result * 59 + (this.isEmergencyLogin() ? 79 : 97);
        return result;
    }

    public String toString() {
        return "EEWinAuthenticationInfo(authenticationId=" + this.getAuthenticationId() + ", authenticationType=" + this.getAuthenticationType() + ", authenticationType1=" + this.getAuthenticationType1() + ", authenticationType2=" + this.getAuthenticationType2() + ", factor=" + this.getFactor() + ", isEmergencyLogin=" + this.isEmergencyLogin() + ")";
    }
}
