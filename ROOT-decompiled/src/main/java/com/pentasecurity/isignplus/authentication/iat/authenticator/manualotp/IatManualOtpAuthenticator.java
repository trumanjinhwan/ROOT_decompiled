/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.DeserializationFeature
 *  com.fasterxml.jackson.databind.ObjectMapper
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
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.context.i18n.LocaleContextHolder
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;
import com.pentasecurity.isignplus.authentication.extern.authenticator.RegisterableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.RequestableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.CheckedAuthRegResponse;
import com.pentasecurity.isignplus.authentication.extern.model.CheckedAuthRegResult;
import com.pentasecurity.isignplus.authentication.extern.model.RegAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.RegAuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthRegResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthRegResult;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResult;
import com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp.IatManualOtpAuthData;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpCheckedAuthRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpRegAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpReqAuthRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpReqAuthResult;
import com.pentasecurity.isignplus.common.util.HttpUtil;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.helper.LanguageHelper;
import com.pentasecurity.isignplus.iat.IatServerResultCode;
import com.pentasecurity.isignplus.iat.model.IatCommonRequestVO;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;
import com.pentasecurity.isignplus.iat.model.IatServerResultVO;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.i18n.LocaleContextHolder;

public class IatManualOtpAuthenticator
implements RegisterableAuthenticator,
RequestableAuthenticator {
    private static final Logger log = LoggerFactory.getLogger(IatManualOtpAuthenticator.class);

    @Override
    public AuthResponse authenticate(AuthData authData) {
        IatCommonResponseVO responseVO = null;
        try {
            IatManualOtpAuthData iatManualOtpAuthData = (IatManualOtpAuthData)authData;
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            log.debug("IatManualOtpAuthenticator authenticate request Json : {}", (Object)mapper.writeValueAsString((Object)iatManualOtpAuthData));
            IatCommonRequestVO requestVO = new IatCommonRequestVO();
            requestVO.setRequestId(iatManualOtpAuthData.getRequestId());
            requestVO.setOtpNumber(iatManualOtpAuthData.getOtpNumber());
            String url = iatManualOtpAuthData.getUrl();
            log.debug("url : " + url);
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            String requestData = objectMapper.writeValueAsString((Object)requestVO);
            StringEntity entity = new StringEntity(requestData);
            HttpPost httpPost = new HttpPost(url);
            httpPost.setEntity((HttpEntity)entity);
            httpPost.setHeader("Content-type", "application/json");
            CloseableHttpClient httpClient = HttpUtil.createHttpClient();
            CloseableHttpResponse result = httpClient.execute((HttpUriRequest)httpPost);
            String jsonResult = EntityUtils.toString((HttpEntity)result.getEntity(), (String)StandardCharsets.UTF_8.name());
            responseVO = (IatCommonResponseVO)objectMapper.readValue(jsonResult, IatCommonResponseVO.class);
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
        return new AuthResponse(){

            @Override
            public <T extends AuthResult> T getAuthResult(Class<T> resultType) {
                return (T)((AuthResult)resultType.cast(IatManualOtpAuthResult.builder().code(finalResponseVO.getCode()).msg(finalResponseVO.getMsg()).build()));
            }
        };
    }

    @Override
    public CheckedAuthRegResponse checkAuthRegistration(AuthData authData) {
        try {
            IatManualOtpAuthData iatManualOtpAuthData = (IatManualOtpAuthData)authData;
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            log.debug("IatManualOtpAuthenticator IatManualOtpAuthData request Json : {}", (Object)mapper.writeValueAsString((Object)iatManualOtpAuthData));
            HashMap<String, String> requestMap = new HashMap<String, String>();
            requestMap.put("serviceUserId", iatManualOtpAuthData.getUserId());
            requestMap.put("serviceId", iatManualOtpAuthData.getServiceId());
            log.debug("serviceUserId : " + iatManualOtpAuthData.getUserId());
            log.debug("serviceId : " + iatManualOtpAuthData.getServiceId());
            String url = iatManualOtpAuthData.getUrl();
            log.debug("url : " + url);
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Authorization", iatManualOtpAuthData.getJwt());
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("accept-language", iatManualOtpAuthData.getAcceptLanguage());
            StringEntity entity = new StringEntity(mapper.writeValueAsString(requestMap));
            httpPost.setEntity((HttpEntity)entity);
            CloseableHttpClient httpClient = HttpUtil.createHttpClient();
            CloseableHttpResponse response = httpClient.execute((HttpUriRequest)httpPost);
            HttpEntity responseEntity = response.getEntity();
            String responseJson = EntityUtils.toString((HttpEntity)responseEntity, (String)"UTF-8");
            log.debug("checkAuthRegistration response json : {}", (Object)responseJson);
            final IatCommonResponseVO responseMap = (IatCommonResponseVO)mapper.readValue(responseJson, IatCommonResponseVO.class);
            return new CheckedAuthRegResponse(){

                @Override
                public <T extends CheckedAuthRegResult> T getCheckedAuthRegResult(Class<T> resultType) {
                    return (T)((CheckedAuthRegResult)resultType.cast(IatManualOtpCheckedAuthRegResult.builder().isRegistered(responseMap.getIsManualOtpRegistered()).build()));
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
    public ReqAuthRegResponse requestAuthRegistration(AuthData authData) {
        try {
            IatManualOtpAuthData iatManualOtpAuthData = (IatManualOtpAuthData)authData;
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            log.debug("IatManualOtpAuthenticator requestAuthRegistration request Json : {}", (Object)mapper.writeValueAsString((Object)iatManualOtpAuthData));
            HashMap<String, String> requestMap = new HashMap<String, String>();
            requestMap.put("serviceUserId", iatManualOtpAuthData.getUserId());
            requestMap.put("serviceId", iatManualOtpAuthData.getServiceId());
            String url = iatManualOtpAuthData.getUrl();
            log.debug("url : " + url);
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Authorization", iatManualOtpAuthData.getJwt());
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("accept-language", iatManualOtpAuthData.getAcceptLanguage());
            StringEntity entity = new StringEntity(mapper.writeValueAsString(requestMap));
            httpPost.setEntity((HttpEntity)entity);
            CloseableHttpClient httpClient = HttpUtil.createHttpClient();
            CloseableHttpResponse response = httpClient.execute((HttpUriRequest)httpPost);
            HttpEntity responseEntity = response.getEntity();
            String responseJson = EntityUtils.toString((HttpEntity)responseEntity, (String)"UTF-8");
            log.debug("IatManualOtpAuthenticator requestAuthRegistration response json : {}", (Object)responseJson);
            final IatCommonResponseVO responseMap = (IatCommonResponseVO)mapper.readValue(responseJson, IatCommonResponseVO.class);
            return new ReqAuthRegResponse(){

                @Override
                public <T extends ReqAuthRegResult> T getReqAuthRegResult(Class<T> resultType) {
                    return (T)((ReqAuthRegResult)resultType.cast(IatManualOtpReqAuthRegResult.builder().requestId(responseMap.getRequestId()).otpKey(responseMap.getOtpKey()).qrCode(responseMap.getQrCode()).build()));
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
    public RegAuthResponse registerAuthentication(AuthData authData) {
        try {
            IatManualOtpAuthData iatManualOtpAuthData = (IatManualOtpAuthData)authData;
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            log.debug("IatManualOtpAuthenticator IatManualOtpAuthData request Json : {}", (Object)mapper.writeValueAsString((Object)iatManualOtpAuthData));
            HashMap<String, String> requestMap = new HashMap<String, String>();
            requestMap.put("requestId", iatManualOtpAuthData.getRequestId());
            requestMap.put("otpNumber", iatManualOtpAuthData.getOtpNumber());
            log.debug("registerAuthentication requestId : " + iatManualOtpAuthData.getRequestId());
            log.debug("registerAuthentication otpNumber : " + iatManualOtpAuthData.getOtpNumber());
            String url = iatManualOtpAuthData.getUrl();
            String acceptLanguage = LanguageHelper.getShortLanguageString(iatManualOtpAuthData.getAcceptLanguage());
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Authorization", iatManualOtpAuthData.getJwt());
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("accept-language", acceptLanguage);
            StringEntity entity = new StringEntity(mapper.writeValueAsString(requestMap));
            httpPost.setEntity((HttpEntity)entity);
            CloseableHttpClient httpClient = HttpUtil.createHttpClient();
            CloseableHttpResponse response = httpClient.execute((HttpUriRequest)httpPost);
            HttpEntity responseEntity = response.getEntity();
            String responseJson = EntityUtils.toString((HttpEntity)responseEntity, (String)"UTF-8");
            log.debug("IatManualOtpAuthenticator registerAuthentication response json : {}", (Object)responseJson);
            final IatCommonResponseVO responseMap = (IatCommonResponseVO)mapper.readValue(responseJson, IatCommonResponseVO.class);
            return new RegAuthResponse(){

                @Override
                public <T extends RegAuthResult> T getRegAuthResult(Class<T> resultType) {
                    return (T)((RegAuthResult)resultType.cast(IatManualOtpRegAuthResult.builder().code(responseMap.getCode()).build()));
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
    public ReqAuthResponse requestAuthentication(AuthData authData) {
        IatCommonResponseVO responseVO = null;
        try {
            IatManualOtpAuthData iatManualOtpAuthData = (IatManualOtpAuthData)authData;
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            log.debug("IatManualOtpAuthenticator requestAuthentication request Json : {}", (Object)mapper.writeValueAsString((Object)iatManualOtpAuthData));
            HashMap<String, String> requestMap = new HashMap<String, String>();
            requestMap.put("serviceUserId", iatManualOtpAuthData.getUserId());
            requestMap.put("serviceId", iatManualOtpAuthData.getServiceId());
            String url = iatManualOtpAuthData.getUrl();
            StringEntity entity = new StringEntity(mapper.writeValueAsString(requestMap));
            HttpPost httpPost = new HttpPost(url);
            httpPost.setEntity((HttpEntity)entity);
            httpPost.setHeader("Content-type", "application/json");
            CloseableHttpClient httpClient = HttpUtil.createHttpClient();
            CloseableHttpResponse result = httpClient.execute((HttpUriRequest)httpPost);
            String jsonResult = EntityUtils.toString((HttpEntity)result.getEntity(), (String)StandardCharsets.UTF_8.name());
            log.debug("IatManualOtpAuthenticator requestAuthentication response json : {}", (Object)jsonResult);
            responseVO = (IatCommonResponseVO)mapper.readValue(jsonResult, IatCommonResponseVO.class);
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
                return (T)((ReqAuthResult)resultType.cast(IatManualOtpReqAuthResult.builder().requestId(finalResponseVO.getRequestId()).resultCode(finalResponseVO.getResultCode()).resultMessage(finalResponseVO.getResultMessage()).build()));
            }
        };
    }
}
