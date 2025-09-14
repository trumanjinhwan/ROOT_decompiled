/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  javax.servlet.http.HttpServletRequest
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.eewin;

import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.eewin.EEWinService;
import com.pentasecurity.isignplus.eewin.model.EEWinAuthenticationInfo;
import com.pentasecurity.isignplus.eewin.model.EEWinInfo;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.eewin.EEWinLoginService;
import com.pentasecurity.isignplus.openapi.model.EEWinAuthenticationRequest;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonResponse;
import java.util.HashMap;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/eewin/authentication"})
public class EEWinLoginController {
    private static final Logger log = LoggerFactory.getLogger(EEWinLoginController.class);
    @Autowired
    private EEWinLoginService eeWinLoginService;
    @Autowired
    private EEWinService eeWinService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;

    @RequestMapping(value={"/login"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse login(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody EEWinAuthenticationRequest authenticationRequest, HttpServletRequest request) {
        return this.loginProcess(authenticationRequest, userAgent, request);
    }

    @RequestMapping(value={"/login/kerberos"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse kerberosLogin(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody EEWinAuthenticationRequest authenticationRequest, HttpServletRequest request) {
        authenticationRequest.setCommand("kerberosLogin");
        return this.loginProcess(authenticationRequest, userAgent, request);
    }

    private OpenApiCommonResponse loginProcess(EEWinAuthenticationRequest authenticationRequest, String userAgent, HttpServletRequest request) {
        String command = authenticationRequest.getCommand();
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> resultData = new HashMap<String, String>();
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        Long authId = 0L;
        String clientIp = authenticationRequest.getClientIP();
        EEWinAuthenticationInfo authenticationInfo = null;
        try {
            boolean eeWinLicense = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_B);
            log.debug("eeWinLicense : " + eeWinLicense);
            if (!eeWinLicense) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_LICENSE, LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY, new String[0]);
            }
            log.debug("command : " + command);
            log.debug("AuthenticationId : " + authenticationRequest.getAuthenticationId());
            log.debug("eeWinId : " + authenticationRequest.getEeWinId());
            if ("issacwebLogin".equalsIgnoreCase(command)) {
                if (!this.configService.getBoolean(ISignPlusConfigKey.LICENSE_IDPW_B)) {
                    throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_LICENSE_AUTHENTICATION_TYPE, LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY, new String[0]);
                }
            } else if ("pkiLogin".equalsIgnoreCase(command)) {
                if (!this.configService.getBoolean(ISignPlusConfigKey.LICENSE_PKI_B)) {
                    throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_LICENSE_AUTHENTICATION_TYPE, LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY, new String[0]);
                }
            } else if ("otpLogin".equalsIgnoreCase(command)) {
                if (!this.configService.getBoolean(ISignPlusConfigKey.LICENSE_OTP_B)) {
                    throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_LICENSE_AUTHENTICATION_TYPE, LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY, new String[0]);
                }
            } else if ("uafRequest".equalsIgnoreCase(command)) {
                if (!this.configService.getBoolean(ISignPlusConfigKey.LICENSE_FIDO_UAF_B)) {
                    throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_LICENSE_AUTHENTICATION_TYPE, LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY, new String[0]);
                }
            } else if ("uafLogin".equalsIgnoreCase(command)) {
                if (!this.configService.getBoolean(ISignPlusConfigKey.LICENSE_FIDO_UAF_B)) {
                    throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_LICENSE_AUTHENTICATION_TYPE, LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY, new String[0]);
                }
            } else if ("kerberosLogin".equalsIgnoreCase(command)) {
                if (!this.configService.getBoolean(ISignPlusConfigKey.LICENSE_KERBEROS_B)) {
                    throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_APPLY_LICENSE_AUTHENTICATION_TYPE, LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY, new String[0]);
                }
            } else {
                throw new ISignPlusException(ISignPlusErrorCode.INVALID_AUTHENTICATION_TYPE, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)authenticationRequest.getAuthenticationId())) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_AUTHENTICATION_ID_DOES_NOT_EXIST, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            try {
                authId = Long.parseLong(authenticationRequest.getAuthenticationId());
            }
            catch (Exception e) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_AUTHENTICATION_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtil.isEmpty((CharSequence)clientIp)) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_CLIENT_IP, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtil.isNotEmpty((CharSequence)authenticationRequest.getIsDuplicationLoginPass()) && StringUtil.isEmpty((CharSequence)authenticationRequest.getSecureSessionId())) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_SECURE_SESSION_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            authenticationInfo = this.eeWinService.findEnableEEWinAuthentication(authId);
            if (authenticationInfo == null) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_AUTHENTICATION_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)authenticationRequest.getEeWinId())) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NO_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            EEWinInfo eeWinInfo = this.eeWinService.findEEWinInfo(authenticationRequest.getEeWinId());
            if (eeWinInfo == null) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            if (e.getLogCode() != null) {
                String detail = MessageUtil.get((Integer)e.getLogCode());
                this.loggerService.insertUserLog(LogCode.USER_LOG_AUTH_FAIL, detail, "", "", -1L, clientIp);
            }
            response.setCommand(command);
            response.setResultData(resultData);
            response.setResultCode(resultCode);
            response.setResultMessage(resultMessage);
            response.setResultEnMessage(resultEnMessage);
            return response;
        }
        catch (Exception e) {
            log.error("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            this.loggerService.insertUserLog(LogCode.USER_LOG_AUTH_FAIL, e.getMessage(), "", "", -1L, clientIp);
            response.setCommand(command);
            response.setResultData(resultData);
            response.setResultCode(resultCode);
            response.setResultMessage(resultMessage);
            response.setResultEnMessage(resultEnMessage);
            return response;
        }
        try {
            response = this.eeWinLoginService.login(authenticationRequest, authenticationInfo, userAgent, request);
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            response.setCommand(command);
            response.setResultData(resultData);
            response.setResultCode(resultCode);
            response.setResultMessage(resultMessage);
            response.setResultEnMessage(resultEnMessage);
        }
        catch (Exception e) {
            log.error("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            response.setCommand(command);
            response.setResultData(resultData);
            response.setResultCode(resultCode);
            response.setResultMessage(resultMessage);
            response.setResultEnMessage(resultEnMessage);
        }
        return response;
    }

    @RequestMapping(value={"/logout"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse logout(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody EEWinAuthenticationRequest authenticationRequest, HttpServletRequest request) {
        String command = "logout";
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> resultData = new HashMap<String, String>();
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        try {
            response = this.eeWinLoginService.logout(authenticationRequest.getSecureSessionId(), authenticationRequest.getEeWinId(), authenticationRequest.getClientIP(), request);
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            response.setCommand(command);
            response.setResultData(resultData);
            response.setResultCode(resultCode);
            response.setResultMessage(resultMessage);
            response.setResultEnMessage(resultEnMessage);
        }
        catch (Exception e) {
            log.error("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            response.setCommand(command);
            response.setResultData(resultData);
            response.setResultCode(resultCode);
            response.setResultMessage(resultMessage);
            response.setResultEnMessage(resultEnMessage);
        }
        return response;
    }
}
