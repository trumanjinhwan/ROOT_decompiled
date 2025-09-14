/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.authenticator;

import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResponse;

public interface RequestableAuthenticator {
    public ReqAuthResponse requestAuthentication(AuthData var1);
}
