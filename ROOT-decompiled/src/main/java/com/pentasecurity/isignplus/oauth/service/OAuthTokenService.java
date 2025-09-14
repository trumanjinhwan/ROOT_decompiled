/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.core.exceptions.OAuthException
 *  com.github.scribejava.core.model.OAuth2AccessToken
 *  com.github.scribejava.core.model.OAuthRequest
 *  com.github.scribejava.core.model.Response
 *  com.github.scribejava.core.model.Verb
 *  com.github.scribejava.core.oauth.OAuth20Service
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  javax.servlet.http.HttpServletRequest
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.oauth.service;

import com.github.scribejava.core.exceptions.OAuthException;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.oauth.component.OAuth20;
import com.pentasecurity.isignplus.oauth.model.OAuthToken;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class OAuthTokenService {
    private static final Logger log = LoggerFactory.getLogger(OAuthTokenService.class);

    public Response requestToken(OAuth20 oAuth20, OAuthToken.Request tokenRequest, HttpServletRequest request) {
        try {
            String resourceUri = oAuth20.getResourceUri();
            Long agentId = tokenRequest.getAgentId();
            OAuth20Service oAuth20Service = oAuth20.createOAuthService(agentId);
            OAuth2AccessToken accessToken = oAuth20Service.getAccessToken(tokenRequest.getCode());
            OAuthRequest oAuthRequest = new OAuthRequest(Verb.GET, resourceUri);
            oAuth20Service.signRequest(accessToken, oAuthRequest);
            Response response = oAuth20Service.execute(oAuthRequest);
            if (response.getCode() != 200) {
                if (response.getCode() == 500) {
                    log.error("oauth server send internal server error (500)");
                    throw new ISignPlusException(ISignPlusErrorCode.OAUTH_INTERNAL_SERVER_ERROR);
                }
                throw new ISignPlusException(ISignPlusErrorCode.OAUTH_CLIENT_SECRET_FAIL);
            }
            log.debug("response code : " + response.getCode());
            return response;
        }
        catch (OAuthException e) {
            request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.OAUTH_TOKEN_CREATE_FAIL.getValue());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.OAUTH_TOKEN_CREATE_FAIL.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
            throw e;
        }
        catch (ISignPlusException e) {
            request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.OAUTH_REQUEST_DATA_FAIL.getValue());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.OAUTH_REQUEST_DATA_FAIL.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
            throw new OAuthException(MessageUtil.get((String)e.getErrorCode(), null, (Locale)LocaleContextHolder.getLocale()));
        }
        catch (Exception e) {
            request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
            throw new OAuthException(e.toString());
        }
    }
}
