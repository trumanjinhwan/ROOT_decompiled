/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.iat.model;

public class ReqDeviceRegisterResponse {
    private String code;
    private String msg;
    private String requestId;
    private String registerQr;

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

    public void setCode(String code) {
        this.code = code;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public void setRegisterQr(String registerQr) {
        this.registerQr = registerQr;
    }
}
