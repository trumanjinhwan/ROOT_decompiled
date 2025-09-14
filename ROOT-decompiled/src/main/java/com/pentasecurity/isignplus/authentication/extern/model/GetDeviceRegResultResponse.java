/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.DeviceRegResult;

public interface GetDeviceRegResultResponse {
    public <T extends DeviceRegResult> T getDeviceRegResult(Class<T> var1);
}
