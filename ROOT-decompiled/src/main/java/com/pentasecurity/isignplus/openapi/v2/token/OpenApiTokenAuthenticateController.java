/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.AcceptLanguage
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.session.model.ValidSessionType
 *  com.pentasecurity.isignplus.core.token.model.TokenVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  com.pentasecurity.isignplus.token.TokenHelpService
 *  com.pentasecurity.isignplus.token.TokenService
 *  javax.servlet.http.HttpServletRequest
 *  org.apache.commons.lang3.StringUtils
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
package com.pentasecurity.isignplus.openapi.v2.token;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.common.util.AcceptLanguage;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.session.model.ValidSessionType;
import com.pentasecurity.isignplus.core.token.model.TokenVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.OpenApiValidationProcessService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;
import com.pentasecurity.isignplus.openapi.v2.token.model.OpenApiTokenAuthenticateRequest;
import com.pentasecurity.isignplus.openapi.v2.token.model.OpenApiTokenDeleteRequest;
import com.pentasecurity.isignplus.openapi.v2.token.model.OpenApiTokenIssueRequest;
import com.pentasecurity.isignplus.openapi.v2.token.model.OpenApiTokenResponse;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.token.TokenHelpService;
import com.pentasecurity.isignplus.token.TokenService;
import com.pentasecurity.isignplus.user.UserService;
import java.time.ZonedDateTime;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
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
public class OpenApiTokenAuthenticateController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiTokenAuthenticateController.class);
    @Autowired
    private OpenApiValidationProcessService openApiValidationProcessService;
    @Autowired
    private TokenHelpService tokenHelpService;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private UserService userService;
    @Autowired
    private AgentService agentService;

    @ResponseBody
    @RequestMapping(value={"/verifyToken"}, method={RequestMethod.POST})
    public OpenApiTokenResponse tokenAuthenticate(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestBody OpenApiTokenAuthenticateRequest openApiTokenAuthenticateRequest, HttpServletRequest request) {
        String resultCode = "";
        String resultMessage = "";
        String newToken = "";
        String userId = "";
        String userName = "";
        long agentServiceId = -1L;
        String clientIp = "";
        LogCode logCode = LogCode.USER_LOG_LOGIN_TOKEN_VERIFY_FAIL;
        String logDetail = "";
        UserVO userVO = null;
        try {
            SessionVO sessionVO;
            agentServiceId = openApiTokenAuthenticateRequest.getAgentServiceId();
            clientIp = openApiTokenAuthenticateRequest.getClientIp();
            String secureToken = openApiTokenAuthenticateRequest.getSecureToken();
            String secureSessionId = openApiTokenAuthenticateRequest.getSecureSessionId();
            if (StringUtils.isEmpty((CharSequence)clientIp)) {
                clientIp = Utility.getClientIP((HttpServletRequest)request);
            }
            if ((sessionVO = this.sessionService.findSessionBySessionId(secureSessionId)) == null) {
                throw new ISignPlusException(ISignPlusErrorCode.TOKEN_SESSIONID_VERIFY_FAIL.getValue(), LogCode.USER_LOG_LOGIN_SESSIONID_VERIFY_FAIL.getLogCode(), new String[0]);
            }
            userId = sessionVO.getUserId();
            userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), new String[0]);
            }
            userName = userVO.getNameKor();
            AgentVO agentVO = this.agentService.findAgent(agentServiceId, false);
            boolean remakeToken = this.tokenHelpService.checkUpdateToken(sessionVO.getUpdateDttm());
            TokenVO decryptionTokenVO = this.tokenHelpService.authorizeToken(sessionVO, agentVO, secureToken, secureSessionId, clientIp, remakeToken);
            newToken = this.tokenHelpService.remakeTokenUpdateSession(decryptionTokenVO, sessionVO, userId, clientIp, Long.valueOf(agentServiceId), remakeToken);
            logCode = LogCode.USER_LOG_LOGIN_TOKEN_VERIFY_SUCCESS;
            logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_LOGIN_TOKEN_RENEWAL_SUCCESS.getLogCode());
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((Integer)e.getLogCode());
            log.error("ISignPlusException /openapi/v2/verifytoken detail : ", (Throwable)e);
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((String)e.getMessage());
            log.error("Exception /openapi/v2/verifytoken detail : ", (Throwable)e);
        }
        log.debug("/openapi/v2/verifytoken code : " + resultCode);
        log.debug("/openapi/v2/verifytoken message : " + resultMessage);
        OpenApiTokenResponse openApiTokenResponse = new OpenApiTokenResponse();
        openApiTokenResponse.setResultCode(resultCode);
        openApiTokenResponse.setResultMessage(resultMessage);
        openApiTokenResponse.setSecureToken(newToken);
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        return openApiTokenResponse;
    }

    @ResponseBody
    @RequestMapping(value={"/deleteToken"}, method={RequestMethod.POST})
    public OpenApiCommonV2Response deleteToken(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody OpenApiTokenDeleteRequest openApiTokenDeleteRequest, HttpServletRequest request) {
        LogCode logCode = LogCode.USER_LOG_TOKEN_DELETE_FAIL;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String userId = "";
        String userName = "";
        String secureSessionId = "";
        String secureToken = "";
        UserVO userVO = null;
        try {
            secureSessionId = openApiTokenDeleteRequest.getSecureSessionId();
            secureToken = openApiTokenDeleteRequest.getSecureToken();
            userId = openApiTokenDeleteRequest.getUserId();
            StringBuffer data = new StringBuffer();
            data.append(secureSessionId).append(secureToken).append(userId);
            this.openApiValidationProcessService.openApiAuthAndSignatureValidation("", apiKey, signature, data.toString());
            userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
            }
            userName = userVO.getNameKor();
            this.sessionService.deleteSession(secureSessionId, userId);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            logCode = LogCode.USER_LOG_TOKEN_DELETE_SUCCESS;
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((String)"\uc2dc\ud050\uc5b4\uc138\uc158\uc544\uc774\ub514", (Locale)LocaleContextHolder.getLocale()) + ":" + secureSessionId;
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((String)e.getMessage(), (Locale)LocaleContextHolder.getLocale());
        }
        OpenApiCommonV2Response openApiCommonV2Response = new OpenApiCommonV2Response();
        openApiCommonV2Response.setResultCode(resultCode);
        openApiCommonV2Response.setResultMessage(resultMessage);
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        return openApiCommonV2Response;
    }

    @ResponseBody
    @RequestMapping(value={"/issueToken"}, method={RequestMethod.POST})
    public OpenApiTokenResponse issueToken(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody OpenApiTokenIssueRequest openApiTokenIssueRequest, HttpServletRequest request) {
        LogCode logCode = LogCode.USER_LOG_TOKEN_ISSUE_FAIL;
        String logDetail = "";
        String resultCode = "";
        String resultMessage = "";
        String newToken = "";
        String userId = "";
        String userName = "";
        long agentServiceId = 0L;
        String clientIp = "";
        String secureSessionId = "";
        int tokenSeq = 1;
        TokenVO tokenVO = new TokenVO();
        SessionVO sessionVO = new SessionVO();
        UserVO userVO = null;
        try {
            secureSessionId = openApiTokenIssueRequest.getSecureSessionId();
            userId = openApiTokenIssueRequest.getUserId();
            clientIp = openApiTokenIssueRequest.getClientIp();
            StringBuffer data = new StringBuffer();
            data.append(secureSessionId).append(userId).append(clientIp);
            this.openApiValidationProcessService.openApiAuthAndSignatureValidation("", apiKey, signature, data.toString());
            if (StringUtils.isEmpty((CharSequence)secureSessionId)) {
                secureSessionId = request.getRequestedSessionId();
            }
            if (StringUtils.isEmpty((CharSequence)clientIp)) {
                clientIp = Utility.getClientIP((HttpServletRequest)request);
            }
            if ((userVO = this.userService.findUserById(userId)) == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), new String[0]);
            }
            userName = userVO.getNameKor();
            tokenVO.setSsid(Long.valueOf(agentServiceId));
            tokenVO.setUserId(userId);
            tokenVO.setTimestamp(ZonedDateTime.now());
            tokenVO.setUserIp(clientIp);
            tokenVO.setTokenSeq(String.valueOf(tokenSeq));
            String[] sToken = this.tokenService.createToken(tokenVO);
            sessionVO.setSessionId(secureSessionId);
            sessionVO.setTokenKey(sToken[1]);
            sessionVO.setTokenSeq(tokenSeq);
            sessionVO.setToken(sToken[0]);
            sessionVO.setUserId(userId);
            sessionVO.setAgentServiceId(agentServiceId);
            sessionVO.setDeviceInfo("");
            sessionVO.setIp(clientIp);
            sessionVO.setAuthorizedAuthTypes("");
            sessionVO.setValidSession(ValidSessionType.VALID.getType());
            this.sessionService.saveSession(sessionVO);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            logCode = LogCode.USER_LOG_TOKEN_ISSUE_SUCCESS;
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            newToken = sToken[0];
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((String)e.getMessage(), (Locale)LocaleContextHolder.getLocale());
        }
        OpenApiTokenResponse openApiTokenResponse = new OpenApiTokenResponse();
        openApiTokenResponse.setResultCode(resultCode);
        openApiTokenResponse.setResultMessage(resultMessage);
        openApiTokenResponse.setSecureToken(newToken);
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        return openApiTokenResponse;
    }
}
