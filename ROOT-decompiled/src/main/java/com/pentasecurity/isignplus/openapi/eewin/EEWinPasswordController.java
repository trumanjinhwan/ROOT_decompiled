/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.session.model.ValidSessionType
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpSession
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

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.session.model.ValidSessionType;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.eewin.EEWinService;
import com.pentasecurity.isignplus.eewin.model.EEWinInfo;
import com.pentasecurity.isignplus.externaldb.ExternaldbService;
import com.pentasecurity.isignplus.ldap.LdapService;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.eewin.EEWinPasswordService;
import com.pentasecurity.isignplus.openapi.model.EEWinPasswordRequest;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonResponse;
import com.pentasecurity.isignplus.password.PasswordService;
import com.pentasecurity.isignplus.password.model.PasswordInfoVO;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.user.UserService;
import java.util.HashMap;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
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
@RequestMapping(value={"/openapi/eewin/password"})
public class EEWinPasswordController {
    private static final Logger log = LoggerFactory.getLogger(EEWinPasswordController.class);
    @Autowired
    private EEWinPasswordService eeWinPasswordService;
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private EEWinService eeWinService;
    @Autowired
    private IssacWebCrypto crypto;
    @Autowired
    private LdapService ldapUserService;
    @Autowired
    private ExternaldbService externaldbUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionService sessionService;

    @RequestMapping(value={"/getInfo"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse getPasswordInfo(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody EEWinPasswordRequest passwordRequest, HttpServletRequest request, HttpSession session) {
        HashMap<String, String> resultData = new HashMap<String, String>();
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        response.setCommand("passwordInfoGet");
        String resultMessage = "";
        String resultEnMessage = "";
        String resultCode = "";
        String userId = "";
        String userName = "";
        Long agentId = -1L;
        String clientIp = passwordRequest.getClientIP();
        try {
            boolean eeWinLicense = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_B);
            log.debug("eeWinLicense : " + eeWinLicense);
            if (!eeWinLicense) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_LICENSE.getValue(), LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY.getLogCode(), new String[0]);
            }
            log.debug("EeWinId : " + passwordRequest.getEeWinId());
            if (StringUtils.isEmpty((CharSequence)passwordRequest.getEeWinId())) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NO_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            EEWinInfo eeWinInfo = this.eeWinService.findEEWinInfo(passwordRequest.getEeWinId());
            if (eeWinInfo == null) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)passwordRequest.getIssacwebdata())) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ISSACWEB_DATA.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            String[] setValue = new String[]{"userId"};
            HashMap decodedIssacwebData = this.crypto.getDataDecryptionByIssacweb(passwordRequest.getIssacwebdata(), setValue);
            userId = (String)decodedIssacwebData.get(setValue[0]);
            if (StringUtils.isEmpty((CharSequence)userId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)passwordRequest.getClientIP())) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_CLIENT_IP.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            log.debug("userId : " + userId);
            Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
            UserVO userVO = this.findUserInfo(userId, databaseMode);
            userName = userVO.getNameKor();
            PasswordInfoVO passwordInfoVO = this.findPasswordInfoVO(userVO, databaseMode);
            this.eeWinPasswordService.isValidAccountAndPasswordStatus(userVO, passwordInfoVO, databaseMode);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            this.loggerService.insertUserLog(LogCode.USER_LOG_EE_WIN_PASSWORD_GET_INFO_SUCCESS, "", userId, userName, agentId, clientIp);
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            if (e.getLogCode() != null) {
                String detail = MessageUtil.get((Integer)e.getLogCode());
                this.loggerService.insertUserLog(LogCode.USER_LOG_EE_WIN_PASSWORD_GET_INFO_FAIL, detail, userId, userName, agentId, clientIp);
            }
        }
        catch (Exception e) {
            log.error("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            this.loggerService.insertUserLog(LogCode.USER_LOG_EE_WIN_PASSWORD_GET_INFO_FAIL, e.getMessage(), userId, userName, agentId, clientIp);
        }
        response.setResultData(resultData);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        return response;
    }

    @RequestMapping(value={"/change"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse changePassword(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody EEWinPasswordRequest passwordRequest, HttpServletRequest request) {
        HashMap<String, String> resultData = new HashMap<String, String>();
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        String resultMessage = "";
        String resultEnMessage = "";
        String resultCode = "";
        String userId = "";
        String userName = "";
        String oldPassword = "";
        String newPassword = "";
        String clientIp = passwordRequest.getClientIP();
        Long agentId = -1L;
        try {
            boolean eeWinLicense = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_B);
            log.debug("eeWinLicense : " + eeWinLicense);
            if (!eeWinLicense) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_LICENSE.getValue(), LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY.getLogCode(), new String[0]);
            }
            log.debug("EeWinId : " + passwordRequest.getEeWinId());
            if (StringUtils.isEmpty((CharSequence)passwordRequest.getEeWinId())) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NO_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            EEWinInfo eeWinInfo = this.eeWinService.findEEWinInfo(passwordRequest.getEeWinId());
            if (eeWinInfo == null) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)passwordRequest.getIssacwebdata())) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ISSACWEB_DATA.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            String[] setValue = new String[]{"userId", "oldPassword", "newPassword"};
            HashMap decodedIssacwebData = this.crypto.getDataDecryptionByIssacweb(passwordRequest.getIssacwebdata(), setValue);
            userId = (String)decodedIssacwebData.get(setValue[0]);
            oldPassword = (String)decodedIssacwebData.get(setValue[1]);
            newPassword = (String)decodedIssacwebData.get(setValue[2]);
            if (StringUtils.isEmpty((CharSequence)userId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)oldPassword)) {
                throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_NO_INPUT_NOW.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)newPassword)) {
                throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_NO_INPUT_NEW.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)passwordRequest.getClientIP())) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_CLIENT_IP.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            log.debug("userId : " + userId);
            Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
            UserVO userVO = this.findUserInfo(userId, databaseMode);
            userName = userVO.getNameKor();
            this.eeWinPasswordService.changePassword(userVO, oldPassword, newPassword);
            resultCode = ISignPlusErrorCode.PASSWORD_CHANGE_SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            this.loggerService.insertUserLog(LogCode.USER_LOG_USER_PASSWORD_CHANGE_SUCCESS, "", userId, userName, agentId, clientIp);
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            if (e.getLogCode() != null) {
                String detail = MessageUtil.get((Integer)e.getLogCode());
                this.loggerService.insertUserLog(LogCode.USER_LOG_USER_PASSWORD_CHANGE_FAIL, detail, userId, userName, agentId, clientIp);
            }
        }
        catch (Exception e) {
            log.error("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            this.loggerService.insertUserLog(LogCode.USER_LOG_USER_PASSWORD_CHANGE_FAIL, e.getMessage(), userId, userName, agentId, clientIp);
        }
        response.setCommand("passwordChange");
        response.setResultData(resultData);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        return response;
    }

    @RequestMapping(value={"/set"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse setPassword(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody EEWinPasswordRequest passwordRequest, HttpServletRequest request) {
        HashMap<String, String> resultData = new HashMap<String, String>();
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        String resultMessage = "";
        String resultEnMessage = "";
        String resultCode = "";
        String userId = "";
        String userName = "";
        String newPassword = "";
        String clientIp = passwordRequest.getClientIP();
        Long agentId = -1L;
        try {
            boolean eeWinLicense = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_B);
            log.debug("eeWinLicense : " + eeWinLicense);
            if (!eeWinLicense) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_LICENSE.getValue(), LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY.getLogCode(), new String[0]);
            }
            log.debug("EeWinId : " + passwordRequest.getEeWinId());
            if (StringUtils.isEmpty((CharSequence)passwordRequest.getEeWinId())) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NO_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            EEWinInfo eeWinInfo = this.eeWinService.findEEWinInfo(passwordRequest.getEeWinId());
            if (eeWinInfo == null) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)passwordRequest.getIssacwebdata())) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ISSACWEB_DATA.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            String[] setValue = new String[]{"userId", "newPassword"};
            HashMap decodedIssacwebData = this.crypto.getDataDecryptionByIssacweb(passwordRequest.getIssacwebdata(), setValue);
            userId = (String)decodedIssacwebData.get(setValue[0]);
            newPassword = (String)decodedIssacwebData.get(setValue[1]);
            if (StringUtils.isEmpty((CharSequence)userId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)newPassword)) {
                throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_NO_INPUT_NEW.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)passwordRequest.getClientIP())) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_CLIENT_IP.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)passwordRequest.getSecureSessionId())) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_SECURE_SESSION_ID.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            SessionVO sessionVO = this.sessionService.findSessionBySessionId(passwordRequest.getSecureSessionId());
            if (sessionVO == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession()) || StringUtils.isEmpty((CharSequence)sessionVO.getAuthorizedAuthTypes())) {
                throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_NO_AUTH.getValue(), LogCode.USER_LOG_USER_PASSWORD_INIT_NO_AUTH.getLogCode(), new String[0]);
            }
            log.debug("userId : " + userId);
            Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
            UserVO userVO = this.findUserInfo(userId, databaseMode);
            userName = userVO.getNameKor();
            this.eeWinPasswordService.setPassword(userVO, newPassword);
            resultCode = ISignPlusErrorCode.PASSWORD_CHANGE_SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            resultData.put("password", this.crypto.hash(newPassword));
            this.loggerService.insertUserLog(LogCode.USER_LOG_PASSWORD_SET_SUCCESS, "", userId, userName, agentId, clientIp);
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            if (e.getLogCode() != null) {
                String detail = MessageUtil.get((Integer)e.getLogCode());
                this.loggerService.insertUserLog(LogCode.USER_LOG_PASSWORD_SET_FAIL, detail, userId, userName, agentId, clientIp);
            }
        }
        catch (Exception e) {
            log.error("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            this.loggerService.insertUserLog(LogCode.USER_LOG_PASSWORD_SET_FAIL, e.getMessage(), userId, userName, agentId, clientIp);
        }
        response.setCommand("passwordSet");
        response.setResultData(resultData);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        return response;
    }

    private UserVO findUserInfo(String userId, Integer databaseMode) {
        UserVO userVO = null;
        UserVO tempVO = this.userService.findUserById(userId);
        if (databaseMode == 0 || databaseMode == 3) {
            userVO = tempVO;
        } else {
            if (databaseMode == 1 || databaseMode == 4) {
                userVO = this.externaldbUserService.findUser(userId);
            } else if (databaseMode == 2) {
                userVO = this.ldapUserService.findUser(userId);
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
        if (userVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
        }
        return userVO;
    }

    private PasswordInfoVO findPasswordInfoVO(UserVO userVO, Integer databaseMode) {
        PasswordInfoVO passwordInfoVO = this.passwordService.findPasswordInfoById(userVO.getId());
        if (passwordInfoVO == null) {
            if (databaseMode == 0 || databaseMode == 3) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_PASSWORD_HISTORY.getValue(), LogCode.USER_LOG_LOGIN_USER_PASSWORD_HISTORY_EMPTY.getLogCode(), new String[0]);
            }
            long userSid = this.userService.insertUserForExternalDb(userVO);
            this.passwordService.insertPasswordInfoForExternalDb(userSid);
            this.userService.insertOtpInfoForExternalDb(userSid);
            passwordInfoVO = this.passwordService.findPasswordInfoBySid(userSid);
        }
        return passwordInfoVO;
    }
}
