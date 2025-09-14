/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafUserStatus
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.HttpServletRequest
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.eewin;

import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO;
import com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData;
import com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafUserStatus;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonResponse;
import com.pentasecurity.isignplus.openapi.model.authentication.EEWinGetUafRegResultRequest;
import com.pentasecurity.isignplus.openapi.model.registration.EEWinRegistrationOtpRequest;
import com.pentasecurity.isignplus.openapi.model.registration.EEWinRegistrationPkiRequest;
import com.pentasecurity.isignplus.openapi.model.registration.EEWinRegistrationUafRequest;
import com.pentasecurity.isignplus.openapi.model.registration.EEWinRegistrationUafResponse;
import com.pentasecurity.isignplus.otp.OtpService;
import com.pentasecurity.isignplus.pki.PkiService;
import com.pentasecurity.isignplus.registauthentication.RegistAuthenticationUserService;
import com.pentasecurity.isignplus.uaf.UafServerService;
import com.pentasecurity.isignplus.uaf.UafService;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/eewin/registration"})
public class EEWinRegistrationController {
    private static final Logger log = LoggerFactory.getLogger(EEWinRegistrationController.class);
    @Autowired
    private OtpService otpService;
    @Autowired
    private PkiService pkiService;
    @Autowired
    private UafService uafService;
    @Autowired
    private RegistAuthenticationUserService registAuthenticationUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private UafServerService uafServerService;
    @Autowired
    private LoggerService loggerService;

    @ResponseBody
    @RequestMapping(value={"/otp"}, method={RequestMethod.POST})
    public OpenApiCommonResponse registerOtp(@RequestBody EEWinRegistrationOtpRequest eeWinRegistrationOtpRequest, HttpServletRequest request) {
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String command = "registrationOtp";
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        String userName = "";
        String logDetail = "";
        LogCode logCode = LogCode.USER_LOG_OTP_REGISTER_SUCCESS;
        log.debug("serverKey : " + eeWinRegistrationOtpRequest.getServerKey());
        log.debug("clientKey : " + eeWinRegistrationOtpRequest.getClientKey());
        log.debug("userId : " + eeWinRegistrationOtpRequest.getUserId());
        try {
            if (StringUtils.isEmpty((CharSequence)eeWinRegistrationOtpRequest.getUserId())) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)eeWinRegistrationOtpRequest.getUserPw())) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            String otpKey = this.otpService.combineOtpKey(eeWinRegistrationOtpRequest.getServerKey(), eeWinRegistrationOtpRequest.getClientKey());
            log.debug("otpKey : " + otpKey);
            UserVO userVO = this.registAuthenticationUserService.verifyUser(eeWinRegistrationOtpRequest.getUserId(), eeWinRegistrationOtpRequest.getUserPw());
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), new String[0]);
            }
            userName = userVO.getNameKor();
            this.otpService.registOtp(userVO.getSid(), otpKey);
            resultCode = ISignPlusErrorCode.OTP_SUCCESS_REGIST.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
        }
        catch (ISignPlusException e) {
            e.printStackTrace();
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            logCode = LogCode.USER_LOG_OTP_REGISTER_FAIL;
            logDetail = resultMessage;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.OTP_FAIL_REGIST.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            logCode = LogCode.USER_LOG_OTP_REGISTER_FAIL;
            logDetail = e.getMessage();
        }
        this.loggerService.insertUserLog(logCode, logDetail, eeWinRegistrationOtpRequest.getUserId(), userName, -1L, clientIp);
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        response.setCommand(command);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/pki"}, method={RequestMethod.POST})
    public OpenApiCommonResponse registerPki(HttpServletRequest request, @RequestBody EEWinRegistrationPkiRequest eeWinRegistrationPkiRequest) {
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String command = "registrationPki";
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        String userName = "";
        String logDetail = "";
        LogCode logCode = LogCode.USER_LOG_CERTIFICATION_REGISTER_SUCCESS;
        log.debug("challenge : " + eeWinRegistrationPkiRequest.getChallenge());
        log.debug("response : " + eeWinRegistrationPkiRequest.getResponse());
        log.debug("clientIP : " + clientIp);
        try {
            if (StringUtils.isEmpty((CharSequence)eeWinRegistrationPkiRequest.getUserId())) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)eeWinRegistrationPkiRequest.getUserPw())) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            UserVO userVO = this.registAuthenticationUserService.verifyUser(eeWinRegistrationPkiRequest.getUserId(), eeWinRegistrationPkiRequest.getUserPw());
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
            }
            userName = userVO.getNameKor();
            this.pkiService.registerPkiInfo(userVO.getSid(), eeWinRegistrationPkiRequest.getUserId(), eeWinRegistrationPkiRequest.getChallenge(), eeWinRegistrationPkiRequest.getResponse());
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            UserVO dnInfo = this.userService.findUserById(eeWinRegistrationPkiRequest.getUserId());
            logDetail = MessageUtil.get((String)"PKI\ub4f1\ub85d_\uc778\uc99d\uc11cDN", null, (Locale)LocaleContextHolder.getLocale()) + " : " + dnInfo.getPkiDn();
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getMessage());
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_CERTIFICATION_REGISTER_FAIL;
            if (LogCode.USER_LOG_LOGIN_USER_PKI_CERT_VERIFY_FAIL.getLogCode().equals(e.getLogCode())) {
                for (int i = 0; i < e.getArgs().length; ++i) {
                    resultMessage = resultMessage + e.getArgs()[i];
                    logDetail = logDetail + e.getArgs()[i];
                }
            } else if (LogCode.USER_LOG_LOGIN_USER_PKI_CERT_CTL_VERIFY_FAIL.getLogCode().equals(e.getLogCode())) {
                for (int i = 0; i < e.getArgs().length; ++i) {
                    logDetail = logDetail + e.getArgs()[i];
                }
            }
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.PKI_REGISTER_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            logDetail = e.getMessage();
            logCode = LogCode.USER_LOG_CERTIFICATION_REGISTER_FAIL;
        }
        this.loggerService.insertUserLog(logCode, logDetail, eeWinRegistrationPkiRequest.getUserId(), userName, -1L, clientIp);
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        response.setCommand(command);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        log.debug("resultResponse : " + response);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/uaf"}, method={RequestMethod.POST})
    public EEWinRegistrationUafResponse requestUafReg(HttpServletRequest request, @RequestBody EEWinRegistrationUafRequest eeWinRegistrationUafRequest) {
        LogCode logCode;
        String logDetail;
        String clientIp;
        String requestId;
        String userName;
        String resultEnMessage;
        String resultMessage;
        String resultCode;
        String command;
        EEWinRegistrationUafResponse response;
        block9: {
            response = new EEWinRegistrationUafResponse();
            command = "registrationUaf";
            resultCode = "";
            resultMessage = "";
            resultEnMessage = "";
            userName = "";
            requestId = "";
            clientIp = Utility.getClientIP((HttpServletRequest)request);
            logDetail = "";
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_SUCCESS;
            try {
                if (StringUtils.isEmpty((CharSequence)eeWinRegistrationUafRequest.getUserId())) {
                    throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
                }
                if (StringUtils.isEmpty((CharSequence)eeWinRegistrationUafRequest.getUserPw())) {
                    throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
                }
                UserVO userVO = this.registAuthenticationUserService.verifyUser(eeWinRegistrationUafRequest.getUserId(), eeWinRegistrationUafRequest.getUserPw());
                if (userVO == null) {
                    throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
                }
                userName = userVO.getNameKor();
                UafUserStatus regStatus = this.uafServerService.getUafUserStatus(eeWinRegistrationUafRequest.getUserId());
                if (UafUserStatus.DEVICE_REGISTRATION_REQUIRED.equals((Object)regStatus)) {
                    requestId = this.uafService.generatorRequestId();
                    UafDeviceRegResponseVO uafDeviceRegResponseVO = this.uafServerService.requestUafDeviceReg(eeWinRegistrationUafRequest.getUserId(), requestId);
                    response.setAuthCode(uafDeviceRegResponseVO.getAuthCode());
                    response.setQrCode(uafDeviceRegResponseVO.getQrCode());
                    response.setUri(uafDeviceRegResponseVO.getUri());
                    resultCode = ISignPlusErrorCode.UAF_SERVER_DEVICE_REG_REQUEST_SUCCESS.getValue();
                    resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
                    resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
                    logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_DEVICE_REGISTRATION.getLogCode());
                    break block9;
                }
                if (UafUserStatus.UAF_REGISTRATION_REQUIRED.equals((Object)regStatus)) {
                    requestId = this.uafService.generatorRequestId();
                    this.uafServerService.pushUaf(UafPushRequestData.OpType.Reg, eeWinRegistrationUafRequest.getUserId(), requestId, "", UafAuthTypeVO.Auth_General);
                    resultCode = ISignPlusErrorCode.UAF_SERVER_UAF_REG_REQUEST_SUCCESS.getValue();
                    resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
                    resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
                    logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_FIDO_REGISTRATION.getLogCode());
                    break block9;
                }
                throw new ISignPlusException(ISignPlusErrorCode.UAF_REGISTERED_USER_FAIL, LogCode.USER_LOG_UAF_EXIST, new String[0]);
            }
            catch (ISignPlusException e) {
                resultCode = e.getErrorCode();
                resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
                resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
                log.debug("ISignPlusException : " + resultMessage);
                if (e.getLogCode() != null) {
                    logDetail = MessageUtil.get((Integer)e.getLogCode());
                }
                logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_FAIL;
            }
            catch (Exception e) {
                log.debug("Exception : " + e.getMessage());
                e.printStackTrace();
                resultCode = ISignPlusErrorCode.UAF_REGISTER_FAIL.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
                resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
                logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_FAIL;
                logDetail = e.getMessage();
            }
        }
        this.loggerService.insertUserLog(logCode, logDetail, eeWinRegistrationUafRequest.getUserId(), userName, -1L, clientIp);
        response.setCommand(command);
        response.setRequestId(requestId);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/getUafRegResult"}, method={RequestMethod.POST})
    public OpenApiCommonResponse getUafRegResult(HttpServletRequest request, @RequestBody EEWinGetUafRegResultRequest eeWinGetUafRegResultRequest) {
        String command = "getUafRegResult";
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        String userName = "";
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        LogCode logCode = LogCode.USER_LOG_UAF_REGISTRATION_CHECK_SUCCESS;
        String logDetail = "";
        try {
            UserVO userVO = this.userService.findUserById(eeWinGetUafRegResultRequest.getUserId());
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
            }
            userName = userVO.getNameKor();
            this.uafServerService.getUafResult(UafResultResponseVO.OpType.UAF_REG, eeWinGetUafRegResultRequest.getUserId(), eeWinGetUafRegResultRequest.getRequestId());
            resultCode = ISignPlusErrorCode.UAF_SERVER_RESULT_REG_COMPLETE.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_REGISTRATION.getLogCode());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_CHECK_FAIL;
            if (e.getLogCode() != null) {
                logDetail = MessageUtil.get((Integer)e.getLogCode());
            }
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.UAF_REGISTER_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_CHECK_FAIL;
            logDetail = e.getMessage();
        }
        this.loggerService.insertUserLog(logCode, logDetail, eeWinGetUafRegResultRequest.getUserId(), userName, -1L, clientIp);
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        response.setCommand(command);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        return response;
    }
}
