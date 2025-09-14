/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.AuthPolicy;
import java.util.List;

public class IatAuthPolicy
implements AuthPolicy {
    private List<String> authenticationTypeList;
    private boolean isPossibleSendMailForEmailAuth;
    private boolean isDeviceRegistered;

    IatAuthPolicy(List<String> authenticationTypeList, boolean isPossibleSendMailForEmailAuth, boolean isDeviceRegistered) {
        this.authenticationTypeList = authenticationTypeList;
        this.isPossibleSendMailForEmailAuth = isPossibleSendMailForEmailAuth;
        this.isDeviceRegistered = isDeviceRegistered;
    }

    public static IatAuthPolicyBuilder builder() {
        return new IatAuthPolicyBuilder();
    }

    public List<String> getAuthenticationTypeList() {
        return this.authenticationTypeList;
    }

    public boolean isPossibleSendMailForEmailAuth() {
        return this.isPossibleSendMailForEmailAuth;
    }

    public boolean isDeviceRegistered() {
        return this.isDeviceRegistered;
    }

    public static class IatAuthPolicyBuilder {
        private List<String> authenticationTypeList;
        private boolean isPossibleSendMailForEmailAuth;
        private boolean isDeviceRegistered;

        IatAuthPolicyBuilder() {
        }

        public IatAuthPolicyBuilder authenticationTypeList(List<String> authenticationTypeList) {
            this.authenticationTypeList = authenticationTypeList;
            return this;
        }

        public IatAuthPolicyBuilder isPossibleSendMailForEmailAuth(boolean isPossibleSendMailForEmailAuth) {
            this.isPossibleSendMailForEmailAuth = isPossibleSendMailForEmailAuth;
            return this;
        }

        public IatAuthPolicyBuilder isDeviceRegistered(boolean isDeviceRegistered) {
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
}
