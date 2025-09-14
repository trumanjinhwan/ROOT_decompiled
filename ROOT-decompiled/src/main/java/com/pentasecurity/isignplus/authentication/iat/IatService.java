/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Propagation
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.authentication.iat;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.extern.ExternalAuthService;
import com.pentasecurity.isignplus.authentication.iat.authenticator.app.IatAppAuthData;
import com.pentasecurity.isignplus.authentication.iat.authenticator.app.IatAppAuthDescriptor;
import com.pentasecurity.isignplus.authentication.iat.authenticator.email.IatEmailAuthData;
import com.pentasecurity.isignplus.authentication.iat.authenticator.email.IatEmailAuthDescriptor;
import com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp.IatManualOtpAuthData;
import com.pentasecurity.isignplus.authentication.iat.authenticator.manualotp.IatManualOtpAuthDescriptor;
import com.pentasecurity.isignplus.authentication.iat.authenticator.otp.IatOtpAuthData;
import com.pentasecurity.isignplus.authentication.iat.authenticator.otp.IatOtpAuthDescriptor;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAppGetAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAppReqAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAuthPolicy;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatDeviceRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatEmailAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatEmailReqAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpCheckedAuthRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpRegAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpReqAuthRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpReqAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatOtpAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatReqDeviceRegResult;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.externaldb.ExternaldbService;
import com.pentasecurity.isignplus.helper.LanguageHelper;
import com.pentasecurity.isignplus.iat.IatAuthenticationType;
import com.pentasecurity.isignplus.ldap.LdapService;
import com.pentasecurity.isignplus.password.PasswordService;
import com.pentasecurity.isignplus.user.UserService;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IatService {
    private static final Logger log = LoggerFactory.getLogger(IatService.class);
    private final ExternalAuthService externalAuthService;
    private final ConfigService configService;
    private final UserService userService;
    private final PasswordService passwordService;
    private final AgentService agentService;
    private final ExternaldbService externaldbUserService;
    private final LdapService ldapUserService;

    public IatService(ExternalAuthService externalAuthService, ConfigService configService, UserService userService, PasswordService passwordService, AgentService agentService, ExternaldbService externaldbUserService, LdapService ldapUserService) {
        this.externalAuthService = externalAuthService;
        this.configService = configService;
        this.userService = userService;
        this.passwordService = passwordService;
        this.agentService = agentService;
        this.externaldbUserService = externaldbUserService;
        this.ldapUserService = ldapUserService;
    }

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

    public IatDeviceRegResult getDeviceRegistrationResult(String userId, String requestId) {
        try {
            return this.externalAuthService.getDeviceRegistrationResult(userId, requestId, IatDeviceRegResult.class);
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.IAT_SERVER_ACCESS_FAIL, LogCode.USER_LOG_IAT_SERVER_ACCESS_FAIL, new String[0]);
        }
    }

    public IatAuthPolicy getAuthenticationType(String userId) {
        try {
            return this.externalAuthService.getAuthPolicy(userId, IatAuthPolicy.class);
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.IAT_SERVER_ACCESS_FAIL, LogCode.USER_LOG_IAT_SERVER_ACCESS_FAIL, new String[0]);
        }
    }

    public IatAppReqAuthResult requestAuthentication(String userId, List<String> authenticationList) {
        try {
            return this.externalAuthService.requestAuthentication(new IatAppAuthDescriptor(IatAppAuthData.builder().apiUrl(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/app/requestAuthentication").userId(userId).language(LanguageHelper.getShortLanguageString(this.configService.get(ISignPlusConfigKey.TEXT_LANGUAGE_T))).serviceId(this.configService.get(ISignPlusConfigKey.IAT_SERVICE_ID_T)).sendPushMessage(true).authenticationList(authenticationList).build()), IatAppReqAuthResult.class);
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.IAT_SERVER_ACCESS_FAIL, LogCode.USER_LOG_IAT_SERVER_ACCESS_FAIL, new String[0]);
        }
    }

    public IatEmailAuthResult authenticateEmail(String authCode, String requestId) {
        try {
            return this.externalAuthService.authenticate(new IatEmailAuthDescriptor(IatEmailAuthData.builder().url(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/email/authenticate").requestId(requestId).authCode(authCode).build()), IatEmailAuthResult.class);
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

    public IatOtpAuthResult authenticateOtp(String otpNumber, String requestId) {
        try {
            return this.externalAuthService.authenticate(new IatOtpAuthDescriptor(IatOtpAuthData.builder().url(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/otp/authenticate").requestId(requestId).otpNumber(otpNumber).build()), IatOtpAuthResult.class);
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

    public IatAppGetAuthResult getAppAuthenticateResult(String requestId) {
        try {
            return this.externalAuthService.getAuthenticationResult(new IatAppAuthDescriptor(IatAppAuthData.builder().language(LanguageHelper.getShortLanguageString(this.configService.get(ISignPlusConfigKey.TEXT_LANGUAGE_T))).apiUrl(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/app/getAuthenticationResult").requestId(requestId).build()), IatAppGetAuthResult.class);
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

    public IatEmailReqAuthResult requestEmailAuthenticate(String userId) {
        try {
            ArrayList<String> authenticationType = new ArrayList<String>();
            authenticationType.add(IatAuthenticationType.EMAIL.name());
            return this.externalAuthService.requestAuthentication(new IatEmailAuthDescriptor(IatEmailAuthData.builder().url(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/email/requestAuthentication").userId(userId).serviceId(this.configService.get(ISignPlusConfigKey.IAT_SERVICE_ID_T)).sendPushMessage(true).authenticationType(authenticationType).build()), IatEmailReqAuthResult.class);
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

    private String getIatServiceId() {
        return this.configService.get(ISignPlusConfigKey.IAT_SERVICE_ID_T);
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

    public boolean getAuthorizedAuthTypeCheck(long agentId) {
        AgentVO agentVO = this.agentService.findAgent(agentId, true);
        if (agentVO.getAuthType2().equals("disabled")) {
            return false;
        }
        return !agentVO.getAuthType().equals(AuthenticationType.IAT.getType());
    }

    public boolean getAuthType1IdPwAndAuthType2IatCheck(long agentId) {
        AgentVO agentVO = this.agentService.findAgent(agentId, true);
        if (agentVO.getAuthType2().equals("disabled")) {
            return false;
        }
        return agentVO.getAuthType().equals(AuthenticationType.IDPW.getType()) && agentVO.getAuthType2().equals(AuthenticationType.IAT.getType());
    }

    public IatManualOtpAuthResult authenticateManualOtp(String otpNumber, String requestId) {
        try {
            return this.externalAuthService.authenticate(new IatManualOtpAuthDescriptor(IatManualOtpAuthData.builder().url(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/manualOtp/authenticate").otpNumber(otpNumber).requestId(requestId).build()), IatManualOtpAuthResult.class);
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

    public IatManualOtpCheckedAuthRegResult checkAuthRegistration(String userId) {
        try {
            String jwt = this.externalAuthService.genUserAuthorizationToken(userId);
            return this.externalAuthService.checkAuthRegistration(new IatManualOtpAuthDescriptor(IatManualOtpAuthData.builder().url(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/manualOtp/checkRegistration").serviceId(this.configService.get(ISignPlusConfigKey.IAT_SERVICE_ID_T)).userId(userId).acceptLanguage(LanguageHelper.getShortLanguageString(this.configService.get(ISignPlusConfigKey.TEXT_LANGUAGE_T))).jwt(jwt).build()), IatManualOtpCheckedAuthRegResult.class);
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

    public IatManualOtpRegAuthResult registerManualOtp(String userId, String otpNumber, String requestId) {
        try {
            String jwt = this.externalAuthService.genUserAuthorizationToken(userId);
            return this.externalAuthService.registerAuthentication(new IatManualOtpAuthDescriptor(IatManualOtpAuthData.builder().url(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/manualOtp/register").acceptLanguage(LanguageHelper.getShortLanguageString(this.configService.get(ISignPlusConfigKey.TEXT_LANGUAGE_T))).jwt(jwt).requestId(requestId).otpNumber(otpNumber).build()), IatManualOtpRegAuthResult.class);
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

    public IatManualOtpReqAuthResult requestManualOtpAuthentication(String userId) {
        try {
            return this.externalAuthService.requestAuthentication(new IatManualOtpAuthDescriptor(IatManualOtpAuthData.builder().url(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/manualOtp/requestAuthenticate").userId(userId).serviceId(this.configService.get(ISignPlusConfigKey.IAT_SERVICE_ID_T)).build()), IatManualOtpReqAuthResult.class);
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

    public IatManualOtpReqAuthRegResult requestManualOtpRegistration(String userId) {
        try {
            String jwt = this.externalAuthService.genUserAuthorizationToken(userId);
            return this.externalAuthService.requestAuthRegistration(new IatManualOtpAuthDescriptor(IatManualOtpAuthData.builder().url(this.configService.get(ISignPlusConfigKey.IAT_URL_T) + "/api/v1" + "/manualOtp/requestRegistration").userId(userId).serviceId(this.configService.get(ISignPlusConfigKey.IAT_SERVICE_ID_T)).acceptLanguage(LanguageHelper.getShortLanguageString(this.configService.get(ISignPlusConfigKey.TEXT_LANGUAGE_T))).jwt(jwt).build()), IatManualOtpReqAuthRegResult.class);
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
}
