/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.authenticator;

import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;

public abstract class AuthDescriptor {
    protected AuthData authData;

    public AuthDescriptor(AuthData authData) {
        this.authData = authData;
    }

    public AuthData getAuthData() {
        return this.authData;
    }
}
