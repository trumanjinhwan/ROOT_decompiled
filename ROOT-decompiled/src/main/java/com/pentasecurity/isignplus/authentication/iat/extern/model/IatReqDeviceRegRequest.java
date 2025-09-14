/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.ReqDeviceRegRequest;

public class IatReqDeviceRegRequest
implements ReqDeviceRegRequest {
    private String userId;
    private String jwt;
    private String serviceId;
    private String apiUrl;
    private String language;

    IatReqDeviceRegRequest(String userId, String jwt, String serviceId, String apiUrl, String language) {
        this.userId = userId;
        this.jwt = jwt;
        this.serviceId = serviceId;
        this.apiUrl = apiUrl;
        this.language = language;
    }

    public static IatReqDeviceRegRequestBuilder builder() {
        return new IatReqDeviceRegRequestBuilder();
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

    public static class IatReqDeviceRegRequestBuilder {
        private String userId;
        private String jwt;
        private String serviceId;
        private String apiUrl;
        private String language;

        IatReqDeviceRegRequestBuilder() {
        }

        public IatReqDeviceRegRequestBuilder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public IatReqDeviceRegRequestBuilder jwt(String jwt) {
            this.jwt = jwt;
            return this;
        }

        public IatReqDeviceRegRequestBuilder serviceId(String serviceId) {
            this.serviceId = serviceId;
            return this;
        }

        public IatReqDeviceRegRequestBuilder apiUrl(String apiUrl) {
            this.apiUrl = apiUrl;
            return this;
        }

        public IatReqDeviceRegRequestBuilder language(String language) {
            this.language = language;
            return this;
        }

        public IatReqDeviceRegRequest build() {
            return new IatReqDeviceRegRequest(this.userId, this.jwt, this.serviceId, this.apiUrl, this.language);
        }

        public String toString() {
            return "IatReqDeviceRegRequest.IatReqDeviceRegRequestBuilder(userId=" + this.userId + ", jwt=" + this.jwt + ", serviceId=" + this.serviceId + ", apiUrl=" + this.apiUrl + ", language=" + this.language + ")";
        }
    }
}
