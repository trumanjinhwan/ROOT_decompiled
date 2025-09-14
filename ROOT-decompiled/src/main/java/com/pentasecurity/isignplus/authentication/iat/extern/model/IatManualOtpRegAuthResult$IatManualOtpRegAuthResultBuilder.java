/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpRegAuthResult;

public static class IatManualOtpRegAuthResult.IatManualOtpRegAuthResultBuilder {
    private String code;

    IatManualOtpRegAuthResult.IatManualOtpRegAuthResultBuilder() {
    }

    public IatManualOtpRegAuthResult.IatManualOtpRegAuthResultBuilder code(String code) {
        this.code = code;
        return this;
    }

    public IatManualOtpRegAuthResult build() {
        return new IatManualOtpRegAuthResult(this.code);
    }

    public String toString() {
        return "IatManualOtpRegAuthResult.IatManualOtpRegAuthResultBuilder(code=" + this.code + ")";
    }
}
