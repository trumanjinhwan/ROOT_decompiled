/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.token.TokenHelpService
 *  javax.servlet.http.HttpServletRequest
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.context.support.ResourceBundleMessageSource
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.service.token;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonRequest;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonResponse;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.token.TokenHelpService;
import java.util.HashMap;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/token"})
public class OpenApiTokenController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiTokenController.class);
    @Autowired
    private ResourceBundleMessageSource messageSource;
    @Autowired
    private TokenHelpService tokenHelpService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private AgentService agentService;

    @ResponseBody
    @RequestMapping(value={"/verify"}, method={RequestMethod.POST})
    public OpenApiCommonResponse tokenVerify(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody OpenApiCommonRequest openApiCommonRequest, HttpServletRequest request) {
        String resultCode = "";
        String resultMessage = "";
        String command = "";
        HashMap<String, String> resultData = new HashMap<String, String>();
        String userId = "";
        long agentId = -1L;
        String clientIp = "";
        LogCode logCode = LogCode.USER_LOG_LOGIN_TOKEN_VERIFY_FAIL;
        try {
            command = openApiCommonRequest.getCommand();
            agentId = openApiCommonRequest.getServiceId();
            clientIp = openApiCommonRequest.getClientIp();
            String secureToken = openApiCommonRequest.getSecureToken();
            String secureSessionId = openApiCommonRequest.getSecureSessionId();
            boolean useOpenApi = this.configService.getBoolean(ISignPlusConfigKey.AUTHENTICATION_SERVER_OPENAPI_CONFIG_B);
            if (!useOpenApi) {
                resultCode = ISignPlusErrorCode.OPENAPI_DO_NOT_USE.getValue();
                resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
            } else {
                SessionVO sessionVO;
                if (StringUtils.isEmpty((CharSequence)clientIp)) {
                    clientIp = Utility.getClientIP((HttpServletRequest)request);
                }
                if ((sessionVO = this.sessionService.findSessionBySessionId(secureSessionId)) == null) {
                    throw new ISignPlusException(ISignPlusErrorCode.TOKEN_SESSIONID_VERIFY_FAIL.getValue(), LogCode.USER_LOG_LOGIN_SESSIONID_VERIFY_FAIL.getLogCode(), new String[0]);
                }
                userId = sessionVO.getUserId();
                AgentVO agentVO = this.agentService.findAgent(agentId, false);
                this.tokenHelpService.authorizeToken(sessionVO, agentVO, secureToken, secureSessionId, clientIp, true);
                logCode = LogCode.USER_LOG_LOGIN_TOKEN_VERIFY_SUCCESS;
                resultCode = ISignPlusErrorCode.SUCCESS.getValue();
                resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
            }
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
            log.error("ISignPlusException /openapi/token/verify detail : ", (Throwable)e);
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
            log.error("Exception /openapi/token/verify detail : ", (Throwable)e);
        }
        log.debug("/openapi/token/verify code : " + resultCode);
        log.debug("/openapi/token/verify message : " + resultMessage);
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        response.setCommand(command);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultData(resultData);
        this.loggerService.insertUserLog(logCode, resultMessage, userId, "", agentId, clientIp);
        return response;
    }
}
