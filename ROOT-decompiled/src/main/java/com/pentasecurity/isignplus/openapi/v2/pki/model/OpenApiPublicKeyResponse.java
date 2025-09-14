/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.pki.model;

import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;

public class OpenApiPublicKeyResponse
extends OpenApiCommonV2Response {
    private String publicKey;

    public String getPublicKey() {
        return this.publicKey;
    }

    public void setPublicKey(String publicKey) {
        this.publicKey = publicKey;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiPublicKeyResponse)) {
            return false;
        }
        OpenApiPublicKeyResponse other = (OpenApiPublicKeyResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$publicKey = this.getPublicKey();
        String other$publicKey = other.getPublicKey();
        return !(this$publicKey == null ? other$publicKey != null : !this$publicKey.equals(other$publicKey));
    }

    @Override
    protected boolean canEqual(Object other) {
        return other instanceof OpenApiPublicKeyResponse;
    }

    @Override
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $publicKey = this.getPublicKey();
        result = result * 59 + ($publicKey == null ? 43 : $publicKey.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OpenApiPublicKeyResponse(publicKey=" + this.getPublicKey() + ")";
    }
}
