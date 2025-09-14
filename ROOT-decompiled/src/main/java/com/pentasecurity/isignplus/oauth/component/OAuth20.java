/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.core.model.Response
 *  com.github.scribejava.core.oauth.OAuth20Service
 *  org.json.simple.parser.ParseException
 */
package com.pentasecurity.isignplus.oauth.component;

import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.pentasecurity.isignplus.oauth.model.OAuthUser;
import java.io.IOException;
import org.json.simple.parser.ParseException;

public interface OAuth20 {
    public OAuth20Service createOAuthService(Long var1);

    public OAuthUser.Info getUserInfo(Response var1) throws IOException, ParseException;

    public String getResourceUri();
}
