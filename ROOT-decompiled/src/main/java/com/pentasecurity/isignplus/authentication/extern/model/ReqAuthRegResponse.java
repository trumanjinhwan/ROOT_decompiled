/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthRegResult;

public interface ReqAuthRegResponse {
    public <T extends ReqAuthRegResult> T getReqAuthRegResult(Class<T> var1);
}
