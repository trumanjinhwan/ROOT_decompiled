/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.pentasecurity.isignplus.cipher.OpenApiUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushRequestVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafServerPushResultVO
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
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.uaf;

import com.google.gson.Gson;
import com.pentasecurity.isignplus.cipher.OpenApiUtil;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData;
import com.pentasecurity.isignplus.core.uaf.model.UafPushRequestVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPushResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafServerPushResultVO;
import com.pentasecurity.isignplus.uaf.UafServerResultCode;
import com.pentasecurity.isignplus.uaf.UafServerSupport;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UafServerOtpPushService {
    private static final Logger log = LoggerFactory.getLogger(UafServerOtpPushService.class);
    @Autowired
    UafServerSupport uafServerSupport;
    @Autowired
    UafServerResultCode uafServerResultCode;

    public UafPushResponseVO pushToUafServer(UafPushRequestVO pushRequestVO) {
        UafPushResponseVO response = new UafPushResponseVO();
        CloseableHttpClient httpClient = null;
        if (pushRequestVO.getData() != null) {
            log.debug("push userId  : " + pushRequestVO.getData().getUserName());
        }
        try {
            String url = this.uafServerSupport.getApiUrl(ISignPlusConfigKey.UAF_URI_PUSH_OTP_T);
            log.debug("UAF Server API URL : " + url);
            JSONObject dataJson = new JSONObject();
            if (pushRequestVO.getData() != null) {
                dataJson.put((Object)"otpPushType", (Object)pushRequestVO.getOtpDevicePushType());
            }
            JSONObject requestDataJson = new JSONObject();
            requestDataJson.put((Object)"title", (Object)pushRequestVO.getTitle());
            requestDataJson.put((Object)"message", (Object)pushRequestVO.getMessage());
            requestDataJson.put((Object)"userName", (Object)pushRequestVO.getData().getUserName());
            requestDataJson.put((Object)"pushData", (Object)dataJson.toJSONString());
            String requestData = requestDataJson.toString();
            log.debug("requestData Data : " + requestData);
            String uafApiId = this.uafServerSupport.getUafApiAccountId();
            String uafApiKey = this.uafServerSupport.getUafApiAccountPw();
            String signature = OpenApiUtil.makeSignatureByApikey((String)uafApiKey, (String)requestData);
            httpClient = this.uafServerSupport.createHttpClient();
            HttpPost httpPost = new HttpPost(url);
            StringEntity postingString = new StringEntity(requestData, "UTF-8");
            log.debug("Push request json : " + postingString);
            httpPost.setEntity((HttpEntity)postingString);
            httpPost.setHeader("Content-type", "application/json");
            httpPost.setHeader("APIKey", uafApiId);
            httpPost.setHeader("Signature", signature);
            httpPost.setHeader("APIVersion", "1");
            CloseableHttpResponse result = httpClient.execute((HttpUriRequest)httpPost);
            String json = EntityUtils.toString((HttpEntity)result.getEntity(), (String)"UTF-8");
            log.debug("Push response json : " + json);
            Gson gson = new Gson();
            response = (UafPushResponseVO)gson.fromJson(json, UafPushResponseVO.class);
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getErrorCode());
            throw e;
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_ACCESS_FAIL, LogCode.USER_LOG_UAF_SERVER_ACCESS_FAIL, new String[0]);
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
        return response;
    }

    public UafServerPushResultVO pushUafForOtpDevice(String pushTitle, String pushMessage, String pushType, String userId) {
        UafServerPushResultVO uafServerPushResultVO = new UafServerPushResultVO();
        try {
            if (userId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
            }
            UafPushRequestData data = new UafPushRequestData();
            data.setUserName(userId);
            UafPushRequestVO request = new UafPushRequestVO();
            request.setTitle(pushTitle);
            request.setMessage(pushMessage);
            request.setData(data);
            request.setOtpDevicePushType(pushType);
            UafPushResponseVO response = this.pushToUafServer(request);
            log.debug("UafServer OTP Push response resultCode : " + response.getResultCode());
            log.debug("UafServer OTP Push response resultMessage : " + response.getResultMessage());
            uafServerPushResultVO = this.uafServerResultCode.getUafServerResponseResult(response.getResultCode());
        }
        catch (ISignPlusException e) {
            uafServerPushResultVO.resultCode = e.getErrorCode();
            uafServerPushResultVO.logCode = LogCode.USER_LOG_OTP_REGISTER_FAIL;
        }
        catch (Exception e) {
            uafServerPushResultVO.resultCode = ISignPlusErrorCode.UAF_SERVER_PUSH_FAILED.getValue();
            uafServerPushResultVO.logCode = LogCode.USER_LOG_UAF_PUSH_FAILED;
        }
        return uafServerPushResultVO;
    }
}
