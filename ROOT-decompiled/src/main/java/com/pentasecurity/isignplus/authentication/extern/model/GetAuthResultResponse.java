/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.GetAuthResult;

public interface GetAuthResultResponse {
    public <T extends GetAuthResult> T getAuthResult(Class<T> var1);
}
