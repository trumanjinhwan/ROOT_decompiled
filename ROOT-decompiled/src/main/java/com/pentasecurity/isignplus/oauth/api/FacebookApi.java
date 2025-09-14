/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.apis.facebook.FacebookAccessTokenJsonExtractor
 *  com.github.scribejava.core.builder.api.DefaultApi20
 *  com.github.scribejava.core.extractors.TokenExtractor
 *  com.github.scribejava.core.httpclient.HttpClient
 *  com.github.scribejava.core.httpclient.HttpClientConfig
 *  com.github.scribejava.core.model.OAuth2AccessToken
 *  com.github.scribejava.core.model.Verb
 *  com.github.scribejava.core.oauth2.clientauthentication.ClientAuthentication
 *  com.github.scribejava.core.oauth2.clientauthentication.RequestBodyAuthenticationScheme
 */
package com.pentasecurity.isignplus.oauth.api;

import com.github.scribejava.apis.facebook.FacebookAccessTokenJsonExtractor;
import com.github.scribejava.core.builder.api.DefaultApi20;
import com.github.scribejava.core.extractors.TokenExtractor;
import com.github.scribejava.core.httpclient.HttpClient;
import com.github.scribejava.core.httpclient.HttpClientConfig;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth2.clientauthentication.ClientAuthentication;
import com.github.scribejava.core.oauth2.clientauthentication.RequestBodyAuthenticationScheme;
import com.pentasecurity.isignplus.oauth.core.FacebookService;
import java.io.OutputStream;

public class FacebookApi
extends DefaultApi20 {
    private final String version;

    protected FacebookApi() {
        this("3.2");
    }

    protected FacebookApi(String version) {
        this.version = version;
    }

    public static FacebookApi instance() {
        return InstanceHolder.INSTANCE;
    }

    public static FacebookApi customVersion(String version) {
        return new FacebookApi(version);
    }

    public Verb getAccessTokenVerb() {
        return Verb.GET;
    }

    public String getAccessTokenEndpoint() {
        return "https://graph.facebook.com/v" + this.version + "/oauth/access_token";
    }

    public String getRefreshTokenEndpoint() {
        throw new UnsupportedOperationException("Facebook doesn't support refreshing tokens");
    }

    protected String getAuthorizationBaseUrl() {
        return "https://www.facebook.com/v" + this.version + "/dialog/oauth";
    }

    public TokenExtractor<OAuth2AccessToken> getAccessTokenExtractor() {
        return FacebookAccessTokenJsonExtractor.instance();
    }

    public ClientAuthentication getClientAuthentication() {
        return RequestBodyAuthenticationScheme.instance();
    }

    public FacebookService createService(String apiKey, String apiSecret, String callback, String defaultScope, String responseType, OutputStream debugStream, String userAgent, HttpClientConfig httpClientConfig, HttpClient httpClient) {
        return new FacebookService(this, apiKey, apiSecret, callback, defaultScope, responseType, debugStream, userAgent, httpClientConfig, httpClient);
    }

    private static class InstanceHolder {
        private static final FacebookApi INSTANCE = new FacebookApi();

        private InstanceHolder() {
        }
    }
}
