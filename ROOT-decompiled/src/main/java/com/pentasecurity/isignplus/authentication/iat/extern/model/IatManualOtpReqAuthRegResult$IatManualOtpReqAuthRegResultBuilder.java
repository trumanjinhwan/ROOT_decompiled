/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpReqAuthRegResult;

public static class IatManualOtpReqAuthRegResult.IatManualOtpReqAuthRegResultBuilder {
    private String requestId;
    private String otpKey;
    private String qrCode;

    IatManualOtpReqAuthRegResult.IatManualOtpReqAuthRegResultBuilder() {
    }

    public IatManualOtpReqAuthRegResult.IatManualOtpReqAuthRegResultBuilder requestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public IatManualOtpReqAuthRegResult.IatManualOtpReqAuthRegResultBuilder otpKey(String otpKey) {
        this.otpKey = otpKey;
        return this;
    }

    public IatManualOtpReqAuthRegResult.IatManualOtpReqAuthRegResultBuilder qrCode(String qrCode) {
        this.qrCode = qrCode;
        return this;
    }

    public IatManualOtpReqAuthRegResult build() {
        return new IatManualOtpReqAuthRegResult(this.requestId, this.otpKey, this.qrCode);
    }

    public String toString() {
        return "IatManualOtpReqAuthRegResult.IatManualOtpReqAuthRegResultBuilder(requestId=" + this.requestId + ", otpKey=" + this.otpKey + ", qrCode=" + this.qrCode + ")";
    }
}
