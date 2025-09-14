/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.DeserializationFeature
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.google.gson.Gson
 *  com.pentasecurity.isignplus.common.util.HttpUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  org.apache.http.HttpEntity
 *  org.apache.http.client.methods.CloseableHttpResponse
 *  org.apache.http.client.methods.HttpPost
 *  org.apache.http.client.methods.HttpUriRequest
 *  org.apache.http.entity.StringEntity
 *  org.apache.http.impl.client.CloseableHttpClient
 *  org.apache.http.util.EntityUtils
 *  org.json.simple.JSONObject
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.context.i18n.LocaleContextHolder
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.email;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;
import com.pentasecurity.isignplus.authentication.extern.authenticator.Authenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.RequestableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.ResultCheckableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.GetAuthResultResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResult;
import com.pentasecurity.isignplus.authentication.iat.authenticator.email.IatEmailAuthData;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatEmailAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatEmailReqAuthResult;
import com.pentasecurity.isignplus.common.util.HttpUtil;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.iat.IatServerResultCode;
import com.pentasecurity.isignplus.iat.model.IatCommonRequestVO;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;
import com.pentasecurity.isignplus.iat.model.IatServerResultVO;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.util.EntityUtils;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.i18n.LocaleContextHolder;

public class IatEmailAuthenticator
implements RequestableAuthenticator,
ResultCheckableAuthenticator,
Authenticator {
    private static final Logger log = LoggerFactory.getLogger(IatEmailAuthenticator.class);

    @Override
    public AuthResponse authenticate(AuthData authData) {
        CloseableHttpClient httpClient = null;
        try {
            IatEmailAuthData iatEmailAuthData = (IatEmailAuthData)authData;
            log.debug("email authCode : " + iatEmailAuthData.getAuthCode());
            log.debug("requestId : " + iatEmailAuthData.getRequestId());
            String url = iatEmailAuthData.getUrl();
            log.debug("API URL : " + url);
            JSONObject requestDataJson = new JSONObject();
            requestDataJson.put((Object)"authCode", (Object)iatEmailAuthData.getAuthCode());
            requestDataJson.put((Object)"requestId", (Object)iatEmailAuthData.getRequestId());
            String requestData = requestDataJson.toString();
            log.debug("requestData Data : " + requestData);
            httpClient = HttpUtil.createHttpClient();
            HttpPost httpPost = new HttpPost(url);
            StringEntity postingString = new StringEntity(requestData);
            log.debug("Push request json : " + postingString);
            httpPost.setEntity((HttpEntity)postingString);
            httpPost.setHeader("Content-Type", "application/json; utf-8");
            CloseableHttpResponse result = httpClient.execute((HttpUriRequest)httpPost);
            String json = EntityUtils.toString((HttpEntity)result.getEntity(), (String)"UTF-8");
            log.debug("Push response json : " + json);
            Gson gson = new Gson();
            final IatCommonResponseVO response = (IatCommonResponseVO)gson.fromJson(json, IatCommonResponseVO.class);
            AuthResponse authResponse = new AuthResponse(){

                @Override
                public <T extends AuthResult> T getAuthResult(Class<T> resultType) {
                    return (T)((AuthResult)resultType.cast(IatEmailAuthResult.builder().code(response.getCode()).build()));
                }
            };
            return authResponse;
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getErrorCode());
            throw e;
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.IAT_SERVER_ACCESS_FAIL, LogCode.USER_LOG_IAT_SERVER_ACCESS_FAIL, new String[0]);
        }
        finally {
            if (httpClient != null) {
                try {
                    httpClient.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public ReqAuthResponse requestAuthentication(AuthData authData) {
        IatCommonResponseVO responseVO = null;
        try {
            IatEmailAuthData iatEmailAuthData = (IatEmailAuthData)authData;
            IatCommonRequestVO requestVO = new IatCommonRequestVO();
            requestVO.setServiceId(iatEmailAuthData.getServiceId());
            requestVO.setServiceUserId(iatEmailAuthData.getUserId());
            requestVO.setSendPushMessage(iatEmailAuthData.isSendPushMessage());
            requestVO.setAuthenticationType(iatEmailAuthData.getAuthenticationType());
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            String requestData = objectMapper.writeValueAsString((Object)requestVO);
            StringEntity entity = new StringEntity(requestData);
            CloseableHttpClient httpClient = HttpUtil.createHttpClient();
            HttpPost httpPost = new HttpPost(iatEmailAuthData.getUrl());
            httpPost.setEntity((HttpEntity)entity);
            httpPost.setHeader("Content-type", "application/json");
            CloseableHttpResponse result = httpClient.execute((HttpUriRequest)httpPost);
            String jsonResult = EntityUtils.toString((HttpEntity)result.getEntity(), (String)StandardCharsets.UTF_8.name());
            responseVO = (IatCommonResponseVO)objectMapper.readValue(jsonResult, IatCommonResponseVO.class);
            IatServerResultCode iatServerResultCode = new IatServerResultCode();
            IatServerResultVO iatServerResultVO = IatServerResultCode.getIatServerResponseResult(responseVO.getCode());
            responseVO.setResultCode(iatServerResultVO.resultCode);
            responseVO.setResultMessage(MessageUtil.get((String)iatServerResultVO.resultCode, null, (Locale)LocaleContextHolder.getLocale()));
        }
        catch (Exception e) {
            e.printStackTrace();
            responseVO = new IatCommonResponseVO();
            responseVO.setResultCode(ISignPlusErrorCode.IAT_SERVER_REQUEST_AUTHENTICATION_FAILURE.getValue());
            responseVO.setResultMessage(MessageUtil.get((String)ISignPlusErrorCode.IAT_SERVER_REQUEST_AUTHENTICATION_FAILURE.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
        }
        final IatCommonResponseVO finalResponseVO = responseVO;
        return new ReqAuthResponse(){

            @Override
            public <T extends ReqAuthResult> T getRequestAuthResult(Class<T> resultType) {
                return (T)((ReqAuthResult)resultType.cast(IatEmailReqAuthResult.builder().requestId(finalResponseVO.getRequestId()).code(finalResponseVO.getResultCode()).msg(finalResponseVO.getResultMessage()).build()));
            }
        };
    }

    @Override
    public GetAuthResultResponse requestAuthenticationResult(AuthData authData) {
        return null;
    }
}
