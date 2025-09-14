/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.AcceptLanguage
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.HttpServletRequest
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.v2.otp;

import com.pentasecurity.isignplus.common.util.AcceptLanguage;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.OpenApiValidationProcessService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;
import com.pentasecurity.isignplus.openapi.v2.OpenApiV2UserInfoService;
import com.pentasecurity.isignplus.openapi.v2.otp.OpenApiOtpRegisterService;
import com.pentasecurity.isignplus.openapi.v2.otp.model.OpenApiDurationOtpResponse;
import com.pentasecurity.isignplus.openapi.v2.otp.model.OpenApiOtpRegisterRequest;
import com.pentasecurity.isignplus.openapi.v2.otp.model.OpenApiOtpResponse;
import com.pentasecurity.isignplus.otp.OtpService;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/v2"})
public class OpenApiOtpRegisterController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiOtpRegisterController.class);
    @Autowired
    private OtpService otpService;
    @Autowired
    OpenApiOtpRegisterService openApiOtpRegisterService;
    @Autowired
    private OpenApiValidationProcessService openApiValidationProcessService;
    @Autowired
    private OpenApiV2UserInfoService openApiV2UserInfoService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private UserService userService;

    @RequestMapping(value={"/generateOtpServerKey"}, method={RequestMethod.GET})
    @ResponseBody
    public OpenApiOtpResponse generateOtpServerKey(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage) {
        String resultCode = "";
        String resultMessage = "";
        OpenApiOtpResponse openApiOtpResponse = new OpenApiOtpResponse();
        String serverKey = this.otpService.generateServerKey();
        resultCode = ISignPlusErrorCode.SUCCESS.getValue();
        resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
        openApiOtpResponse.setResultCode(resultCode);
        openApiOtpResponse.setResultMessage(resultMessage);
        openApiOtpResponse.setServerKey(serverKey);
        return openApiOtpResponse;
    }

    @ResponseBody
    @RequestMapping(value={"/registerOtp"}, method={RequestMethod.POST})
    public OpenApiCommonV2Response registerOtp(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody OpenApiOtpRegisterRequest openApiOtpRegisterRequest, HttpServletRequest request) {
        LogCode logCode = LogCode.USER_LOG_OTP_REGISTER_SUCCESS;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String userId = openApiOtpRegisterRequest.getUserId();
        String serverKey = openApiOtpRegisterRequest.getOtpServerKey();
        String clientKey = openApiOtpRegisterRequest.getOtpClientKey();
        String testOtpNumber = openApiOtpRegisterRequest.getTestOtpNumber();
        UserVO userVO = null;
        try {
            if (StringUtil.isEmpty((CharSequence)userId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
            }
            StringBuffer data = new StringBuffer();
            data.append(userId).append(serverKey).append(clientKey).append(testOtpNumber);
            this.openApiValidationProcessService.openApiAuthAndSignatureValidation("", apiKey, signature, data.toString());
            userVO = this.openApiV2UserInfoService.authenticateUserInfo(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), new String[0]);
            }
            String otpKey = this.openApiOtpRegisterService.combineOtpKey(serverKey, clientKey);
            this.openApiOtpRegisterService.verifyTempOtp(otpKey, testOtpNumber);
            this.openApiOtpRegisterService.registerOtp(userVO, otpKey);
            userName = userVO.getNameKor();
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getMessage());
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_OTP_REGISTER_FAIL;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            resultCode = ISignPlusErrorCode.OTP_FAIL_REGIST.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = e.getMessage();
            logCode = LogCode.USER_LOG_OTP_REGISTER_FAIL;
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        OpenApiCommonV2Response openApiCommonV2Response = new OpenApiCommonV2Response();
        openApiCommonV2Response.setResultCode(resultCode);
        openApiCommonV2Response.setResultMessage(resultMessage);
        log.debug("resultResponse : " + openApiCommonV2Response);
        return openApiCommonV2Response;
    }

    @ResponseBody
    @RequestMapping(value={"/registerOtpWithPassword"}, method={RequestMethod.POST})
    public OpenApiCommonV2Response registerOtpWithPassword(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody OpenApiOtpRegisterRequest openApiOtpRegisterRequest, HttpServletRequest request) {
        LogCode logCode = LogCode.USER_LOG_OTP_REGISTER_SUCCESS;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String userId = openApiOtpRegisterRequest.getUserId();
        String userPassword = openApiOtpRegisterRequest.getUserPassword();
        String serverKey = openApiOtpRegisterRequest.getOtpServerKey();
        String clientKey = openApiOtpRegisterRequest.getOtpClientKey();
        String testOtpNumber = openApiOtpRegisterRequest.getTestOtpNumber();
        UserVO userVO = null;
        try {
            if (userId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
            }
            if (userPassword.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW.getValue(), new String[0]);
            }
            userVO = this.openApiV2UserInfoService.authenticateUserInfo(userId, userPassword);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), new String[0]);
            }
            userName = userVO.getNameKor();
            String otpKey = this.openApiOtpRegisterService.combineOtpKey(serverKey, clientKey);
            if (testOtpNumber != null && !testOtpNumber.isEmpty()) {
                this.openApiOtpRegisterService.verifyTempOtp(otpKey, testOtpNumber);
            }
            this.openApiOtpRegisterService.registerOtp(userVO, otpKey);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getMessage());
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_OTP_REGISTER_FAIL;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            resultCode = ISignPlusErrorCode.OTP_FAIL_REGIST.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = e.getMessage();
            logCode = LogCode.USER_LOG_OTP_REGISTER_FAIL;
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        OpenApiCommonV2Response openApiCommonV2Response = new OpenApiCommonV2Response();
        openApiCommonV2Response.setResultCode(resultCode);
        openApiCommonV2Response.setResultMessage(resultMessage);
        log.debug("resultResponse : " + openApiCommonV2Response);
        return openApiCommonV2Response;
    }

    @ResponseBody
    @RequestMapping(value={"/issueDurationOtp"}, method={RequestMethod.POST})
    public OpenApiDurationOtpResponse issueDurationOtp(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody OpenApiOtpRegisterRequest openApiOtpRegisterRequest, HttpServletRequest request) {
        LogCode logCode = LogCode.USER_LOG_OTP_TEMP_NUMBER_RESET_SUCCESS;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String resultTempOtp = "";
        String userId = "";
        try {
            userId = openApiOtpRegisterRequest.getUserId();
            if (userId == null || userId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
            }
            String effectiveTime = openApiOtpRegisterRequest.getEffectiveTime();
            if (effectiveTime == null || effectiveTime.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.OTP_TEMP_EFFECTIVE_TIME_EMPTY.getValue(), new String[0]);
            }
            StringBuffer data = new StringBuffer();
            data.append(userId).append(effectiveTime);
            this.openApiValidationProcessService.openApiAuthAndSignatureValidation("", apiKey, signature, data.toString());
            UserVO userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), new String[0]);
            }
            resultTempOtp = this.openApiOtpRegisterService.generateDurationOtp(userVO, Long.parseLong(effectiveTime));
            if (resultTempOtp == null || resultTempOtp.length() <= 0) {
                resultCode = ISignPlusErrorCode.OTP_FAIL_GENERATE_DURATION_OTP.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            } else {
                resultCode = ISignPlusErrorCode.SUCCESS.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            }
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getMessage());
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_TEMP_NUMBER_RESET_FAIL;
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            resultCode = ISignPlusErrorCode.OTP_FAIL_GENERATE_DURATION_OTP.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_TEMP_NUMBER_RESET_FAIL;
            logDetail = e.getMessage();
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        OpenApiDurationOtpResponse openApiDurationOtpResponse = new OpenApiDurationOtpResponse();
        openApiDurationOtpResponse.setResultCode(resultCode);
        openApiDurationOtpResponse.setResultMessage(resultMessage);
        openApiDurationOtpResponse.setDurationOtp(resultTempOtp);
        log.debug("resultResponse : " + openApiDurationOtpResponse);
        return openApiDurationOtpResponse;
    }
}
