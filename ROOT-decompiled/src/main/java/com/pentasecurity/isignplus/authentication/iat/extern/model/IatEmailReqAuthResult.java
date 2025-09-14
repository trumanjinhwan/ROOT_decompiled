/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResult;

public class IatEmailReqAuthResult
implements ReqAuthResult {
    private String requestId;
    private String code;
    private String msg;

    IatEmailReqAuthResult(String requestId, String code, String msg) {
        this.requestId = requestId;
        this.code = code;
        this.msg = msg;
    }

    public static IatEmailReqAuthResultBuilder builder() {
        return new IatEmailReqAuthResultBuilder();
    }

    public String getRequestId() {
        return this.requestId;
    }

    public String getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    public static class IatEmailReqAuthResultBuilder {
        private String requestId;
        private String code;
        private String msg;

        IatEmailReqAuthResultBuilder() {
        }

        public IatEmailReqAuthResultBuilder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public IatEmailReqAuthResultBuilder code(String code) {
            this.code = code;
            return this;
        }

        public IatEmailReqAuthResultBuilder msg(String msg) {
            this.msg = msg;
            return this;
        }

        public IatEmailReqAuthResult build() {
            return new IatEmailReqAuthResult(this.requestId, this.code, this.msg);
        }

        public String toString() {
            return "IatEmailReqAuthResult.IatEmailReqAuthResultBuilder(requestId=" + this.requestId + ", code=" + this.code + ", msg=" + this.msg + ")";
        }
    }
}
