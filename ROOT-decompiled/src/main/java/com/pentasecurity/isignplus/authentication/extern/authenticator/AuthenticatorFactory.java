/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern.authenticator;

import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthDescriptor;
import com.pentasecurity.isignplus.authentication.extern.authenticator.Authenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.RegisterableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.RequestableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.ResultCheckableAuthenticator;

public interface AuthenticatorFactory {
    public Authenticator createAuthenticator(AuthDescriptor var1);

    public RequestableAuthenticator createRequestableAuthenticator(AuthDescriptor var1);

    public RegisterableAuthenticator createRegisterableAuthenticator(AuthDescriptor var1);

    public ResultCheckableAuthenticator createResultCheckableAuthenticator(AuthDescriptor var1);
}
