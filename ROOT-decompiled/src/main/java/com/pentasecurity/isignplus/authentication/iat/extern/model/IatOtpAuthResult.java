/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.AuthResult;

public class IatOtpAuthResult
implements AuthResult {
    private String code;

    IatOtpAuthResult(String code) {
        this.code = code;
    }

    public static IatOtpAuthResultBuilder builder() {
        return new IatOtpAuthResultBuilder();
    }

    public String getCode() {
        return this.code;
    }

    public static class IatOtpAuthResultBuilder {
        private String code;

        IatOtpAuthResultBuilder() {
        }

        public IatOtpAuthResultBuilder code(String code) {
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
}
