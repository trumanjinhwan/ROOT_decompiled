/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatEmailAuthResult;

public static class IatEmailAuthResult.IatEmailAuthResultBuilder {
    private String code;

    IatEmailAuthResult.IatEmailAuthResultBuilder() {
    }

    public IatEmailAuthResult.IatEmailAuthResultBuilder code(String code) {
        this.code = code;
        return this;
    }

    public IatEmailAuthResult build() {
        return new IatEmailAuthResult(this.code);
    }

    public String toString() {
        return "IatEmailAuthResult.IatEmailAuthResultBuilder(code=" + this.code + ")";
    }
}
