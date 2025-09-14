/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.uaf;

import java.security.cert.X509Certificate;
import javax.net.ssl.X509TrustManager;

class UafServerSupport.1
implements X509TrustManager {
    UafServerSupport.1() {
    }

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
}
