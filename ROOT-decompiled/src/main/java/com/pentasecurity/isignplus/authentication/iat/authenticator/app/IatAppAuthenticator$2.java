/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.app;

import com.pentasecurity.isignplus.authentication.extern.model.GetAuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.GetAuthResultResponse;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAppGetAuthResult;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;

class IatAppAuthenticator.2
implements GetAuthResultResponse {
    final /* synthetic */ IatCommonResponseVO val$finalResponseVO;

    IatAppAuthenticator.2(IatCommonResponseVO iatCommonResponseVO) {
        this.val$finalResponseVO = iatCommonResponseVO;
    }

    @Override
    public <T extends GetAuthResult> T getAuthResult(Class<T> resultType) {
        return (T)((GetAuthResult)resultType.cast(IatAppGetAuthResult.builder().code(this.val$finalResponseVO.getCode()).build()));
    }
}
