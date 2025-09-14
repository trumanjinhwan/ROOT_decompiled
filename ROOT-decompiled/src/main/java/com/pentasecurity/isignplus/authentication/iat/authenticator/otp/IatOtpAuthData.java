/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.otp;

import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;

public class IatOtpAuthData
implements AuthData {
    private String otpNumber;
    private String requestId;
    private String url;

    IatOtpAuthData(String otpNumber, String requestId, String url) {
        this.otpNumber = otpNumber;
        this.requestId = requestId;
        this.url = url;
    }

    public static IatOtpAuthDataBuilder builder() {
        return new IatOtpAuthDataBuilder();
    }

    public String getOtpNumber() {
        return this.otpNumber;
    }

    public String getRequestId() {
        return this.requestId;
    }

    public String getUrl() {
        return this.url;
    }

    public static class IatOtpAuthDataBuilder {
        private String otpNumber;
        private String requestId;
        private String url;

        IatOtpAuthDataBuilder() {
        }

        public IatOtpAuthDataBuilder otpNumber(String otpNumber) {
            this.otpNumber = otpNumber;
            return this;
        }

        public IatOtpAuthDataBuilder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public IatOtpAuthDataBuilder url(String url) {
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
}
