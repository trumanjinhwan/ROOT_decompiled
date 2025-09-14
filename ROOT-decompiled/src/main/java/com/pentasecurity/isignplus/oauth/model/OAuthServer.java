/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.oauth.model;

public enum OAuthServer {
    NAVER("naver"),
    KAKAO("kakao"),
    GOOGLE("google"),
    FACEBOOK("facebook"),
    WHALE("whale");

    private final String value;

    private OAuthServer(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
