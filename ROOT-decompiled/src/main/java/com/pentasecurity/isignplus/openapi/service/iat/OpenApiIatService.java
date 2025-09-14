/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Propagation
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.openapi.service.iat;

import com.pentasecurity.isignplus.authentication.extern.ExternalAuthService;
import com.pentasecurity.isignplus.authentication.iat.authenticator.email.IatEmailAuthData;
import com.pentasecurity.isignplus.authentication.iat.authenticator.email.IatEmailAuthDescriptor;
import com.pentasecurity.isignplus.authentication.iat.authenticator.otp.IatOtpAuthData;
import com.pentasecurity.isignplus.authentication.iat.authenticator.otp.IatOtpAuthDescriptor;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAuthPolicy;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatDeviceRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatEmailAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatOtpAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatReqDeviceRegResult;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.externaldb.ExternaldbService;
import com.pentasecurity.isignplus.iat.IatAuthenticationType;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;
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
public class OpenApiIatService {
    private static final Logger log = LoggerFactory.getLogger(OpenApiIatService.class);
    @Autowired
    private ExternalAuthService externalAuthService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private UserService userService;
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private ExternaldbService externaldbUserService;
    @Autowired
    private LdapService ldapUserService;

    public IatReqDeviceRegResult requestDeviceRegistration(String userId) {
        try {
            return this.externalAuthService.requestDeviceRegistration(userId, IatReqDeviceRegResult.class);
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.IAT_SERVER_ACCESS_FAIL, LogCode.USER_LOG_IAT_SERVER_ACCESS_FAIL, new String[0]);
        }
    }

    public IatDeviceRegResult registerDevice(String userId, String requestId) {
        try {
            return this.externalAuthService.getDeviceRegistrationResult(userId, requestId, IatDeviceRegResult.class);
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.IAT_SERVER_ACCESS_FAIL, LogCode.USER_LOG_IAT_SERVER_ACCESS_FAIL, new String[0]);
        }
    }

    public IatAuthPolicy getAuthenticationPolicy(String userId) {
        try {
            return this.externalAuthService.getAuthPolicy(userId, IatAuthPolicy.class);
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.IAT_SERVER_ACCESS_FAIL, LogCode.USER_LOG_IAT_SERVER_ACCESS_FAIL, new String[0]);
        }
    }

    public IatCommonResponseVO authenticate(String otpOrEmail, String requestId, IatAuthenticationType iatAuthenticationType) {
        IatCommonResponseVO response = null;
        return response;
    }

    public IatOtpAuthResult authenticateOtp(String otpNumber, String requestId) {
        try {
            return this.externalAuthService.authenticate(new IatOtpAuthDescriptor(IatOtpAuthData.builder().requestId(requestId).otpNumber(otpNumber).build()), IatOtpAuthResult.class);
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getErrorCode());
            throw e;
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.IAT_SERVER_ACCESS_FAIL, LogCode.USER_LOG_IAT_SERVER_ACCESS_FAIL, new String[0]);
        }
    }

    public IatEmailAuthResult authenticateEmail(String authCode, String requestId) {
        try {
            return this.externalAuthService.authenticate(new IatEmailAuthDescriptor(IatEmailAuthData.builder().requestId(requestId).authCode(authCode).build()), IatEmailAuthResult.class);
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getErrorCode());
            throw e;
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.IAT_SERVER_ACCESS_FAIL, LogCode.USER_LOG_IAT_SERVER_ACCESS_FAIL, new String[0]);
        }
    }

    public IatAuthenticationType getAuthenticationType(String auth) {
        switch (auth.toLowerCase()) {
            case "otp": {
                return IatAuthenticationType.OTP;
            }
            case "pki": {
                return IatAuthenticationType.PKI;
            }
            case "uaf": {
                return IatAuthenticationType.UAF;
            }
            case "pin": {
                return IatAuthenticationType.PIN;
            }
            case "pattern": {
                return IatAuthenticationType.PATTERN;
            }
            case "qr": {
                return IatAuthenticationType.QR;
            }
            case "email": {
                return IatAuthenticationType.EMAIL;
            }
        }
        return null;
    }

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
}
