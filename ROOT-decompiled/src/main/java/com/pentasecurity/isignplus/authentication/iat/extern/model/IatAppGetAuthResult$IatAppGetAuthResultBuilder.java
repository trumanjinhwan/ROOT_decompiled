/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAppGetAuthResult;

public static class IatAppGetAuthResult.IatAppGetAuthResultBuilder {
    private String code;
    private String msg;

    IatAppGetAuthResult.IatAppGetAuthResultBuilder() {
    }

    public IatAppGetAuthResult.IatAppGetAuthResultBuilder code(String code) {
        this.code = code;
        return this;
    }

    public IatAppGetAuthResult.IatAppGetAuthResultBuilder msg(String msg) {
        this.msg = msg;
        return this;
    }

    public IatAppGetAuthResult build() {
        return new IatAppGetAuthResult(this.code, this.msg);
    }

    public String toString() {
        return "IatAppGetAuthResult.IatAppGetAuthResultBuilder(code=" + this.code + ", msg=" + this.msg + ")";
    }
}
