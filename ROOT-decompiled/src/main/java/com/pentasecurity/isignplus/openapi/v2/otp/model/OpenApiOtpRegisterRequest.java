/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.otp.model;

import java.io.Serializable;

public class OpenApiOtpRegisterRequest
implements Serializable {
    private static final long serialVersionUID = -8571478747190228712L;
    private String userId;
    private String userPassword;
    private String otpServerKey;
    private String otpClientKey;
    private String testOtpNumber;
    private String effectiveTime;

    public String getUserId() {
        return this.userId;
    }

    public String getUserPassword() {
        return this.userPassword;
    }

    public String getOtpServerKey() {
        return this.otpServerKey;
    }

    public String getOtpClientKey() {
        return this.otpClientKey;
    }

    public String getTestOtpNumber() {
        return this.testOtpNumber;
    }

    public String getEffectiveTime() {
        return this.effectiveTime;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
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

    public void setEffectiveTime(String effectiveTime) {
        this.effectiveTime = effectiveTime;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiOtpRegisterRequest)) {
            return false;
        }
        OpenApiOtpRegisterRequest other = (OpenApiOtpRegisterRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        String this$userPassword = this.getUserPassword();
        String other$userPassword = other.getUserPassword();
        if (this$userPassword == null ? other$userPassword != null : !this$userPassword.equals(other$userPassword)) {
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
        if (this$testOtpNumber == null ? other$testOtpNumber != null : !this$testOtpNumber.equals(other$testOtpNumber)) {
            return false;
        }
        String this$effectiveTime = this.getEffectiveTime();
        String other$effectiveTime = other.getEffectiveTime();
        return !(this$effectiveTime == null ? other$effectiveTime != null : !this$effectiveTime.equals(other$effectiveTime));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiOtpRegisterRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $userPassword = this.getUserPassword();
        result = result * 59 + ($userPassword == null ? 43 : $userPassword.hashCode());
        String $otpServerKey = this.getOtpServerKey();
        result = result * 59 + ($otpServerKey == null ? 43 : $otpServerKey.hashCode());
        String $otpClientKey = this.getOtpClientKey();
        result = result * 59 + ($otpClientKey == null ? 43 : $otpClientKey.hashCode());
        String $testOtpNumber = this.getTestOtpNumber();
        result = result * 59 + ($testOtpNumber == null ? 43 : $testOtpNumber.hashCode());
        String $effectiveTime = this.getEffectiveTime();
        result = result * 59 + ($effectiveTime == null ? 43 : $effectiveTime.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiOtpRegisterRequest(userId=" + this.getUserId() + ", userPassword=" + this.getUserPassword() + ", otpServerKey=" + this.getOtpServerKey() + ", otpClientKey=" + this.getOtpClientKey() + ", testOtpNumber=" + this.getTestOtpNumber() + ", effectiveTime=" + this.getEffectiveTime() + ")";
    }
}
