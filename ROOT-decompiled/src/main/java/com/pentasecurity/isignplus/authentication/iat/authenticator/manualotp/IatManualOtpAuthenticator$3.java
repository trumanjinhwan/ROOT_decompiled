/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp;

import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthRegResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpReqAuthRegResult;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;

class IatManualOtpAuthenticator.3
implements ReqAuthRegResponse {
    final /* synthetic */ IatCommonResponseVO val$responseMap;

    IatManualOtpAuthenticator.3(IatCommonResponseVO iatCommonResponseVO) {
        this.val$responseMap = iatCommonResponseVO;
    }

    @Override
    public <T extends ReqAuthRegResult> T getReqAuthRegResult(Class<T> resultType) {
        return (T)((ReqAuthRegResult)resultType.cast(IatManualOtpReqAuthRegResult.builder().requestId(this.val$responseMap.getRequestId()).otpKey(this.val$responseMap.getOtpKey()).qrCode(this.val$responseMap.getQrCode()).build()));
    }
}
