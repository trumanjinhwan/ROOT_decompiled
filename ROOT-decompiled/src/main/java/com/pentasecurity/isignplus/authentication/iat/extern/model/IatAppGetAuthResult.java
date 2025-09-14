/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.GetAuthResult;

public class IatAppGetAuthResult
implements GetAuthResult {
    private String code;
    private String msg;

    IatAppGetAuthResult(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static IatAppGetAuthResultBuilder builder() {
        return new IatAppGetAuthResultBuilder();
    }

    public String getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    public static class IatAppGetAuthResultBuilder {
        private String code;
        private String msg;

        IatAppGetAuthResultBuilder() {
        }

        public IatAppGetAuthResultBuilder code(String code) {
            this.code = code;
            return this;
        }

        public IatAppGetAuthResultBuilder msg(String msg) {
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
}
