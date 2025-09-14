/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.AuthResult;

public class IatEmailAuthResult
implements AuthResult {
    private String code;

    IatEmailAuthResult(String code) {
        this.code = code;
    }

    public static IatEmailAuthResultBuilder builder() {
        return new IatEmailAuthResultBuilder();
    }

    public String getCode() {
        return this.code;
    }

    public static class IatEmailAuthResultBuilder {
        private String code;

        IatEmailAuthResultBuilder() {
        }

        public IatEmailAuthResultBuilder code(String code) {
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
}
