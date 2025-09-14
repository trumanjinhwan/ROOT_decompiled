/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.DeserializationFeature
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.pentasecurity.isignplus.common.util.HttpUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  org.apache.http.HttpEntity
 *  org.apache.http.client.methods.CloseableHttpResponse
 *  org.apache.http.client.methods.HttpPost
 *  org.apache.http.client.methods.HttpUriRequest
 *  org.apache.http.entity.StringEntity
 *  org.apache.http.impl.client.CloseableHttpClient
 *  org.apache.http.util.EntityUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Component
 */
package com.pentasecurity.isignplus.authentication.iat.extern.api;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pentasecurity.isignplus.authentication.extern.ExternalAuthApi;
import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;
import com.pentasecurity.isignplus.authentication.extern.authenticator.Authenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.RegisterableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.RequestableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.ResultCheckableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.model.AuthPolicy;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.CheckedAuthRegResponse;
import com.pentasecurity.isignplus.authentication.extern.model.DeviceRegResult;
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
import com.pentasecurity.isignplus.authentication.extern.model.ReqDeviceRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAuthPolicy;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatDeviceRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatGetAuthPolicyRequest;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatGetDeviceRegResultRequest;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatReqDeviceRegRequest;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatReqDeviceRegResult;
import com.pentasecurity.isignplus.common.util.HttpUtil;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.iat.model.AuthTypeResponse;
import com.pentasecurity.isignplus.iat.model.ReqDeviceRegisterResponse;
import com.pentasecurity.isignplus.iat.model.ReqDeviceRegisterResultResponse;
import java.util.HashMap;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class IatAuthApi
implements ExternalAuthApi {
    private static final Logger log = LoggerFactory.getLogger(IatAuthApi.class);

    @Override
    public AuthResponse authenticate(Authenticator authenticator, AuthData authData) {
        return authenticator.authenticate(authData);
    }

    @Override
    public ReqAuthResponse requestAuthentication(RequestableAuthenticator requestableAuthenticator, AuthData authData) {
        return requestableAuthenticator.requestAuthentication(authData);
    }

    @Override
    public GetAuthResultResponse requestAuthenticationResult(ResultCheckableAuthenticator resultCheckableAuthenticator, AuthData authData) {
        return resultCheckableAuthenticator.requestAuthenticationResult(authData);
    }

    @Override
    public GetAuthPolicyResponse getAuthPolicy(GetAuthPolicyRequest getAuthPolicyRequest) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            IatGetAuthPolicyRequest iatGetAuthPolicyRequest = (IatGetAuthPolicyRequest)getAuthPolicyRequest;
            CloseableHttpClient httpClient = HttpUtil.createHttpClient();
            HashMap<String, String> requestMap = new HashMap<String, String>();
            requestMap.put("serviceUserId", iatGetAuthPolicyRequest.getUserId());
            requestMap.put("serviceId", iatGetAuthPolicyRequest.getServiceId());
            log.debug("getAuthenticationType request Json : {}", (Object)mapper.writeValueAsString(requestMap));
            HttpPost httpPost = new HttpPost(iatGetAuthPolicyRequest.getApiUrl());
            httpPost.setHeader("Authorization", iatGetAuthPolicyRequest.getJwt());
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("accept-language", iatGetAuthPolicyRequest.getLanguage());
            StringEntity entity = new StringEntity(mapper.writeValueAsString(requestMap));
            httpPost.setEntity((HttpEntity)entity);
            CloseableHttpResponse response = httpClient.execute((HttpUriRequest)httpPost);
            HttpEntity responseEntity = response.getEntity();
            String responseJson = EntityUtils.toString((HttpEntity)responseEntity, (String)"UTF-8");
            log.debug("AuthenticationType response Json : {}", (Object)responseJson);
            final AuthTypeResponse authTypeResponse = (AuthTypeResponse)mapper.readValue(responseJson, AuthTypeResponse.class);
            return new GetAuthPolicyResponse(){

                @Override
                public <T extends AuthPolicy> T getAuthPolicy(Class<T> resultType) {
                    return (T)((AuthPolicy)resultType.cast(IatAuthPolicy.builder().isPossibleSendMailForEmailAuth(authTypeResponse.isPossibleSendMailForEmailAuth()).authenticationTypeList(authTypeResponse.getAuthenticationTypeList()).isDeviceRegistered(authTypeResponse.isDeviceRegistered()).build()));
                }
            };
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.IAT_SERVER_ACCESS_FAIL, LogCode.USER_LOG_IAT_SERVER_ACCESS_FAIL, new String[0]);
        }
    }

    @Override
    public ReqDeviceRegResponse requestDeviceRegistration(ReqDeviceRegRequest reqDeviceRegRequest) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            IatReqDeviceRegRequest iatGetAuthPolicyRequest = (IatReqDeviceRegRequest)reqDeviceRegRequest;
            CloseableHttpClient httpClient = HttpUtil.createHttpClient();
            HashMap<String, String> requestMap = new HashMap<String, String>();
            requestMap.put("serviceUserId", iatGetAuthPolicyRequest.getUserId());
            requestMap.put("serviceId", iatGetAuthPolicyRequest.getServiceId());
            log.debug("getDeviceRegistrationQrInfo request Json : {}", (Object)mapper.writeValueAsString(requestMap));
            HttpPost httpPost = new HttpPost(iatGetAuthPolicyRequest.getApiUrl());
            httpPost.setHeader("Authorization", iatGetAuthPolicyRequest.getJwt());
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("accept-language", iatGetAuthPolicyRequest.getLanguage());
            StringEntity entity = new StringEntity(mapper.writeValueAsString(requestMap));
            httpPost.setEntity((HttpEntity)entity);
            CloseableHttpResponse response = httpClient.execute((HttpUriRequest)httpPost);
            HttpEntity responseEntity = response.getEntity();
            String responseJson = EntityUtils.toString((HttpEntity)responseEntity, (String)"UTF-8");
            log.debug("QR information response json : {}", (Object)responseJson);
            final ReqDeviceRegisterResponse reqDeviceRegisterResponse = (ReqDeviceRegisterResponse)mapper.readValue(responseJson, ReqDeviceRegisterResponse.class);
            return new ReqDeviceRegResponse(){

                @Override
                public <T extends ReqDeviceRegResult> T getReqDeviceRegResult(Class<T> resultType) {
                    return (T)((ReqDeviceRegResult)resultType.cast(IatReqDeviceRegResult.builder().code(reqDeviceRegisterResponse.getCode()).msg(reqDeviceRegisterResponse.getMsg()).registerQr(reqDeviceRegisterResponse.getRegisterQr()).requestId(reqDeviceRegisterResponse.getRequestId()).build()));
                }
            };
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.IAT_SERVER_ACCESS_FAIL, LogCode.USER_LOG_IAT_SERVER_ACCESS_FAIL, new String[0]);
        }
    }

    @Override
    public GetDeviceRegResultResponse getDeviceRegistrationResult(GetDeviceRegResultRequest getDeviceRegResultRequest) {
        try {
            IatGetDeviceRegResultRequest iatGetDeviceRegResultRequest = (IatGetDeviceRegResultRequest)getDeviceRegResultRequest;
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            CloseableHttpClient httpClient = HttpUtil.createHttpClient();
            HashMap<String, String> requestMap = new HashMap<String, String>();
            requestMap.put("requestId", iatGetDeviceRegResultRequest.getRequestId());
            log.debug("device registered check request json : {}", (Object)mapper.writeValueAsString(requestMap));
            HttpPost httpPost = new HttpPost(iatGetDeviceRegResultRequest.getApiUrl());
            httpPost.setHeader("Authorization", iatGetDeviceRegResultRequest.getJwt());
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("accept-language", iatGetDeviceRegResultRequest.getLanguage());
            StringEntity entity = new StringEntity(mapper.writeValueAsString(requestMap));
            httpPost.setEntity((HttpEntity)entity);
            CloseableHttpResponse response = httpClient.execute((HttpUriRequest)httpPost);
            HttpEntity responseEntity = response.getEntity();
            String responseJson = EntityUtils.toString((HttpEntity)responseEntity, (String)"UTF-8");
            log.debug("device registered response json  : {}", (Object)responseJson);
            final ReqDeviceRegisterResultResponse reqDeviceRegisterResultResponse = (ReqDeviceRegisterResultResponse)mapper.readValue(responseJson, ReqDeviceRegisterResultResponse.class);
            return new GetDeviceRegResultResponse(){

                @Override
                public <T extends DeviceRegResult> T getDeviceRegResult(Class<T> resultType) {
                    return (T)((DeviceRegResult)resultType.cast(IatDeviceRegResult.builder().code(reqDeviceRegisterResultResponse.getCode()).msg(reqDeviceRegisterResultResponse.getMsg()).build()));
                }
            };
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.IAT_SERVER_ACCESS_FAIL, LogCode.USER_LOG_IAT_SERVER_ACCESS_FAIL, new String[0]);
        }
    }

    @Override
    public CheckedAuthRegResponse checkAuthRegistration(RegisterableAuthenticator registerableAuthenticator, AuthData authData) {
        return registerableAuthenticator.checkAuthRegistration(authData);
    }

    @Override
    public ReqAuthRegResponse requestAuthRegistration(RegisterableAuthenticator registerableAuthenticator, AuthData authData) {
        return registerableAuthenticator.requestAuthRegistration(authData);
    }

    @Override
    public RegAuthResponse registerAuthentication(RegisterableAuthenticator registerableAuthenticator, AuthData authData) {
        return registerableAuthenticator.registerAuthentication(authData);
    }
}
