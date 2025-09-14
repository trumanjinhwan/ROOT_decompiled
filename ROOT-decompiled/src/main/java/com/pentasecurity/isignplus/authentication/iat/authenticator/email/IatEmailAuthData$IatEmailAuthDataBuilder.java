/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.email;

import com.pentasecurity.isignplus.authentication.iat.authenticator.email.IatEmailAuthData;
import java.util.List;

public static class IatEmailAuthData.IatEmailAuthDataBuilder {
    private String url;
    private String authCode;
    private String userId;
    private String serviceId;
    private String requestId;
    private boolean sendPushMessage;
    private List<String> authenticationType;

    IatEmailAuthData.IatEmailAuthDataBuilder() {
    }

    public IatEmailAuthData.IatEmailAuthDataBuilder url(String url) {
        this.url = url;
        return this;
    }

    public IatEmailAuthData.IatEmailAuthDataBuilder authCode(String authCode) {
        this.authCode = authCode;
        return this;
    }

    public IatEmailAuthData.IatEmailAuthDataBuilder userId(String userId) {
        this.userId = userId;
        return this;
    }

    public IatEmailAuthData.IatEmailAuthDataBuilder serviceId(String serviceId) {
        this.serviceId = serviceId;
        return this;
    }

    public IatEmailAuthData.IatEmailAuthDataBuilder requestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public IatEmailAuthData.IatEmailAuthDataBuilder sendPushMessage(boolean sendPushMessage) {
        this.sendPushMessage = sendPushMessage;
        return this;
    }

    public IatEmailAuthData.IatEmailAuthDataBuilder authenticationType(List<String> authenticationType) {
        this.authenticationType = authenticationType;
        return this;
    }

    public IatEmailAuthData build() {
        return new IatEmailAuthData(this.url, this.authCode, this.userId, this.serviceId, this.requestId, this.sendPushMessage, this.authenticationType);
    }

    public String toString() {
        return "IatEmailAuthData.IatEmailAuthDataBuilder(url=" + this.url + ", authCode=" + this.authCode + ", userId=" + this.userId + ", serviceId=" + this.serviceId + ", requestId=" + this.requestId + ", sendPushMessage=" + this.sendPushMessage + ", authenticationType=" + this.authenticationType + ")";
    }
}
