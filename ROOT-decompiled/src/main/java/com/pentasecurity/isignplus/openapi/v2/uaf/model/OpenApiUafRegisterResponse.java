/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.uaf.model;

import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;

public class OpenApiUafRegisterResponse
extends OpenApiCommonV2Response {
    private String authCode;
    private String uri;
    private String resultId;
    private String qrCode;

    public String getAuthCode() {
        return this.authCode;
    }

    public String getUri() {
        return this.uri;
    }

    public String getResultId() {
        return this.resultId;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public void setAuthCode(String authCode) {
        this.authCode = authCode;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public void setResultId(String resultId) {
        this.resultId = resultId;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiUafRegisterResponse)) {
            return false;
        }
        OpenApiUafRegisterResponse other = (OpenApiUafRegisterResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$authCode = this.getAuthCode();
        String other$authCode = other.getAuthCode();
        if (this$authCode == null ? other$authCode != null : !this$authCode.equals(other$authCode)) {
            return false;
        }
        String this$uri = this.getUri();
        String other$uri = other.getUri();
        if (this$uri == null ? other$uri != null : !this$uri.equals(other$uri)) {
            return false;
        }
        String this$resultId = this.getResultId();
        String other$resultId = other.getResultId();
        if (this$resultId == null ? other$resultId != null : !this$resultId.equals(other$resultId)) {
            return false;
        }
        String this$qrCode = this.getQrCode();
        String other$qrCode = other.getQrCode();
        return !(this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode));
    }

    @Override
    protected boolean canEqual(Object other) {
        return other instanceof OpenApiUafRegisterResponse;
    }

    @Override
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $authCode = this.getAuthCode();
        result = result * 59 + ($authCode == null ? 43 : $authCode.hashCode());
        String $uri = this.getUri();
        result = result * 59 + ($uri == null ? 43 : $uri.hashCode());
        String $resultId = this.getResultId();
        result = result * 59 + ($resultId == null ? 43 : $resultId.hashCode());
        String $qrCode = this.getQrCode();
        result = result * 59 + ($qrCode == null ? 43 : $qrCode.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OpenApiUafRegisterResponse(authCode=" + this.getAuthCode() + ", uri=" + this.getUri() + ", resultId=" + this.getResultId() + ", qrCode=" + this.getQrCode() + ")";
    }
}
