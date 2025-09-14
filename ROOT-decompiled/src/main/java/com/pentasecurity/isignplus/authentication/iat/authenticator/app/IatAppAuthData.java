/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.app;

import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;
import java.util.List;

public class IatAppAuthData
implements AuthData {
    private String apiUrl;
    private String userId;
    private String serviceId;
    private String requestId;
    private String language;
    private boolean sendPushMessage;
    private List<String> authenticationList;

    IatAppAuthData(String apiUrl, String userId, String serviceId, String requestId, String language, boolean sendPushMessage, List<String> authenticationList) {
        this.apiUrl = apiUrl;
        this.userId = userId;
        this.serviceId = serviceId;
        this.requestId = requestId;
        this.language = language;
        this.sendPushMessage = sendPushMessage;
        this.authenticationList = authenticationList;
    }

    public static IatAppAuthDataBuilder builder() {
        return new IatAppAuthDataBuilder();
    }

    public String getApiUrl() {
        return this.apiUrl;
    }

    public String getUserId() {
        return this.userId;
    }

    public String getServiceId() {
        return this.serviceId;
    }

    public String getRequestId() {
        return this.requestId;
    }

    public String getLanguage() {
        return this.language;
    }

    public boolean isSendPushMessage() {
        return this.sendPushMessage;
    }

    public List<String> getAuthenticationList() {
        return this.authenticationList;
    }

    public static class IatAppAuthDataBuilder {
        private String apiUrl;
        private String userId;
        private String serviceId;
        private String requestId;
        private String language;
        private boolean sendPushMessage;
        private List<String> authenticationList;

        IatAppAuthDataBuilder() {
        }

        public IatAppAuthDataBuilder apiUrl(String apiUrl) {
            this.apiUrl = apiUrl;
            return this;
        }

        public IatAppAuthDataBuilder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public IatAppAuthDataBuilder serviceId(String serviceId) {
            this.serviceId = serviceId;
            return this;
        }

        public IatAppAuthDataBuilder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public IatAppAuthDataBuilder language(String language) {
            this.language = language;
            return this;
        }

        public IatAppAuthDataBuilder sendPushMessage(boolean sendPushMessage) {
            this.sendPushMessage = sendPushMessage;
            return this;
        }

        public IatAppAuthDataBuilder authenticationList(List<String> authenticationList) {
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
}
