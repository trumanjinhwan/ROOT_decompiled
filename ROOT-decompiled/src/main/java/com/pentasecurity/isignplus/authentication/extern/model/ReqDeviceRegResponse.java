/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.ReqDeviceRegResult;

public interface ReqDeviceRegResponse {
    public <T extends ReqDeviceRegResult> T getReqDeviceRegResult(Class<T> var1);
}
