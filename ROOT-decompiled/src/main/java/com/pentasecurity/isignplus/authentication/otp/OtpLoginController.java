/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.authentication.model.CommonAuthenticationResponseVO
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.model.CommonResponseVO
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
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
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.authentication.otp;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.otp.OtpLoginService;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.CommonAuthenticationResponseVO;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.model.CommonResponseVO;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.externaldb.ExternaldbService;
import com.pentasecurity.isignplus.ldap.LdapService;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.otp.OtpService;
import com.pentasecurity.isignplus.otp.model.GenerateServerKeyResponseVO;
import com.pentasecurity.isignplus.otp.model.OtpInfoVO;
import com.pentasecurity.isignplus.otp.model.OtpInitialization;
import com.pentasecurity.isignplus.otp.model.OtpRegistResponseVO;
import com.pentasecurity.isignplus.otp.model.OtpTemporaryNumberVO;
import com.pentasecurity.isignplus.otp.model.TemporaryOtpNumberResponseVO;
import com.pentasecurity.isignplus.password.PasswordService;
import com.pentasecurity.isignplus.securityqna.SecurityQnaService;
import com.pentasecurity.isignplus.session.SessionHelpService;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Date;
import java.util.List;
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
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/authentication/otp"})
public class OtpLoginController {
    private static final Logger log = LoggerFactory.getLogger(OtpLoginController.class);
    @Autowired
    private OtpService otpService;
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private SecurityQnaService securityQnaService;
    @Autowired
    private UserService userService;
    @Autowired
    private OtpLoginService otpLoginService;
    @Autowired
    private LdapService ldapUserService;
    @Autowired
    private ExternaldbService externaldbUserService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private SessionHelpService sessionHelpService;
    @Autowired
    private AgentService agentService;

    @RequestMapping(value={"/otpRegister.html"})
    public String otpRegisterPage(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) long agentId, Model model) {
        SessionVO sessionVO;
        log.debug("agentId : " + agentId);
        model.addAttribute("agentId", (Object)agentId);
        String sessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = session.getId();
        }
        if ((sessionVO = this.sessionService.findSessionBySessionId(sessionId)) == null) {
            request.setAttribute("javax.servlet.error.status_code", (Object)200);
            request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.WRONG_REQUEST.getValue());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.WRONG_REQUEST.getValue()));
            return "forward:/error.html";
        }
        model.addAttribute("userId", (Object)sessionVO.getUserId());
        return "authentication/otp/otpRegister";
    }

    @ResponseBody
    @RequestMapping(value={"/generateServerKey"}, method={RequestMethod.POST})
    public GenerateServerKeyResponseVO generateServerKey() {
        String resultCode = "";
        String resultMessage = "";
        String serverKey = "";
        try {
            serverKey = this.otpService.generateServerKey();
            log.debug("serverkey : " + serverKey);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.OTP_FAIL_GENERATE_SERVER_KEY.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        GenerateServerKeyResponseVO response = new GenerateServerKeyResponseVO();
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setServerKey(serverKey);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/verifyOtpNumber"}, method={RequestMethod.POST})
    public CommonResponseVO verifyOtpNumber(@RequestParam(value="serverKey") String serverKey, @RequestParam(value="clientKey") String clientKey, @RequestParam(value="otpNumber") String otpNumber) {
        String resultCode = "";
        String resultMessage = "";
        log.debug("serverKey : " + serverKey);
        log.debug("clientKey : " + clientKey);
        log.debug("otpNumber : " + otpNumber);
        log.debug("now : " + new Date());
        try {
            if (otpNumber.indexOf(32) > -1) {
                otpNumber = otpNumber.replace(" ", "");
            }
            String otpKey = this.otpService.combineOtpKey(serverKey, clientKey);
            log.debug("otpKey : " + otpKey);
            boolean isValidOtpNumber = this.otpService.verifyOtpNumber(otpKey, 0L, otpNumber);
            log.debug("isValidOtpNumber : " + isValidOtpNumber);
            if (isValidOtpNumber) {
                resultCode = ISignPlusErrorCode.OTP_SUCCESS_VERIFY_OTP_NUMBER.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            } else {
                resultCode = ISignPlusErrorCode.OTP_INVALID_OTP_NUMBER.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            }
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.OTP_FAIL_VERIFY_OTP_NUMBER.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        CommonResponseVO response = new CommonResponseVO();
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/registerProcess"}, method={RequestMethod.POST})
    public OtpRegistResponseVO registerProcess(HttpSession session, @RequestParam(value="serverKey") String serverKey, @RequestParam(value="clientKey") String clientKey, @RequestParam(value="agentId", required=false) Long agentId, HttpServletRequest request) {
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String resultCode = "";
        String resultMessage = "";
        String returnUrl = "/login.html?agentId=" + agentId;
        String userId = "";
        String userName = "";
        String logDetail = "";
        String sessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = session.getId();
        }
        LogCode logCode = LogCode.USER_LOG_OTP_REGISTER_SUCCESS;
        log.debug("serverKey : " + serverKey);
        log.debug("clientKey : " + clientKey);
        log.debug("agentId : " + agentId);
        try {
            SessionVO sessionVO;
            String secureSessionId = this.sessionHelpService.getSecureSessionId();
            if (StringUtil.isEmpty((CharSequence)secureSessionId)) {
                secureSessionId = session.getId();
            }
            if ((sessionVO = this.sessionService.findSessionBySessionId(secureSessionId)) == null) {
                throw new ISignPlusException(ISignPlusErrorCode.WRONG_REQUEST.getValue(), new String[]{MessageUtil.get((String)ISignPlusErrorCode.WRONG_REQUEST.getValue())});
            }
            userId = sessionVO.getUserId();
            UserVO userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), new String[0]);
            }
            userName = userVO.getNameKor();
            String otpKey = this.otpService.combineOtpKey(serverKey, clientKey);
            log.debug("otpKey : " + otpKey);
            this.otpService.registOtp(userVO.getSid(), otpKey);
            resultCode = ISignPlusErrorCode.OTP_SUCCESS_REGIST.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            logCode = LogCode.USER_LOG_OTP_REGISTER_FAIL;
            logDetail = resultMessage;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.OTP_FAIL_REGIST.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_OTP_REGISTER_FAIL;
            logDetail = e.getMessage();
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setAgentServiceId(agentId);
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        OtpRegistResponseVO response = new OtpRegistResponseVO();
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setReturnUrl(returnUrl);
        return response;
    }

    @RequestMapping(value={"/otpLogin.html"})
    public String otpLoginPage(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) Long agentId, Model model) {
        SessionVO sessionVO;
        log.debug("agentId : " + agentId);
        if (agentId == null) {
            AgentVO agentVO = this.agentService.findDefaultAgent();
            log.debug("Default agentId : " + agentVO.getSid());
            agentId = agentVO.getSid();
        }
        model.addAttribute("agentId", (Object)agentId);
        String sessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = session.getId();
        }
        if ((sessionVO = this.sessionService.findSessionBySessionId(sessionId)) == null) {
            request.setAttribute("javax.servlet.error.status_code", (Object)200);
            request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.WRONG_REQUEST.getValue());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.WRONG_REQUEST.getValue()));
            return "forward:/error.html";
        }
        String userId = sessionVO.getUserId();
        model.addAttribute("userId", (Object)userId);
        OtpInfoVO otpInfoVO = this.otpService.findOtpInfoById(userId);
        if (otpInfoVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_FOUND_HISTORY.getValue(), new String[0]);
        }
        if (otpInfoVO.getIsDefaultOtp() == OtpInitialization.INITIALIZED.getValue()) {
            String url = "/authentication/otp/otpRegister.html?agentId=" + agentId;
            this.sessionHelpService.setPageMovePermission(url);
            return "forward:" + url;
        }
        return "authentication/otp/otpLogin";
    }

    @RequestMapping(value={"/loginProcess"}, method={RequestMethod.POST})
    public String otpLoginProcess(HttpServletRequest request, HttpSession session, Model model, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="otpNumber", required=false) String otpNumber, @RequestParam(value="clientIp", required=false) String paramClientIp, @RequestParam(value="userAgent", required=false) String paramUserAgent, @RequestHeader(value="User-Agent", required=false) String userAgent) {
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
        log.debug("userId : " + userId);
        log.debug("otpNumber : " + otpNumber);
        log.debug("paramClientIp : " + paramClientIp);
        log.debug("paramUserAgent : " + paramUserAgent);
        log.debug("userAgent : " + userAgent);
        log.debug("sessionId : " + sessionId);
        try {
            agentVO = this.agentService.findAgent(agentId, true);
            if (agentVO.isIsignPage(AuthenticationType.OTP) || StringUtil.isEmpty((CharSequence)paramClientIp)) {
                clientIp = Utility.getClientIP((HttpServletRequest)request);
                deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
            } else {
                clientIp = paramClientIp;
                deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)paramUserAgent));
            }
            log.debug("clientIP : " + clientIp);
            log.debug("deviceName : " + deviceName);
            LoginVO loginVO = new LoginVO(agentId.longValue(), AuthenticationType.OTP, clientIp, deviceName, sessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
            loginVO.setUserId(userId);
            loginVO.setOtpNumber(otpNumber);
            secureToken = this.otpLoginService.loginProcess(loginVO);
            if (loginVO.isTemporaryOtpNumber()) {
                OtpTemporaryNumberVO otpTemporaryNumberVO = new OtpTemporaryNumberVO();
                otpTemporaryNumberVO.setSid(loginVO.getSid());
                otpTemporaryNumberVO.setTemporaryMotpNumber(otpNumber);
                this.otpService.updateOtpTemporaryNumberUsed(otpTemporaryNumberVO);
            } else {
                this.otpService.updateIncorrectNum(loginVO.getSid(), 0, loginVO.getLastVerified());
            }
            log.debug("secureToken : " + secureToken);
            sessionId = loginVO.getSessionId();
            String authorizedAuthTypes = loginVO.getAuthorizedAuthTypes();
            returnUrl = this.agentService.getReturnUrlAfterAuthSuccess(agentVO, AuthenticationType.OTP, authorizedAuthTypes);
            log.debug("returnUrl : " + returnUrl);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            isToken = "Y";
            reTry = "N";
            method = "checkToken";
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.OTP);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.OTP);
        }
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
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("isToken", (Object)isToken);
        model.addAttribute("reTry", (Object)reTry);
        model.addAttribute("method", (Object)method);
        return "authentication/send";
    }

    @RequestMapping(value={"/temporaryOtpNumber.html"})
    public String temporaryOtpNumberPage(@RequestParam(value="agentId") Long agentId, Model model, HttpServletRequest request, HttpSession session) {
        SessionVO sessionVO;
        String sessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = session.getId();
        }
        if ((sessionVO = this.sessionService.findSessionBySessionId(sessionId)) == null) {
            request.setAttribute("javax.servlet.error.status_code", (Object)200);
            request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.WRONG_REQUEST.getValue());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.WRONG_REQUEST.getValue()));
            return "forward:/error.html";
        }
        String userId = sessionVO.getUserId();
        String returnUrl = AuthenticationType.OTP.getUrl() + "?agentId=" + agentId;
        this.sessionHelpService.setPageMovePermission(returnUrl);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("userId", (Object)userId);
        return "authentication/otp/temporaryOtpNumber";
    }

    @ResponseBody
    @RequestMapping(value={"/getTemporaryOtpNumber"}, method={RequestMethod.POST})
    public TemporaryOtpNumberResponseVO getTempOtpNumber(@RequestParam(value="userId") String userId, @RequestParam(value="userPw") String userPw, @RequestParam(value="securityQuestion") String securityQuestion, @RequestParam(value="securityAnswer") String securityAnswer, HttpServletRequest request, HttpSession session) {
        long userSid = -1L;
        String resultCode = "";
        String resultMessage = "";
        String tempOtpNumber = "";
        int tempOtpNumberCnt = 0;
        log.debug("userId : " + userId);
        try {
            UserVO userVO = this.verifyUser(userId, userPw);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
            }
            userSid = userVO.getSid();
            this.securityQnaService.isExistSecurityQna(userSid);
            this.securityQnaService.verifySecurityQna(userSid, securityQuestion, securityAnswer);
            List<OtpTemporaryNumberVO> tempOtpNumberList = this.otpService.findValidOtpTemporaryNumberListById(userId);
            if (tempOtpNumberList == null || tempOtpNumberList.size() <= 0) {
                throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_FOUND_TEMP_OTP.getValue(), new String[0]);
            }
            tempOtpNumberCnt = tempOtpNumberList.size();
            tempOtpNumber = tempOtpNumberList.get(0).getTemporaryMotpNumber();
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        TemporaryOtpNumberResponseVO response = new TemporaryOtpNumberResponseVO();
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setTempOtpNumber(tempOtpNumber);
        response.setTempOtpNumberCnt(tempOtpNumberCnt);
        return response;
    }

    private UserVO verifyUser(String userId, String userPw) {
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        UserVO tempVO = this.userService.findUserById(userId);
        if (tempVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), new String[0]);
        }
        UserVO userVO = null;
        if (databaseMode == 0 || databaseMode == 3) {
            userVO = tempVO;
        } else {
            if (databaseMode == 1 || databaseMode == 4) {
                userVO = this.externaldbUserService.findUser(userId);
            } else if (databaseMode == 2) {
                userVO = this.ldapUserService.verifyUser(userId, userPw);
            }
            if (userVO != null) {
                userVO.setSid(tempVO.getSid());
                userVO.setUseIpControl(tempVO.getUseIpControl());
            }
        }
        if (databaseMode != 2) {
            this.passwordService.verifyPassword(userVO.getPwd(), userPw);
        }
        return userVO;
    }
}
