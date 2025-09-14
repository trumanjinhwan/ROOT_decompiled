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
 *  com.pentasecurity.isignplus.core.uaf.model.UafDeviceDeregResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPreRequestVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPreResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafUserStatusResponseVO
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.http.HttpEntity
 *  org.apache.http.client.methods.CloseableHttpResponse
 *  org.apache.http.client.methods.HttpGet
 *  org.apache.http.client.methods.HttpPost
 *  org.apache.http.client.methods.HttpUriRequest
 *  org.apache.http.conn.socket.LayeredConnectionSocketFactory
 *  org.apache.http.conn.ssl.NoopHostnameVerifier
 *  org.apache.http.conn.ssl.SSLConnectionSocketFactory
 *  org.apache.http.entity.StringEntity
 *  org.apache.http.impl.client.CloseableHttpClient
 *  org.apache.http.impl.client.HttpClientBuilder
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
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.uaf.model.UafDeviceDeregResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPreRequestVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPreResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafUserStatusResponseVO;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.socket.LayeredConnectionSocketFactory;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UafServerSupport {
    private static final Logger log = LoggerFactory.getLogger(UafServerSupport.class);
    @Autowired
    private ConfigService configService;

    public UafDeviceRegResponseVO reqeustDeviceRegistrationToUafServer(String userId, String requestId) {
        UafDeviceRegResponseVO response = new UafDeviceRegResponseVO();
        CloseableHttpClient httpClient = null;
        log.debug("DeviceRegistration userId  : " + userId);
        log.debug("DeviceRegistration requestId : " + requestId);
        try {
            String url = this.getApiUrl(ISignPlusConfigKey.UAF_URI_DEVICE_REG_T);
            log.debug("API URL : " + url);
            String uafApiId = this.getUafApiAccountId();
            String uafApiKey = this.getUafApiAccountPw();
            JSONObject pushJson = new JSONObject();
            pushJson.put((Object)"title", (Object)"");
            pushJson.put((Object)"message", (Object)"");
            JSONObject requestDataJson = new JSONObject();
            requestDataJson.put((Object)"userName", (Object)userId);
            requestDataJson.put((Object)"push", (Object)pushJson);
            requestDataJson.put((Object)"requestId", (Object)requestId);
            String requestData = requestDataJson.toJSONString();
            log.debug("requestData Data : " + requestData);
            String signature = OpenApiUtil.makeSignatureByApikey((String)uafApiKey, (String)requestData);
            httpClient = this.createHttpClient();
            HttpPost httpPost = new HttpPost(url);
            StringEntity postingString = new StringEntity(requestData);
            httpPost.setEntity((HttpEntity)postingString);
            httpPost.setHeader("Content-type", "application/json");
            httpPost.setHeader("APIKey", uafApiId);
            httpPost.setHeader("Signature", signature);
            httpPost.setHeader("APIVersion", "1");
            CloseableHttpResponse result = httpClient.execute((HttpUriRequest)httpPost);
            String json = EntityUtils.toString((HttpEntity)result.getEntity(), (String)"UTF-8");
            log.debug("DeviceRegistration response json : " + json);
            Gson gson = new Gson();
            response = (UafDeviceRegResponseVO)gson.fromJson(json, UafDeviceRegResponseVO.class);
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

    public UafDeviceDeregResponseVO removeDeviceToUafServer(String userId) {
        UafDeviceDeregResponseVO response = new UafDeviceDeregResponseVO();
        CloseableHttpClient httpClient = null;
        log.debug("DeviceRegistration userId  : " + userId);
        try {
            String url = this.getApiUrl(ISignPlusConfigKey.UAF_URI_DEVICE_DEL_T);
            log.debug("API URL : " + url);
            String uafApiId = this.getUafApiAccountId();
            String uafApiKey = this.getUafApiAccountPw();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put((Object)"userName", (Object)userId);
            String requestData = jsonObject.toString();
            log.debug("requestData Data : " + requestData);
            String signature = OpenApiUtil.makeSignatureByApikey((String)uafApiKey, (String)requestData);
            httpClient = this.createHttpClient();
            HttpPost httpPost = new HttpPost(url);
            StringEntity postingString = new StringEntity(requestData);
            httpPost.setEntity((HttpEntity)postingString);
            httpPost.setHeader("Content-type", "application/json");
            httpPost.setHeader("APIKey", uafApiId);
            httpPost.setHeader("Signature", signature);
            httpPost.setHeader("APIVersion", "1");
            CloseableHttpResponse result = httpClient.execute((HttpUriRequest)httpPost);
            String json = EntityUtils.toString((HttpEntity)result.getEntity(), (String)"UTF-8");
            log.debug("DeviceRegistration response json : " + json);
            Gson gson = new Gson();
            response = (UafDeviceDeregResponseVO)gson.fromJson(json, UafDeviceDeregResponseVO.class);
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

    public UafPreResponseVO requestPreUaf(UafPreRequestVO preRequestVO) {
        UafPreResponseVO response = new UafPreResponseVO();
        CloseableHttpClient httpClient = null;
        if (preRequestVO.getData() != null) {
            log.debug("pre op  : " + preRequestVO.getData().getOp());
            log.debug("pre userId  : " + preRequestVO.getData().getUserName());
        }
        log.debug("pre requestId : " + preRequestVO.getRequestId());
        try {
            String url = this.getApiUrl(ISignPlusConfigKey.UAF_URI_PRE_T);
            log.debug("API URL : " + url);
            String uafApiId = this.getUafApiAccountId();
            String uafApiKey = this.getUafApiAccountPw();
            JSONObject dataJson = new JSONObject();
            if (preRequestVO.getData() != null) {
                dataJson.put((Object)"op", (Object)preRequestVO.getData().getOp());
                dataJson.put((Object)"userName", (Object)preRequestVO.getData().getUserName());
            }
            JSONObject requestDataJson = new JSONObject();
            requestDataJson.put((Object)"data", (Object)dataJson);
            requestDataJson.put((Object)"requestId", (Object)preRequestVO.getRequestId());
            String requestData = requestDataJson.toString();
            log.debug("requestData Data : " + requestData);
            String signature = OpenApiUtil.makeSignatureByApikey((String)uafApiKey, (String)requestData);
            httpClient = this.createHttpClient();
            HttpPost httpPost = new HttpPost(url);
            StringEntity postingString = new StringEntity(requestData);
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
            response = (UafPreResponseVO)gson.fromJson(json, UafPreResponseVO.class);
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

    public UafResultResponseVO getResultToUafServer(String userId, String requestId) {
        CloseableHttpClient httpClient = null;
        UafResultResponseVO response = new UafResultResponseVO();
        log.debug("getResult userId  : " + userId);
        log.debug("getResult requestId : " + requestId);
        try {
            String url = this.getApiUrl(ISignPlusConfigKey.UAF_URI_RESULT_T) + "?requestId=" + requestId + "&userName=" + userId;
            log.debug("API URL : " + url);
            String uafApiId = this.getUafApiAccountId();
            String uafApiKey = this.getUafApiAccountPw();
            String signatureData = requestId + userId;
            log.debug("Signature Data : " + signatureData);
            String signature = OpenApiUtil.makeSignatureByApikey((String)uafApiKey, (String)signatureData);
            httpClient = this.createHttpClient();
            HttpGet httpGet = new HttpGet(url);
            Gson gson = new Gson();
            httpGet.setHeader("Content-type", "application/json");
            httpGet.setHeader("APIKey", uafApiId);
            httpGet.setHeader("Signature", signature);
            httpGet.setHeader("APIVersion", "1");
            CloseableHttpResponse result = httpClient.execute((HttpUriRequest)httpGet);
            String json = EntityUtils.toString((HttpEntity)result.getEntity(), (String)"UTF-8");
            log.debug("Result response json : " + json);
            response = (UafResultResponseVO)gson.fromJson(json, UafResultResponseVO.class);
            log.debug("UafResult response resultCode : " + response.getResultCode());
            log.debug("UafResult response resultMessag : " + response.getResultMessage());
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

    public UafUserStatusResponseVO getUserStatusToUafServer(String userId) {
        CloseableHttpClient httpClient = null;
        UafUserStatusResponseVO response = new UafUserStatusResponseVO();
        try {
            String url = this.getApiUrl(ISignPlusConfigKey.UAF_URI_USER_STATUS_T) + "/" + userId;
            log.debug("API URL : " + url);
            String uafApiId = this.getUafApiAccountId();
            String uafApiKey = this.getUafApiAccountPw();
            if (StringUtils.isEmpty((CharSequence)uafApiId) || StringUtils.isEmpty((CharSequence)uafApiKey)) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_API_ACCOUNT_DOES_NOT_EXIST, LogCode.USER_LOG_UAF_API_ACCOUNT_DOES_NOT_EXIST, new String[0]);
            }
            String signatureData = userId;
            log.debug("Signature Data : " + signatureData);
            String signature = OpenApiUtil.makeSignatureByApikey((String)uafApiKey, (String)signatureData);
            httpClient = this.createHttpClient();
            HttpGet httpGet = new HttpGet(url);
            Gson gson = new Gson();
            httpGet.setHeader("Content-type", "application/json");
            httpGet.setHeader("APIKey", uafApiId);
            httpGet.setHeader("Signature", signature);
            httpGet.setHeader("APIVersion", "1");
            CloseableHttpResponse result = httpClient.execute((HttpUriRequest)httpGet);
            String json = EntityUtils.toString((HttpEntity)result.getEntity(), (String)"UTF-8");
            log.debug("UafUserStatus response json : " + json);
            response = (UafUserStatusResponseVO)gson.fromJson(json, UafUserStatusResponseVO.class);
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

    public String getUafApiAccountId() {
        String uafApiId = this.configService.get(ISignPlusConfigKey.UAF_API_ID_T);
        if (StringUtils.isEmpty((CharSequence)uafApiId)) {
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_API_ACCOUNT_DOES_NOT_EXIST, LogCode.USER_LOG_UAF_API_ACCOUNT_DOES_NOT_EXIST, new String[0]);
        }
        return uafApiId;
    }

    public String getUafApiAccountPw() {
        String uafApiKey = this.configService.get(ISignPlusConfigKey.UAF_API_PW_T);
        if (StringUtils.isEmpty((CharSequence)uafApiKey)) {
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_API_ACCOUNT_DOES_NOT_EXIST, LogCode.USER_LOG_UAF_API_ACCOUNT_DOES_NOT_EXIST, new String[0]);
        }
        return uafApiKey;
    }

    public CloseableHttpClient createHttpClient() throws NoSuchAlgorithmException, KeyManagementException {
        TrustManager[] trustAllCerts = new TrustManager[]{new X509TrustManager(){

            @Override
            public X509Certificate[] getAcceptedIssuers() {
                return null;
            }

            @Override
            public void checkClientTrusted(X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkServerTrusted(X509Certificate[] certs, String authType) {
            }
        }};
        SSLContext sc = SSLContext.getInstance("SSL");
        sc.init(null, trustAllCerts, new SecureRandom());
        NoopHostnameVerifier hostnameVerifier = new NoopHostnameVerifier();
        SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(sc, (HostnameVerifier)hostnameVerifier);
        CloseableHttpClient httpClient = HttpClientBuilder.create().setSSLSocketFactory((LayeredConnectionSocketFactory)sslSocketFactory).build();
        return httpClient;
    }

    public String getApiUrl(ISignPlusConfigKey ApiUri) {
        String protocol = this.configService.get(ISignPlusConfigKey.UAF_PROTOCOL_T);
        String address = this.configService.get(ISignPlusConfigKey.UAF_ADDRESS_T);
        String port = this.configService.get(ISignPlusConfigKey.UAF_PORT_T);
        String apiUri = this.configService.get(ApiUri);
        if (StringUtils.isEmpty((CharSequence)protocol) || StringUtils.isEmpty((CharSequence)address) || StringUtils.isEmpty((CharSequence)port)) {
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_SERVER_INFO_DOES_NOT_EXIS, LogCode.USER_LOG_UAF_SERVER_INFO_DOES_NOT_EXIST, new String[0]);
        }
        if (StringUtils.isEmpty((CharSequence)apiUri)) {
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_API_URI_DOES_NOT_EXIST, LogCode.USER_LOG_UAF_API_URI_DOES_NOT_EXIST, new String[0]);
        }
        String url = protocol + address + ":" + port + apiUri;
        log.debug("API URL : " + url);
        return url;
    }
}
