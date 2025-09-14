/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.uaf.model;

import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;

public class OpenApiUafAuthenticateResponse
extends OpenApiCommonV2Response {
    private String authenticationCode;
    private String qrCode;
    private String resultId;

    public String getAuthenticationCode() {
        return this.authenticationCode;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public String getResultId() {
        return this.resultId;
    }

    public void setAuthenticationCode(String authenticationCode) {
        this.authenticationCode = authenticationCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public void setResultId(String resultId) {
        this.resultId = resultId;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiUafAuthenticateResponse)) {
            return false;
        }
        OpenApiUafAuthenticateResponse other = (OpenApiUafAuthenticateResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$authenticationCode = this.getAuthenticationCode();
        String other$authenticationCode = other.getAuthenticationCode();
        if (this$authenticationCode == null ? other$authenticationCode != null : !this$authenticationCode.equals(other$authenticationCode)) {
            return false;
        }
        String this$qrCode = this.getQrCode();
        String other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) {
            return false;
        }
        String this$resultId = this.getResultId();
        String other$resultId = other.getResultId();
        return !(this$resultId == null ? other$resultId != null : !this$resultId.equals(other$resultId));
    }

    @Override
    protected boolean canEqual(Object other) {
        return other instanceof OpenApiUafAuthenticateResponse;
    }

    @Override
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $authenticationCode = this.getAuthenticationCode();
        result = result * 59 + ($authenticationCode == null ? 43 : $authenticationCode.hashCode());
        String $qrCode = this.getQrCode();
        result = result * 59 + ($qrCode == null ? 43 : $qrCode.hashCode());
        String $resultId = this.getResultId();
        result = result * 59 + ($resultId == null ? 43 : $resultId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OpenApiUafAuthenticateResponse(authenticationCode=" + this.getAuthenticationCode() + ", qrCode=" + this.getQrCode() + ", resultId=" + this.getResultId() + ")";
    }
}
