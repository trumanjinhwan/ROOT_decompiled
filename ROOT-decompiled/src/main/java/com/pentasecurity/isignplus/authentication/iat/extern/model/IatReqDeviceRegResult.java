/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.ReqDeviceRegResult;

public class IatReqDeviceRegResult
implements ReqDeviceRegResult {
    private String code;
    private String msg;
    private String requestId;
    private String registerQr;

    IatReqDeviceRegResult(String code, String msg, String requestId, String registerQr) {
        this.code = code;
        this.msg = msg;
        this.requestId = requestId;
        this.registerQr = registerQr;
    }

    public static IatReqDeviceRegResultBuilder builder() {
        return new IatReqDeviceRegResultBuilder();
    }

    public String getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    public String getRequestId() {
        return this.requestId;
    }

    public String getRegisterQr() {
        return this.registerQr;
    }

    public static class IatReqDeviceRegResultBuilder {
        private String code;
        private String msg;
        private String requestId;
        private String registerQr;

        IatReqDeviceRegResultBuilder() {
        }

        public IatReqDeviceRegResultBuilder code(String code) {
            this.code = code;
            return this;
        }

        public IatReqDeviceRegResultBuilder msg(String msg) {
            this.msg = msg;
            return this;
        }

        public IatReqDeviceRegResultBuilder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public IatReqDeviceRegResultBuilder registerQr(String registerQr) {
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
}
