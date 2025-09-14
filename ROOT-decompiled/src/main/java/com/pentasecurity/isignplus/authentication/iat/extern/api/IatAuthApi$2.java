/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.api;

import com.pentasecurity.isignplus.authentication.extern.model.ReqDeviceRegResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqDeviceRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatReqDeviceRegResult;
import com.pentasecurity.isignplus.iat.model.ReqDeviceRegisterResponse;

class IatAuthApi.2
implements ReqDeviceRegResponse {
    final /* synthetic */ ReqDeviceRegisterResponse val$reqDeviceRegisterResponse;

    IatAuthApi.2(ReqDeviceRegisterResponse reqDeviceRegisterResponse) {
        this.val$reqDeviceRegisterResponse = reqDeviceRegisterResponse;
    }

    @Override
    public <T extends ReqDeviceRegResult> T getReqDeviceRegResult(Class<T> resultType) {
        return (T)((ReqDeviceRegResult)resultType.cast(IatReqDeviceRegResult.builder().code(this.val$reqDeviceRegisterResponse.getCode()).msg(this.val$reqDeviceRegisterResponse.getMsg()).registerQr(this.val$reqDeviceRegisterResponse.getRegisterQr()).requestId(this.val$reqDeviceRegisterResponse.getRequestId()).build()));
    }
}
