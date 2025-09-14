/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.model;

import com.pentasecurity.isignplus.authentication.extern.model.AuthResult;

public interface AuthResponse {
    public <T extends AuthResult> T getAuthResult(Class<T> var1);
}
