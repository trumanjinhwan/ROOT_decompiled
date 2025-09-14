/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.api;

import com.pentasecurity.isignplus.authentication.extern.model.DeviceRegResult;
import com.pentasecurity.isignplus.authentication.extern.model.GetDeviceRegResultResponse;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatDeviceRegResult;
import com.pentasecurity.isignplus.iat.model.ReqDeviceRegisterResultResponse;

class IatAuthApi.3
implements GetDeviceRegResultResponse {
    final /* synthetic */ ReqDeviceRegisterResultResponse val$reqDeviceRegisterResultResponse;

    IatAuthApi.3(ReqDeviceRegisterResultResponse reqDeviceRegisterResultResponse) {
        this.val$reqDeviceRegisterResultResponse = reqDeviceRegisterResultResponse;
    }

    @Override
    public <T extends DeviceRegResult> T getDeviceRegResult(Class<T> resultType) {
        return (T)((DeviceRegResult)resultType.cast(IatDeviceRegResult.builder().code(this.val$reqDeviceRegisterResultResponse.getCode()).msg(this.val$reqDeviceRegisterResultResponse.getMsg()).build()));
    }
}
