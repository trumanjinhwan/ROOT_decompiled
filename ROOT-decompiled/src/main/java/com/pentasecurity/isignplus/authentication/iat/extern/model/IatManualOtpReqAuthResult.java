/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResult;

public class IatManualOtpReqAuthResult
implements ReqAuthResult {
    private String requestId;
    private String resultMessage;
    private String resultCode;

    IatManualOtpReqAuthResult(String requestId, String resultMessage, String resultCode) {
        this.requestId = requestId;
        this.resultMessage = resultMessage;
        this.resultCode = resultCode;
    }

    public static IatManualOtpReqAuthResultBuilder builder() {
        return new IatManualOtpReqAuthResultBuilder();
    }

    public String getRequestId() {
        return this.requestId;
    }

    public String getResultMessage() {
        return this.resultMessage;
    }

    public String getResultCode() {
        return this.resultCode;
    }

    public static class IatManualOtpReqAuthResultBuilder {
        private String requestId;
        private String resultMessage;
        private String resultCode;

        IatManualOtpReqAuthResultBuilder() {
        }

        public IatManualOtpReqAuthResultBuilder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public IatManualOtpReqAuthResultBuilder resultMessage(String resultMessage) {
            this.resultMessage = resultMessage;
            return this;
        }

        public IatManualOtpReqAuthResultBuilder resultCode(String resultCode) {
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
}
