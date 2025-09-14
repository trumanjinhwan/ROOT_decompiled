/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResult;

public interface ReqAuthResponse {
    public <T extends ReqAuthResult> T getRequestAuthResult(Class<T> var1);
}
