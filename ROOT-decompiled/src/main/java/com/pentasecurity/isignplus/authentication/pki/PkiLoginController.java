/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.core.java8.Base64
 *  com.penta.sdk.easig.IssacEASIGCONTEXT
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
package com.pentasecurity.isignplus.authentication.pki;

import com.github.scribejava.core.java8.Base64;
import com.penta.sdk.easig.IssacEASIGCONTEXT;
import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.pki.PkiLoginService;
import com.pentasecurity.isignplus.authentication.pki.PkiUserService;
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
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.pki.PkiService;
import com.pentasecurity.isignplus.session.SessionHelpService;
import com.pentasecurity.isignplus.session.SessionService;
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
@RequestMapping(value={"/authentication/pki"})
public class PkiLoginController {
    private static final Logger log = LoggerFactory.getLogger(PkiLoginController.class);
    @Autowired
    private PkiService pkiService;
    @Autowired
    private PkiUserService pkiUserService;
    @Autowired
    private PkiLoginService loginService;
    @Autowired
    private ExternaldbService externaldbService;
    @Autowired
    private UserService userService;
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

    @RequestMapping(value={"/pkiLogin.html"})
    public String pkiLoginPage(@RequestParam(value="agentId", required=false) Long agentId, HttpSession session, Model model) {
        UserVO userVO;
        SessionVO sessionVO;
        String pkiRegisterPageUrl = this.getPkiRegisterPageUrl(agentId);
        String secureSessionId = this.sessionHelpService.getSecureSessionId();
        log.debug("agentId : " + agentId);
        log.debug("secureSessionId : " + secureSessionId);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("pkiRegisterPageUrl", (Object)pkiRegisterPageUrl);
        String whiteList = this.configService.get(ISignPlusConfigKey.DAMO_WA_WHITE_LIST_T);
        model.addAttribute("whiteList", (Object)whiteList);
        boolean moveRegistPage = false;
        String userId = "";
        if (StringUtils.isEmpty((CharSequence)secureSessionId)) {
            secureSessionId = session.getId();
        }
        if ((sessionVO = this.sessionService.findSessionBySessionId(secureSessionId)) != null) {
            userId = sessionVO.getUserId();
        }
        if (StringUtil.isNotEmpty((CharSequence)userId) && (StringUtil.isEmpty((CharSequence)(userVO = this.findUserInfoForPki(userId)).getPkiDn()) || StringUtil.isEmpty((CharSequence)userVO.getPkiSn()))) {
            moveRegistPage = true;
        }
        if (moveRegistPage) {
            return "forward:" + pkiRegisterPageUrl;
        }
        IssacEASIGCONTEXT eaContext = new IssacEASIGCONTEXT();
        byte[] pbChallenge = null;
        try {
            pbChallenge = eaContext.MakeChallenge();
            String challenge = Base64.getEncoder().encodeToString(pbChallenge);
            model.addAttribute("challenge", (Object)challenge);
        }
        catch (Exception e) {
            throw e;
        }
        finally {
            if (eaContext != null) {
                eaContext.Delete();
            }
        }
        return "authentication/pki/pkiLogin";
    }

    @RequestMapping(value={"/loginProcess"}, method={RequestMethod.POST})
    public String pkiLoginProcess(HttpServletRequest request, HttpSession session, Model model, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="challenge", required=false) String challenge, @RequestParam(value="response", required=false) String response, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        String deviceName = "";
        String clientIp = "";
        String returnUrl = "";
        String resultCode = "";
        String resultMessage = "";
        String secureToken = "";
        String isToken = "";
        String reTry = "";
        String method = "";
        String sessionId = this.sessionHelpService.getSecureSessionId();
        AgentVO agentVO = new AgentVO();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        log.debug("agentId : " + agentId);
        log.debug("challenge : " + challenge);
        log.debug("response : " + response);
        log.debug("userAgent : " + userAgent);
        log.debug("sessionId : " + sessionId);
        try {
            agentVO = this.agentService.findAgent(agentId, true);
            clientIp = Utility.getClientIP((HttpServletRequest)request);
            deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
            log.debug("clientIP : " + clientIp);
            log.debug("deviceName : " + deviceName);
            LoginVO loginVO = new LoginVO(agentId.longValue(), AuthenticationType.PKI, clientIp, deviceName, sessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
            loginVO.setChallenge(challenge);
            loginVO.setResponse(response);
            secureToken = this.loginService.loginProcess(loginVO);
            log.debug("secureToken : " + secureToken);
            sessionId = loginVO.getSessionId();
            String authorizedAuthTypes = loginVO.getAuthorizedAuthTypes();
            returnUrl = this.agentService.getReturnUrlAfterAuthSuccess(agentVO, AuthenticationType.PKI, authorizedAuthTypes);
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
            if (LogCode.USER_LOG_LOGIN_USER_PKI_CERT_VERIFY_FAIL.getLogCode().equals(e.getLogCode())) {
                for (int i = 0; i < e.getArgs().length; ++i) {
                    resultMessage = resultMessage + e.getArgs()[i];
                }
            }
            log.debug("ISignPlusException : " + resultMessage);
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.PKI);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            returnUrl = this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.PKI);
        }
        this.sessionHelpService.setPageMovePermission(returnUrl);
        CommonAuthenticationResponseVO responseResult = new CommonAuthenticationResponseVO();
        responseResult.setResultCode(resultCode);
        responseResult.setSecureToken(secureToken);
        responseResult.setSecureSessionId(sessionId);
        responseResult.setResultMessage(resultMessage);
        responseResult.setReturnUrl(returnUrl);
        responseResult.setReturnUrl(isToken);
        log.debug("resultResponse : " + responseResult);
        model.addAttribute("resultCode", (Object)resultCode);
        model.addAttribute("resultMessage", (Object)resultMessage);
        model.addAttribute("secureToken", (Object)secureToken);
        model.addAttribute("secureSessionId", (Object)sessionId);
        model.addAttribute("returnUrl", (Object)returnUrl);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("isToken", (Object)isToken);
        model.addAttribute("reTry", (Object)reTry);
        model.addAttribute("method", (Object)method);
        return "authentication/send";
    }

    @RequestMapping(value={"/pkiRegister.html"})
    public String pkiRegisterPage(@RequestParam(value="agentId", required=false) long agentId, Model model) {
        log.debug("agentId : " + agentId);
        model.addAttribute("agentId", (Object)agentId);
        String whiteList = this.configService.get(ISignPlusConfigKey.DAMO_WA_WHITE_LIST_T);
        model.addAttribute("whiteList", (Object)whiteList);
        IssacEASIGCONTEXT eaContext = new IssacEASIGCONTEXT();
        byte[] pbChallenge = null;
        try {
            pbChallenge = eaContext.MakeChallenge();
            String challenge = Base64.getEncoder().encodeToString(pbChallenge);
            model.addAttribute("challenge", (Object)challenge);
        }
        catch (Exception e) {
            throw e;
        }
        finally {
            if (eaContext != null) {
                eaContext.Delete();
            }
        }
        return "authentication/pki/pkiRegister";
    }

    @ResponseBody
    @RequestMapping(value={"/registerProcess"}, method={RequestMethod.POST})
    public CommonAuthenticationResponseVO registerPki(HttpServletRequest request, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="challenge", required=false) String challenge, @RequestParam(value="response", required=false) String response, @RequestParam(value="id", required=false) String id, @RequestParam(value="pw", required=false) String pw, @RequestHeader(value="User-Agent", required=false) String userAgent) {
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        String sessionId = request.getSession().getId();
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String returnUrl = "";
        String resultCode = "";
        String resultMessage = "";
        String secureToken = "";
        String userName = "";
        String logDetail = "";
        LogCode logCode = LogCode.USER_LOG_CERTIFICATION_REGISTER_SUCCESS;
        log.debug("agentId : " + agentId);
        log.debug("challenge : " + challenge);
        log.debug("response : " + response);
        log.debug("clientIP : " + clientIp);
        log.debug("deviceName : " + deviceName);
        log.debug("sessionId : " + sessionId);
        try {
            UserVO userVO = this.pkiUserService.verifyUser(id, pw);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
            }
            userName = userVO.getNameKor();
            this.pkiService.registerPkiInfo(userVO.getSid(), id, challenge, response);
            returnUrl = "/login.html?agentId=" + agentId;
            log.debug("returnUrl : " + returnUrl);
            this.sessionHelpService.setPageMovePermission(returnUrl);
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
        userLogDataVO.setAgentServiceId(agentId);
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        CommonAuthenticationResponseVO responseResult = new CommonAuthenticationResponseVO();
        responseResult.setResultCode(resultCode);
        responseResult.setSecureToken(secureToken);
        responseResult.setSecureSessionId(sessionId);
        responseResult.setResultMessage(resultMessage);
        responseResult.setReturnUrl(returnUrl);
        log.debug("resultResponse : " + responseResult);
        return responseResult;
    }

    @ResponseBody
    @RequestMapping(value={"/verifyIdPw"}, method={RequestMethod.POST})
    public CommonResponseVO verifyIdPw(@RequestParam(value="id") String id, @RequestParam(value="pw") String pw, HttpServletRequest request, HttpSession session) {
        String resultCode = "";
        String resultMessage = "";
        log.debug("id : " + id);
        try {
            if (StringUtil.isEmpty((CharSequence)id)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
            }
            if (StringUtil.isEmpty((CharSequence)pw)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW.getValue(), new String[0]);
            }
            UserVO userVO = this.pkiUserService.verifyUser(id, pw);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
            }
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

    private String getPkiRegisterPageUrl(long agentId) {
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        String pkiRegisterPageUrl = "";
        pkiRegisterPageUrl = databaseMode == 1 || databaseMode == 3 ? this.configService.get(ISignPlusConfigKey.EXTERNAL_PKI_REGISTER_PAGE_URL_T) : "/authentication/pki/pkiRegister.html?agentId=" + agentId;
        return pkiRegisterPageUrl;
    }

    private UserVO findUserInfoForPki(String userId) {
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        UserVO userVo = null;
        if (databaseMode == 0) {
            userVo = this.userService.findUserById(userId);
        } else if (databaseMode == 1) {
            userVo = this.externaldbService.findUser(userId);
        } else if (databaseMode == 3) {
            UserVO tempVo;
            userVo = this.userService.findUserById(userId);
            if (userVo != null && (tempVo = this.externaldbService.findUser(userId)) != null) {
                userVo.setPkiDn(tempVo.getPkiDn());
                userVo.setPkiSn(tempVo.getPkiSn());
            }
        } else if (databaseMode == 4) {
            UserVO tempVo;
            userVo = this.externaldbService.findUser(userId);
            if (userVo != null && (tempVo = this.userService.findUserById(userId)) != null) {
                userVo.setPkiDn(tempVo.getPkiDn());
                userVo.setPkiSn(tempVo.getPkiSn());
            }
        } else {
            userVo = databaseMode == 2 ? this.userService.findUserById(userId) : this.userService.findUserById(userId);
        }
        return userVo;
    }
}
