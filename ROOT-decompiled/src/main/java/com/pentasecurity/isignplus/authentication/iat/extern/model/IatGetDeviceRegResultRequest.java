/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.GetDeviceRegResultRequest;

public class IatGetDeviceRegResultRequest
implements GetDeviceRegResultRequest {
    private String serviceId;
    private String apiUrl;
    private String language;
    private String requestId;
    private String jwt;

    IatGetDeviceRegResultRequest(String serviceId, String apiUrl, String language, String requestId, String jwt) {
        this.serviceId = serviceId;
        this.apiUrl = apiUrl;
        this.language = language;
        this.requestId = requestId;
        this.jwt = jwt;
    }

    public static IatGetDeviceRegResultRequestBuilder builder() {
        return new IatGetDeviceRegResultRequestBuilder();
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

    public String getRequestId() {
        return this.requestId;
    }

    public String getJwt() {
        return this.jwt;
    }

    public static class IatGetDeviceRegResultRequestBuilder {
        private String serviceId;
        private String apiUrl;
        private String language;
        private String requestId;
        private String jwt;

        IatGetDeviceRegResultRequestBuilder() {
        }

        public IatGetDeviceRegResultRequestBuilder serviceId(String serviceId) {
            this.serviceId = serviceId;
            return this;
        }

        public IatGetDeviceRegResultRequestBuilder apiUrl(String apiUrl) {
            this.apiUrl = apiUrl;
            return this;
        }

        public IatGetDeviceRegResultRequestBuilder language(String language) {
            this.language = language;
            return this;
        }

        public IatGetDeviceRegResultRequestBuilder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public IatGetDeviceRegResultRequestBuilder jwt(String jwt) {
            this.jwt = jwt;
            return this;
        }

        public IatGetDeviceRegResultRequest build() {
            return new IatGetDeviceRegResultRequest(this.serviceId, this.apiUrl, this.language, this.requestId, this.jwt);
        }

        public String toString() {
            return "IatGetDeviceRegResultRequest.IatGetDeviceRegResultRequestBuilder(serviceId=" + this.serviceId + ", apiUrl=" + this.apiUrl + ", language=" + this.language + ", requestId=" + this.requestId + ", jwt=" + this.jwt + ")";
        }
    }
}
