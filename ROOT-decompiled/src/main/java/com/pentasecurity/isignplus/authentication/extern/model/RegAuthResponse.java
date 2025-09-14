/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.RegAuthResult;

public interface RegAuthResponse {
    public <T extends RegAuthResult> T getRegAuthResult(Class<T> var1);
}
