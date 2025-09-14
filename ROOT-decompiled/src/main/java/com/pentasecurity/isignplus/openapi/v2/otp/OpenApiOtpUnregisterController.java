/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.AcceptLanguage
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
import com.pentasecurity.isignplus.openapi.v2.otp.OpenApiOtpUnregisterService;
import com.pentasecurity.isignplus.openapi.v2.otp.model.OpenApiDurationOtpRemoveRequest;
import com.pentasecurity.isignplus.openapi.v2.otp.model.OpenApiOtpUnregisterRequest;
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
public class OpenApiOtpUnregisterController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiOtpUnregisterController.class);
    @Autowired
    OpenApiOtpUnregisterService openApiOtpUnregisterService;
    @Autowired
    private OpenApiValidationProcessService openApiValidationProcessService;
    @Autowired
    private OpenApiV2UserInfoService openApiV2UserInfoService;
    @Autowired
    private UserService userService;
    @Autowired
    private LoggerService loggerService;

    @ResponseBody
    @RequestMapping(value={"/deregisterOtpWithoutPassword"}, method={RequestMethod.POST})
    public OpenApiCommonV2Response deregisterOtpWithoutPassword(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody OpenApiOtpUnregisterRequest openApiOtpUnregisterRequest, HttpServletRequest request) {
        LogCode logCode = LogCode.USER_LOG_OTP_REGISTER_SUCCESS;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String userId = openApiOtpUnregisterRequest.getUserId();
        String userPassword = openApiOtpUnregisterRequest.getUserPassword();
        try {
            if (userId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
            }
            StringBuffer data = new StringBuffer();
            data.append(userId);
            this.openApiValidationProcessService.openApiAuthAndSignatureValidation("", apiKey, signature, data.toString());
            UserVO userVO = this.openApiV2UserInfoService.authenticateUserInfo(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), new String[0]);
            }
            this.openApiOtpUnregisterService.removeOtpUserInfo(userVO.getSid());
            resultCode = ISignPlusErrorCode.OTP_SUCCESS_UNREGISTER_USER_OTP.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_UNREGSITER_SUCCESS;
            logDetail = MessageUtil.get((Integer)logCode.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_UNREGSITER_FAIL;
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OTP_FAIL_UNREGISTER_USER_OTP.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_UNREGSITER_FAIL;
            logDetail = MessageUtil.get((Integer)logCode.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        OpenApiCommonV2Response responseData = new OpenApiCommonV2Response();
        responseData.setResultCode(resultCode);
        responseData.setResultMessage(resultMessage);
        return responseData;
    }

    @ResponseBody
    @RequestMapping(value={"/deregisterOtp"}, method={RequestMethod.POST})
    public OpenApiCommonV2Response deregisterOtp(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody OpenApiOtpUnregisterRequest openApiOtpUnregisterRequest, HttpServletRequest request) {
        LogCode logCode = LogCode.USER_LOG_OTP_REGISTER_SUCCESS;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String userId = openApiOtpUnregisterRequest.getUserId();
        String userPassword = openApiOtpUnregisterRequest.getUserPassword();
        try {
            if (userId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
            }
            if (userPassword.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW.getValue(), new String[0]);
            }
            UserVO userVO = this.openApiV2UserInfoService.authenticateUserInfo(userId, userPassword);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), new String[0]);
            }
            this.openApiOtpUnregisterService.removeOtpUserInfo(userVO.getSid());
            resultCode = ISignPlusErrorCode.OTP_SUCCESS_UNREGISTER_USER_OTP.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_UNREGSITER_SUCCESS;
            logDetail = MessageUtil.get((Integer)logCode.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_UNREGSITER_FAIL;
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OTP_FAIL_UNREGISTER_USER_OTP.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_UNREGSITER_FAIL;
            logDetail = MessageUtil.get((Integer)logCode.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        OpenApiCommonV2Response responseData = new OpenApiCommonV2Response();
        responseData.setResultCode(resultCode);
        responseData.setResultMessage(resultMessage);
        return responseData;
    }

    @ResponseBody
    @RequestMapping(value={"/removeDurationOtp"}, method={RequestMethod.POST})
    public OpenApiCommonV2Response removeDurationOtp(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody OpenApiDurationOtpRemoveRequest openApiDurationOtpRemoveRequest, HttpServletRequest request) {
        LogCode logCode = LogCode.USER_LOG_OTP_DURATION_DEREGISTER_SUCCESS;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String userId = "";
        try {
            userId = openApiDurationOtpRemoveRequest.getUserId();
            if (userId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
            }
            this.openApiValidationProcessService.openApiAuthAndSignatureValidation("", apiKey, signature, userId);
            UserVO userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), new String[0]);
            }
            this.openApiOtpUnregisterService.removeDurationOtpInfo(userVO);
            resultCode = ISignPlusErrorCode.OTP_SUCCESS_UNREGISTER_DURATION_OTP.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getMessage());
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_TEMP_NUMBER_DEREGISTER_FAIL;
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            resultCode = ISignPlusErrorCode.OTP_FAIL_UNREGISTER_DURATION_OTP.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_TEMP_NUMBER_DEREGISTER_FAIL;
            logDetail = MessageUtil.get((Integer)logCode.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        OpenApiCommonV2Response responseData = new OpenApiCommonV2Response();
        responseData.setResultCode(resultCode);
        responseData.setResultMessage(resultMessage);
        return responseData;
    }
}
