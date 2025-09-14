/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern;

import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;
import com.pentasecurity.isignplus.authentication.extern.authenticator.Authenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.RegisterableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.RequestableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.ResultCheckableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.CheckedAuthRegResponse;
import com.pentasecurity.isignplus.authentication.extern.model.GetAuthPolicyRequest;
import com.pentasecurity.isignplus.authentication.extern.model.GetAuthPolicyResponse;
import com.pentasecurity.isignplus.authentication.extern.model.GetAuthResultResponse;
import com.pentasecurity.isignplus.authentication.extern.model.GetDeviceRegResultRequest;
import com.pentasecurity.isignplus.authentication.extern.model.GetDeviceRegResultResponse;
import com.pentasecurity.isignplus.authentication.extern.model.RegAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthRegResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqDeviceRegRequest;
import com.pentasecurity.isignplus.authentication.extern.model.ReqDeviceRegResponse;

public interface ExternalAuthApi {
    public AuthResponse authenticate(Authenticator var1, AuthData var2);

    public ReqAuthResponse requestAuthentication(RequestableAuthenticator var1, AuthData var2);

    public GetAuthResultResponse requestAuthenticationResult(ResultCheckableAuthenticator var1, AuthData var2);

    public GetAuthPolicyResponse getAuthPolicy(GetAuthPolicyRequest var1);

    public ReqDeviceRegResponse requestDeviceRegistration(ReqDeviceRegRequest var1);

    public GetDeviceRegResultResponse getDeviceRegistrationResult(GetDeviceRegResultRequest var1);

    public CheckedAuthRegResponse checkAuthRegistration(RegisterableAuthenticator var1, AuthData var2);

    public ReqAuthRegResponse requestAuthRegistration(RegisterableAuthenticator var1, AuthData var2);

    public RegAuthResponse registerAuthentication(RegisterableAuthenticator var1, AuthData var2);
}
