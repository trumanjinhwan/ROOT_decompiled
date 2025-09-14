/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.email;

import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatEmailReqAuthResult;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;

class IatEmailAuthenticator.2
implements ReqAuthResponse {
    final /* synthetic */ IatCommonResponseVO val$finalResponseVO;

    IatEmailAuthenticator.2(IatCommonResponseVO iatCommonResponseVO) {
        this.val$finalResponseVO = iatCommonResponseVO;
    }

    @Override
    public <T extends ReqAuthResult> T getRequestAuthResult(Class<T> resultType) {
        return (T)((ReqAuthResult)resultType.cast(IatEmailReqAuthResult.builder().requestId(this.val$finalResponseVO.getRequestId()).code(this.val$finalResponseVO.getResultCode()).msg(this.val$finalResponseVO.getResultMessage()).build()));
    }
}
