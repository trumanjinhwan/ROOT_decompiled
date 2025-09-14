/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthRegResult;

public class IatManualOtpReqAuthRegResult
implements ReqAuthRegResult {
    private String requestId;
    private String otpKey;
    private String qrCode;

    IatManualOtpReqAuthRegResult(String requestId, String otpKey, String qrCode) {
        this.requestId = requestId;
        this.otpKey = otpKey;
        this.qrCode = qrCode;
    }

    public static IatManualOtpReqAuthRegResultBuilder builder() {
        return new IatManualOtpReqAuthRegResultBuilder();
    }

    public String getRequestId() {
        return this.requestId;
    }

    public String getOtpKey() {
        return this.otpKey;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public static class IatManualOtpReqAuthRegResultBuilder {
        private String requestId;
        private String otpKey;
        private String qrCode;

        IatManualOtpReqAuthRegResultBuilder() {
        }

        public IatManualOtpReqAuthRegResultBuilder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public IatManualOtpReqAuthRegResultBuilder otpKey(String otpKey) {
            this.otpKey = otpKey;
            return this;
        }

        public IatManualOtpReqAuthRegResultBuilder qrCode(String qrCode) {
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
}
