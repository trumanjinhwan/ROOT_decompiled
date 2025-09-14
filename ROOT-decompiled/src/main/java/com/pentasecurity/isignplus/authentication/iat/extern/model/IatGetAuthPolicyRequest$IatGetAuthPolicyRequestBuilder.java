/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatGetAuthPolicyRequest;

public static class IatGetAuthPolicyRequest.IatGetAuthPolicyRequestBuilder {
    private String userId;
    private String jwt;
    private String serviceId;
    private String apiUrl;
    private String language;

    IatGetAuthPolicyRequest.IatGetAuthPolicyRequestBuilder() {
    }

    public IatGetAuthPolicyRequest.IatGetAuthPolicyRequestBuilder userId(String userId) {
        this.userId = userId;
        return this;
    }

    public IatGetAuthPolicyRequest.IatGetAuthPolicyRequestBuilder jwt(String jwt) {
        this.jwt = jwt;
        return this;
    }

    public IatGetAuthPolicyRequest.IatGetAuthPolicyRequestBuilder serviceId(String serviceId) {
        this.serviceId = serviceId;
        return this;
    }

    public IatGetAuthPolicyRequest.IatGetAuthPolicyRequestBuilder apiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
        return this;
    }

    public IatGetAuthPolicyRequest.IatGetAuthPolicyRequestBuilder language(String language) {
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
