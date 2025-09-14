/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.app;

import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAppReqAuthResult;
import com.pentasecurity.isignplus.iat.model.RequestAuthenticationResponse;

class IatAppAuthenticator.1
implements ReqAuthResponse {
    final /* synthetic */ RequestAuthenticationResponse val$requestAuthenticationResponse;

    IatAppAuthenticator.1(RequestAuthenticationResponse requestAuthenticationResponse) {
        this.val$requestAuthenticationResponse = requestAuthenticationResponse;
    }

    @Override
    public <T extends ReqAuthResult> T getRequestAuthResult(Class<T> resultType) {
        return (T)((ReqAuthResult)resultType.cast(IatAppReqAuthResult.builder().requestId(this.val$requestAuthenticationResponse.getRequestId()).authenticationQr(this.val$requestAuthenticationResponse.getAuthenticationQr()).availableAuthenticationType(this.val$requestAuthenticationResponse.getAvailableAuthenticationType()).qrCode(this.val$requestAuthenticationResponse.getQrCode()).code(this.val$requestAuthenticationResponse.getCode()).build()));
    }
}
