/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.model.CommonResponseVO
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafUserStatus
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
package com.pentasecurity.isignplus.registauthentication;

import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.model.CommonResponseVO;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO;
import com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData;
import com.pentasecurity.isignplus.core.uaf.model.UafResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafUserStatus;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.otp.OtpService;
import com.pentasecurity.isignplus.otp.model.OtpRegistResponseVO;
import com.pentasecurity.isignplus.pki.PkiService;
import com.pentasecurity.isignplus.registauthentication.RegistAuthenticationUserService;
import com.pentasecurity.isignplus.session.SessionHelpService;
import com.pentasecurity.isignplus.uaf.UafServerService;
import com.pentasecurity.isignplus.uaf.UafService;
import com.pentasecurity.isignplus.user.UserService;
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
@RequestMapping(value={"/user/registauthentication"})
public class RegistAuthenticationController {
    private static final Logger log = LoggerFactory.getLogger(RegistAuthenticationController.class);
    @Autowired
    private OtpService otpService;
    @Autowired
    private PkiService pkiService;
    @Autowired
    private UafService uafService;
    @Autowired
    private RegistAuthenticationUserService registAuthenticationUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private UafServerService uafServerService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionHelpService sessionHelpService;

    public RegistAuthenticationController() {
        log.debug("load RegistAuthenticationController");
    }

    @RequestMapping(value={"/registAuthentication.html"})
    public String userPortalPage(Model model, HttpServletRequest request, HttpSession session) {
        boolean useOtp = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_OTP_B);
        boolean usePki = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_PKI_B);
        boolean useUaf = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_FIDO_UAF_B);
        String whiteList = this.configService.get(ISignPlusConfigKey.DAMO_WA_WHITE_LIST_T);
        int databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        String pkiRegisterPageUrl = this.configService.get(ISignPlusConfigKey.EXTERNAL_PKI_REGISTER_PAGE_URL_T);
        model.addAttribute("useOtp", (Object)useOtp);
        model.addAttribute("usePki", (Object)usePki);
        model.addAttribute("useUaf", (Object)useUaf);
        model.addAttribute("databaseMode", (Object)databaseMode);
        model.addAttribute("pkiRegisterPageUrl", (Object)pkiRegisterPageUrl);
        model.addAttribute("whiteList", (Object)whiteList);
        return "user/registAuthentication";
    }

    @ResponseBody
    @RequestMapping(value={"/verifyIdPw"}, method={RequestMethod.POST})
    public CommonResponseVO verifyIdPw(@RequestParam(value="id") String id, @RequestParam(value="pw") String pw, HttpServletRequest request, HttpSession session) {
        String resultCode = "";
        String resultMessage = "";
        log.debug("id : " + id);
        try {
            if (StringUtil.isEmpty((CharSequence)id)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            if (StringUtil.isEmpty((CharSequence)pw)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            this.registAuthenticationUserService.verifyUser(id, pw);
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
    @RequestMapping(value={"/registerOtp"}, method={RequestMethod.POST})
    public OtpRegistResponseVO registerOtp(HttpSession session, @RequestParam(value="serverKey") String serverKey, @RequestParam(value="clientKey") String clientKey, @RequestParam(value="userId") String userId, @RequestParam(value="userPw") String userPw, HttpServletRequest request) {
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String logDetail = "";
        String sessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = session.getId();
        }
        LogCode logCode = LogCode.USER_LOG_OTP_REGISTER_SUCCESS;
        log.debug("serverKey : " + serverKey);
        log.debug("clientKey : " + clientKey);
        log.debug("userId : " + userId);
        try {
            if (StringUtils.isEmpty((CharSequence)userId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)userPw)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            String otpKey = this.otpService.combineOtpKey(serverKey, clientKey);
            log.debug("otpKey : " + otpKey);
            UserVO userVO = this.registAuthenticationUserService.verifyUser(userId, userPw);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), new String[0]);
            }
            userName = userVO.getNameKor();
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
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        OtpRegistResponseVO response = new OtpRegistResponseVO();
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }

    @ResponseBody
    @RequestMapping(value={"/registerPki"}, method={RequestMethod.POST})
    public CommonResponseVO registerPki(HttpServletRequest request, @RequestParam(value="challenge", required=false) String challenge, @RequestParam(value="response", required=false) String response, @RequestParam(value="id", required=false) String id, @RequestParam(value="pw", required=false) String pw, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String logDetail = "";
        LogCode logCode = LogCode.USER_LOG_CERTIFICATION_REGISTER_SUCCESS;
        log.debug("challenge : " + challenge);
        log.debug("response : " + response);
        log.debug("clientIP : " + clientIp);
        log.debug("deviceName : " + deviceName);
        try {
            if (StringUtils.isEmpty((CharSequence)id)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)pw)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            UserVO userVO = this.registAuthenticationUserService.verifyUser(id, pw);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
            }
            userName = userVO.getNameKor();
            this.pkiService.registerPkiInfo(userVO.getSid(), id, challenge, response);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            UserVO dnInfo = this.userService.findUserById(id);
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
        userLogDataVO.setUserId(id);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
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
    public UafResponseVO requestUafReg(HttpServletRequest request, HttpSession session, @RequestParam(value="id", required=false) String id, @RequestParam(value="pw", required=false) String pw, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        String logDetail;
        LogCode logCode;
        String clientIp;
        String requestId;
        String userName;
        String resultMessage;
        String resultCode;
        UafResponseVO response;
        block10: {
            response = new UafResponseVO();
            resultCode = "";
            resultMessage = "";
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
                if (StringUtils.isEmpty((CharSequence)id)) {
                    throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
                }
                if (StringUtils.isEmpty((CharSequence)pw)) {
                    throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
                }
                UserVO userVO = this.registAuthenticationUserService.verifyUser(id, pw);
                if (userVO == null) {
                    throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST, LogCode.USER_LOG_LOGIN_USER_NO_EXIST, new String[0]);
                }
                userName = userVO.getNameKor();
                UafUserStatus regStatus = this.uafServerService.getUafUserStatus(id);
                if (UafUserStatus.DEVICE_REGISTRATION_REQUIRED.equals((Object)regStatus)) {
                    requestId = this.uafService.generatorRequestId();
                    UafDeviceRegResponseVO uafDeviceRegResponseVO = this.uafServerService.requestUafDeviceReg(id, requestId);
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
                    this.uafServerService.pushUaf(UafPushRequestData.OpType.Reg, id, requestId, "", UafAuthTypeVO.Auth_General);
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
        userLogDataVO.setUserId(id);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        response.setRequestId(requestId);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }
}
