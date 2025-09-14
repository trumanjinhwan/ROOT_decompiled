/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.oauth.api;

import com.pentasecurity.isignplus.oauth.api.KakaoApi;

private static class KakaoApi.InstanceHolder {
    private static final KakaoApi INSTANCE = new KakaoApi();

    private KakaoApi.InstanceHolder() {
    }

    static /* synthetic */ KakaoApi access$000() {
        return INSTANCE;
    }
}
