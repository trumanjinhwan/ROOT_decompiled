/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.AuthResult;

public class IatManualOtpAuthResult
implements AuthResult {
    private String code;
    private String msg;

    IatManualOtpAuthResult(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static IatManualOtpAuthResultBuilder builder() {
        return new IatManualOtpAuthResultBuilder();
    }

    public String getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    public static class IatManualOtpAuthResultBuilder {
        private String code;
        private String msg;

        IatManualOtpAuthResultBuilder() {
        }

        public IatManualOtpAuthResultBuilder code(String code) {
            this.code = code;
            return this;
        }

        public IatManualOtpAuthResultBuilder msg(String msg) {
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
}
