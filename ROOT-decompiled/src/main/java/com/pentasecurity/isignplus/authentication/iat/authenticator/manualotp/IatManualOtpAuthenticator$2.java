/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp;

import com.pentasecurity.isignplus.authentication.extern.model.CheckedAuthRegResponse;
import com.pentasecurity.isignplus.authentication.extern.model.CheckedAuthRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpCheckedAuthRegResult;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;

class IatManualOtpAuthenticator.2
implements CheckedAuthRegResponse {
    final /* synthetic */ IatCommonResponseVO val$responseMap;

    IatManualOtpAuthenticator.2(IatCommonResponseVO iatCommonResponseVO) {
        this.val$responseMap = iatCommonResponseVO;
    }

    @Override
    public <T extends CheckedAuthRegResult> T getCheckedAuthRegResult(Class<T> resultType) {
        return (T)((CheckedAuthRegResult)resultType.cast(IatManualOtpCheckedAuthRegResult.builder().isRegistered(this.val$responseMap.getIsManualOtpRegistered()).build()));
    }
}
