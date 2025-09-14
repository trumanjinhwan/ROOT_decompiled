/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.model;

import java.io.Serializable;

public class CertificationPolicyVO
implements Serializable {
    private static final long serialVersionUID = -4142004815736553211L;
    boolean registerDevice;
    boolean useManualOtp;
    boolean registerManualOtp;
    boolean registerEmail;

    public CertificationPolicyVO() {
        this.setUseManualOtp(false);
        this.setRegisterDevice(false);
        this.setRegisterEmail(false);
        this.setRegisterManualOtp(false);
    }

    public boolean isRegisterDevice() {
        return this.registerDevice;
    }

    public boolean isUseManualOtp() {
        return this.useManualOtp;
    }

    public boolean isRegisterManualOtp() {
        return this.registerManualOtp;
    }

    public boolean isRegisterEmail() {
        return this.registerEmail;
    }

    public void setRegisterDevice(boolean registerDevice) {
        this.registerDevice = registerDevice;
    }

    public void setUseManualOtp(boolean useManualOtp) {
        this.useManualOtp = useManualOtp;
    }

    public void setRegisterManualOtp(boolean registerManualOtp) {
        this.registerManualOtp = registerManualOtp;
    }

    public void setRegisterEmail(boolean registerEmail) {
        this.registerEmail = registerEmail;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof CertificationPolicyVO)) {
            return false;
        }
        CertificationPolicyVO other = (CertificationPolicyVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.isRegisterDevice() != other.isRegisterDevice()) {
            return false;
        }
        if (this.isUseManualOtp() != other.isUseManualOtp()) {
            return false;
        }
        if (this.isRegisterManualOtp() != other.isRegisterManualOtp()) {
            return false;
        }
        return this.isRegisterEmail() == other.isRegisterEmail();
    }

    protected boolean canEqual(Object other) {
        return other instanceof CertificationPolicyVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + (this.isRegisterDevice() ? 79 : 97);
        result = result * 59 + (this.isUseManualOtp() ? 79 : 97);
        result = result * 59 + (this.isRegisterManualOtp() ? 79 : 97);
        result = result * 59 + (this.isRegisterEmail() ? 79 : 97);
        return result;
    }

    public String toString() {
        return "CertificationPolicyVO(registerDevice=" + this.isRegisterDevice() + ", useManualOtp=" + this.isUseManualOtp() + ", registerManualOtp=" + this.isRegisterManualOtp() + ", registerEmail=" + this.isRegisterEmail() + ")";
    }
}
