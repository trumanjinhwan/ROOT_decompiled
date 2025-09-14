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
package com.pentasecurity.isignplus.authentication.pki;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.externaldb.ExternaldbService;
import com.pentasecurity.isignplus.ldap.LdapService;
import com.pentasecurity.isignplus.password.PasswordService;
import com.pentasecurity.isignplus.pki.PkiService;
import com.pentasecurity.isignplus.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PkiUserService {
    private static final Logger log = LoggerFactory.getLogger(PkiUserService.class);
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private PkiService pkiService;
    @Autowired
    private ExternaldbService externaldbUserService;
    @Autowired
    private LdapService ldapUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private ConfigService configService;

    @Transactional(propagation=Propagation.REQUIRES_NEW, noRollbackFor={ISignPlusException.class})
    public UserVO verifyUser(String userId, String userPw) {
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        if (databaseMode < 0) {
            return null;
        }
        UserVO userVO = this.findUserInfo(databaseMode, userId, userPw);
        if (userVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), new String[0]);
        }
        if (userVO.getSid() <= 0L) {
            this.insertUserInfoForExternalDb(userVO);
        }
        if (databaseMode != 2) {
            this.passwordService.verifyPassword(userVO.getPwd(), userPw);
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

    @Transactional(propagation=Propagation.REQUIRES_NEW, noRollbackFor={ISignPlusException.class})
    public UserVO findUserByPkiDn(String pkiDn) {
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        UserVO userVo = null;
        if (databaseMode == 0 || databaseMode == 4 || databaseMode == 2) {
            userVo = this.userService.findUserByPkiDn(pkiDn);
        } else if ((databaseMode == 1 || databaseMode == 3) && (userVo = this.externaldbUserService.findUserByPkiDn(pkiDn)) != null) {
            UserVO tempVo = this.userService.findUserById(userVo.getId());
            if (tempVo == null) {
                long sid = this.userService.insertUserForExternalDb(userVo);
                this.passwordService.insertPasswordInfoForExternalDb(sid);
                this.userService.insertOtpInfoForExternalDb(sid);
                this.pkiService.initPkiInfo(sid);
                userVo.setSid(sid);
            } else {
                userVo.setSid(tempVo.getSid());
                userVo.setUseIpControl(tempVo.getUseIpControl());
            }
        }
        return userVo;
    }
}
