/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp;

import com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp.IatManualOtpAuthData;

public static class IatManualOtpAuthData.IatManualOtpAuthDataBuilder {
    private String userId;
    private String serviceId;
    private String jwt;
    private String otpNumber;
    private String requestId;
    private String url;
    private String acceptLanguage;

    IatManualOtpAuthData.IatManualOtpAuthDataBuilder() {
    }

    public IatManualOtpAuthData.IatManualOtpAuthDataBuilder userId(String userId) {
        this.userId = userId;
        return this;
    }

    public IatManualOtpAuthData.IatManualOtpAuthDataBuilder serviceId(String serviceId) {
        this.serviceId = serviceId;
        return this;
    }

    public IatManualOtpAuthData.IatManualOtpAuthDataBuilder jwt(String jwt) {
        this.jwt = jwt;
        return this;
    }

    public IatManualOtpAuthData.IatManualOtpAuthDataBuilder otpNumber(String otpNumber) {
        this.otpNumber = otpNumber;
        return this;
    }

    public IatManualOtpAuthData.IatManualOtpAuthDataBuilder requestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public IatManualOtpAuthData.IatManualOtpAuthDataBuilder url(String url) {
        this.url = url;
        return this;
    }

    public IatManualOtpAuthData.IatManualOtpAuthDataBuilder acceptLanguage(String acceptLanguage) {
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
