/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp;

import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpReqAuthResult;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;

class IatManualOtpAuthenticator.5
implements ReqAuthResponse {
    final /* synthetic */ IatCommonResponseVO val$finalResponseVO;

    IatManualOtpAuthenticator.5(IatCommonResponseVO iatCommonResponseVO) {
        this.val$finalResponseVO = iatCommonResponseVO;
    }

    @Override
    public <T extends ReqAuthResult> T getRequestAuthResult(Class<T> resultType) {
        return (T)((ReqAuthResult)resultType.cast(IatManualOtpReqAuthResult.builder().requestId(this.val$finalResponseVO.getRequestId()).resultCode(this.val$finalResponseVO.getResultCode()).resultMessage(this.val$finalResponseVO.getResultMessage()).build()));
    }
}
