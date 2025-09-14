/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatDeviceRegResult;

public static class IatDeviceRegResult.IatDeviceRegResultBuilder {
    private String code;
    private String msg;

    IatDeviceRegResult.IatDeviceRegResultBuilder() {
    }

    public IatDeviceRegResult.IatDeviceRegResultBuilder code(String code) {
        this.code = code;
        return this;
    }

    public IatDeviceRegResult.IatDeviceRegResultBuilder msg(String msg) {
        this.msg = msg;
        return this;
    }

    public IatDeviceRegResult build() {
        return new IatDeviceRegResult(this.code, this.msg);
    }

    public String toString() {
        return "IatDeviceRegResult.IatDeviceRegResultBuilder(code=" + this.code + ", msg=" + this.msg + ")";
    }
}
