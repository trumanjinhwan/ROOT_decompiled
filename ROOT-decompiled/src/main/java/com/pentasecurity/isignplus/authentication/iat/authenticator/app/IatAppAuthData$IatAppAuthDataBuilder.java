/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.app;

import com.pentasecurity.isignplus.authentication.iat.authenticator.app.IatAppAuthData;
import java.util.List;

public static class IatAppAuthData.IatAppAuthDataBuilder {
    private String apiUrl;
    private String userId;
    private String serviceId;
    private String requestId;
    private String language;
    private boolean sendPushMessage;
    private List<String> authenticationList;

    IatAppAuthData.IatAppAuthDataBuilder() {
    }

    public IatAppAuthData.IatAppAuthDataBuilder apiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
        return this;
    }

    public IatAppAuthData.IatAppAuthDataBuilder userId(String userId) {
        this.userId = userId;
        return this;
    }

    public IatAppAuthData.IatAppAuthDataBuilder serviceId(String serviceId) {
        this.serviceId = serviceId;
        return this;
    }

    public IatAppAuthData.IatAppAuthDataBuilder requestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public IatAppAuthData.IatAppAuthDataBuilder language(String language) {
        this.language = language;
        return this;
    }

    public IatAppAuthData.IatAppAuthDataBuilder sendPushMessage(boolean sendPushMessage) {
        this.sendPushMessage = sendPushMessage;
        return this;
    }

    public IatAppAuthData.IatAppAuthDataBuilder authenticationList(List<String> authenticationList) {
        this.authenticationList = authenticationList;
        return this;
    }

    public IatAppAuthData build() {
        return new IatAppAuthData(this.apiUrl, this.userId, this.serviceId, this.requestId, this.language, this.sendPushMessage, this.authenticationList);
    }

    public String toString() {
        return "IatAppAuthData.IatAppAuthDataBuilder(apiUrl=" + this.apiUrl + ", userId=" + this.userId + ", serviceId=" + this.serviceId + ", requestId=" + this.requestId + ", language=" + this.language + ", sendPushMessage=" + this.sendPushMessage + ", authenticationList=" + this.authenticationList + ")";
    }
}
