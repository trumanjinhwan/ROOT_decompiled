/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.model.CommonResponseVO
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.context.support.ResourceBundleMessageSource
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.openapi.service.authentication;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.idpw.IdPwLoginService;
import com.pentasecurity.isignplus.authentication.otp.OtpLoginService;
import com.pentasecurity.isignplus.authentication.pki.PkiLoginService;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.model.CommonResponseVO;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.logout.LogoutService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonRequest;
import com.pentasecurity.isignplus.openapi.service.iat.OpenApiIatLoginService;
import com.pentasecurity.isignplus.otp.OtpService;
import com.pentasecurity.isignplus.session.SessionService;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.HashMap;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Service;

@Service
public class OpenApiAuthenticationService {
    private static final Logger log = LoggerFactory.getLogger(OpenApiAuthenticationService.class);
    @Autowired
    private ResourceBundleMessageSource messageSource;
    @Autowired
    private OtpService otpService;
    @Autowired
    private LogoutService logoutService;
    @Autowired
    private IssacWebCrypto crypto;
    @Autowired
    private IdPwLoginService idpwLoginService;
    @Autowired
    private PkiLoginService pkiLoginService;
    @Autowired
    private OtpLoginService otpLoginService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private AgentService agentService;
    @Autowired
    private OpenApiIatLoginService openApiIatLoginService;

    public OpenApiAuthenticationService() {
        log.debug("load OpenApiAuthenticationService");
    }

    public HashMap<String, String> login(OpenApiCommonRequest openApiCommonRequest, String userAgent, HttpServletRequest request) {
        String command = openApiCommonRequest.getCommand();
        String secureSessionId = openApiCommonRequest.getSecureSessionId();
        HashMap<String, String> map = new HashMap();
        Long serviceId = openApiCommonRequest.getServiceId();
        String userId = null;
        switch (command) {
            case "sslIdpwLogin": 
            case "idpwLogin": {
                if (!this.configService.getBoolean(ISignPlusConfigKey.LICENSE_IDPW_B)) {
                    throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_LICENSE_AUTHENTICATION_TYPE);
                }
                userId = openApiCommonRequest.getRequestData().get("userId");
                String userPw = openApiCommonRequest.getRequestData().get("userPw");
                map = this.idpwLogin(AuthenticationType.IDPW, serviceId, secureSessionId, userId, userPw, userAgent, request);
                break;
            }
            case "issacwebLogin": {
                if (!this.configService.getBoolean(ISignPlusConfigKey.LICENSE_IDPW_B)) {
                    throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_LICENSE_AUTHENTICATION_TYPE);
                }
                String issacwebData = openApiCommonRequest.getRequestData().get("issacwebdata");
                map = this.issacwebLogin(serviceId, secureSessionId, issacwebData, userAgent, request);
                break;
            }
            case "pkiLogin": {
                if (!this.configService.getBoolean(ISignPlusConfigKey.LICENSE_PKI_B)) {
                    throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_LICENSE_AUTHENTICATION_TYPE);
                }
                String challenge = openApiCommonRequest.getRequestData().get("challenge");
                String response = openApiCommonRequest.getRequestData().get("response");
                map = this.pkiLogin(serviceId, secureSessionId, challenge, response, userAgent, request);
                break;
            }
            case "otpLogin": 
            case "idOtpLogin": {
                if (!this.configService.getBoolean(ISignPlusConfigKey.LICENSE_OTP_B)) {
                    throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_LICENSE_AUTHENTICATION_TYPE);
                }
                userId = openApiCommonRequest.getRequestData().get("userId");
                String otpNumber = openApiCommonRequest.getRequestData().get("otpNumber");
                if (command.equals("otpLogin")) {
                    map = this.otpLogin(serviceId, secureSessionId, userId, otpNumber, userAgent, request);
                    break;
                }
                map = this.idOtpLogin(serviceId, secureSessionId, userId, otpNumber, userAgent, Utility.getClientIP((HttpServletRequest)request), request);
                break;
            }
            default: {
                throw new ISignPlusException(ISignPlusErrorCode.INVALID_AUTHENTICATION_TYPE.getValue(), new String[0]);
            }
        }
        return map;
    }

    public String getValidationData(OpenApiCommonRequest request) {
        String data = "";
        String command = request.getCommand();
        long serviceId = request.getServiceId();
        HashMap<String, String> requestData = request.getRequestData();
        switch (command) {
            case "sslIdpwLogin": 
            case "idpwLogin": {
                String userId = requestData.get("userId");
                String userPw = requestData.get("userPw");
                data = command + serviceId + userId + userPw;
                break;
            }
            case "issacwebLogin": {
                String issacwebData = requestData.get("issacwebdata");
                data = command + serviceId + issacwebData;
                break;
            }
            case "pkiLogin": {
                String challenge = requestData.get("challenge");
                String response = requestData.get("response");
                data = command + serviceId + challenge + response;
            }
        }
        return data;
    }

    public HashMap<String, String> logout(OpenApiCommonRequest openApiCommonRequest, String userAgent, HttpServletRequest request) {
        SessionVO sessionVO = null;
        String secureSessionId = openApiCommonRequest.getSecureSessionId();
        if (StringUtils.isNotEmpty((CharSequence)secureSessionId)) {
            HttpSession session = request.getSession();
            sessionVO = this.sessionService.findSessionBySessionId(secureSessionId);
            if (StringUtils.isNotEmpty((CharSequence)sessionVO.getUserId())) {
                this.logoutService.logout(session, secureSessionId, sessionVO.getUserId());
            }
        }
        HashMap<String, String> result = new HashMap<String, String>();
        String resultCode = ISignPlusErrorCode.SUCCESS.getValue();
        String resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
        result.put("resultCode", resultCode);
        result.put("resultMessage", resultMessage);
        result.put("userId", sessionVO.getUserId());
        result.put("agentId", Long.toString(sessionVO.getAgentServiceId()));
        return result;
    }

    public CommonResponseVO passwordChange(OpenApiCommonRequest openApiCommonRequest, HttpServletRequest request) {
        String passwordChangeData = openApiCommonRequest.getRequestData().get("passwordChangeData");
        String id = "";
        String pw = "";
        String newPw = "";
        String rePw = "";
        String[] set_Value = new String[]{"id", "pw", "newPw", "rePw"};
        HashMap decodedData = new HashMap();
        try {
            decodedData = this.crypto.getDataDecryptionByIssacweb(passwordChangeData, set_Value);
            id = (String)decodedData.get("id");
            pw = (String)decodedData.get("pw");
            newPw = (String)decodedData.get("newPw");
            rePw = (String)decodedData.get("rePw");
            log.debug("id : " + id);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private HashMap<String, String> idpwLogin(AuthenticationType authType, Long agentId, String secureSessionId, String userId, String userPw, String userAgent, HttpServletRequest request) {
        boolean useAuthentication = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_IDPW_B.name());
        if (!useAuthentication) {
            throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_AUTHENTICATION_TYPE.getValue(), new String[0]);
        }
        if (userId == null || userId.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
        }
        if (userPw == null || userPw.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW.getValue(), new String[0]);
        }
        AgentVO agentVO = this.agentService.findAgent(agentId, true);
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        String sessionId = secureSessionId;
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        String tempPw = "";
        try {
            tempPw = URLDecoder.decode(userPw, "UTF-8");
        }
        catch (UnsupportedEncodingException e) {
            log.debug("urldecode fail");
        }
        LoginVO loginVO = new LoginVO(agentId.longValue(), authType, clientIp, deviceName, sessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
        loginVO.setUserId(userId);
        loginVO.setUserPw(tempPw);
        loginVO.setBlockFirstUser(true);
        String secureToken = this.idpwLoginService.loginProcess(loginVO);
        log.debug("secureToken : " + secureToken);
        sessionId = loginVO.getSessionId();
        String nextAuthentication = this.getNextAuthentication(agentVO, loginVO.getAuthorizedAuthTypes());
        String resultCode = "";
        String resultMessage = "";
        if (loginVO.isNotifyChangePassword()) {
            resultCode = ISignPlusErrorCode.NOTIFY_PASSWORD_CHANGE.getValue();
            resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
        } else {
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
        }
        HashMap<String, String> result = new HashMap<String, String>();
        result.put("resultCode", resultCode);
        result.put("resultMessage", resultMessage);
        result.put("secureSessionId", sessionId);
        result.put("secureToken", secureToken);
        result.put("nextAuthType", nextAuthentication);
        log.debug("secureSessionId : " + sessionId);
        log.debug("secureToken : " + secureToken);
        return result;
    }

    private HashMap<String, String> issacwebLogin(Long serviceId, String secureSessionId, String issacwebData, String userAgent, HttpServletRequest request) {
        if (issacwebData == null || issacwebData.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ISSACWEB_DATA.getValue(), new String[0]);
        }
        String id = "";
        String pw = "";
        String[] set_Value = new String[]{"id", "pw"};
        HashMap decodedIssacwebData = new HashMap();
        try {
            decodedIssacwebData = this.crypto.getDataDecryptionByIssacweb(issacwebData, set_Value);
        }
        catch (Exception e1) {
            e1.printStackTrace();
        }
        id = (String)decodedIssacwebData.get("id");
        pw = (String)decodedIssacwebData.get("pw");
        log.debug("id : " + id);
        String encodedPW = "";
        try {
            encodedPW = URLEncoder.encode(pw, "UTF-8");
        }
        catch (UnsupportedEncodingException e) {
            log.debug("issacwebLogin - urlencode fail");
        }
        HashMap<String, String> result = this.idpwLogin(AuthenticationType.ISSACWEB, serviceId, secureSessionId, id, encodedPW, userAgent, request);
        return result;
    }

    private HashMap<String, String> pkiLogin(Long agentId, String secureSessionId, String challenge, String response, String userAgent, HttpServletRequest request) {
        boolean useAuthentication = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_PKI_B);
        if (!useAuthentication) {
            throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_AUTHENTICATION_TYPE.getValue(), new String[0]);
        }
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        String sessionId = secureSessionId;
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        AgentVO agentVO = this.agentService.findAgent(agentId, true);
        LoginVO loginVO = new LoginVO(agentId.longValue(), AuthenticationType.PKI, clientIp, deviceName, sessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
        loginVO.setChallenge(challenge);
        loginVO.setResponse(response);
        String secureToken = this.pkiLoginService.loginProcess(loginVO);
        log.debug("secureToken : " + secureToken);
        sessionId = loginVO.getSessionId();
        String nextAuthentication = this.getNextAuthentication(agentVO, loginVO.getAuthorizedAuthTypes());
        String resultCode = ISignPlusErrorCode.SUCCESS.getValue();
        String resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
        HashMap<String, String> result = new HashMap<String, String>();
        result.put("resultCode", resultCode);
        result.put("resultMessage", resultMessage);
        result.put("secureSessionId", sessionId);
        result.put("secureToken", secureToken);
        result.put("nextAuthType", nextAuthentication);
        return result;
    }

    private HashMap<String, String> idOtpLogin(Long serviceId, String secureSessionId, String userId, String otpNumber, String userAgent, String clientIp, HttpServletRequest request) {
        boolean useAuthentication = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_OTP_B.name());
        if (!useAuthentication) {
            throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_AUTHENTICATION_TYPE.getValue(), new String[0]);
        }
        if (otpNumber == null || otpNumber.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NO_INPUT_OTP_NUMBER.getValue(), new String[0]);
        }
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        String sessionId = secureSessionId;
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        if (StringUtils.isNotEmpty((CharSequence)secureSessionId) && StringUtils.isEmpty((CharSequence)userId)) {
            userId = this.sessionService.findUserIdBySessionId(sessionId);
            log.debug("userId : " + userId);
        }
        AgentVO agentServiceVO = this.agentService.findAgent(serviceId, false);
        LoginVO loginVO = new LoginVO(serviceId.longValue(), AuthenticationType.IDOTP, clientIp, deviceName, sessionId, agentServiceVO.getAuthType(), agentServiceVO.getAuthType2(), agentServiceVO.getAgentServiceFactor());
        loginVO.setUserId(userId);
        loginVO.setOtpNumber(otpNumber);
        String secureToken = this.otpLoginService.loginProcess(loginVO);
        this.otpService.loginPostProcess(loginVO);
        log.debug("secureToken : " + secureToken);
        sessionId = loginVO.getSessionId();
        String nextAuthentication = this.getNextAuthentication(agentServiceVO, loginVO.getAuthorizedAuthTypes());
        String resultCode = ISignPlusErrorCode.SUCCESS.getValue();
        String resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
        HashMap<String, String> result = new HashMap<String, String>();
        result.put("resultCode", resultCode);
        result.put("resultMessage", resultMessage);
        result.put("secureSessionId", sessionId);
        result.put("secureToken", secureToken);
        result.put("nextAuthType", nextAuthentication);
        return result;
    }

    private HashMap<String, String> iatLogin(Long agentId, String secureSessionId, String userId, String userAgent, HttpServletRequest request) {
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        String sessionId = secureSessionId;
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        if (StringUtils.isNotEmpty((CharSequence)secureSessionId) && StringUtils.isEmpty((CharSequence)userId)) {
            userId = this.sessionService.findUserIdBySessionId(sessionId);
            log.debug("userId : " + userId);
        }
        AgentVO agentVO = this.agentService.findAgent(agentId, true);
        LoginVO loginVO = new LoginVO(agentId.longValue(), AuthenticationType.IAT, clientIp, deviceName, sessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
        loginVO.setUserId(userId);
        String secureToken = this.openApiIatLoginService.loginProcess(loginVO);
        log.debug("secureToken : " + secureToken);
        sessionId = loginVO.getSessionId();
        String nextAuthentication = this.getNextAuthentication(agentVO, loginVO.getAuthorizedAuthTypes());
        String resultCode = ISignPlusErrorCode.SUCCESS.getValue();
        String resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
        HashMap<String, String> result = new HashMap<String, String>();
        result.put("resultCode", resultCode);
        result.put("resultMessage", resultMessage);
        result.put("secureSessionId", sessionId);
        result.put("secureToken", secureToken);
        result.put("nextAuthType", nextAuthentication);
        return result;
    }

    private HashMap<String, String> otpLogin(Long agentId, String secureSessionId, String userId, String otpNumber, String userAgent, HttpServletRequest request) {
        boolean useAuthentication = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_OTP_B);
        if (!useAuthentication) {
            throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_AUTHENTICATION_TYPE.getValue(), new String[0]);
        }
        if (otpNumber == null || otpNumber.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NO_INPUT_OTP_NUMBER.getValue(), new String[0]);
        }
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        String sessionId = secureSessionId;
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        if (StringUtils.isNotEmpty((CharSequence)secureSessionId) && StringUtils.isEmpty((CharSequence)userId)) {
            userId = this.sessionService.findUserIdBySessionId(sessionId);
            log.debug("userId : " + userId);
        }
        AgentVO agentVO = this.agentService.findAgent(agentId, true);
        LoginVO loginVO = new LoginVO(agentId.longValue(), AuthenticationType.OTP, clientIp, deviceName, sessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
        loginVO.setUserId(userId);
        loginVO.setOtpNumber(otpNumber);
        String secureToken = this.otpLoginService.loginProcess(loginVO);
        this.otpService.updateIncorrectNum(loginVO.getSid(), 0, loginVO.getLastVerified());
        log.debug("secureToken : " + secureToken);
        sessionId = loginVO.getSessionId();
        String nextAuthentication = this.getNextAuthentication(agentVO, loginVO.getAuthorizedAuthTypes());
        String resultCode = ISignPlusErrorCode.SUCCESS.getValue();
        String resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
        HashMap<String, String> result = new HashMap<String, String>();
        result.put("resultCode", resultCode);
        result.put("resultMessage", resultMessage);
        result.put("secureSessionId", sessionId);
        result.put("secureToken", secureToken);
        result.put("nextAuthType", nextAuthentication);
        return result;
    }

    public String getNextAuthentication(AgentVO agentVO, String authorizedAuthTypes) {
        String nextAuthentication = "";
        if (StringUtils.isEmpty((CharSequence)authorizedAuthTypes)) {
            nextAuthentication = agentVO.getAuthType();
        } else {
            String authType1 = agentVO.getAuthType();
            String authType2 = agentVO.getAuthType2();
            if (this.isIncludedInAuthenticationTypes(authorizedAuthTypes, authType1)) {
                nextAuthentication = authType2;
            }
            if (this.isIncludedInAuthenticationTypes(authorizedAuthTypes, authType2)) {
                nextAuthentication = "";
            }
        }
        return nextAuthentication;
    }

    private boolean isIncludedInAuthenticationTypes(String authorizedAuthTypes, String authType) {
        if (StringUtils.isEmpty((CharSequence)authorizedAuthTypes)) {
            return false;
        }
        return authorizedAuthTypes.indexOf(authType) > -1;
    }
}
