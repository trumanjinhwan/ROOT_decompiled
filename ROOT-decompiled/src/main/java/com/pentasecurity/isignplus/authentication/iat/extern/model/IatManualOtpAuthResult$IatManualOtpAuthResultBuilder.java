/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpAuthResult;

public static class IatManualOtpAuthResult.IatManualOtpAuthResultBuilder {
    private String code;
    private String msg;

    IatManualOtpAuthResult.IatManualOtpAuthResultBuilder() {
    }

    public IatManualOtpAuthResult.IatManualOtpAuthResultBuilder code(String code) {
        this.code = code;
        return this;
    }

    public IatManualOtpAuthResult.IatManualOtpAuthResultBuilder msg(String msg) {
        this.msg = msg;
        return this;
    }

    public IatManualOtpAuthResult build() {
        return new IatManualOtpAuthResult(this.code, this.msg);
    }

    public String toString() {
        return "IatManualOtpAuthResult.IatManualOtpAuthResultBuilder(code=" + this.code + ", msg=" + this.msg + ")";
    }
}
