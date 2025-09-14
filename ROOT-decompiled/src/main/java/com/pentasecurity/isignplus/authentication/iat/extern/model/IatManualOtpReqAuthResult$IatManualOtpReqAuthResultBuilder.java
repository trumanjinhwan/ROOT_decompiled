/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpReqAuthResult;

public static class IatManualOtpReqAuthResult.IatManualOtpReqAuthResultBuilder {
    private String requestId;
    private String resultMessage;
    private String resultCode;

    IatManualOtpReqAuthResult.IatManualOtpReqAuthResultBuilder() {
    }

    public IatManualOtpReqAuthResult.IatManualOtpReqAuthResultBuilder requestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public IatManualOtpReqAuthResult.IatManualOtpReqAuthResultBuilder resultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
        return this;
    }

    public IatManualOtpReqAuthResult.IatManualOtpReqAuthResultBuilder resultCode(String resultCode) {
        this.resultCode = resultCode;
        return this;
    }

    public IatManualOtpReqAuthResult build() {
        return new IatManualOtpReqAuthResult(this.requestId, this.resultMessage, this.resultCode);
    }

    public String toString() {
        return "IatManualOtpReqAuthResult.IatManualOtpReqAuthResultBuilder(requestId=" + this.requestId + ", resultMessage=" + this.resultMessage + ", resultCode=" + this.resultCode + ")";
    }
}
