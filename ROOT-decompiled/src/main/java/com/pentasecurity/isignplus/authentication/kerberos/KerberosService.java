/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.authentication.LoginTemplate
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.authentication.kerberos;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.authentication.LoginTemplate;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.ldap.LdapService;
import com.pentasecurity.isignplus.password.PasswordService;
import com.pentasecurity.isignplus.user.UserService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KerberosService
extends LoginTemplate {
    private static final Logger log = LoggerFactory.getLogger(KerberosService.class);
    private final UserService userService;
    private final ConfigService configService;
    private final LdapService ldapUserService;
    private final PasswordService passwordService;

    @Autowired
    public KerberosService(UserService userService, ConfigService configService, LdapService ldapUserService, PasswordService passwordService) {
        this.userService = userService;
        this.configService = configService;
        this.ldapUserService = ldapUserService;
        this.passwordService = passwordService;
    }

    @Transactional
    public void verifyUserAccount(LoginVO loginVO) {
        UserVO userVO;
        String userId = loginVO.getUserId();
        log.debug("userId : " + userId);
        if (StringUtils.isEmpty((CharSequence)userId)) {
            throw new ISignPlusException(ISignPlusErrorCode.NONE_ID_OR_PW.getValue(), LogCode.USER_LOG_LOGIN_FAIL.getLogCode(), new String[0]);
        }
        UserVO tempUserVO = this.userService.findUserById(userId);
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        if (databaseMode == 2) {
            userVO = this.ldapUserService.findUser(userId);
            if (userVO != null && tempUserVO == null) {
                long userSid = this.userService.insertUserForExternalDb(userVO);
                this.passwordService.insertPasswordInfoForExternalDb(userSid);
                this.userService.insertOtpInfoForExternalDb(userSid);
            }
        } else {
            userVO = tempUserVO;
        }
        if (userVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.KERBEROS_FAIL.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
        }
    }
}
