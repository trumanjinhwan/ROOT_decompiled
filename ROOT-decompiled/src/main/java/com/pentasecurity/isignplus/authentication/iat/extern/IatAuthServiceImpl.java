/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  io.jsonwebtoken.Jwts
 *  io.jsonwebtoken.SignatureAlgorithm
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.authentication.iat.extern;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pentasecurity.isignplus.authentication.extern.ExternalAuthApi;
import com.pentasecurity.isignplus.authentication.extern.ExternalAuthService;
import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthDescriptor;
import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthenticatorFactory;
import com.pentasecurity.isignplus.authentication.extern.model.AuthPolicy;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.CheckedAuthRegResponse;
import com.pentasecurity.isignplus.authentication.extern.model.CheckedAuthRegResult;
import com.pentasecurity.isignplus.authentication.extern.model.DeviceRegResult;
import com.pentasecurity.isignplus.authentication.extern.model.GetAuthPolicyResponse;
import com.pentasecurity.isignplus.authentication.extern.model.GetAuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.GetAuthResultResponse;
import com.pentasecurity.isignplus.authentication.extern.model.GetDeviceRegResultResponse;
import com.pentasecurity.isignplus.authentication.extern.model.RegAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.RegAuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthRegResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthRegResult;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.ReqDeviceRegResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqDeviceRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatGetAuthPolicyRequest;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatGetDeviceRegResultRequest;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatReqDeviceRegRequest;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.helper.LanguageHelper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class IatAuthServiceImpl
implements ExternalAuthService {
    private static final Logger log = LoggerFactory.getLogger(IatAuthServiceImpl.class);
    private final ExternalAuthApi externalAuthApi;
    private final AuthenticatorFactory authenticatorFactory;
    private final ConfigService configService;

    public IatAuthServiceImpl(ExternalAuthApi externalAuthApi, AuthenticatorFactory authenticatorFactory, ConfigService configService) {
        this.externalAuthApi = externalAuthApi;
        this.authenticatorFactory = authenticatorFactory;
        this.configService = configService;
    }

    @Override
    public <T extends AuthResult> T authenticate(AuthDescriptor authDescriptor, Class<T> resultType) {
        AuthResponse response = this.externalAuthApi.authenticate(this.authenticatorFactory.createAuthenticator(authDescriptor), authDescriptor.getAuthData());
        return response.getAuthResult(resultType);
    }

    @Override
    public <T extends ReqAuthResult> T requestAuthentication(AuthDescriptor authDescriptor, Class<T> resultType) {
        ReqAuthResponse response = this.externalAuthApi.requestAuthentication(this.authenticatorFactory.createRequestableAuthenticator(authDescriptor), authDescriptor.getAuthData());
        return response.getRequestAuthResult(resultType);
    }

    @Override
    public <T extends GetAuthResult> T getAuthenticationResult(AuthDescriptor authDescriptor, Class<T> resultType) {
        GetAuthResultResponse response = this.externalAuthApi.requestAuthenticationResult(this.authenticatorFactory.createResultCheckableAuthenticator(authDescriptor), authDescriptor.getAuthData());
        return response.getAuthResult(resultType);
    }

    @Override
    public <T extends AuthPolicy> T getAuthPolicy(String userId, Class<T> resultType) {
        GetAuthPolicyResponse response = this.externalAuthApi.getAuthPolicy(IatGetAuthPolicyRequest.builder().userId(userId).language(LanguageHelper.getShortLanguageString(this.configService.get(ISignPlusConfigKey.TEXT_LANGUAGE_T))).apiUrl(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/getAuthenticationType").serviceId(this.configService.get(ISignPlusConfigKey.IAT_SERVICE_ID_T)).jwt(this.genUserAuthorizationToken(userId)).build());
        return response.getAuthPolicy(resultType);
    }

    @Override
    public <T extends ReqDeviceRegResult> T requestDeviceRegistration(String userId, Class<T> resultType) {
        ReqDeviceRegResponse response = this.externalAuthApi.requestDeviceRegistration(IatReqDeviceRegRequest.builder().userId(userId).language(LanguageHelper.getShortLanguageString(this.configService.get(ISignPlusConfigKey.TEXT_LANGUAGE_T))).apiUrl(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/getDeviceRegistrationQr").serviceId(this.configService.get(ISignPlusConfigKey.IAT_SERVICE_ID_T)).jwt(this.genUserAuthorizationToken(userId)).build());
        return response.getReqDeviceRegResult(resultType);
    }

    @Override
    public <T extends DeviceRegResult> T getDeviceRegistrationResult(String userId, String requestId, Class<T> resultType) {
        GetDeviceRegResultResponse response = this.externalAuthApi.getDeviceRegistrationResult(IatGetDeviceRegResultRequest.builder().language(LanguageHelper.getShortLanguageString(this.configService.get(ISignPlusConfigKey.TEXT_LANGUAGE_T))).apiUrl(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/getDeviceRegistrationResult").serviceId(this.configService.get(ISignPlusConfigKey.IAT_SERVICE_ID_T)).requestId(requestId).jwt(this.genUserAuthorizationToken(userId)).build());
        return response.getDeviceRegResult(resultType);
    }

    @Override
    public <T extends CheckedAuthRegResult> T checkAuthRegistration(AuthDescriptor authDescriptor, Class<T> resultType) {
        CheckedAuthRegResponse response = this.externalAuthApi.checkAuthRegistration(this.authenticatorFactory.createRegisterableAuthenticator(authDescriptor), authDescriptor.getAuthData());
        return response.getCheckedAuthRegResult(resultType);
    }

    @Override
    public <T extends ReqAuthRegResult> T requestAuthRegistration(AuthDescriptor authDescriptor, Class<T> resultType) {
        ReqAuthRegResponse response = this.externalAuthApi.requestAuthRegistration(this.authenticatorFactory.createRegisterableAuthenticator(authDescriptor), authDescriptor.getAuthData());
        return response.getReqAuthRegResult(resultType);
    }

    @Override
    public <T extends RegAuthResult> T registerAuthentication(AuthDescriptor authDescriptor, Class<T> resultType) {
        RegAuthResponse response = this.externalAuthApi.registerAuthentication(this.authenticatorFactory.createRegisterableAuthenticator(authDescriptor), authDescriptor.getAuthData());
        return response.getRegAuthResult(resultType);
    }

    @Override
    public String genUserAuthorizationToken(String userId) {
        try {
            String jwt = "";
            SignatureAlgorithm algo = SignatureAlgorithm.HS256;
            long iat = System.currentTimeMillis() / 1000L;
            long exp = iat + 120L;
            HashMap<String, Object> payloadMap = new HashMap<String, Object>();
            payloadMap.put("iat", iat);
            payloadMap.put("exp", exp);
            payloadMap.put("serviceUserId", userId);
            payloadMap.put("serviceId", this.configService.get(ISignPlusConfigKey.IAT_SERVICE_ID_T));
            ObjectMapper mapper = new ObjectMapper();
            String payload = mapper.writeValueAsString(payloadMap);
            jwt = Jwts.builder().setHeaderParam("typ", (Object)"JWT").setPayload(payload).signWith(algo, this.configService.get(ISignPlusConfigKey.IAT_SERVICE_KEY_T).getBytes(StandardCharsets.UTF_8)).compact();
            log.debug("generated JWT : {}", (Object)jwt);
            return jwt;
        }
        catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
