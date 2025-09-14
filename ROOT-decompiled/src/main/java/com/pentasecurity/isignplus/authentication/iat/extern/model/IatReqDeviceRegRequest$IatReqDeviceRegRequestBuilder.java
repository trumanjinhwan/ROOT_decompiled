/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatReqDeviceRegRequest;

public static class IatReqDeviceRegRequest.IatReqDeviceRegRequestBuilder {
    private String userId;
    private String jwt;
    private String serviceId;
    private String apiUrl;
    private String language;

    IatReqDeviceRegRequest.IatReqDeviceRegRequestBuilder() {
    }

    public IatReqDeviceRegRequest.IatReqDeviceRegRequestBuilder userId(String userId) {
        this.userId = userId;
        return this;
    }

    public IatReqDeviceRegRequest.IatReqDeviceRegRequestBuilder jwt(String jwt) {
        this.jwt = jwt;
        return this;
    }

    public IatReqDeviceRegRequest.IatReqDeviceRegRequestBuilder serviceId(String serviceId) {
        this.serviceId = serviceId;
        return this;
    }

    public IatReqDeviceRegRequest.IatReqDeviceRegRequestBuilder apiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
        return this;
    }

    public IatReqDeviceRegRequest.IatReqDeviceRegRequestBuilder language(String language) {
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
