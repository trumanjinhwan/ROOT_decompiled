/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.authentication.model.CommonAuthenticationResponseVO
 */
package com.pentasecurity.isignplus.oauth.model;

import com.pentasecurity.isignplus.core.authentication.model.CommonAuthenticationResponseVO;
import java.beans.ConstructorProperties;

public static class OAuthLogin.Response
extends CommonAuthenticationResponseVO {
    private static final long serialVersionUID = -5240039893044859923L;
    private String id;
    private String method;
    private String errorUri;

    public boolean checkError() {
        return this.errorUri != null;
    }

    public String getId() {
        return this.id;
    }

    public String getMethod() {
        return this.method;
    }

    public String getErrorUri() {
        return this.errorUri;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public void setErrorUri(String errorUri) {
        this.errorUri = errorUri;
    }

    public OAuthLogin.Response() {
    }

    @ConstructorProperties(value={"id", "method", "errorUri"})
    public OAuthLogin.Response(String id, String method, String errorUri) {
        this.id = id;
        this.method = method;
        this.errorUri = errorUri;
    }
}
