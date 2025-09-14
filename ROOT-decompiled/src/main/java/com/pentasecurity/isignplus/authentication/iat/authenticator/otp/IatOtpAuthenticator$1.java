/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.otp;

import com.pentasecurity.isignplus.authentication.extern.model.AuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatOtpAuthResult;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;

class IatOtpAuthenticator.1
implements AuthResponse {
    final /* synthetic */ IatCommonResponseVO val$response;

    IatOtpAuthenticator.1(IatCommonResponseVO iatCommonResponseVO) {
        this.val$response = iatCommonResponseVO;
    }

    @Override
    public <T extends AuthResult> T getAuthResult(Class<T> resultType) {
        return (T)((AuthResult)resultType.cast(IatOtpAuthResult.builder().code(this.val$response.getCode()).build()));
    }
}
