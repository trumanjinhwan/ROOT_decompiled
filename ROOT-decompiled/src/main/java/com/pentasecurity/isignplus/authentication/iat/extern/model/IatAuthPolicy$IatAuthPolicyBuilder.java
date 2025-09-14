/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAuthPolicy;
import java.util.List;

public static class IatAuthPolicy.IatAuthPolicyBuilder {
    private List<String> authenticationTypeList;
    private boolean isPossibleSendMailForEmailAuth;
    private boolean isDeviceRegistered;

    IatAuthPolicy.IatAuthPolicyBuilder() {
    }

    public IatAuthPolicy.IatAuthPolicyBuilder authenticationTypeList(List<String> authenticationTypeList) {
        this.authenticationTypeList = authenticationTypeList;
        return this;
    }

    public IatAuthPolicy.IatAuthPolicyBuilder isPossibleSendMailForEmailAuth(boolean isPossibleSendMailForEmailAuth) {
        this.isPossibleSendMailForEmailAuth = isPossibleSendMailForEmailAuth;
        return this;
    }

    public IatAuthPolicy.IatAuthPolicyBuilder isDeviceRegistered(boolean isDeviceRegistered) {
        this.isDeviceRegistered = isDeviceRegistered;
        return this;
    }

    public IatAuthPolicy build() {
        return new IatAuthPolicy(this.authenticationTypeList, this.isPossibleSendMailForEmailAuth, this.isDeviceRegistered);
    }

    public String toString() {
        return "IatAuthPolicy.IatAuthPolicyBuilder(authenticationTypeList=" + this.authenticationTypeList + ", isPossibleSendMailForEmailAuth=" + this.isPossibleSendMailForEmailAuth + ", isDeviceRegistered=" + this.isDeviceRegistered + ")";
    }
}
