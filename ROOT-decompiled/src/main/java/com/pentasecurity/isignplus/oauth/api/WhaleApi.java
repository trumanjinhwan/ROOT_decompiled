/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.core.builder.api.DefaultApi20
 *  com.github.scribejava.core.oauth2.clientauthentication.ClientAuthentication
 *  com.github.scribejava.core.oauth2.clientauthentication.RequestBodyAuthenticationScheme
 */
package com.pentasecurity.isignplus.oauth.api;

import com.github.scribejava.core.builder.api.DefaultApi20;
import com.github.scribejava.core.oauth2.clientauthentication.ClientAuthentication;
import com.github.scribejava.core.oauth2.clientauthentication.RequestBodyAuthenticationScheme;

public class WhaleApi
extends DefaultApi20 {
    protected WhaleApi() {
    }

    public static WhaleApi instance() {
        return InstanceHolder.INSTANCE;
    }

    public String getAccessTokenEndpoint() {
        return "https://auth.whalespace.io/oauth2/v1/token";
    }

    protected String getAuthorizationBaseUrl() {
        return "https://auth.whalespace.io/oauth2/v1/authorize";
    }

    public ClientAuthentication getClientAuthentication() {
        return RequestBodyAuthenticationScheme.instance();
    }

    private static class InstanceHolder {
        private static final WhaleApi INSTANCE = new WhaleApi();

        private InstanceHolder() {
        }
    }
}
