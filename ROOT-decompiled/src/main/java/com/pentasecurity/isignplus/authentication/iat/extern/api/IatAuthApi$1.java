/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.api;

import com.pentasecurity.isignplus.authentication.extern.model.AuthPolicy;
import com.pentasecurity.isignplus.authentication.extern.model.GetAuthPolicyResponse;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAuthPolicy;
import com.pentasecurity.isignplus.iat.model.AuthTypeResponse;

class IatAuthApi.1
implements GetAuthPolicyResponse {
    final /* synthetic */ AuthTypeResponse val$authTypeResponse;

    IatAuthApi.1(AuthTypeResponse authTypeResponse) {
        this.val$authTypeResponse = authTypeResponse;
    }

    @Override
    public <T extends AuthPolicy> T getAuthPolicy(Class<T> resultType) {
        return (T)((AuthPolicy)resultType.cast(IatAuthPolicy.builder().isPossibleSendMailForEmailAuth(this.val$authTypeResponse.isPossibleSendMailForEmailAuth()).authenticationTypeList(this.val$authTypeResponse.getAuthenticationTypeList()).isDeviceRegistered(this.val$authTypeResponse.isDeviceRegistered()).build()));
    }
}
