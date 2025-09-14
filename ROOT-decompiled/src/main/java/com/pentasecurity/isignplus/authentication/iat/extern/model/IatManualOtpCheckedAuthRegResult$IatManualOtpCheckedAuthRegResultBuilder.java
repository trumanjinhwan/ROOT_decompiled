/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpCheckedAuthRegResult;

public static class IatManualOtpCheckedAuthRegResult.IatManualOtpCheckedAuthRegResultBuilder {
    private String isRegistered;

    IatManualOtpCheckedAuthRegResult.IatManualOtpCheckedAuthRegResultBuilder() {
    }

    public IatManualOtpCheckedAuthRegResult.IatManualOtpCheckedAuthRegResultBuilder isRegistered(String isRegistered) {
        this.isRegistered = isRegistered;
        return this;
    }

    public IatManualOtpCheckedAuthRegResult build() {
        return new IatManualOtpCheckedAuthRegResult(this.isRegistered);
    }

    public String toString() {
        return "IatManualOtpCheckedAuthRegResult.IatManualOtpCheckedAuthRegResultBuilder(isRegistered=" + this.isRegistered + ")";
    }
}
