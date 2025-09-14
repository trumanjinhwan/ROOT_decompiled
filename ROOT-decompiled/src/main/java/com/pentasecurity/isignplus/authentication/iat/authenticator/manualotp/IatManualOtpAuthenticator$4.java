/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp;

import com.pentasecurity.isignplus.authentication.extern.model.RegAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.RegAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpRegAuthResult;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;

class IatManualOtpAuthenticator.4
implements RegAuthResponse {
    final /* synthetic */ IatCommonResponseVO val$responseMap;

    IatManualOtpAuthenticator.4(IatCommonResponseVO iatCommonResponseVO) {
        this.val$responseMap = iatCommonResponseVO;
    }

    @Override
    public <T extends RegAuthResult> T getRegAuthResult(Class<T> resultType) {
        return (T)((RegAuthResult)resultType.cast(IatManualOtpRegAuthResult.builder().code(this.val$responseMap.getCode()).build()));
    }
}
