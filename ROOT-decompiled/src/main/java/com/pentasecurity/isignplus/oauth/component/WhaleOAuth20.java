/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.core.builder.ServiceBuilder
 *  com.github.scribejava.core.builder.api.DefaultApi20
 *  com.github.scribejava.core.model.Response
 *  com.github.scribejava.core.oauth.OAuth20Service
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  org.json.simple.JSONObject
 *  org.json.simple.parser.JSONParser
 *  org.json.simple.parser.ParseException
 */
package com.pentasecurity.isignplus.oauth.component;

import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.builder.api.DefaultApi20;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.oauth.api.WhaleApi;
import com.pentasecurity.isignplus.oauth.component.OAuth20;
import com.pentasecurity.isignplus.oauth.model.OAuthUser;
import java.io.IOException;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class WhaleOAuth20
implements OAuth20 {
    private final ConfigService configService;

    public WhaleOAuth20(ConfigService configService) {
        this.configService = configService;
    }

    @Override
    public OAuth20Service createOAuthService(Long agentId) {
        String redirectUri = this.configService.get(ISignPlusConfigKey.ATH_URL_ADDRESS_T) + "/authentication/oauth2/whale/callback?agentId=" + agentId;
        return new ServiceBuilder(this.configService.get(ISignPlusConfigKey.OAUTH_SERVER_WHALE_CLIENT_ID_T)).apiSecret(this.configService.get(ISignPlusConfigKey.OAUTH_SERVER_WHALE_CLIENT_SECRET_T)).defaultScope(this.configService.get(ISignPlusConfigKey.OAUTH_SERVER_WHALE_SCOPE_T)).callback(redirectUri).build((DefaultApi20)WhaleApi.instance());
    }

    @Override
    public OAuthUser.Info getUserInfo(Response response) throws IOException, ParseException {
        JSONParser jsonParse = new JSONParser();
        JSONObject jsonObj = (JSONObject)jsonParse.parse(response.getBody());
        String userId = jsonObj.get((Object)"primaryEmail").toString();
        OAuthUser.Info userInfo = new OAuthUser.Info();
        userInfo.setId(userId.split("@")[0]);
        return userInfo;
    }

    @Override
    public String getResourceUri() {
        return this.configService.get(ISignPlusConfigKey.OAUTH_SERVER_WHALE_URL_T);
    }
}
