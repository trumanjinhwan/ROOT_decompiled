/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.penta.sdk.easig.IssacEASIGCONTEXT
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.model.CommonResponseVO
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  javax.servlet.http.HttpServletRequest
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.context.support.ResourceBundleMessageSource
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.service.authentication;

import com.penta.sdk.easig.IssacEASIGCONTEXT;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.model.CommonResponseVO;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonRequest;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonResponse;
import com.pentasecurity.isignplus.openapi.service.authentication.OpenApiAuthenticationService;
import java.time.ZonedDateTime;
import java.util.Base64;
import java.util.HashMap;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/authentication"})
public class OpenApiAuthenticationController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiAuthenticationController.class);
    @Autowired
    private ResourceBundleMessageSource messageSource;
    @Autowired
    private OpenApiAuthenticationService openApiAuthenticationService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;

    public OpenApiAuthenticationController() {
        log.debug("load OpenApiAuthenticationController");
    }

    @RequestMapping(value={"/login"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse login(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody OpenApiCommonRequest openApiCommonRequest, HttpServletRequest request) {
        String command = openApiCommonRequest.getCommand();
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> resultData = new HashMap();
        String resultMessage = "";
        String resultCode = "";
        try {
            boolean useOpenApi = this.configService.getBoolean(ISignPlusConfigKey.AUTHENTICATION_SERVER_OPENAPI_CONFIG_B);
            if (!useOpenApi) {
                resultCode = ISignPlusErrorCode.OPENAPI_DO_NOT_USE.getValue();
                resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
            } else {
                HashMap<String, String> map = this.openApiAuthenticationService.login(openApiCommonRequest, userAgent, request);
                resultCode = (String)map.get("resultCode");
                resultMessage = (String)map.get("resultMessage");
                map.remove("resultCode");
                map.remove("resultMessage");
                resultData = map;
            }
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = this.messageSource.getMessage(resultCode, (Object[])e.getArgs(), LocaleContextHolder.getLocale());
            log.error("ISignPlusException /openapi/authentication/login detail : ", (Throwable)e);
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
            log.error("Exception /openapi/authentication/login detail : ", (Throwable)e);
        }
        log.debug("/openapi/authentication/login code : " + resultCode);
        log.debug("/openapi/authentication/login message : " + resultMessage);
        response.setCommand(command);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultData(resultData);
        return response;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @RequestMapping(value={"/challenge/get"}, method={RequestMethod.GET})
    @ResponseBody
    public OpenApiCommonResponse getChallenge(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature) {
        String command = "getChallenge";
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> resultData = new HashMap<String, String>();
        String resultMessage = "";
        String resultCode = "";
        response.setCommand(command);
        IssacEASIGCONTEXT eaContext = new IssacEASIGCONTEXT();
        try {
            byte[] pbChallenge = null;
            pbChallenge = eaContext.MakeChallenge();
            String challenge = Base64.getEncoder().encodeToString(pbChallenge);
            resultData.put("challenge", challenge);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = this.messageSource.getMessage(resultCode, (Object[])e.getArgs(), LocaleContextHolder.getLocale());
            log.error("ISignPlusException /openapi/authentication/challenge/get detail : ", (Throwable)e);
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
            log.error("Exception /openapi/authentication/challenge/get detail : ", (Throwable)e);
        }
        finally {
            if (eaContext != null) {
                eaContext.Delete();
            }
        }
        log.debug("/openapi/authentication/challenge/get code : " + resultCode);
        log.debug("/openapi/authentication/challenge/get message : " + resultMessage);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultData(resultData);
        return response;
    }

    @CrossOrigin(value={"*"})
    @RequestMapping(value={"/publickey/get"}, method={RequestMethod.GET})
    @ResponseBody
    public OpenApiCommonResponse getPublicKeyInfo(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature) {
        String command = "getPublicKey";
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> resultData = new HashMap<String, String>();
        String resultMessage = "";
        String resultCode = "";
        String publicKey = "";
        response.setCommand(command);
        try {
            String configPublicKey = this.configService.get(ISignPlusConfigKey.ISSACWEB_PUBLIC_KEY_T);
            resultCode = StringUtils.isEmpty((CharSequence)configPublicKey) ? ISignPlusErrorCode.NO_ISSACWEB_PUBLIC_KEY.getValue() : ISignPlusErrorCode.SUCCESS.getValue();
            publicKey = configPublicKey;
            resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = this.messageSource.getMessage(resultCode, (Object[])e.getArgs(), LocaleContextHolder.getLocale());
            log.error("ISignPlusException /openapi/authentication/publickey/get detail : ", (Throwable)e);
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
            log.error("Exception /openapi/authentication/publickey/get detail : ", (Throwable)e);
        }
        log.debug("/openapi/authentication/publickey/get code : " + resultCode);
        log.debug("/openapi/authentication/publickey/get message : " + resultMessage);
        resultData.put("publicKey", publicKey);
        resultData.put("timeStamp", ZonedDateTime.now().toString());
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultData(resultData);
        return response;
    }

    @RequestMapping(value={"/logout"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse logout(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody OpenApiCommonRequest openApiCommonRequest, HttpServletRequest request) {
        String command = "logout";
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        String resultMessage = "";
        String resultCode = "";
        boolean useOpenApi = this.configService.getBoolean(ISignPlusConfigKey.AUTHENTICATION_SERVER_OPENAPI_CONFIG_B);
        if (!useOpenApi) {
            resultCode = ISignPlusErrorCode.OPENAPI_DO_NOT_USE.getValue();
            resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
            log.debug("/openapi/authentication/logout code : " + resultCode);
            log.debug("/openapi/authentication/logout message : " + resultMessage);
        } else {
            HashMap<String, String> map = this.openApiAuthenticationService.logout(openApiCommonRequest, userAgent, request);
            resultCode = map.get("resultCode");
            resultMessage = map.get("resultMessage");
            UserLogDataVO userLogDataVO = new UserLogDataVO();
            userLogDataVO.setUserId(map.get("userId"));
            userLogDataVO.setDttm(Utility.now());
            userLogDataVO.setAgentServiceId(Long.valueOf(map.get("agentId")));
            userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
            userLogDataVO.setLogCode(LogCode.USER_LOG_LOGOUT_SUCCESS.getLogCode());
            userLogDataVO.setDetail(MessageUtil.get((Integer)LogCode.USER_LOG_LOGOUT_USER.getLogCode()));
            this.loggerService.insertUserLog(userLogDataVO);
        }
        response.setCommand(command);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }

    @RequestMapping(value={"/password/change"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse passwordChange(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody OpenApiCommonRequest openApiCommonRequest, HttpServletRequest request) {
        String command = "passwordChange";
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        String resultMessage = "";
        String resultCode = "";
        boolean useOpenApi = this.configService.getBoolean(ISignPlusConfigKey.AUTHENTICATION_SERVER_OPENAPI_CONFIG_B);
        try {
            if (!useOpenApi) {
                resultCode = ISignPlusErrorCode.OPENAPI_DO_NOT_USE.getValue();
                resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
            } else {
                CommonResponseVO commonResponseVo = this.openApiAuthenticationService.passwordChange(openApiCommonRequest, request);
                resultCode = commonResponseVo.getResultCode();
                resultMessage = commonResponseVo.getResultMessage();
            }
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = this.messageSource.getMessage(resultCode, (Object[])e.getArgs(), LocaleContextHolder.getLocale());
            log.error("ISignPlusException openapi/authentication/password/change detail : ", (Throwable)e);
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
            log.error("Exception openapi/authentication/password/change detail : ", (Throwable)e);
        }
        log.debug("openapi/authentication/password/change code : " + resultCode);
        log.debug("openapi/authentication/password/change message : " + resultMessage);
        response.setCommand(command);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }
}
