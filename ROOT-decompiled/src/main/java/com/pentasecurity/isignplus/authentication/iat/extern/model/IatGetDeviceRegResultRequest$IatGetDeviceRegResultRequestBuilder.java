/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatGetDeviceRegResultRequest;

public static class IatGetDeviceRegResultRequest.IatGetDeviceRegResultRequestBuilder {
    private String serviceId;
    private String apiUrl;
    private String language;
    private String requestId;
    private String jwt;

    IatGetDeviceRegResultRequest.IatGetDeviceRegResultRequestBuilder() {
    }

    public IatGetDeviceRegResultRequest.IatGetDeviceRegResultRequestBuilder serviceId(String serviceId) {
        this.serviceId = serviceId;
        return this;
    }

    public IatGetDeviceRegResultRequest.IatGetDeviceRegResultRequestBuilder apiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
        return this;
    }

    public IatGetDeviceRegResultRequest.IatGetDeviceRegResultRequestBuilder language(String language) {
        this.language = language;
        return this;
    }

    public IatGetDeviceRegResultRequest.IatGetDeviceRegResultRequestBuilder requestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public IatGetDeviceRegResultRequest.IatGetDeviceRegResultRequestBuilder jwt(String jwt) {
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
