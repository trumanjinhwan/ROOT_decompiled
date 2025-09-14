/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.model.CommonResponseVO
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.session.model.ValidSessionType
 *  com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafUserStatus
 *  com.pentasecurity.isignplus.core.user.model.TempOtpNumberResponseVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.http.ResponseEntity
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.userportal;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.model.CommonResponseVO;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.session.model.ValidSessionType;
import com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO;
import com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData;
import com.pentasecurity.isignplus.core.uaf.model.UafResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafUserStatus;
import com.pentasecurity.isignplus.core.user.model.TempOtpNumberResponseVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.email.EmailService;
import com.pentasecurity.isignplus.externaldb.ExternaldbService;
import com.pentasecurity.isignplus.ldap.LdapService;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.otp.OtpService;
import com.pentasecurity.isignplus.otp.model.OtpInfoVO;
import com.pentasecurity.isignplus.otp.model.OtpRegistResponseVO;
import com.pentasecurity.isignplus.otp.model.OtpTemporaryNumberVO;
import com.pentasecurity.isignplus.password.PasswordService;
import com.pentasecurity.isignplus.pki.PkiService;
import com.pentasecurity.isignplus.securityqna.SecurityQnaService;
import com.pentasecurity.isignplus.securityqna.model.SecurityQnaVO;
import com.pentasecurity.isignplus.session.SessionHelpService;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.uaf.UafServerService;
import com.pentasecurity.isignplus.uaf.UafService;
import com.pentasecurity.isignplus.user.UserService;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/user/portal"})
public class UserPortalController {
    private static final Logger log = LoggerFactory.getLogger(UserPortalController.class);
    @Autowired
    private OtpService otpService;
    @Autowired
    private PkiService pkiService;
    @Autowired
    private UafService uafService;
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private SecurityQnaService securityQnaService;
    @Autowired
    private IssacWebCrypto crypto;
    @Autowired
    private UserService userService;
    @Autowired
    private UafServerService uafServerService;
    @Autowired
    private LdapService ldapUserService;
    @Autowired
    private ExternaldbService externaldbUserService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private EmailService emailService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private SessionHelpService sessionHelpService;
    @Autowired
    private AgentService agentService;

    public UserPortalController() {
        log.debug("load UserPortalController");
    }

    @RequestMapping(value={"/userPortal.html"})
    public String userPortalPage(@RequestParam(value="agentId", required=false) String agentId, Model model, HttpServletRequest request, HttpSession session) {
        SessionVO sessionVO;
        String secureSessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtil.isEmpty((CharSequence)secureSessionId)) {
            secureSessionId = session.getId();
        }
        if ((sessionVO = this.sessionService.findSessionBySessionId(secureSessionId)) == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession())) {
            request.setAttribute("javax.servlet.error.status_code", (Object)200);
            request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.WRONG_REQUEST.getValue());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.WRONG_REQUEST.getValue()));
            return "forward:/error.html";
        }
        String userId = sessionVO.getUserId();
        UserVO userVO = this.userService.findUserById(userId);
        if (userVO == null) {
            request.setAttribute("javax.servlet.error.status_code", (Object)200);
            request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.NOT_FOUND_USER.getValue());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.NOT_FOUND_USER.getValue()));
            return "forward:/error.html";
        }
        boolean useIdpw = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_IDPW_B);
        boolean useOtp = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_OTP_B);
        boolean usePki = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_PKI_B);
        boolean useUaf = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_FIDO_UAF_B);
        boolean useU2f = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_FIDO_U2F_B);
        boolean useIat = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_IAT_B);
        if (userVO.getType().equals("OAUTH")) {
            useOtp = false;
            usePki = false;
            useUaf = false;
            useU2f = false;
            useIdpw = false;
            useIat = false;
        }
        boolean useEEWin = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_B);
        String whiteList = this.configService.get(ISignPlusConfigKey.DAMO_WA_WHITE_LIST_T);
        OtpInfoVO otpHistoryVO = new OtpInfoVO();
        int countValidOtpTemporaryNumber = 0;
        if (useOtp) {
            otpHistoryVO = this.otpService.findOtpInfoBySid(userVO.getSid());
            countValidOtpTemporaryNumber = this.otpService.countValidOtpTemporaryNumberListBySid(userVO.getSid());
        }
        boolean securityQna = false;
        if (userVO.getType().equals("GENERAL")) {
            try {
                securityQna = this.securityQnaService.isExistSecurityQna(userVO.getSid());
            }
            catch (ISignPlusException e) {
                securityQna = false;
            }
        }
        UafUserStatus uafUserStatus = UafUserStatus.UNABLE_TO_REGISTER;
        if (useUaf) {
            uafUserStatus = this.uafServerService.getUafUserStatusExcludeException(userId);
        }
        int databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        String passwordChangePageUrl = this.configService.get(ISignPlusConfigKey.EXTERNAL_PASSWORD_CHANGE_PAGE_URL_T);
        String pkiRegisterPageUrl = this.configService.get(ISignPlusConfigKey.EXTERNAL_PKI_REGISTER_PAGE_URL_T);
        model.addAttribute("useIdpw", (Object)useIdpw);
        model.addAttribute("usePki", (Object)usePki);
        model.addAttribute("useEEWin", (Object)useEEWin);
        model.addAttribute("userVO", (Object)userVO);
        model.addAttribute("otpHistoryVO", (Object)otpHistoryVO);
        model.addAttribute("countValidOtpTemporaryNumber", (Object)countValidOtpTemporaryNumber);
        model.addAttribute("securityQna", (Object)securityQna);
        model.addAttribute("uafUserStatus", (Object)uafUserStatus.name());
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("databaseMode", (Object)databaseMode);
        model.addAttribute("passwordChangePageUrl", (Object)passwordChangePageUrl);
        model.addAttribute("pkiRegisterPageUrl", (Object)pkiRegisterPageUrl);
        model.addAttribute("whiteList", (Object)whiteList);
        model.addAttribute("useIat", (Object)useIat);
        return "user/userPortal";
    }

    @ResponseBody
    @RequestMapping(value={"/registerOtp"}, method={RequestMethod.POST})
    public OtpRegistResponseVO registerOtp(HttpSession session, @RequestParam(value="serverKey") String serverKey, @RequestParam(value="clientKey") String clientKey, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="userPw") String userPw, @RequestParam(value="securityQuestion") String securityQuestion, @RequestParam(value="securityAnswer") String securityAnswer, HttpServletRequest request) {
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
            SessionVO sessionVO = this.sessionService.findSessionBySessionId(sessionId);
            if (sessionVO == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession())) {
                throw new ISignPlusException(ISignPlusErrorCode.WRONG_REQUEST.getValue(), new String[0]);
            }
            userId = sessionVO.getUserId();
            String otpKey = this.otpService.combineOtpKey(serverKey, clientKey);
            log.debug("otpKey : " + otpKey);
            UserVO userVO = this.findUserInfo(userId);
            log.debug("userVO : " + userVO);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), new String[0]);
            }
            long userSid = userVO.getSid();
            userName = userVO.getNameKor();
            this.passwordService.verifyPasswordWithLdap(userId, userVO.getPwd(), userPw);
            this.securityQnaService.isExistSecurityQna(userSid);
            this.securityQnaService.verifySecurityQna(userSid, securityQuestion, securityAnswer);
            this.otpService.registOtp(userVO.getSid(), otpKey);
            resultCode = ISignPlusErrorCode.OTP_SUCCESS_REGIST.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            e.printStackTrace();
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

    @ResponseBody
    @RequestMapping(value={"/resetTempOtpNumber"}, method={RequestMethod.POST})
    public TempOtpNumberResponseVO resetTemporaryOtpNumber(@RequestParam(value="userPw") String userPw, @RequestParam(value="securityQuestion") String securityQuestion, @RequestParam(value="securityAnswer") String securityAnswer, HttpServletRequest request, HttpSession session) {
        SessionVO sessionVO;
        String resultCode = "";
        String resultMessage = "";
        String tempOtpNumber = "";
        boolean enableEmailSend = false;
        String userId = "";
        String userName = "";
        String logDetail = "";
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        LogCode logCode = LogCode.USER_LOG_OTP_TEMP_NUMBER_RESET_SUCCESS;
        String secureSessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtil.isEmpty((CharSequence)secureSessionId)) {
            secureSessionId = session.getId();
        }
        if ((sessionVO = this.sessionService.findSessionBySessionId(secureSessionId)) == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession())) {
            resultCode = ISignPlusErrorCode.WRONG_REQUEST.getValue();
            resultMessage = MessageUtil.get((String)resultCode, (Locale)LocaleContextHolder.getLocale());
            TempOtpNumberResponseVO response = new TempOtpNumberResponseVO();
            response.setResultCode(resultCode);
            response.setResultMessage(resultMessage);
            return response;
        }
        userId = sessionVO.getUserId();
        try {
            UserVO userVO = this.findUserInfo(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), new String[0]);
            }
            userName = userVO.getNameKor();
            long userSid = userVO.getSid();
            this.passwordService.verifyPasswordWithLdap(userId, userVO.getPwd(), userPw);
            this.securityQnaService.isExistSecurityQna(userSid);
            this.securityQnaService.verifySecurityQna(userSid, securityQuestion, securityAnswer);
            OtpInfoVO otpInfoVO = this.otpService.findOtpInfoBySid(userSid);
            if (otpInfoVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_FOUND_HISTORY.getValue(), new String[0]);
            }
            if (otpInfoVO.getIsDefaultOtp() == 1) {
                throw new ISignPlusException(ISignPlusErrorCode.OTP_FAIL_RESET_TEMP_OTP_NOT_REGISTER_USER.getValue(), new String[0]);
            }
            this.otpService.resetUserTemporaryOtpNumber(userSid);
            List<OtpTemporaryNumberVO> numberList = this.otpService.findValidOtpTemporaryNumberListBySid(userSid);
            for (int i = 0; i < numberList.size(); ++i) {
                if (i > 0) {
                    tempOtpNumber = tempOtpNumber + ", ";
                }
                tempOtpNumber = tempOtpNumber + numberList.get(i).getTemporaryMotpNumber();
            }
            enableEmailSend = this.emailService.enableEmailSend();
            resultCode = ISignPlusErrorCode.OTP_SUCCESS_RESET_TEMP_OTP.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            logCode = LogCode.USER_LOG_OTP_TEMP_NUMBER_RESET_FAIL;
            logDetail = resultMessage;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_OTP_TEMP_NUMBER_RESET_FAIL;
            logDetail = resultMessage;
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        TempOtpNumberResponseVO response = new TempOtpNumberResponseVO();
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setTempOtpNumber(tempOtpNumber);
        response.setEnableEmailSend(enableEmailSend);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/getTemporaryOtpNumberList"}, method={RequestMethod.POST})
    public TempOtpNumberResponseVO getTemporaryOtpNumberList(@RequestParam(value="userPw") String userPw, @RequestParam(value="securityQuestion") String securityQuestion, @RequestParam(value="securityAnswer") String securityAnswer, HttpServletRequest request, HttpSession session) {
        String resultCode = "";
        String resultMessage = "";
        String tempOtpNumber = "";
        boolean enableEmailSend = false;
        try {
            SessionVO sessionVO;
            String secureSessionId = this.sessionHelpService.getSecureSessionId();
            if (StringUtil.isEmpty((CharSequence)secureSessionId)) {
                secureSessionId = session.getId();
            }
            if ((sessionVO = this.sessionService.findSessionBySessionId(secureSessionId)) == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession())) {
                throw new ISignPlusException(ISignPlusErrorCode.WRONG_REQUEST.getValue(), new String[0]);
            }
            String userId = sessionVO.getUserId();
            UserVO userVO = this.findUserInfo(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), new String[0]);
            }
            long userSid = userVO.getSid();
            this.passwordService.verifyPasswordWithLdap(userId, userVO.getPwd(), userPw);
            this.securityQnaService.isExistSecurityQna(userSid);
            this.securityQnaService.verifySecurityQna(userSid, securityQuestion, securityAnswer);
            List<OtpTemporaryNumberVO> numberList = this.otpService.findValidOtpTemporaryNumberListBySid(userSid);
            for (int i = 0; i < numberList.size(); ++i) {
                if (i > 0) {
                    tempOtpNumber = tempOtpNumber + ", ";
                }
                tempOtpNumber = tempOtpNumber + numberList.get(i).getTemporaryMotpNumber();
            }
            enableEmailSend = this.emailService.enableEmailSend();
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
        TempOtpNumberResponseVO response = new TempOtpNumberResponseVO();
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setTempOtpNumber(tempOtpNumber);
        response.setEnableEmailSend(enableEmailSend);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/sendTemporaryOtpNumberEmail"}, method={RequestMethod.POST})
    public CommonResponseVO sendTemporaryOtpNumberEmail(HttpServletRequest request, HttpSession session) {
        String resultCode = "";
        String resultMessage = "";
        try {
            SessionVO sessionVO;
            String secureSessionId = this.sessionHelpService.getSecureSessionId();
            if (StringUtil.isEmpty((CharSequence)secureSessionId)) {
                secureSessionId = session.getId();
            }
            if ((sessionVO = this.sessionService.findSessionBySessionId(secureSessionId)) == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession())) {
                throw new ISignPlusException(ISignPlusErrorCode.WRONG_REQUEST.getValue(), new String[0]);
            }
            String userId = sessionVO.getUserId();
            UserVO userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), new String[0]);
            }
            if (StringUtil.isEmpty((CharSequence)userVO.getEmail())) {
                throw new ISignPlusException(ISignPlusErrorCode.OTP_FAIL_SEND_TEMP_OTP_NOT_EMAIL.getValue(), new String[0]);
            }
            List<OtpTemporaryNumberVO> numberList = this.otpService.findValidOtpTemporaryNumberListBySid(userVO.getSid());
            if (numberList == null || numberList.size() == 0) {
                throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_TEMP_OTP.getValue(), new String[0]);
            }
            ArrayList<String> tempOtpList = new ArrayList<String>();
            for (OtpTemporaryNumberVO otpNumber : numberList) {
                tempOtpList.add(otpNumber.getTemporaryMotpNumber());
            }
            this.sendMailUserTempOTPNumber(userVO.getEmail(), tempOtpList);
            resultCode = ISignPlusErrorCode.OTP_SUCCESS_SEND_TEMP_OTP.getValue();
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
        CommonResponseVO response = new CommonResponseVO();
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }

    @RequestMapping(value={"/service/list/{userSid}"}, method={RequestMethod.GET})
    public ResponseEntity<List<AgentVO>> getAgentServiceList(@PathVariable(value="userSid") Integer userSid) {
        List<Object> list = new ArrayList();
        boolean useRole = this.configService.getBoolean(ISignPlusConfigKey.SERVICE_ACCESS_ROLE_USE_B);
        list = useRole ? this.agentService.findAuthorizedAgentListByUserSid(userSid.intValue()) : this.agentService.findAgentList();
        for (AgentVO agentVO : list) {
            if (!AuthenticationType.ISSACWEB.getType().equals(agentVO.getAuthType())) continue;
            agentVO.setAuthType(AuthenticationType.IDPW.getType());
        }
        return ResponseEntity.ok(list);
    }

    @ResponseBody
    @RequestMapping(value={"/saveSecurityQna"}, method={RequestMethod.POST})
    public CommonResponseVO saveSecurityQna(@RequestParam(value="securityQnaPw") String pw, @RequestParam(value="nowSecurityQuestion") String nowSecurityQuestion, @RequestParam(value="nowSecurityAnswer") String nowSecurityAnswer, @RequestParam(value="newSecurityQuestion") String newSecurityQuestion, @RequestParam(value="newSecurityAnswer") String newSecurityAnswer, HttpServletRequest request, HttpSession session) {
        log.debug("nowSecurityQuestion : " + nowSecurityQuestion);
        log.debug("newSecurityQuestion : " + newSecurityQuestion);
        String resultCode = "";
        String resultMessage = "";
        String userId = "";
        String userName = "";
        String logDetail = "";
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        LogCode logCode = LogCode.USER_LOG_SECURITY_QNA_REGISTER_SUCCESS;
        try {
            SessionVO sessionVO;
            String secureSessionId = this.sessionHelpService.getSecureSessionId();
            if (StringUtil.isEmpty((CharSequence)secureSessionId)) {
                secureSessionId = session.getId();
            }
            if ((sessionVO = this.sessionService.findSessionBySessionId(secureSessionId)) == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession())) {
                throw new ISignPlusException(ISignPlusErrorCode.WRONG_REQUEST.getValue(), new String[0]);
            }
            userId = sessionVO.getUserId();
            if (StringUtil.isEmpty((CharSequence)newSecurityQuestion)) {
                throw new ISignPlusException(ISignPlusErrorCode.SECURITY_QNA_NO_INPUT_NEW_QUESTION.getValue(), new String[0]);
            }
            if (StringUtil.isEmpty((CharSequence)newSecurityAnswer)) {
                throw new ISignPlusException(ISignPlusErrorCode.SECURITY_QNA_NO_INPUT_NEW_ANSWER.getValue(), new String[0]);
            }
            UserVO userVO = this.findUserInfo(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), new String[0]);
            }
            userName = userVO.getNameKor();
            long userSid = userVO.getSid();
            this.passwordService.verifyPasswordWithLdap(userId, userVO.getPwd(), pw);
            this.securityQnaService.verifySecurityQna(userSid, nowSecurityQuestion, nowSecurityAnswer);
            SecurityQnaVO securityQnaVO = new SecurityQnaVO();
            securityQnaVO.setSid(userSid);
            securityQnaVO.setQuestion(newSecurityQuestion);
            securityQnaVO.setAnswer(this.crypto.hash(newSecurityAnswer));
            this.securityQnaService.saveSecurityQna(securityQnaVO);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            logCode = LogCode.USER_LOG_SECURITY_QNA_REGISTER_FAIL;
            logDetail = resultMessage;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_SECURITY_QNA_REGISTER_FAIL;
            logDetail = resultMessage;
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        CommonResponseVO response = new CommonResponseVO();
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/verifyPwAndSecurityQna"}, method={RequestMethod.POST})
    public CommonResponseVO verifyPwAndSecurityQna(@RequestParam(value="userPw") String userPw, @RequestParam(value="securityQuestion") String securityQuestion, @RequestParam(value="securityAnswer") String securityAnswer, HttpServletRequest request, HttpSession session) {
        log.debug("securityQuestion : " + securityQuestion);
        String resultCode = "";
        String resultMessage = "";
        try {
            SessionVO sessionVO;
            String secureSessionId = this.sessionHelpService.getSecureSessionId();
            if (StringUtil.isEmpty((CharSequence)secureSessionId)) {
                secureSessionId = session.getId();
            }
            if ((sessionVO = this.sessionService.findSessionBySessionId(secureSessionId)) == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession())) {
                throw new ISignPlusException(ISignPlusErrorCode.WRONG_REQUEST.getValue(), new String[0]);
            }
            String userId = sessionVO.getUserId();
            UserVO userVO = this.findUserInfo(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), new String[0]);
            }
            long userSid = userVO.getSid();
            this.passwordService.verifyPasswordWithLdap(userId, userVO.getPwd(), userPw);
            this.securityQnaService.isExistSecurityQna(userSid);
            this.securityQnaService.verifySecurityQna(userSid, securityQuestion, securityAnswer);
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
        CommonResponseVO response = new CommonResponseVO();
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/registerPki"}, method={RequestMethod.POST})
    public CommonResponseVO registerPki(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="challenge", required=false) String challenge, @RequestParam(value="response", required=false) String response, @RequestParam(value="pw", required=false) String pw, @RequestParam(value="securityQuestion") String securityQuestion, @RequestParam(value="securityAnswer") String securityAnswer, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String logDetail = "";
        String userId = "";
        LogCode logCode = LogCode.USER_LOG_CERTIFICATION_REGISTER_SUCCESS;
        log.debug("agentId : " + agentId);
        log.debug("challenge : " + challenge);
        log.debug("response : " + response);
        log.debug("clientIP : " + clientIp);
        log.debug("deviceName : " + deviceName);
        try {
            SessionVO sessionVO;
            String secureSessionId = this.sessionHelpService.getSecureSessionId();
            if (StringUtil.isEmpty((CharSequence)secureSessionId)) {
                secureSessionId = session.getId();
            }
            if ((sessionVO = this.sessionService.findSessionBySessionId(secureSessionId)) == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession())) {
                throw new ISignPlusException(ISignPlusErrorCode.WRONG_REQUEST.getValue(), new String[0]);
            }
            userId = sessionVO.getUserId();
            UserVO userVO = this.findUserInfo(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
            }
            long userSid = userVO.getSid();
            userName = userVO.getNameKor();
            this.passwordService.verifyPasswordWithLdap(userId, userVO.getPwd(), pw);
            this.securityQnaService.isExistSecurityQna(userSid);
            this.securityQnaService.verifySecurityQna(userSid, securityQuestion, securityAnswer);
            this.pkiService.registerPkiInfo(userVO.getSid(), userId, challenge, response);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            UserVO dnInfo = this.userService.findUserById(userId);
            logDetail = MessageUtil.get((String)"PKI\ub4f1\ub85d_\uc778\uc99d\uc11cDN", null, (Locale)LocaleContextHolder.getLocale()) + " : " + dnInfo.getPkiDn();
        }
        catch (ISignPlusException e) {
            int i;
            log.debug("ISignPlusException : " + e.getMessage());
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_CERTIFICATION_REGISTER_FAIL;
            if (LogCode.USER_LOG_LOGIN_USER_PKI_CERT_VERIFY_FAIL.getLogCode().equals(e.getLogCode())) {
                for (i = 0; i < e.getArgs().length; ++i) {
                    resultMessage = resultMessage + e.getArgs()[i];
                    logDetail = logDetail + e.getArgs()[i];
                }
            } else if (LogCode.USER_LOG_LOGIN_USER_PKI_CERT_CTL_VERIFY_FAIL.getLogCode().equals(e.getLogCode())) {
                for (i = 0; i < e.getArgs().length; ++i) {
                    logDetail = logDetail + e.getArgs()[i];
                }
            }
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.PKI_REGISTER_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logDetail = e.getMessage();
            logCode = LogCode.USER_LOG_CERTIFICATION_REGISTER_FAIL;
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
        CommonResponseVO responseResult = new CommonResponseVO();
        responseResult.setResultCode(resultCode);
        responseResult.setResultMessage(resultMessage);
        log.debug("resultResponse : " + responseResult);
        return responseResult;
    }

    @ResponseBody
    @RequestMapping(value={"/registerUaf"}, method={RequestMethod.POST})
    public UafResponseVO requestUafReg(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="pw", required=false) String pw, @RequestParam(value="securityQuestion", required=false) String securityQuestion, @RequestParam(value="securityAnswer", required=false) String securityAnswer, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        String logDetail;
        LogCode logCode;
        String clientIp;
        String requestId;
        String userName;
        String userId;
        String resultMessage;
        String resultCode;
        UafResponseVO response;
        block10: {
            response = new UafResponseVO();
            resultCode = "";
            resultMessage = "";
            userId = "";
            userName = "";
            requestId = "";
            clientIp = Utility.getClientIP((HttpServletRequest)request);
            logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_SUCCESS;
            logDetail = "";
            String secureSessionId = this.sessionHelpService.getSecureSessionId();
            if (StringUtils.isEmpty((CharSequence)secureSessionId)) {
                secureSessionId = session.getId();
            }
            try {
                SessionVO sessionVO = this.sessionService.findSessionBySessionId(secureSessionId);
                if (sessionVO == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession())) {
                    throw new ISignPlusException(ISignPlusErrorCode.WRONG_REQUEST.getValue(), new String[0]);
                }
                userId = sessionVO.getUserId();
                if (StringUtils.isEmpty((CharSequence)pw)) {
                    throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
                }
                UserVO userVO = this.findUserInfo(userId);
                if (userVO == null) {
                    throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
                }
                long userSid = userVO.getSid();
                userName = userVO.getNameKor();
                this.passwordService.verifyPasswordWithLdap(userId, userVO.getPwd(), pw);
                this.securityQnaService.isExistSecurityQna(userSid);
                this.securityQnaService.verifySecurityQna(userSid, securityQuestion, securityAnswer);
                UafUserStatus regStatus = this.uafServerService.getUafUserStatus(userId);
                if (UafUserStatus.DEVICE_REGISTRATION_REQUIRED.equals((Object)regStatus)) {
                    requestId = this.uafService.generatorRequestId();
                    UafDeviceRegResponseVO uafDeviceRegResponseVO = this.uafServerService.requestUafDeviceReg(userId, requestId);
                    response.setAuthCode(uafDeviceRegResponseVO.getAuthCode());
                    response.setQrCode(uafDeviceRegResponseVO.getQrCode());
                    response.setUri(uafDeviceRegResponseVO.getUri());
                    resultCode = ISignPlusErrorCode.UAF_SERVER_DEVICE_REG_REQUEST_SUCCESS.getValue();
                    resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_DEVICE_REGISTRATION.getLogCode());
                    break block10;
                }
                if (UafUserStatus.UAF_REGISTRATION_REQUIRED.equals((Object)regStatus)) {
                    requestId = this.uafService.generatorRequestId();
                    this.uafServerService.pushUaf(UafPushRequestData.OpType.Reg, userId, requestId, "", UafAuthTypeVO.Auth_General);
                    resultCode = ISignPlusErrorCode.UAF_SERVER_UAF_REG_REQUEST_SUCCESS.getValue();
                    resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_FIDO_REGISTRATION.getLogCode());
                    break block10;
                }
                throw new ISignPlusException(ISignPlusErrorCode.UAF_REGISTERED_USER_FAIL, LogCode.USER_LOG_UAF_EXIST, new String[0]);
            }
            catch (ISignPlusException e) {
                resultCode = e.getErrorCode();
                resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
                log.debug("ISignPlusException : " + resultMessage);
                if (e.getLogCode() != null) {
                    logDetail = MessageUtil.get((Integer)e.getLogCode());
                }
                logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_FAIL;
            }
            catch (Exception e) {
                log.debug("Exception : " + e.getMessage());
                e.printStackTrace();
                resultCode = ISignPlusErrorCode.UAF_REGISTER_FAIL.getValue();
                resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_FAIL;
                logDetail = e.getMessage();
            }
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
        response.setRequestId(requestId);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/removeUafDevice"}, method={RequestMethod.POST})
    public UafResponseVO removeUafDevice(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="pw", required=false) String pw, @RequestParam(value="securityQuestion", required=false) String securityQuestion, @RequestParam(value="securityAnswer", required=false) String securityAnswer, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        UafResponseVO response = new UafResponseVO();
        String resultCode = "";
        String resultMessage = "";
        String userId = "";
        String userName = "";
        String requestId = "";
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        LogCode logCode = LogCode.USER_LOG_UAF_REMOVE_DEVICE_SUCCESS;
        String logDetail = "";
        String secureSessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)secureSessionId)) {
            secureSessionId = session.getId();
        }
        try {
            SessionVO sessionVO = this.sessionService.findSessionBySessionId(secureSessionId);
            if (sessionVO == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession())) {
                throw new ISignPlusException(ISignPlusErrorCode.WRONG_REQUEST.getValue(), new String[0]);
            }
            userId = sessionVO.getUserId();
            if (StringUtils.isEmpty((CharSequence)pw)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            UserVO userVO = this.findUserInfo(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
            }
            long userSid = userVO.getSid();
            userName = userVO.getNameKor();
            this.passwordService.verifyPasswordWithLdap(userId, userVO.getPwd(), pw);
            this.securityQnaService.isExistSecurityQna(userSid);
            this.securityQnaService.verifySecurityQna(userSid, securityQuestion, securityAnswer);
            this.uafServerService.removeUafDevice(userId);
            logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_DEVICE_REMOVE.getLogCode());
            resultCode = ISignPlusErrorCode.UAF_SERVER_RESULT_DEREG_COMPLETE.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            if (e.getLogCode() != null) {
                logDetail = MessageUtil.get((Integer)e.getLogCode());
            }
            logCode = LogCode.USER_LOG_UAF_REMOVE_DEVICE_FAIL;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.UAF_SERVER_UAF_DEVICE_DEREG_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_UAF_REMOVE_DEVICE_FAIL;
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
        response.setRequestId(requestId);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/removeUaf"}, method={RequestMethod.POST})
    public UafResponseVO requestUafDeReg(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="pw", required=false) String pw, @RequestParam(value="securityQuestion", required=false) String securityQuestion, @RequestParam(value="securityAnswer", required=false) String securityAnswer, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        UafResponseVO response = new UafResponseVO();
        String resultCode = "";
        String resultMessage = "";
        String userId = "";
        String userName = "";
        String requestId = "";
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        LogCode logCode = LogCode.USER_LOG_UAF_REMOVE_REQUEST_SUCCESS;
        String logDetail = "";
        String secureSessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)secureSessionId)) {
            secureSessionId = session.getId();
        }
        try {
            SessionVO sessionVO = this.sessionService.findSessionBySessionId(secureSessionId);
            if (sessionVO == null || ValidSessionType.INVALID.getType().equals(sessionVO.getValidSession())) {
                throw new ISignPlusException(ISignPlusErrorCode.WRONG_REQUEST.getValue(), new String[0]);
            }
            userId = sessionVO.getUserId();
            if (StringUtils.isEmpty((CharSequence)pw)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            UserVO userVO = this.findUserInfo(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
            }
            long userSid = userVO.getSid();
            userName = userVO.getNameKor();
            this.passwordService.verifyPasswordWithLdap(userId, userVO.getPwd(), pw);
            this.securityQnaService.isExistSecurityQna(userSid);
            this.securityQnaService.verifySecurityQna(userSid, securityQuestion, securityAnswer);
            requestId = this.uafService.generatorRequestId();
            this.uafServerService.pushUaf(UafPushRequestData.OpType.Dereg, userId, requestId, "", UafAuthTypeVO.Auth_General);
            resultCode = ISignPlusErrorCode.UAF_SERVER_UAF_DEREG_REQUEST_SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logDetail = MessageUtil.get((Integer)LogCode.USER_LOG_UAF_FIDO_REMOVE.getLogCode());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            if (e.getLogCode() != null) {
                logDetail = MessageUtil.get((Integer)e.getLogCode());
            }
            logCode = LogCode.USER_LOG_UAF_FIDO_REMOVE;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.UAF_SERVER_UAF_DEREG_REQUEST_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_UAF_REMOVE_REQUEST_FAIL;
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
        response.setRequestId(requestId);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }

    private UserVO findUserInfo(String userId) {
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
                userVO = this.ldapUserService.findUser(userId);
            }
            if (userVO != null) {
                userVO.setSid(tempVO.getSid());
                userVO.setUseIpControl(tempVO.getUseIpControl());
            }
        }
        return userVO;
    }

    private void sendMailUserTempOTPNumber(String to, List<String> motpTemporaryNumberList) {
        String subject = MessageUtil.get((String)"\uc0ac\uc6a9\uc790\ud3ec\ud138_\uc784\uc2dcOTP\uc774\uba54\uc77c_\ud0c0\uc774\ud2c0");
        StringBuffer bodyMsg = new StringBuffer();
        bodyMsg.append("<html>");
        bodyMsg.append("<body>");
        bodyMsg.append("<div>");
        int index = 1;
        for (String number : motpTemporaryNumberList) {
            bodyMsg.append("* ").append(index).append(". ").append(number).append("<br>");
            ++index;
        }
        bodyMsg.append("</div>");
        bodyMsg.append("</body>");
        bodyMsg.append("</html>");
        this.emailService.sendMail(subject, bodyMsg.toString(), to);
    }
}
