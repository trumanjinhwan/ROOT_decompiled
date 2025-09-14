/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.CheckedAuthRegResult;

public interface CheckedAuthRegResponse {
    public <T extends CheckedAuthRegResult> T getCheckedAuthRegResult(Class<T> var1);
}
