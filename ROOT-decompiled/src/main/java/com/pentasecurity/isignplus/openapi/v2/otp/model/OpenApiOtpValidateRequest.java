/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.otp.model;

import java.io.Serializable;

public class OpenApiOtpValidateRequest
implements Serializable {
    private static final long serialVersionUID = -8571478747190228712L;
    private String otpServerKey;
    private String otpClientKey;
    private String testOtpNumber;

    public String getOtpServerKey() {
        return this.otpServerKey;
    }

    public String getOtpClientKey() {
        return this.otpClientKey;
    }

    public String getTestOtpNumber() {
        return this.testOtpNumber;
    }

    public void setOtpServerKey(String otpServerKey) {
        this.otpServerKey = otpServerKey;
    }

    public void setOtpClientKey(String otpClientKey) {
        this.otpClientKey = otpClientKey;
    }

    public void setTestOtpNumber(String testOtpNumber) {
        this.testOtpNumber = testOtpNumber;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiOtpValidateRequest)) {
            return false;
        }
        OpenApiOtpValidateRequest other = (OpenApiOtpValidateRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$otpServerKey = this.getOtpServerKey();
        String other$otpServerKey = other.getOtpServerKey();
        if (this$otpServerKey == null ? other$otpServerKey != null : !this$otpServerKey.equals(other$otpServerKey)) {
            return false;
        }
        String this$otpClientKey = this.getOtpClientKey();
        String other$otpClientKey = other.getOtpClientKey();
        if (this$otpClientKey == null ? other$otpClientKey != null : !this$otpClientKey.equals(other$otpClientKey)) {
            return false;
        }
        String this$testOtpNumber = this.getTestOtpNumber();
        String other$testOtpNumber = other.getTestOtpNumber();
        return !(this$testOtpNumber == null ? other$testOtpNumber != null : !this$testOtpNumber.equals(other$testOtpNumber));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiOtpValidateRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $otpServerKey = this.getOtpServerKey();
        result = result * 59 + ($otpServerKey == null ? 43 : $otpServerKey.hashCode());
        String $otpClientKey = this.getOtpClientKey();
        result = result * 59 + ($otpClientKey == null ? 43 : $otpClientKey.hashCode());
        String $testOtpNumber = this.getTestOtpNumber();
        result = result * 59 + ($testOtpNumber == null ? 43 : $testOtpNumber.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiOtpValidateRequest(otpServerKey=" + this.getOtpServerKey() + ", otpClientKey=" + this.getOtpClientKey() + ", testOtpNumber=" + this.getTestOtpNumber() + ")";
    }
}
