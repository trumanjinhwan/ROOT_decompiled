/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.otp;

import com.pentasecurity.isignplus.authentication.iat.authenticator.otp.IatOtpAuthData;

public static class IatOtpAuthData.IatOtpAuthDataBuilder {
    private String otpNumber;
    private String requestId;
    private String url;

    IatOtpAuthData.IatOtpAuthDataBuilder() {
    }

    public IatOtpAuthData.IatOtpAuthDataBuilder otpNumber(String otpNumber) {
        this.otpNumber = otpNumber;
        return this;
    }

    public IatOtpAuthData.IatOtpAuthDataBuilder requestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public IatOtpAuthData.IatOtpAuthDataBuilder url(String url) {
        this.url = url;
        return this;
    }

    public IatOtpAuthData build() {
        return new IatOtpAuthData(this.otpNumber, this.requestId, this.url);
    }

    public String toString() {
        return "IatOtpAuthData.IatOtpAuthDataBuilder(otpNumber=" + this.otpNumber + ", requestId=" + this.requestId + ", url=" + this.url + ")";
    }
}
