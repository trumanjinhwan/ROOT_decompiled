/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatReqDeviceRegResult;

public static class IatReqDeviceRegResult.IatReqDeviceRegResultBuilder {
    private String code;
    private String msg;
    private String requestId;
    private String registerQr;

    IatReqDeviceRegResult.IatReqDeviceRegResultBuilder() {
    }

    public IatReqDeviceRegResult.IatReqDeviceRegResultBuilder code(String code) {
        this.code = code;
        return this;
    }

    public IatReqDeviceRegResult.IatReqDeviceRegResultBuilder msg(String msg) {
        this.msg = msg;
        return this;
    }

    public IatReqDeviceRegResult.IatReqDeviceRegResultBuilder requestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public IatReqDeviceRegResult.IatReqDeviceRegResultBuilder registerQr(String registerQr) {
        this.registerQr = registerQr;
        return this;
    }

    public IatReqDeviceRegResult build() {
        return new IatReqDeviceRegResult(this.code, this.msg, this.requestId, this.registerQr);
    }

    public String toString() {
        return "IatReqDeviceRegResult.IatReqDeviceRegResultBuilder(code=" + this.code + ", msg=" + this.msg + ", requestId=" + this.requestId + ", registerQr=" + this.registerQr + ")";
    }
}
