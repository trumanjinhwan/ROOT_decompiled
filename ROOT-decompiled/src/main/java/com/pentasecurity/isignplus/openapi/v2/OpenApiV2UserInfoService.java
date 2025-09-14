/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Propagation
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.openapi.v2;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.externaldb.ExternaldbService;
import com.pentasecurity.isignplus.ldap.LdapService;
import com.pentasecurity.isignplus.password.PasswordService;
import com.pentasecurity.isignplus.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OpenApiV2UserInfoService {
    private static final Logger log = LoggerFactory.getLogger(OpenApiV2UserInfoService.class);
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private UserService userService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private ExternaldbService externaldbUserService;
    @Autowired
    private LdapService ldapUserService;

    @Transactional(propagation=Propagation.REQUIRES_NEW, noRollbackFor={ISignPlusException.class})
    public UserVO authenticateUserInfo(String userId) {
        return this.authenticateUserInfo(userId, null, false);
    }

    @Transactional(propagation=Propagation.REQUIRES_NEW, noRollbackFor={ISignPlusException.class})
    public UserVO authenticateUserInfo(String userId, String userPassword) {
        return this.authenticateUserInfo(userId, userPassword, true);
    }

    private UserVO authenticateUserInfo(String userId, String userPassword, boolean authPassword) {
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        if (databaseMode < 0) {
            return null;
        }
        UserVO userVO = this.findUserInfo(databaseMode, userId, userPassword);
        if (userVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), new String[0]);
        }
        if (userVO.getSid() <= 0L) {
            this.insertUserInfoForExternalDb(userVO);
        }
        if (authPassword && databaseMode != 2 && databaseMode != 1) {
            this.passwordService.verifyPassword(userVO.getPwd(), userPassword);
        }
        return userVO;
    }

    private UserVO findUserInfo(Integer databaseMode, String userId, String userPassword) {
        UserVO tempVO = this.userService.findUserById(userId);
        UserVO userVO = null;
        if (databaseMode == 0 || databaseMode == 3) {
            userVO = tempVO;
        } else {
            if (databaseMode == 1 || databaseMode == 4) {
                userVO = this.externaldbUserService.findUser(userId);
            } else if (databaseMode == 2) {
                userVO = this.ldapUserService.verifyUser(userId, userPassword);
            }
            if (userVO != null) {
                if (tempVO == null) {
                    userVO.setSid(-1L);
                } else {
                    userVO.setSid(tempVO.getSid());
                    userVO.setUseIpControl(tempVO.getUseIpControl());
                }
            }
        }
        return userVO;
    }

    private void insertUserInfoForExternalDb(UserVO userVO) {
        try {
            long userSid = this.userService.insertUserForExternalDb(userVO);
            this.userService.insertOtpInfoForExternalDb(userSid);
            this.passwordService.insertPasswordInfoForExternalDb(userSid);
            userVO.setSid(userSid);
        }
        catch (Exception e) {
            log.debug("insertUserInfoForExternalDb Exception : " + e.getMessage());
            throw e;
        }
    }
}
