/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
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
package com.pentasecurity.isignplus.openapi.v2.uaf;

import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;
import com.pentasecurity.isignplus.openapi.v2.OpenApiV2UserInfoService;
import com.pentasecurity.isignplus.openapi.v2.uaf.OpenApiUafRegisterService;
import com.pentasecurity.isignplus.openapi.v2.uaf.model.OpenApiUafRegisterRequest;
import com.pentasecurity.isignplus.openapi.v2.uaf.model.OpenApiUafRegisterResponse;
import com.pentasecurity.isignplus.openapi.v2.uaf.model.UafServerResult;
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
public class OpenApiUafRegisterController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiUafRegisterController.class);
    @Autowired
    private OpenApiV2UserInfoService openApiV2UserInfoService;
    @Autowired
    private OpenApiUafRegisterService openApiUafRegisterService;
    @Autowired
    private UserService userService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;

    @ResponseBody
    @RequestMapping(value={"/registerUaf"}, method={RequestMethod.POST})
    public OpenApiUafRegisterResponse registerUaf(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody OpenApiUafRegisterRequest openApiUafRegisterRequest, HttpServletRequest request) {
        LogCode logCode = LogCode.USER_LOG_OTP_REGISTER_SUCCESS;
        UserVO userVO = null;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String authCode = "";
        String uri = "";
        String qrCode = "";
        String resutlId = "";
        String userId = openApiUafRegisterRequest.getUserId();
        String userPassword = openApiUafRegisterRequest.getUserPassword();
        try {
            if (userId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            if (userPassword.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            userVO = this.openApiV2UserInfoService.authenticateUserInfo(userId, userPassword);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), new String[0]);
            }
            userName = userVO.getNameKor();
            UafServerResult uafServerResult = this.openApiUafRegisterService.registerProcessUaf(userId);
            authCode = uafServerResult.getAuthCode();
            uri = uafServerResult.getUri();
            resutlId = uafServerResult.getResultId();
            qrCode = uafServerResult.getQrCode();
            resultCode = uafServerResult.getResultCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = uafServerResult.getLogCode();
            logDetail = MessageUtil.get((Integer)logCode.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_FAIL;
            if (e.getLogCode() != null) {
                logDetail = MessageUtil.get((Integer)e.getLogCode());
            }
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.UAF_REGISTER_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_FAIL;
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
        OpenApiUafRegisterResponse openApiUafRegisterResponse = new OpenApiUafRegisterResponse();
        openApiUafRegisterResponse.setResultCode(resultCode);
        openApiUafRegisterResponse.setResultMessage(resultMessage);
        openApiUafRegisterResponse.setAuthCode(authCode);
        openApiUafRegisterResponse.setUri(uri);
        openApiUafRegisterResponse.setResultId(resutlId);
        openApiUafRegisterResponse.setQrCode(qrCode);
        return openApiUafRegisterResponse;
    }

    @ResponseBody
    @RequestMapping(value={"/completeUafRegistration"}, method={RequestMethod.POST})
    public OpenApiCommonV2Response registerCompleteUaf(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody OpenApiUafRegisterRequest openApiUafRegisterRequest, HttpServletRequest request) {
        LogCode logCode;
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String logDetail = "";
        String userId = openApiUafRegisterRequest.getUserId();
        String resultId = openApiUafRegisterRequest.getResultId();
        try {
            boolean useOpenApi = this.configService.getBoolean(ISignPlusConfigKey.AUTHENTICATION_SERVER_OPENAPI_CONFIG_B);
            if (!useOpenApi) {
                throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_DO_NOT_USE.getValue(), new String[0]);
            }
            if (userId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            if (resultId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.FIDO_INVALID_TRANSACTION_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            UserVO userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
            }
            userName = userVO.getNameKor();
            UafServerResult uafServerResult = this.openApiUafRegisterService.registerDeviceCompleteUaf(userId, resultId);
            resultCode = uafServerResult.getResultCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = uafServerResult.getLogCode();
            logDetail = MessageUtil.get((Integer)logCode.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_CHECK_FAIL;
            if (e.getLogCode() != null) {
                logDetail = MessageUtil.get((Integer)e.getLogCode());
            }
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.UAF_REGISTER_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_CHECK_FAIL;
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
        OpenApiCommonV2Response openApiCommonV2ExResponse = new OpenApiCommonV2Response();
        openApiCommonV2ExResponse.setResultCode(resultCode);
        openApiCommonV2ExResponse.setResultMessage(resultMessage);
        return openApiCommonV2ExResponse;
    }
}
