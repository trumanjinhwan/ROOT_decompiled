/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.otp.model;

public class OpenApiOtpAuthenticateRequest {
    public String userId;
    public String otpNumber;

    public String getUserId() {
        return this.userId;
    }

    public String getOtpNumber() {
        return this.otpNumber;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setOtpNumber(String otpNumber) {
        this.otpNumber = otpNumber;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiOtpAuthenticateRequest)) {
            return false;
        }
        OpenApiOtpAuthenticateRequest other = (OpenApiOtpAuthenticateRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        String this$otpNumber = this.getOtpNumber();
        String other$otpNumber = other.getOtpNumber();
        return !(this$otpNumber == null ? other$otpNumber != null : !this$otpNumber.equals(other$otpNumber));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiOtpAuthenticateRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $otpNumber = this.getOtpNumber();
        result = result * 59 + ($otpNumber == null ? 43 : $otpNumber.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiOtpAuthenticateRequest(userId=" + this.getUserId() + ", otpNumber=" + this.getOtpNumber() + ")";
    }
}
