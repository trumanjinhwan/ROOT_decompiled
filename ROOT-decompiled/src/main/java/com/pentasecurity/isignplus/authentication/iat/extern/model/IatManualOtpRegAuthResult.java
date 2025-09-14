/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.RegAuthResult;

public class IatManualOtpRegAuthResult
implements RegAuthResult {
    private String code;

    IatManualOtpRegAuthResult(String code) {
        this.code = code;
    }

    public static IatManualOtpRegAuthResultBuilder builder() {
        return new IatManualOtpRegAuthResultBuilder();
    }

    public String getCode() {
        return this.code;
    }

    public static class IatManualOtpRegAuthResultBuilder {
        private String code;

        IatManualOtpRegAuthResultBuilder() {
        }

        public IatManualOtpRegAuthResultBuilder code(String code) {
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
}
