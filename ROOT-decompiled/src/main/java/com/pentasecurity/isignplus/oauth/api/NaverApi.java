/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.core.builder.api.DefaultApi20
 *  com.github.scribejava.core.oauth2.bearersignature.BearerSignature
 *  com.github.scribejava.core.oauth2.bearersignature.BearerSignatureURIQueryParameter
 */
package com.pentasecurity.isignplus.oauth.api;

import com.github.scribejava.core.builder.api.DefaultApi20;
import com.github.scribejava.core.oauth2.bearersignature.BearerSignature;
import com.github.scribejava.core.oauth2.bearersignature.BearerSignatureURIQueryParameter;

public class NaverApi
extends DefaultApi20 {
    protected NaverApi() {
    }

    public static NaverApi instance() {
        return InstanceHolder.INSTANCE;
    }

    public String getAccessTokenEndpoint() {
        return "https://nid.naver.com/oauth2.0/token?grant_type=authorization_code";
    }

    protected String getAuthorizationBaseUrl() {
        return "https://nid.naver.com/oauth2.0/authorize";
    }

    public BearerSignature getBearerSignature() {
        return BearerSignatureURIQueryParameter.instance();
    }

    private static class InstanceHolder {
        private static final NaverApi INSTANCE = new NaverApi();

        private InstanceHolder() {
        }
    }
}
