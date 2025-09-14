/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.otp.model;

import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;

public class OpenApiOtpResponse
extends OpenApiCommonV2Response {
    private static final long serialVersionUID = 1L;
    private String serverKey;

    public String getServerKey() {
        return this.serverKey;
    }

    public void setServerKey(String serverKey) {
        this.serverKey = serverKey;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiOtpResponse)) {
            return false;
        }
        OpenApiOtpResponse other = (OpenApiOtpResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$serverKey = this.getServerKey();
        String other$serverKey = other.getServerKey();
        return !(this$serverKey == null ? other$serverKey != null : !this$serverKey.equals(other$serverKey));
    }

    @Override
    protected boolean canEqual(Object other) {
        return other instanceof OpenApiOtpResponse;
    }

    @Override
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $serverKey = this.getServerKey();
        result = result * 59 + ($serverKey == null ? 43 : $serverKey.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OpenApiOtpResponse(serverKey=" + this.getServerKey() + ")";
    }
}
