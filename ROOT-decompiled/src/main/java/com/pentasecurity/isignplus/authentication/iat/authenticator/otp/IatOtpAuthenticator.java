/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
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
 *  org.json.simple.JSONObject
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.pentasecurity.isignplus.authentication.iat.authenticator.otp;

import com.google.gson.Gson;
import com.pentasecurity.isignplus.authentication.extern.authenticator.AuthData;
import com.pentasecurity.isignplus.authentication.extern.authenticator.Authenticator;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResponse;
import com.pentasecurity.isignplus.authentication.extern.model.AuthResult;
import com.pentasecurity.isignplus.authentication.iat.authenticator.otp.IatOtpAuthData;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatOtpAuthResult;
import com.pentasecurity.isignplus.common.util.HttpUtil;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;
import java.io.IOException;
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

public class IatOtpAuthenticator
implements Authenticator {
    private static final Logger log = LoggerFactory.getLogger(IatOtpAuthenticator.class);

    @Override
    public AuthResponse authenticate(AuthData authData) {
        CloseableHttpClient httpClient = null;
        try {
            IatOtpAuthData iatOtpAuthData = (IatOtpAuthData)authData;
            log.debug("otp number : " + iatOtpAuthData.getOtpNumber());
            log.debug("requestId : " + iatOtpAuthData.getRequestId());
            String url = iatOtpAuthData.getUrl();
            log.debug("API URL : " + url);
            JSONObject requestDataJson = new JSONObject();
            requestDataJson.put((Object)"otpNumber", (Object)iatOtpAuthData.getOtpNumber());
            requestDataJson.put((Object)"requestId", (Object)iatOtpAuthData.getRequestId());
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
                    return (T)((AuthResult)resultType.cast(IatOtpAuthResult.builder().code(response.getCode()).build()));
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
}
