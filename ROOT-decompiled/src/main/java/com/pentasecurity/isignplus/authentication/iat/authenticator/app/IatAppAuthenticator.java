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
package com.pentasecurity.isignplus.authentication.iat.authenticator.app;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;
import com.pentasecurity.isignplus.authentication.extern.authenticator.RequestableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.authenticator.ResultCheckableAuthenticator;
import com.pentasecurity.isignplus.authentication.extern.model.GetAuthResult;
import com.pentasecurity.isignplus.authentication.extern.model.GetAuthResultResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.ReqAuthResult;
import com.pentasecurity.isignplus.authentication.iat.authenticator.app.IatAppAuthData;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAppGetAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAppReqAuthResult;
import com.pentasecurity.isignplus.common.util.HttpUtil;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.iat.IatServerResultCode;
import com.pentasecurity.isignplus.iat.model.IatCommonRequestVO;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;
import com.pentasecurity.isignplus.iat.model.IatServerResultVO;
import com.pentasecurity.isignplus.iat.model.RequestAuthenticationResponse;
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

public class IatAppAuthenticator
implements RequestableAuthenticator,
ResultCheckableAuthenticator {
    private static final Logger log = LoggerFactory.getLogger(IatAppAuthenticator.class);

    @Override
    public ReqAuthResponse requestAuthentication(AuthData authData) {
        try {
            IatAppAuthData iatAppAuthData = (IatAppAuthData)authData;
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            CloseableHttpClient httpClient = HttpUtil.createHttpClient();
            HashMap<String, Object> requestMap = new HashMap<String, Object>();
            requestMap.put("serviceUserId", iatAppAuthData.getUserId());
            requestMap.put("serviceId", iatAppAuthData.getServiceId());
            requestMap.put("sendPushMessage", iatAppAuthData.isSendPushMessage());
            requestMap.put("authenticationType", iatAppAuthData.getAuthenticationList());
            log.debug("requestAuthentication request Json : {}", (Object)mapper.writeValueAsString(requestMap));
            String iatServerUrl = iatAppAuthData.getApiUrl();
            HttpPost httpPost = new HttpPost(iatAppAuthData.getApiUrl());
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("accept-language", iatAppAuthData.getLanguage());
            StringEntity entity = new StringEntity(mapper.writeValueAsString(requestMap));
            httpPost.setEntity((HttpEntity)entity);
            CloseableHttpResponse response = httpClient.execute((HttpUriRequest)httpPost);
            HttpEntity responseEntity = response.getEntity();
            String responseJson = EntityUtils.toString((HttpEntity)responseEntity, (String)"UTF-8");
            log.debug("requestAuthenticationResponse response Json : {}", (Object)responseJson);
            final RequestAuthenticationResponse requestAuthenticationResponse = (RequestAuthenticationResponse)mapper.readValue(responseJson, RequestAuthenticationResponse.class);
            return new ReqAuthResponse(){

                @Override
                public <T extends ReqAuthResult> T getRequestAuthResult(Class<T> resultType) {
                    return (T)((ReqAuthResult)resultType.cast(IatAppReqAuthResult.builder().requestId(requestAuthenticationResponse.getRequestId()).authenticationQr(requestAuthenticationResponse.getAuthenticationQr()).availableAuthenticationType(requestAuthenticationResponse.getAvailableAuthenticationType()).qrCode(requestAuthenticationResponse.getQrCode()).code(requestAuthenticationResponse.getCode()).build()));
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
    public GetAuthResultResponse requestAuthenticationResult(AuthData authData) {
        IatCommonResponseVO responseVO = null;
        try {
            IatAppAuthData iatAppAuthData = (IatAppAuthData)authData;
            IatCommonRequestVO requestVO = new IatCommonRequestVO();
            requestVO.setRequestId(iatAppAuthData.getRequestId());
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            String requestData = objectMapper.writeValueAsString((Object)requestVO);
            StringEntity entity = new StringEntity(requestData);
            CloseableHttpClient httpClient = HttpUtil.createHttpClient();
            HttpPost httpPost = new HttpPost(iatAppAuthData.getApiUrl());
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
            responseVO.setResultCode(ISignPlusErrorCode.IAT_SERVER_GET_AUTHENTICATION_RESULT_FAILURE.getValue());
            responseVO.setResultMessage(MessageUtil.get((String)ISignPlusErrorCode.IAT_SERVER_GET_AUTHENTICATION_RESULT_FAILURE.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
        }
        final IatCommonResponseVO finalResponseVO = responseVO;
        return new GetAuthResultResponse(){

            @Override
            public <T extends GetAuthResult> T getAuthResult(Class<T> resultType) {
                return (T)((GetAuthResult)resultType.cast(IatAppGetAuthResult.builder().code(finalResponseVO.getCode()).build()));
            }
        };
    }
}
