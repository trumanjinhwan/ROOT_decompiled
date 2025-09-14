/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp;

import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;

public class IatManualOtpAuthData
implements AuthData {
    private String userId;
    private String serviceId;
    private String jwt;
    private String otpNumber;
    private String requestId;
    private String url;
    private String acceptLanguage;

    IatManualOtpAuthData(String userId, String serviceId, String jwt, String otpNumber, String requestId, String url, String acceptLanguage) {
        this.userId = userId;
        this.serviceId = serviceId;
        this.jwt = jwt;
        this.otpNumber = otpNumber;
        this.requestId = requestId;
        this.url = url;
        this.acceptLanguage = acceptLanguage;
    }

    public static IatManualOtpAuthDataBuilder builder() {
        return new IatManualOtpAuthDataBuilder();
    }

    public String getUserId() {
        return this.userId;
    }

    public String getServiceId() {
        return this.serviceId;
    }

    public String getJwt() {
        return this.jwt;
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

    public String getAcceptLanguage() {
        return this.acceptLanguage;
    }

    public static class IatManualOtpAuthDataBuilder {
        private String userId;
        private String serviceId;
        private String jwt;
        private String otpNumber;
        private String requestId;
        private String url;
        private String acceptLanguage;

        IatManualOtpAuthDataBuilder() {
        }

        public IatManualOtpAuthDataBuilder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public IatManualOtpAuthDataBuilder serviceId(String serviceId) {
            this.serviceId = serviceId;
            return this;
        }

        public IatManualOtpAuthDataBuilder jwt(String jwt) {
            this.jwt = jwt;
            return this;
        }

        public IatManualOtpAuthDataBuilder otpNumber(String otpNumber) {
            this.otpNumber = otpNumber;
            return this;
        }

        public IatManualOtpAuthDataBuilder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public IatManualOtpAuthDataBuilder url(String url) {
            this.url = url;
            return this;
        }

        public IatManualOtpAuthDataBuilder acceptLanguage(String acceptLanguage) {
            this.acceptLanguage = acceptLanguage;
            return this;
        }

        public IatManualOtpAuthData build() {
            return new IatManualOtpAuthData(this.userId, this.serviceId, this.jwt, this.otpNumber, this.requestId, this.url, this.acceptLanguage);
        }

        public String toString() {
            return "IatManualOtpAuthData.IatManualOtpAuthDataBuilder(userId=" + this.userId + ", serviceId=" + this.serviceId + ", jwt=" + this.jwt + ", otpNumber=" + this.otpNumber + ", requestId=" + this.requestId + ", url=" + this.url + ", acceptLanguage=" + this.acceptLanguage + ")";
        }
    }
}
