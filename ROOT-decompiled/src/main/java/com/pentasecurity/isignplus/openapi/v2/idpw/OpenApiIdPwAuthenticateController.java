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
package com.pentasecurity.isignplus.openapi.v2.idpw;

import com.pentasecurity.isignplus.common.util.AcceptLanguage;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;
import com.pentasecurity.isignplus.openapi.v2.idpw.OpenApiIdPwAuthenticateService;
import com.pentasecurity.isignplus.openapi.v2.idpw.model.OpenApiIdpwAuthenticateRequest;
import java.util.HashMap;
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
public class OpenApiIdPwAuthenticateController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiIdPwAuthenticateController.class);
    @Autowired
    OpenApiIdPwAuthenticateService openApiIdPwAuthenticateService;
    @Autowired
    private LoggerService loggerService;

    @RequestMapping(value={"/authenticateIdpw"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonV2Response authenticateOtp(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestBody OpenApiIdpwAuthenticateRequest openApiIdpwAuthenticateRequest, HttpServletRequest request) {
        LogCode logCode = LogCode.USER_LOG_AUTH_IDPW_SUCCESS;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String userId = "";
        try {
            String issacwebData = openApiIdpwAuthenticateRequest.getIssacwebdata();
            HashMap<String, String> decDataMap = this.openApiIdPwAuthenticateService.decryptIssacwebData(issacwebData);
            if (decDataMap.size() > 0) {
                this.openApiIdPwAuthenticateService.authenticateUserAccount(decDataMap.get("id"), decDataMap.get("pw"));
            }
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getMessage());
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_AUTH_FAIL;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            resultCode = ISignPlusErrorCode.OTP_FAIL_REGIST.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = e.getMessage();
            logCode = LogCode.USER_LOG_AUTH_FAIL;
        }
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
