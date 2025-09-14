/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatEmailReqAuthResult;

public static class IatEmailReqAuthResult.IatEmailReqAuthResultBuilder {
    private String requestId;
    private String code;
    private String msg;

    IatEmailReqAuthResult.IatEmailReqAuthResultBuilder() {
    }

    public IatEmailReqAuthResult.IatEmailReqAuthResultBuilder requestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public IatEmailReqAuthResult.IatEmailReqAuthResultBuilder code(String code) {
        this.code = code;
        return this;
    }

    public IatEmailReqAuthResult.IatEmailReqAuthResultBuilder msg(String msg) {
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
