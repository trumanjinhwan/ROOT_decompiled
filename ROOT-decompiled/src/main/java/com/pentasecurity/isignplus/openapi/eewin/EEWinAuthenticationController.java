/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  javax.servlet.http.HttpServletRequest
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.eewin;

import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonResponse;
import com.pentasecurity.isignplus.openapi.model.authentication.EEWinGenerateServerKeyResponse;
import com.pentasecurity.isignplus.openapi.model.authentication.EEWinVerifyIdPwRequest;
import com.pentasecurity.isignplus.openapi.model.authentication.EEWinVerifyOtpNumberRequest;
import com.pentasecurity.isignplus.otp.OtpService;
import com.pentasecurity.isignplus.registauthentication.RegistAuthenticationUserService;
import java.util.Date;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/eewin/authentication"})
public class EEWinAuthenticationController {
    private static final Logger log = LoggerFactory.getLogger(EEWinAuthenticationController.class);
    @Autowired
    private RegistAuthenticationUserService registAuthenticationUserService;
    @Autowired
    private OtpService otpService;

    @ResponseBody
    @RequestMapping(value={"/generateServerKey"}, method={RequestMethod.POST})
    public EEWinGenerateServerKeyResponse generateServerKey() {
        String command = "generateServerKey";
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        String serverKey = "";
        try {
            serverKey = this.otpService.generateServerKey();
            log.debug("generateServerKey : " + serverKey);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.OTP_FAIL_GENERATE_SERVER_KEY.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
        }
        EEWinGenerateServerKeyResponse response = new EEWinGenerateServerKeyResponse();
        response.setCommand(command);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        response.setServerKey(serverKey);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/verifyIdPw"}, method={RequestMethod.POST})
    public OpenApiCommonResponse verifyIdPw(@RequestBody EEWinVerifyIdPwRequest eeWinVerifyIdPwRequest, HttpServletRequest request) {
        String command = "verifyIdPw";
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        log.debug("userId : " + eeWinVerifyIdPwRequest.getUserId());
        try {
            if (StringUtil.isEmpty((CharSequence)eeWinVerifyIdPwRequest.getUserId())) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            if (StringUtil.isEmpty((CharSequence)eeWinVerifyIdPwRequest.getUserPw())) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            this.registAuthenticationUserService.verifyUser(eeWinVerifyIdPwRequest.getUserId(), eeWinVerifyIdPwRequest.getUserPw());
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
        }
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        response.setCommand(command);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/verifyOtpNumber"}, method={RequestMethod.POST})
    public OpenApiCommonResponse verifyOtpNumber(@RequestBody EEWinVerifyOtpNumberRequest eeWinVerifyOtpNumberRequest) {
        String command = "verifyOtpNumber";
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        log.debug("serverKey : " + eeWinVerifyOtpNumberRequest.getServerKey());
        log.debug("clientKey : " + eeWinVerifyOtpNumberRequest.getClientKey());
        log.debug("otpNumber : " + eeWinVerifyOtpNumberRequest.getOtpNumber());
        log.debug("now : " + new Date());
        try {
            if (eeWinVerifyOtpNumberRequest.getOtpNumber().indexOf(32) > -1) {
                eeWinVerifyOtpNumberRequest.setOtpNumber(eeWinVerifyOtpNumberRequest.getOtpNumber().replace(" ", ""));
            }
            String otpKey = this.otpService.combineOtpKey(eeWinVerifyOtpNumberRequest.getServerKey(), eeWinVerifyOtpNumberRequest.getClientKey());
            log.debug("otpKey : " + otpKey);
            boolean isValidOtpNumber = this.otpService.verifyOtpNumber(otpKey, 0L, eeWinVerifyOtpNumberRequest.getOtpNumber());
            log.debug("isValidOtpNumber : " + isValidOtpNumber);
            if (isValidOtpNumber) {
                resultCode = ISignPlusErrorCode.OTP_SUCCESS_VERIFY_OTP_NUMBER.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
                resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            } else {
                resultCode = ISignPlusErrorCode.OTP_INVALID_OTP_NUMBER.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
                resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            }
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.OTP_FAIL_VERIFY_OTP_NUMBER.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
        }
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        response.setCommand(command);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        return response;
    }
}
