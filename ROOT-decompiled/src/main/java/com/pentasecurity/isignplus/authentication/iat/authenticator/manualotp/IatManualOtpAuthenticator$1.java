/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp;

import com.pentasecurity.isignplus.authentication.extern.model.AuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpAuthResult;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;

class IatManualOtpAuthenticator.1
implements AuthResponse {
    final /* synthetic */ IatCommonResponseVO val$finalResponseVO;

    IatManualOtpAuthenticator.1(IatCommonResponseVO iatCommonResponseVO) {
        this.val$finalResponseVO = iatCommonResponseVO;
    }

    @Override
    public <T extends AuthResult> T getAuthResult(Class<T> resultType) {
        return (T)((AuthResult)resultType.cast(IatManualOtpAuthResult.builder().code(this.val$finalResponseVO.getCode()).msg(this.val$finalResponseVO.getMsg()).build()));
    }
}
