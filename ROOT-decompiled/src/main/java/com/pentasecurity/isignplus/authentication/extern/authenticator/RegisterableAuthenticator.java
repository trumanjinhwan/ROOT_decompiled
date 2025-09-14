/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.authenticator;

import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;
import com.pentasecurity.isignplus.authentication.extern.authenticator.Authenticator;
import com.pentasecurity.isignplus.authentication.extern.model.CheckedAuthRegResponse;
import com.pentasecurity.isignplus.authentication.extern.model.RegAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthRegResponse;

public interface RegisterableAuthenticator
extends Authenticator {
    public CheckedAuthRegResponse checkAuthRegistration(AuthData var1);

    public ReqAuthRegResponse requestAuthRegistration(AuthData var1);

    public RegAuthResponse registerAuthentication(AuthData var1);
}
