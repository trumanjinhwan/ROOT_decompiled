/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 */
package com.pentasecurity.isignplus.oauth.component;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.oauth.component.FacebookOAuth20;
import com.pentasecurity.isignplus.oauth.component.GoogleOAuth20;
import com.pentasecurity.isignplus.oauth.component.KakaoOAuth20;
import com.pentasecurity.isignplus.oauth.component.NaverOAuth20;
import com.pentasecurity.isignplus.oauth.component.OAuth20;
import com.pentasecurity.isignplus.oauth.component.WhaleOAuth20;
import com.pentasecurity.isignplus.oauth.model.OAuthServer;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OAuthServerFactory {
    private final ConfigService configService;

    @Autowired
    public OAuthServerFactory(ConfigService configService) {
        this.configService = configService;
    }

    public OAuth20 createOAuth20(String site) {
        OAuthServer server = OAuthServer.valueOf(site.toUpperCase());
        OAuth20 oAuth20 = null;
        switch (server) {
            case NAVER: {
                oAuth20 = new NaverOAuth20(this.configService);
                break;
            }
            case KAKAO: {
                oAuth20 = new KakaoOAuth20(this.configService);
                break;
            }
            case GOOGLE: {
                oAuth20 = new GoogleOAuth20(this.configService);
                break;
            }
            case FACEBOOK: {
                oAuth20 = new FacebookOAuth20(this.configService);
                break;
            }
            case WHALE: {
                oAuth20 = new WhaleOAuth20(this.configService);
            }
        }
        return Optional.ofNullable(oAuth20).orElseThrow(() -> new ISignPlusException("fail to create oauth service", new String[0]));
    }
}
