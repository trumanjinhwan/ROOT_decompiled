/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.session.model.ValidSessionType
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.openapi.eewin;

import com.pentasecurity.isignplus.authentication.idpw.IdPwLoginService;
import com.pentasecurity.isignplus.authentication.kerberos.KerberosService;
import com.pentasecurity.isignplus.authentication.otp.OtpLoginService;
import com.pentasecurity.isignplus.authentication.pki.PkiLoginService;
import com.pentasecurity.isignplus.authentication.uaf.UafLoginService;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.session.model.ValidSessionType;
import com.pentasecurity.isignplus.duplicationlogin.DuplicationLoginHelpService;
import com.pentasecurity.isignplus.eewin.EEWinService;
import com.pentasecurity.isignplus.eewin.model.EEWinAuthenticationInfo;
import com.pentasecurity.isignplus.eewin.model.EEWinInfo;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.logout.LogoutService;
import com.pentasecurity.isignplus.openapi.model.EEWinAuthenticationRequest;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonResponse;
import com.pentasecurity.isignplus.openapi.service.iat.OpenApiIatLoginService;
import com.pentasecurity.isignplus.session.SessionHelpService;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.uaf.UafAuthenticationService;
import com.pentasecurity.isignplus.uaf.model.UafRequestAuthResultVO;
import java.util.HashMap;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EEWinLoginService {
    private static final Logger log = LoggerFactory.getLogger(EEWinLoginService.class);
    @Autowired
    private EEWinService eeWinService;
    @Autowired
    private LogoutService logoutService;
    @Autowired
    private DuplicationLoginHelpService duplicationLoginHelpService;
    @Autowired
    private UafAuthenticationService uafAuthenticationService;
    @Autowired
    private IssacWebCrypto crypto;
    @Autowired
    private IdPwLoginService idpwLoginService;
    @Autowired
    private OtpLoginService otpLoginService;
    @Autowired
    private UafLoginService uafLoginService;
    @Autowired
    private PkiLoginService pkiLoginService;
    @Autowired
    private KerberosService kerberosLoginService;
    @Autowired
    private OpenApiIatLoginService openApiIatLoginService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private SessionHelpService sessionHelpService;

    public OpenApiCommonResponse login(EEWinAuthenticationRequest authenticationRequest, EEWinAuthenticationInfo authenticationInfo, String userAgent, HttpServletRequest request) throws Exception {
        String command = authenticationRequest.getCommand();
        String secureSessionId = authenticationRequest.getSecureSessionId();
        String clientIp = authenticationRequest.getClientIP();
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        if (StringUtil.isNotEmpty((CharSequence)authenticationRequest.getIsDuplicationLoginPass()) && StringUtil.isNotEmpty((CharSequence)secureSessionId)) {
            boolean isBlockFirstUser = "true".equals(authenticationRequest.getIsDuplicationLoginPass());
            response = this.duplicationLogin(secureSessionId, command, deviceName, clientIp, isBlockFirstUser, authenticationInfo, request);
        } else if ("issacwebLogin".equalsIgnoreCase(command)) {
            String issacwebData = "";
            if (authenticationRequest.getRequestData() != null) {
                issacwebData = authenticationRequest.getRequestData().get("issacwebdata");
            }
            response = this.issacwebLogin(secureSessionId, issacwebData, deviceName, clientIp, authenticationInfo, request);
        } else if ("pkiLogin".equalsIgnoreCase(command)) {
            String pkiChallenge = "";
            String pkiResponse = "";
            if (authenticationRequest.getRequestData() != null) {
                pkiChallenge = authenticationRequest.getRequestData().get("challenge");
                pkiResponse = authenticationRequest.getRequestData().get("response");
            }
            response = this.pkiLogin(secureSessionId, pkiChallenge, pkiResponse, deviceName, clientIp, authenticationInfo, request);
        } else if ("otpLogin".equalsIgnoreCase(command)) {
            String userId = "";
            String otpNumber = "";
            if (authenticationRequest.getRequestData() != null) {
                userId = authenticationRequest.getRequestData().get("userId");
                otpNumber = authenticationRequest.getRequestData().get("otpNumber");
            }
            response = this.otpLogin(secureSessionId, userId, otpNumber, deviceName, clientIp, authenticationInfo, request);
        } else if ("uafRequest".equalsIgnoreCase(command)) {
            String userId = "";
            if (authenticationRequest.getRequestData() != null) {
                userId = authenticationRequest.getRequestData().get("userId");
            }
            response = this.uafRequest(secureSessionId, userId, clientIp, authenticationInfo, request);
        } else if ("uafLogin".equalsIgnoreCase(command)) {
            String userId = "";
            String requestId = "";
            if (authenticationRequest.getRequestData() != null) {
                userId = authenticationRequest.getRequestData().get("userId");
                requestId = authenticationRequest.getRequestData().get("requestId");
            }
            response = this.uafLogin(secureSessionId, userId, requestId, deviceName, clientIp, authenticationInfo, request);
        } else if ("kerberosLogin".equalsIgnoreCase(command)) {
            log.debug("RemoteUser : " + request.getRemoteUser());
            String userId = request.getRemoteUser();
            response = this.kerberosLogin(secureSessionId, userId, deviceName, clientIp, authenticationInfo, request);
        } else {
            throw new ISignPlusException(ISignPlusErrorCode.INVALID_AUTHENTICATION_TYPE, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
        }
        response.setCommand(command);
        return response;
    }

    public OpenApiCommonResponse logout(String secureSessionId, String eeWinId, String clientIp, HttpServletRequest request) {
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        String userId = "";
        Long serviceId = -1L;
        try {
            boolean eeWinLicense = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_B);
            log.debug("eeWinLicense : " + eeWinLicense);
            if (!eeWinLicense) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_LICENSE.getValue(), LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY.getLogCode(), new String[0]);
            }
            log.debug("EEWinId : " + eeWinId);
            if (StringUtils.isEmpty((CharSequence)eeWinId)) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NO_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            EEWinInfo eeWinInfo = this.eeWinService.findEEWinInfo(eeWinId);
            if (eeWinInfo == null) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            log.debug("secureSessionId : " + secureSessionId);
            log.debug("clientIP : " + clientIp);
            if (StringUtil.isEmpty((CharSequence)secureSessionId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_SECURE_SESSION_ID.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            SessionVO sessionVO = this.sessionService.findSessionBySessionId(secureSessionId);
            if (sessionVO == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession())) {
                throw new ISignPlusException(ISignPlusErrorCode.INVALID_SESSION_ID.getValue(), LogCode.USER_LOG_LOGOUT_FAIL_INVAID_SECURE_SESSION_ID.getLogCode(), new String[0]);
            }
            userId = sessionVO.getUserId();
            if (StringUtil.isEmpty((CharSequence)clientIp)) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_CLIENT_IP.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            HttpSession session = request.getSession();
            this.logoutService.logout(session, secureSessionId, userId);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            this.loggerService.insertUserLog(LogCode.USER_LOG_LOGOUT_SUCCESS, MessageUtil.get((Integer)LogCode.USER_LOG_LOGOUT_USER.getLogCode()), userId, "", serviceId, clientIp);
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            if (e.getLogCode() != null) {
                String detail = MessageUtil.get((Integer)e.getLogCode());
                this.loggerService.insertUserLog(LogCode.USER_LOG_LOGOUT_FAIL, detail, userId, "", serviceId, clientIp);
            }
        }
        catch (Exception e) {
            log.error("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            this.loggerService.insertUserLog(LogCode.USER_LOG_LOGOUT_FAIL, e.getMessage(), userId, "", serviceId, clientIp);
        }
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> result = new HashMap<String, String>();
        response.setResultData(result);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        response.setCommand("logout");
        return response;
    }

    private OpenApiCommonResponse duplicationLogin(String secureSessionId, String command, String deviceName, String clientIp, boolean isBlockFirstUser, EEWinAuthenticationInfo authenticationInfo, HttpServletRequest request) throws Exception {
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> result = new HashMap<String, String>();
        response.setCommand(command);
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        String userId = "";
        Long serviceId = -1L;
        AuthenticationType authType = null;
        try {
            SessionVO sessionVO = this.sessionService.findSessionBySessionId(secureSessionId);
            if (sessionVO == null || !ValidSessionType.TEMPORARY.getType().equals(sessionVO.getValidSession())) {
                throw new ISignPlusException(ISignPlusErrorCode.INVALID_SESSION_ID.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            if (isBlockFirstUser) {
                if ("issacwebLogin".equalsIgnoreCase(command)) {
                    authType = AuthenticationType.ISSACWEB;
                } else if ("pkiLogin".equalsIgnoreCase(command)) {
                    authType = AuthenticationType.PKI;
                } else if ("otpLogin".equalsIgnoreCase(command)) {
                    authType = AuthenticationType.OTP;
                } else if ("uafLogin".equalsIgnoreCase(command)) {
                    authType = AuthenticationType.UAF;
                } else if ("kerberosLogin".equalsIgnoreCase(command)) {
                    authType = AuthenticationType.KERBEROS;
                } else {
                    throw new ISignPlusException(ISignPlusErrorCode.INVALID_AUTHENTICATION_TYPE.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
                }
                this.duplicationLoginHelpService.duplicationLoginProcess(sessionVO, authType, clientIp);
                resultCode = ISignPlusErrorCode.SUCCESS.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
                resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
                result.put("secureSessionId", sessionVO.getSessionId());
                result.put("secureToken", sessionVO.getToken());
            } else {
                this.duplicationLoginHelpService.duplicationLoginCancelProcess(sessionVO, clientIp);
                resultCode = ISignPlusErrorCode.EE_WIN_REMOVE_AUTH_INFO.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
                resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            }
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            if (e.getLogCode() != null) {
                String detail = MessageUtil.get((Integer)e.getLogCode());
                this.loggerService.insertUserLog(LogCode.USER_LOG_LOGIN_FAIL, detail, userId, "", serviceId, clientIp);
            }
        }
        catch (Exception e) {
            log.error("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            this.loggerService.insertUserLog(LogCode.USER_LOG_LOGIN_FAIL, e.getMessage(), userId, "", serviceId, clientIp);
        }
        response.setResultData(result);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        return response;
    }

    private OpenApiCommonResponse issacwebLogin(String secureSessionId, String issacwebData, String deviceName, String clientIp, EEWinAuthenticationInfo authenticationInfo, HttpServletRequest request) throws Exception {
        String id = "";
        String pw = "";
        String[] setValue = new String[]{"id", "pw"};
        HashMap decodedIssacwebData = new HashMap();
        if (StringUtils.isEmpty((CharSequence)issacwebData)) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ISSACWEB_DATA);
        }
        decodedIssacwebData = this.crypto.getDataDecryptionByIssacweb(issacwebData, setValue);
        id = StringUtil.nullToWhiteSpace((String)((String)decodedIssacwebData.get(setValue[0])));
        pw = StringUtil.nullToWhiteSpace((String)((String)decodedIssacwebData.get(setValue[1])));
        log.debug("id : " + id);
        LoginVO loginVO = new LoginVO(-1L, AuthenticationType.ISSACWEB, clientIp, deviceName, secureSessionId, authenticationInfo.getAuthenticationType1(), authenticationInfo.getAuthenticationType2(), authenticationInfo.getFactor());
        loginVO.setUserId(id);
        loginVO.setUserPw(pw);
        loginVO.setEEWinEmergencyLogin(authenticationInfo.isEmergencyLogin());
        OpenApiCommonResponse response = this.loginProcess(loginVO, secureSessionId, clientIp, authenticationInfo);
        response.setCommand("issacwebLogin");
        return response;
    }

    private OpenApiCommonResponse otpLogin(String secureSessionId, String userId, String otpNumber, String deviceName, String clientIp, EEWinAuthenticationInfo authenticationInfo, HttpServletRequest request) throws Exception {
        LoginVO loginVO = new LoginVO(-1L, AuthenticationType.OTP, clientIp, deviceName, secureSessionId, authenticationInfo.getAuthenticationType1(), authenticationInfo.getAuthenticationType2(), authenticationInfo.getFactor());
        loginVO.setUserId(userId);
        loginVO.setOtpNumber(otpNumber);
        OpenApiCommonResponse response = this.loginProcess(loginVO, secureSessionId, clientIp, authenticationInfo);
        return response;
    }

    private OpenApiCommonResponse uafRequest(String secureSessionId, String userId, String clientIp, EEWinAuthenticationInfo authenticationInfo, HttpServletRequest request) throws Exception {
        secureSessionId = this.sessionHelpService.getSessionId();
        UafRequestAuthResultVO result = this.uafAuthenticationService.requestAuthentication(userId, secureSessionId, -1L, clientIp);
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> resultData = new HashMap<String, String>();
        response.setCommand("uafRequest");
        response.setResultCode(result.getResultCode());
        response.setResultMessage(result.getResultMessage());
        response.setResultEnMessage(MessageUtil.get((String)result.getResultCode(), null, (Locale)Locale.US));
        if (ISignPlusErrorCode.UAF_SERVER_AUTH_PUSH_SUCCESS.getValue().equals(result.getResultCode())) {
            resultData.put("authCode", result.getCode());
            resultData.put("requestId", result.getRequestId());
        }
        response.setResultData(resultData);
        return response;
    }

    private OpenApiCommonResponse iatLogin(String secureSessionId, String userId, String deviceName, String clientIp, EEWinAuthenticationInfo authenticationInfo, HttpServletRequest request) throws Exception {
        LoginVO loginVO = new LoginVO(-1L, AuthenticationType.IAT, clientIp, deviceName, secureSessionId, authenticationInfo.getAuthenticationType1(), authenticationInfo.getAuthenticationType2(), authenticationInfo.getFactor());
        loginVO.setUserId(userId);
        OpenApiCommonResponse response = this.loginProcess(loginVO, secureSessionId, clientIp, authenticationInfo);
        return response;
    }

    private OpenApiCommonResponse uafLogin(String secureSessionId, String userId, String requestId, String deviceName, String clientIp, EEWinAuthenticationInfo authenticationInfo, HttpServletRequest request) throws Exception {
        LoginVO loginVO = new LoginVO(-1L, AuthenticationType.UAF, clientIp, deviceName, secureSessionId, authenticationInfo.getAuthenticationType1(), authenticationInfo.getAuthenticationType2(), authenticationInfo.getFactor());
        loginVO.setUserId(userId);
        loginVO.setRequestId(requestId);
        OpenApiCommonResponse response = this.loginProcess(loginVO, secureSessionId, clientIp, authenticationInfo);
        return response;
    }

    private OpenApiCommonResponse pkiLogin(String secureSessionId, String pkiChallenge, String pkiResponse, String deviceName, String clientIp, EEWinAuthenticationInfo authenticationInfo, HttpServletRequest request) throws Exception {
        LoginVO loginVO = new LoginVO(-1L, AuthenticationType.PKI, clientIp, deviceName, secureSessionId, authenticationInfo.getAuthenticationType1(), authenticationInfo.getAuthenticationType2(), authenticationInfo.getFactor());
        loginVO.setChallenge(pkiChallenge);
        loginVO.setResponse(pkiResponse);
        OpenApiCommonResponse response = this.loginProcess(loginVO, secureSessionId, clientIp, authenticationInfo);
        return response;
    }

    private OpenApiCommonResponse kerberosLogin(String secureSessionId, String userId, String deviceName, String clientIp, EEWinAuthenticationInfo authenticationInfo, HttpServletRequest request) throws Exception {
        LoginVO loginVO = new LoginVO(-1L, AuthenticationType.KERBEROS, clientIp, deviceName, secureSessionId, authenticationInfo.getAuthenticationType1(), authenticationInfo.getAuthenticationType2(), authenticationInfo.getFactor());
        loginVO.setUserId(userId);
        OpenApiCommonResponse response = this.loginProcess(loginVO, secureSessionId, clientIp, authenticationInfo);
        return response;
    }

    private OpenApiCommonResponse loginProcess(LoginVO loginVO, String secureSessionId, String clientIp, EEWinAuthenticationInfo authenticationInfo) throws Exception {
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        String secureToken = "";
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> result = new HashMap<String, String>();
        if (StringUtils.isEmpty((CharSequence)secureSessionId) || loginVO.getAuthType().getType().equals(authenticationInfo.getAuthenticationType1())) {
            secureSessionId = this.sessionHelpService.getSessionId();
        }
        loginVO.setSessionId(secureSessionId);
        try {
            if (AuthenticationType.ISSACWEB.equals((Object)loginVO.getAuthType())) {
                secureToken = this.idpwLoginService.loginProcess(loginVO);
            } else if (AuthenticationType.OTP.equals((Object)loginVO.getAuthType())) {
                secureToken = this.otpLoginService.loginProcess(loginVO);
            } else if (AuthenticationType.UAF.equals((Object)loginVO.getAuthType())) {
                secureToken = this.uafLoginService.loginProcess(loginVO);
            } else if (AuthenticationType.PKI.equals((Object)loginVO.getAuthType())) {
                secureToken = this.pkiLoginService.loginProcess(loginVO);
            } else if (AuthenticationType.KERBEROS.equals((Object)loginVO.getAuthType())) {
                secureToken = this.kerberosLoginService.loginProcess(loginVO);
            } else if (AuthenticationType.IAT.equals((Object)loginVO.getAuthType())) {
                secureToken = this.openApiIatLoginService.loginProcess(loginVO);
            } else {
                throw new ISignPlusException(ISignPlusErrorCode.INVALID_AUTHENTICATION_TYPE);
            }
            log.debug("secureToken : " + secureToken);
            if (AuthenticationType.ISSACWEB.equals((Object)loginVO.getAuthType()) && loginVO.isNotifyChangePassword()) {
                resultCode = ISignPlusErrorCode.NOTIFY_PASSWORD_CHANGE.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
                resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            } else {
                resultCode = ISignPlusErrorCode.SUCCESS.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
                resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            }
            result.put("secureSessionId", loginVO.getSessionId());
            if (StringUtils.isNotEmpty((CharSequence)secureToken)) {
                result.put("secureToken", secureToken);
            }
        }
        catch (ISignPlusException e) {
            if (e.getErrorCode().equals(ISignPlusErrorCode.DUPLICATION_LOGIN_LAST_USER_LOGIN_WARN.getValue())) {
                resultCode = e.getErrorCode();
                resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
                resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
                result.put("secureSessionId", loginVO.getSessionId());
            }
            throw e;
        }
        response.setResultData(result);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        log.debug("secureSessionId : " + secureSessionId);
        return response;
    }
}
