/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.core.builder.api.DefaultApi20
 *  com.github.scribejava.core.httpclient.HttpClient
 *  com.github.scribejava.core.httpclient.HttpClientConfig
 *  com.github.scribejava.core.model.OAuthRequest
 *  com.github.scribejava.core.oauth.OAuth20Service
 */
package com.pentasecurity.isignplus.oauth.core;

import com.github.scribejava.core.builder.api.DefaultApi20;
import com.github.scribejava.core.httpclient.HttpClient;
import com.github.scribejava.core.httpclient.HttpClientConfig;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.pentasecurity.isignplus.oauth.api.FacebookApi;
import java.io.OutputStream;
import java.util.Formatter;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class FacebookService
extends OAuth20Service {
    public FacebookService(FacebookApi api, String apiKey, String apiSecret, String callback, String defaultScope, String responseType, OutputStream debugStream, String userAgent, HttpClientConfig httpClientConfig, HttpClient httpClient) {
        super((DefaultApi20)api, apiKey, apiSecret, callback, defaultScope, responseType, debugStream, userAgent, httpClientConfig, httpClient);
    }

    public void signRequest(String accessToken, OAuthRequest request) {
        super.signRequest(accessToken, request);
        try (Formatter appsecretProof = new Formatter();){
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(this.getApiSecret().getBytes(), "HmacSHA256");
            mac.init(secretKey);
            for (byte b : mac.doFinal(accessToken.getBytes())) {
                appsecretProof.format("%02x", b);
            }
            request.addParameter("appsecret_proof", appsecretProof.toString());
        }
    }
}
