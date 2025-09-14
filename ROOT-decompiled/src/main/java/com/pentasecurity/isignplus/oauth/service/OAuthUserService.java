/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.core.exceptions.OAuthException
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.HttpServletRequest
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.oauth.service;

import com.github.scribejava.core.exceptions.OAuthException;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.oauth.component.OAuth20;
import com.pentasecurity.isignplus.oauth.model.OAuthUser;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class OAuthUserService {
    private static final Logger log = LoggerFactory.getLogger(OAuthUserService.class);
    private final UserService userService;

    @Autowired
    public OAuthUserService(UserService userService) {
        this.userService = userService;
    }

    public String saveOAuthUser(OAuth20 oAuth20, OAuthUser.Save oAuthUserSave, HttpServletRequest request) {
        try {
            OAuthUser.Info userInfo = oAuth20.getUserInfo(oAuthUserSave.getResponse());
            String id = oAuthUserSave.getSite() + "-" + userInfo.getId();
            String type = oAuthUserSave.getType();
            UserVO userVO = new UserVO(id, type);
            boolean existsUser = this.userService.checkOAuthUser(id);
            if (!existsUser) {
                this.userService.insertOAuthUser(userVO);
            }
            return id;
        }
        catch (Exception e) {
            request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
            throw new OAuthException(e.toString());
        }
    }
}
