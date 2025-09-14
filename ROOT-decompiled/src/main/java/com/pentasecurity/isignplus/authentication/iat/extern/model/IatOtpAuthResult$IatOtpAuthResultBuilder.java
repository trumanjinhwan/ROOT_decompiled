/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatOtpAuthResult;

public static class IatOtpAuthResult.IatOtpAuthResultBuilder {
    private String code;

    IatOtpAuthResult.IatOtpAuthResultBuilder() {
    }

    public IatOtpAuthResult.IatOtpAuthResultBuilder code(String code) {
        this.code = code;
        return this;
    }

    public IatOtpAuthResult build() {
        return new IatOtpAuthResult(this.code);
    }

    public String toString() {
        return "IatOtpAuthResult.IatOtpAuthResultBuilder(code=" + this.code + ")";
    }
}
