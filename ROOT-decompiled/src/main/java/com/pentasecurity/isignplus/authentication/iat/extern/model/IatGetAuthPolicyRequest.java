/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.GetAuthPolicyRequest;

public class IatGetAuthPolicyRequest
implements GetAuthPolicyRequest {
    private String userId;
    private String jwt;
    private String serviceId;
    private String apiUrl;
    private String language;

    IatGetAuthPolicyRequest(String userId, String jwt, String serviceId, String apiUrl, String language) {
        this.userId = userId;
        this.jwt = jwt;
        this.serviceId = serviceId;
        this.apiUrl = apiUrl;
        this.language = language;
    }

    public static IatGetAuthPolicyRequestBuilder builder() {
        return new IatGetAuthPolicyRequestBuilder();
    }

    public String getUserId() {
        return this.userId;
    }

    public String getJwt() {
        return this.jwt;
    }

    public String getServiceId() {
        return this.serviceId;
    }

    public String getApiUrl() {
        return this.apiUrl;
    }

    public String getLanguage() {
        return this.language;
    }

    public static class IatGetAuthPolicyRequestBuilder {
        private String userId;
        private String jwt;
        private String serviceId;
        private String apiUrl;
        private String language;

        IatGetAuthPolicyRequestBuilder() {
        }

        public IatGetAuthPolicyRequestBuilder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public IatGetAuthPolicyRequestBuilder jwt(String jwt) {
            this.jwt = jwt;
            return this;
        }

        public IatGetAuthPolicyRequestBuilder serviceId(String serviceId) {
            this.serviceId = serviceId;
            return this;
        }

        public IatGetAuthPolicyRequestBuilder apiUrl(String apiUrl) {
            this.apiUrl = apiUrl;
            return this;
        }

        public IatGetAuthPolicyRequestBuilder language(String language) {
            this.language = language;
            return this;
        }

        public IatGetAuthPolicyRequest build() {
            return new IatGetAuthPolicyRequest(this.userId, this.jwt, this.serviceId, this.apiUrl, this.language);
        }

        public String toString() {
            return "IatGetAuthPolicyRequest.IatGetAuthPolicyRequestBuilder(userId=" + this.userId + ", jwt=" + this.jwt + ", serviceId=" + this.serviceId + ", apiUrl=" + this.apiUrl + ", language=" + this.language + ")";
        }
    }
}
