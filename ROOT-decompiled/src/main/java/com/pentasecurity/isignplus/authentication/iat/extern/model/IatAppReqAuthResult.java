/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResult;
import java.util.List;

public class IatAppReqAuthResult
implements ReqAuthResult {
    private String requestId;
    private String authenticationQr;
    private List<String> availableAuthenticationType;
    private String qrCode;
    private String code;

    IatAppReqAuthResult(String requestId, String authenticationQr, List<String> availableAuthenticationType, String qrCode, String code) {
        this.requestId = requestId;
        this.authenticationQr = authenticationQr;
        this.availableAuthenticationType = availableAuthenticationType;
        this.qrCode = qrCode;
        this.code = code;
    }

    public static IatAppReqAuthResultBuilder builder() {
        return new IatAppReqAuthResultBuilder();
    }

    public String getRequestId() {
        return this.requestId;
    }

    public String getAuthenticationQr() {
        return this.authenticationQr;
    }

    public List<String> getAvailableAuthenticationType() {
        return this.availableAuthenticationType;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public String getCode() {
        return this.code;
    }

    public static class IatAppReqAuthResultBuilder {
        private String requestId;
        private String authenticationQr;
        private List<String> availableAuthenticationType;
        private String qrCode;
        private String code;

        IatAppReqAuthResultBuilder() {
        }

        public IatAppReqAuthResultBuilder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public IatAppReqAuthResultBuilder authenticationQr(String authenticationQr) {
            this.authenticationQr = authenticationQr;
            return this;
        }

        public IatAppReqAuthResultBuilder availableAuthenticationType(List<String> availableAuthenticationType) {
            this.availableAuthenticationType = availableAuthenticationType;
            return this;
        }

        public IatAppReqAuthResultBuilder qrCode(String qrCode) {
            this.qrCode = qrCode;
            return this;
        }

        public IatAppReqAuthResultBuilder code(String code) {
            this.code = code;
            return this;
        }

        public IatAppReqAuthResult build() {
            return new IatAppReqAuthResult(this.requestId, this.authenticationQr, this.availableAuthenticationType, this.qrCode, this.code);
        }

        public String toString() {
            return "IatAppReqAuthResult.IatAppReqAuthResultBuilder(requestId=" + this.requestId + ", authenticationQr=" + this.authenticationQr + ", availableAuthenticationType=" + this.availableAuthenticationType + ", qrCode=" + this.qrCode + ", code=" + this.code + ")";
        }
    }
}
