/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.email;

import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;
import java.util.List;

public class IatEmailAuthData
implements AuthData {
    private String url;
    private String authCode;
    private String userId;
    private String serviceId;
    private String requestId;
    private boolean sendPushMessage;
    private List<String> authenticationType;

    IatEmailAuthData(String url, String authCode, String userId, String serviceId, String requestId, boolean sendPushMessage, List<String> authenticationType) {
        this.url = url;
        this.authCode = authCode;
        this.userId = userId;
        this.serviceId = serviceId;
        this.requestId = requestId;
        this.sendPushMessage = sendPushMessage;
        this.authenticationType = authenticationType;
    }

    public static IatEmailAuthDataBuilder builder() {
        return new IatEmailAuthDataBuilder();
    }

    public String getUrl() {
        return this.url;
    }

    public String getAuthCode() {
        return this.authCode;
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

    public boolean isSendPushMessage() {
        return this.sendPushMessage;
    }

    public List<String> getAuthenticationType() {
        return this.authenticationType;
    }

    public static class IatEmailAuthDataBuilder {
        private String url;
        private String authCode;
        private String userId;
        private String serviceId;
        private String requestId;
        private boolean sendPushMessage;
        private List<String> authenticationType;

        IatEmailAuthDataBuilder() {
        }

        public IatEmailAuthDataBuilder url(String url) {
            this.url = url;
            return this;
        }

        public IatEmailAuthDataBuilder authCode(String authCode) {
            this.authCode = authCode;
            return this;
        }

        public IatEmailAuthDataBuilder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public IatEmailAuthDataBuilder serviceId(String serviceId) {
            this.serviceId = serviceId;
            return this;
        }

        public IatEmailAuthDataBuilder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public IatEmailAuthDataBuilder sendPushMessage(boolean sendPushMessage) {
            this.sendPushMessage = sendPushMessage;
            return this;
        }

        public IatEmailAuthDataBuilder authenticationType(List<String> authenticationType) {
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
}
