/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.DeviceRegResult;

public class IatDeviceRegResult
implements DeviceRegResult {
    private String code;
    private String msg;

    IatDeviceRegResult(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static IatDeviceRegResultBuilder builder() {
        return new IatDeviceRegResultBuilder();
    }

    public String getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    public static class IatDeviceRegResultBuilder {
        private String code;
        private String msg;

        IatDeviceRegResultBuilder() {
        }

        public IatDeviceRegResultBuilder code(String code) {
            this.code = code;
            return this;
        }

        public IatDeviceRegResultBuilder msg(String msg) {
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
}
