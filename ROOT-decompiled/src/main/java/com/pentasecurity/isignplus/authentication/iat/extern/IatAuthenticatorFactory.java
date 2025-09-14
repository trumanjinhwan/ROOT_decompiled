/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.stereotype.Component
 */
package com.pentasecurity.isignplus.authentication.iat.extern;

import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthDescriptor;
import com.pentasecurity.isignplus.authentication.extern.authenticator.Authenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthenticatorFactory;
import com.pentasecurity.isignplus.authentication.extern.authenticator.RegisterableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.RequestableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.ResultCheckableAuthenticator;
import com.pentasecurity.isignplus.authentication.iat.authenticator.app.IatAppAuthDescriptor;
import com.pentasecurity.isignplus.authentication.iat.authenticator.app.IatAppAuthenticator;
import com.pentasecurity.isignplus.authentication.iat.authenticator.email.IatEmailAuthDescriptor;
import com.pentasecurity.isignplus.authentication.iat.authenticator.email.IatEmailAuthenticator;
import com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp.IatManualOtpAuthDescriptor;
import com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp.IatManualOtpAuthenticator;
import com.pentasecurity.isignplus.authentication.iat.authenticator.otp.IatOtpAuthDescriptor;
import com.pentasecurity.isignplus.authentication.iat.authenticator.otp.IatOtpAuthenticator;
import org.springframework.stereotype.Component;

@Component
public class IatAuthenticatorFactory
implements AuthenticatorFactory {
    @Override
    public Authenticator createAuthenticator(AuthDescriptor authDescriptor) {
        if (authDescriptor instanceof IatOtpAuthDescriptor) {
            return new IatOtpAuthenticator();
        }
        if (authDescriptor instanceof IatEmailAuthDescriptor) {
            return new IatEmailAuthenticator();
        }
        if (authDescriptor instanceof IatManualOtpAuthDescriptor) {
            return new IatManualOtpAuthenticator();
        }
        return null;
    }

    @Override
    public RequestableAuthenticator createRequestableAuthenticator(AuthDescriptor authDescriptor) {
        if (authDescriptor instanceof IatAppAuthDescriptor) {
            return new IatAppAuthenticator();
        }
        if (authDescriptor instanceof IatEmailAuthDescriptor) {
            return new IatEmailAuthenticator();
        }
        if (authDescriptor instanceof IatManualOtpAuthDescriptor) {
            return new IatManualOtpAuthenticator();
        }
        return null;
    }

    @Override
    public RegisterableAuthenticator createRegisterableAuthenticator(AuthDescriptor authDescriptor) {
        if (authDescriptor instanceof IatManualOtpAuthDescriptor) {
            return new IatManualOtpAuthenticator();
        }
        return null;
    }

    @Override
    public ResultCheckableAuthenticator createResultCheckableAuthenticator(AuthDescriptor authDescriptor) {
        if (authDescriptor instanceof IatAppAuthDescriptor) {
            return new IatAppAuthenticator();
        }
        return null;
    }
}
