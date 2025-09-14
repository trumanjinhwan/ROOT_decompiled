/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.DataHandling
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.authentication.model.CommonAuthenticationResponseVO
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.RequestParam
 */
package com.pentasecurity.isignplus.authentication.issacweb;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.idpw.IdPwLoginService;
import com.pentasecurity.isignplus.common.util.DataHandling;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.CommonAuthenticationResponseVO;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.password.PasswordService;
import com.pentasecurity.isignplus.session.SessionHelpService;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping(value={"/authentication/issacweb"})
public class IssacwebLoginController {
    private static final Logger log = LoggerFactory.getLogger(IssacwebLoginController.class);
    private static final String ISSACWEB_KEY_ID = "id";
    private static final String ISSACWEB_KEY_PW = "pw";
    private static final String ISSACWEB_KEY_TIMESTAMP = "timeStamp";
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private IssacWebCrypto crypto;
    @Autowired
    private IdPwLoginService loginService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionHelpService sessionHelpService;
    @Autowired
    private AgentService agentService;

    @RequestMapping(value={"/issacwebLogin.html"})
    public String issacwebLoginPage(@RequestParam(value="agentId", required=false) Long agentId, Model model) {
        int databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("databaseMode", (Object)databaseMode);
        return "authentication/issacweb/issacwebLogin";
    }

    @RequestMapping(value={"/loginProcess"}, method={RequestMethod.POST})
    public String issacwebLoginProcess(HttpServletRequest request, HttpSession session, Model model, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="issacwebData", required=false) String issacwebData, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestParam(value="legacyAgent", required=false, defaultValue="false") boolean legacyAgent) {
        String deviceName = "";
        String clientIp = "";
        String returnUrl = "";
        String resultCode = "";
        String resultMessage = "";
        String secureToken = "";
        String isToken = "";
        String reTry = "";
        String method = "";
        AgentVO agentVO = new AgentVO();
        String sessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        log.debug("agentId : " + agentId);
        log.debug("issacwebData : " + issacwebData);
        log.debug("userAgent : " + userAgent);
        log.debug("sessionId : " + sessionId);
        String id = "";
        String pw = "";
        String timeStamp = "";
        try {
            long diffSeconds;
            String[] setValue = new String[]{ISSACWEB_KEY_ID, ISSACWEB_KEY_PW, ISSACWEB_KEY_TIMESTAMP};
            HashMap decodedIssacwebData = new HashMap();
            decodedIssacwebData = this.crypto.getDataDecryptionByIssacweb(issacwebData, setValue);
            id = (String)decodedIssacwebData.get(ISSACWEB_KEY_ID);
            pw = (String)decodedIssacwebData.get(ISSACWEB_KEY_PW);
            log.debug("id : " + id);
            timeStamp = (String)decodedIssacwebData.get(ISSACWEB_KEY_TIMESTAMP);
            if (timeStamp != null && !timeStamp.equals("") && (diffSeconds = DataHandling.getsecondDifferrenceFromCurrentTimeTo((ZonedDateTime)ZonedDateTime.parse(timeStamp))) > (long)this.configService.getInt(ISignPlusConfigKey.ISSACWEBDATA_TIME_LIMIT_SECONDS_N)) {
                throw new ISignPlusException(ISignPlusErrorCode.ISSACWEB_TIMESTAMP_VALIDATION_FAIL.getValue(), new String[0]);
            }
            agentVO = this.agentService.findAgent(agentId, true);
            clientIp = Utility.getClientIP((HttpServletRequest)request);
            deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
            log.debug("clientIP : " + clientIp);
            log.debug("deviceName : " + deviceName);
            AuthenticationType authenticationType = legacyAgent ? AuthenticationType.IDPW : AuthenticationType.ISSACWEB;
            LoginVO loginVO = new LoginVO(agentId.longValue(), authenticationType, clientIp, deviceName, sessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
            loginVO.setUserId(id);
            loginVO.setUserPw(pw);
            secureToken = this.loginService.loginProcess(loginVO);
            log.debug("secureToken : " + secureToken);
            sessionId = loginVO.getSessionId();
            returnUrl = this.agentService.getReturnUrlAfterAuthSuccess(agentVO, authenticationType, loginVO.getAuthorizedAuthTypes());
            log.debug("returnUrl : " + returnUrl);
            if (loginVO.isNotifyChangePassword()) {
                resultCode = ISignPlusErrorCode.NOTIFY_PASSWORD_CHANGE.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            } else {
                resultCode = ISignPlusErrorCode.SUCCESS.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            }
            isToken = "Y";
            reTry = "N";
            method = "checkToken";
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.ISSACWEB);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.ISSACWEB);
        }
        String externalPasswordChangePageUrl = this.passwordService.getPasswordChangePageUrl();
        this.sessionHelpService.setPageMovePermission(returnUrl);
        CommonAuthenticationResponseVO responseResult = new CommonAuthenticationResponseVO();
        responseResult.setResultCode(resultCode);
        responseResult.setSecureToken(secureToken);
        responseResult.setSecureSessionId(sessionId);
        responseResult.setResultMessage(resultMessage);
        responseResult.setReturnUrl(returnUrl);
        responseResult.setIsToken(isToken);
        log.debug("resultResponse : " + responseResult);
        model.addAttribute("resultCode", (Object)resultCode);
        model.addAttribute("resultMessage", (Object)resultMessage);
        model.addAttribute("secureToken", (Object)secureToken);
        model.addAttribute("secureSessionId", (Object)sessionId);
        model.addAttribute("returnUrl", (Object)returnUrl);
        model.addAttribute("userId", (Object)id);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("externalPasswordChangePageUrl", (Object)externalPasswordChangePageUrl);
        model.addAttribute("isToken", (Object)isToken);
        model.addAttribute("reTry", (Object)reTry);
        model.addAttribute("method", (Object)method);
        return "authentication/send";
    }
}
