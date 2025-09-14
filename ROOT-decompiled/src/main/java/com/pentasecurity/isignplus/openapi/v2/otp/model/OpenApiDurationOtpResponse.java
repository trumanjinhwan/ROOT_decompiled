/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.otp.model;

import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;

public class OpenApiDurationOtpResponse
extends OpenApiCommonV2Response {
    private static final long serialVersionUID = 1L;
    private String durationOtp;

    public String getDurationOtp() {
        return this.durationOtp;
    }

    public void setDurationOtp(String durationOtp) {
        this.durationOtp = durationOtp;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiDurationOtpResponse)) {
            return false;
        }
        OpenApiDurationOtpResponse other = (OpenApiDurationOtpResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$durationOtp = this.getDurationOtp();
        String other$durationOtp = other.getDurationOtp();
        return !(this$durationOtp == null ? other$durationOtp != null : !this$durationOtp.equals(other$durationOtp));
    }

    @Override
    protected boolean canEqual(Object other) {
        return other instanceof OpenApiDurationOtpResponse;
    }

    @Override
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $durationOtp = this.getDurationOtp();
        result = result * 59 + ($durationOtp == null ? 43 : $durationOtp.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OpenApiDurationOtpResponse(durationOtp=" + this.getDurationOtp() + ")";
    }
}
