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

import com.pentasecurity.isignplus.common.util.AcceptLanguage;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;
import com.pentasecurity.isignplus.openapi.v2.uaf.OpenApiUafAuthenticateService;
import com.pentasecurity.isignplus.openapi.v2.uaf.model.OpenApiUafAuthenticateRequest;
import com.pentasecurity.isignplus.openapi.v2.uaf.model.OpenApiUafAuthenticateResponse;
import com.pentasecurity.isignplus.openapi.v2.uaf.model.UafAuthenticateResult;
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
public class OpenApiUafAuthenticateController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiUafAuthenticateController.class);
    @Autowired
    OpenApiUafAuthenticateService openApiUafAuthenticateService;
    @Autowired
    private LoggerService loggerService;

    @ResponseBody
    @RequestMapping(value={"/authenticateUaf"}, method={RequestMethod.POST})
    public OpenApiUafAuthenticateResponse authenticateUaf(@RequestHeader(value="User-Agent", required=false) String userAgent, @RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestBody OpenApiUafAuthenticateRequest openApiUafRequestVO, HttpServletRequest request) {
        LogCode logCode;
        String resultCode = "";
        String resultMessage = "";
        String logDetail = "";
        UafAuthenticateResult uafAuthenticateResult = new UafAuthenticateResult();
        try {
            String userId = openApiUafRequestVO.getUserId();
            String uafAuthType = openApiUafRequestVO.getUafAuthType();
            uafAuthenticateResult = this.openApiUafAuthenticateService.uafAuthenticate(userId, uafAuthType);
            resultCode = uafAuthenticateResult.getResultCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = uafAuthenticateResult.getLogCode();
            logDetail = uafAuthenticateResult.getLogDetail();
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_AUTH_FAIL;
            logDetail = MessageUtil.get((String)resultCode, (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            log.debug("Authenticate Uaf By General Controller Exception : " + e.getMessage());
            resultCode = ISignPlusErrorCode.UAF_SERVER_AUTH_PUSH_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_UAF_AUTH_REQUEST_FAIL;
            logDetail = e.getMessage();
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(openApiUafRequestVO.getUserId());
        userLogDataVO.setUserName(uafAuthenticateResult.getUserName());
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setAgentServiceId(Long.valueOf(-1L));
        userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        String authenticationCode = "";
        String qrCode = "";
        String resultId = "";
        if (openApiUafRequestVO.getUafAuthType().equals("general")) {
            authenticationCode = uafAuthenticateResult.getAuthenticationCode();
        } else if (openApiUafRequestVO.getUafAuthType().equals("qr")) {
            qrCode = uafAuthenticateResult.getQrCode();
        }
        resultId = uafAuthenticateResult.getResultId();
        OpenApiUafAuthenticateResponse openApiUafAuthenticateResponse = new OpenApiUafAuthenticateResponse();
        openApiUafAuthenticateResponse.setResultCode(resultCode);
        openApiUafAuthenticateResponse.setResultMessage(resultMessage);
        openApiUafAuthenticateResponse.setAuthenticationCode(authenticationCode);
        openApiUafAuthenticateResponse.setQrCode(qrCode);
        openApiUafAuthenticateResponse.setResultId(resultId);
        return openApiUafAuthenticateResponse;
    }

    @ResponseBody
    @RequestMapping(value={"/completeUafAuthentication"}, method={RequestMethod.POST})
    public OpenApiCommonV2Response completeUaf(@RequestHeader(value="User-Agent", required=false) String userAgent, @RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestBody OpenApiUafAuthenticateRequest openApiUafRequestVO, HttpServletRequest request) {
        LogCode logCode;
        String resultCode = "";
        String resultMessage = "";
        String logDetail = "";
        UafAuthenticateResult uafAuthenticateResult = new UafAuthenticateResult();
        try {
            uafAuthenticateResult = this.openApiUafAuthenticateService.uafLoginProcess(openApiUafRequestVO.getUserId(), openApiUafRequestVO.getResultId());
            resultCode = uafAuthenticateResult.getResultCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = uafAuthenticateResult.getLogCode();
            logDetail = uafAuthenticateResult.getLogDetail();
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_AUTH_FAIL;
            logDetail = MessageUtil.get((String)resultCode, (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logCode = LogCode.USER_LOG_AUTH_FAIL;
            logDetail = e.getMessage();
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(openApiUafRequestVO.getUserId());
        userLogDataVO.setUserName(uafAuthenticateResult.getUserName());
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setAgentServiceId(Long.valueOf(-1L));
        userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        OpenApiCommonV2Response uafLoginResponse = new OpenApiCommonV2Response();
        uafLoginResponse.setResultCode(resultCode);
        uafLoginResponse.setResultMessage(resultMessage);
        return uafLoginResponse;
    }
}
