/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.extern;

import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthDescriptor;
import com.pentasecurity.isignplus.authentication.extern.model.AuthPolicy;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.CheckedAuthRegResult;
import com.pentasecurity.isignplus.authentication.extern.model.DeviceRegResult;
import com.pentasecurity.isignplus.authentication.extern.model.GetAuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.RegAuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthRegResult;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.ReqDeviceRegResult;

public interface ExternalAuthService {
    public <T extends AuthResult> T authenticate(AuthDescriptor var1, Class<T> var2);

    public <T extends ReqAuthResult> T requestAuthentication(AuthDescriptor var1, Class<T> var2);

    public <T extends GetAuthResult> T getAuthenticationResult(AuthDescriptor var1, Class<T> var2);

    public <T extends AuthPolicy> T getAuthPolicy(String var1, Class<T> var2);

    public <T extends ReqDeviceRegResult> T requestDeviceRegistration(String var1, Class<T> var2);

    public <T extends DeviceRegResult> T getDeviceRegistrationResult(String var1, String var2, Class<T> var3);

    public <T extends CheckedAuthRegResult> T checkAuthRegistration(AuthDescriptor var1, Class<T> var2);

    public <T extends ReqAuthRegResult> T requestAuthRegistration(AuthDescriptor var1, Class<T> var2);

    public <T extends RegAuthResult> T registerAuthentication(AuthDescriptor var1, Class<T> var2);

    public String genUserAuthorizationToken(String var1);
}
