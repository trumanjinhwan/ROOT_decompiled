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
 *  com.pentasecurity.isignplus.core.uaf.model.UafServerPushResultVO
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
import com.pentasecurity.isignplus.core.uaf.model.UafServerPushResultVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;
import com.pentasecurity.isignplus.openapi.v2.otp.OpenApiOtpAuthenticateService;
import com.pentasecurity.isignplus.openapi.v2.otp.model.OpenApiOtpAuthenticateRequest;
import com.pentasecurity.isignplus.openapi.v2.otp.model.OpenApiOtpUnlockRequest;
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
public class OpenApiOtpAuthenticateController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiOtpAuthenticateController.class);
    @Autowired
    OpenApiOtpAuthenticateService openApiOtpAuthenticateService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private UserService userService;

    @RequestMapping(value={"/authenticateOtp"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonV2Response authenticateOtp(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestBody OpenApiOtpAuthenticateRequest openApiOtpAuthenticateRequest, HttpServletRequest request) {
        LogCode logCode = null;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String userId = "";
        String userName = "";
        UserVO userVO = this.userService.findUserForOtpById(openApiOtpAuthenticateRequest.getUserId());
        try {
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
            }
            userId = userVO.getId();
            userName = userVO.getNameKor();
            this.openApiOtpAuthenticateService.verify(openApiOtpAuthenticateRequest.getUserId(), openApiOtpAuthenticateRequest.getOtpNumber());
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_AUTH_OTP_SUCCESS;
            logDetail = "";
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            log.debug("ISignPlusException /openapi/v2/otpauthenticate detail : ", (Object)resultMessage);
            logCode = LogCode.USER_LOG_AUTH_FAIL;
            logDetail = MessageUtil.get((String)resultCode, (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OTP_FAIL_VERIFY_OTP_NUMBER.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            log.debug("Exception /openapi/v2/otpauthenticate detail : ", (Object)resultMessage);
            logCode = LogCode.USER_LOG_AUTH_FAIL;
            logDetail = e.getMessage();
        }
        log.debug("/openapi/v2/otpauthenticate code : " + resultCode);
        log.debug("/openapi/v2/otpauthenticate message : " + resultMessage);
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
        return openApiCommonV2Response;
    }

    @RequestMapping(value={"/unlockOtp"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonV2Response unlockOtp(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestBody OpenApiOtpUnlockRequest openApiOtpUnlockRequest, HttpServletRequest request) {
        LogCode logCode = null;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String userId = "";
        String userName = "";
        UserVO userVO = this.userService.findUserForOtpById(openApiOtpUnlockRequest.getUserId());
        try {
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
            }
            userId = userVO.getId();
            userName = userVO.getNameKor();
            this.openApiOtpAuthenticateService.unlockOtp(userId);
            resultCode = ISignPlusErrorCode.OTP_SUCCESS_UNLOCK.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_UNLOCK_SUCCESS;
            logDetail = "";
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_UNLOCK_FAIL;
            logDetail = MessageUtil.get((String)resultCode, (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OTP_FAIL_UNLOCK.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_OTP_UNLOCK_FAIL;
            logDetail = e.getMessage();
        }
        log.debug("/openapi/v2/otpauthenticate code : " + resultCode);
        log.debug("/openapi/v2/otpauthenticate message : " + resultMessage);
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
        return openApiCommonV2Response;
    }

    @RequestMapping(value={"/sendOtpPushToUser"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonV2Response sendOtpPushToUser(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestBody OpenApiOtpAuthenticateRequest openApiOtpAuthenticateRequest, HttpServletRequest request) {
        LogCode logCode = null;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String userId = openApiOtpAuthenticateRequest.getUserId();
        try {
            UafServerPushResultVO pushResult = this.openApiOtpAuthenticateService.pushDeviceMessage(userId);
            resultCode = pushResult.resultCode;
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = pushResult.logCode;
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_PUSH_FAIL;
            logDetail = MessageUtil.get((String)resultCode, (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.PUSH_DEVICE_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_PUSH_FAIL;
            logDetail = e.getMessage();
        }
        log.debug("/openapi/v2/sendOtpPushToUser code : " + resultCode);
        log.debug("/openapi/v2/sendOtpPushToUser message : " + resultMessage);
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userId);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        OpenApiCommonV2Response openApiCommonV2Response = new OpenApiCommonV2Response();
        openApiCommonV2Response.setResultCode(resultCode);
        openApiCommonV2Response.setResultMessage(resultMessage);
        return openApiCommonV2Response;
    }
}
