/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.token.model;

import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;

public class OpenApiTokenResponse
extends OpenApiCommonV2Response {
    private String secureToken;

    public String getSecureToken() {
        return this.secureToken;
    }

    public void setSecureToken(String secureToken) {
        this.secureToken = secureToken;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiTokenResponse)) {
            return false;
        }
        OpenApiTokenResponse other = (OpenApiTokenResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$secureToken = this.getSecureToken();
        String other$secureToken = other.getSecureToken();
        return !(this$secureToken == null ? other$secureToken != null : !this$secureToken.equals(other$secureToken));
    }

    @Override
    protected boolean canEqual(Object other) {
        return other instanceof OpenApiTokenResponse;
    }

    @Override
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $secureToken = this.getSecureToken();
        result = result * 59 + ($secureToken == null ? 43 : $secureToken.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OpenApiTokenResponse(secureToken=" + this.getSecureToken() + ")";
    }
}
