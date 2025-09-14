/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.authenticator;

import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResponse;

public interface Authenticator {
    public AuthResponse authenticate(AuthData var1);
}
