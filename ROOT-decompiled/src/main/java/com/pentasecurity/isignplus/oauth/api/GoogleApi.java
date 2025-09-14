/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.apis.openid.OpenIdJsonTokenExtractor
 *  com.github.scribejava.core.builder.api.DefaultApi20
 *  com.github.scribejava.core.extractors.TokenExtractor
 *  com.github.scribejava.core.model.OAuth2AccessToken
 */
package com.pentasecurity.isignplus.oauth.api;

import com.github.scribejava.apis.openid.OpenIdJsonTokenExtractor;
import com.github.scribejava.core.builder.api.DefaultApi20;
import com.github.scribejava.core.extractors.TokenExtractor;
import com.github.scribejava.core.model.OAuth2AccessToken;

public class GoogleApi
extends DefaultApi20 {
    protected GoogleApi() {
    }

    public static GoogleApi instance() {
        return InstanceHolder.INSTANCE;
    }

    public String getAccessTokenEndpoint() {
        return "https://www.googleapis.com/oauth2/v4/token";
    }

    protected String getAuthorizationBaseUrl() {
        return "https://accounts.google.com/o/oauth2/auth";
    }

    public TokenExtractor<OAuth2AccessToken> getAccessTokenExtractor() {
        return OpenIdJsonTokenExtractor.instance();
    }

    public String getRevokeTokenEndpoint() {
        return "https://accounts.google.com/o/oauth2/revoke";
    }

    private static class InstanceHolder {
        private static final GoogleApi INSTANCE = new GoogleApi();

        private InstanceHolder() {
        }
    }
}
