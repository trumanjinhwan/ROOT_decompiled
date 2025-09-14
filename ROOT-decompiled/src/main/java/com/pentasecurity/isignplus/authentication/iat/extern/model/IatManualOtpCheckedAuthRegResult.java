/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.CheckedAuthRegResult;

public class IatManualOtpCheckedAuthRegResult
implements CheckedAuthRegResult {
    private String isRegistered;

    IatManualOtpCheckedAuthRegResult(String isRegistered) {
        this.isRegistered = isRegistered;
    }

    public static IatManualOtpCheckedAuthRegResultBuilder builder() {
        return new IatManualOtpCheckedAuthRegResultBuilder();
    }

    public String getIsRegistered() {
        return this.isRegistered;
    }

    public static class IatManualOtpCheckedAuthRegResultBuilder {
        private String isRegistered;

        IatManualOtpCheckedAuthRegResultBuilder() {
        }

        public IatManualOtpCheckedAuthRegResultBuilder isRegistered(String isRegistered) {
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
}
