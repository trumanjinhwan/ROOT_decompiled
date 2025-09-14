/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAppReqAuthResult;
import java.util.List;

public static class IatAppReqAuthResult.IatAppReqAuthResultBuilder {
    private String requestId;
    private String authenticationQr;
    private List<String> availableAuthenticationType;
    private String qrCode;
    private String code;

    IatAppReqAuthResult.IatAppReqAuthResultBuilder() {
    }

    public IatAppReqAuthResult.IatAppReqAuthResultBuilder requestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public IatAppReqAuthResult.IatAppReqAuthResultBuilder authenticationQr(String authenticationQr) {
        this.authenticationQr = authenticationQr;
        return this;
    }

    public IatAppReqAuthResult.IatAppReqAuthResultBuilder availableAuthenticationType(List<String> availableAuthenticationType) {
        this.availableAuthenticationType = availableAuthenticationType;
        return this;
    }

    public IatAppReqAuthResult.IatAppReqAuthResultBuilder qrCode(String qrCode) {
        this.qrCode = qrCode;
        return this;
    }

    public IatAppReqAuthResult.IatAppReqAuthResultBuilder code(String code) {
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
