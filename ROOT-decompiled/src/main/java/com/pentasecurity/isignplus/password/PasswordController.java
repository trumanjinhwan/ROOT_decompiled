/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.model.CommonResponseVO
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.common.utility.captcha.CaptchaUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  javax.servlet.http.HttpSession
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.password;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.model.CommonResponseVO;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.common.utility.captcha.CaptchaUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.password.PasswordService;
import com.pentasecurity.isignplus.securityqna.SecurityQnaService;
import com.pentasecurity.isignplus.securityqna.model.SecurityQnaVO;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/password"})
public class PasswordController {
    private static final Logger log = LoggerFactory.getLogger(PasswordController.class);
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private SecurityQnaService securityQnaService;
    @Autowired
    private UserService userService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private AgentService agentService;

    public PasswordController() {
        log.debug("load PasswordController");
    }

    @RequestMapping(value={"/passwordChange.html"})
    public String passwordChangePage(@RequestParam(value="agentId") Long agentId, @RequestParam(value="userId") String userId, Model model) {
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("userId", (Object)userId);
        return "password/passwordChange";
    }

    @ResponseBody
    @RequestMapping(value={"/passwordChangeProcess"})
    public CommonResponseVO passwordChangeProcess(@RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="userId") String userId, @RequestParam(value="pw") String password, @RequestParam(value="newPw") String newPassword, @RequestParam(value="rePw") String rePassword, @RequestParam(value="clientIp", required=false) String clientIp, HttpServletRequest request) {
        CommonResponseVO responseResult = new CommonResponseVO();
        String resultCode = "";
        String resultMessage = "";
        if (StringUtil.isEmpty((CharSequence)clientIp)) {
            clientIp = Utility.getClientIP((HttpServletRequest)request);
        }
        try {
            UserVO userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), new String[0]);
            }
            boolean minLengthLimitUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_MIN_LENGTH_LIMIT_USE_B);
            int minLength = this.configService.getInt(ISignPlusConfigKey.PWD_POLICY_MIN_LENGTH_LIMIT_LENGTH_N);
            boolean lowerCaseUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_COMBINATION_LOWER_CASE_USE_B);
            boolean upperCaseUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_COMBINATION_UPPER_CASE_USE_B);
            boolean numberUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_COMBINATION_NUMBER_USE_B);
            boolean specialCharUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_COMBINATION_SPECIAL_CHAR_USE_B);
            boolean repeatCharUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_SAME_CHAR_USE_B);
            boolean qwertUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_QWERTY_CHAR_USE_B);
            boolean prevPasswordHistoryUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_PREVIOUS_HISTORY_USE_B);
            int prevPasswordHistoryCheckCount = this.configService.getInt(ISignPlusConfigKey.PWD_POLICY_PREVIOUS_HISTORY_CHECK_COUNT_N);
            this.passwordService.isValidPasswordPolicy(newPassword, rePassword, password, userVO.getPwd(), minLengthLimitUse, minLength, lowerCaseUse, upperCaseUse, numberUse, specialCharUse, repeatCharUse, qwertUse, prevPasswordHistoryUse, prevPasswordHistoryCheckCount, userVO.getSid(), true);
            this.passwordService.changePassword(userVO.getSid(), newPassword);
            UserLogDataVO userLogDataVO = new UserLogDataVO();
            userLogDataVO.setUserId(userId);
            userLogDataVO.setDttm(Utility.now());
            userLogDataVO.setAgentServiceId(agentId);
            userLogDataVO.setUserIp(clientIp);
            userLogDataVO.setLogCode(LogCode.USER_LOG_USER_PASSWORD_CHANGE_SUCCESS.getLogCode());
            this.loggerService.insertUserLog(userLogDataVO);
            resultCode = ISignPlusErrorCode.PASSWORD_CHANGE_SUCCESS.getValue();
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
        responseResult.setResultCode(resultCode);
        responseResult.setResultMessage(resultMessage);
        return responseResult;
    }

    @RequestMapping(value={"/userId.html"})
    public String userIdPage(@RequestParam(value="agentId", required=false) Long agentId, Model model, HttpServletRequest request) {
        if (agentId == null) {
            AgentVO agentVO = this.agentService.findDefaultAgent();
            log.debug("default Agent ID : " + agentVO.getSid());
            agentId = agentVO.getSid();
        }
        model.addAttribute("agentId", (Object)agentId);
        return "password/userId";
    }

    @ResponseBody
    @RequestMapping(value={"/checkUserId"}, method={RequestMethod.POST})
    public CommonResponseVO checkUserId(@RequestParam(value="userId") String userId, @RequestParam(value="agentId") Long agentId, @RequestParam(value="captcha") String captcha, HttpServletRequest request, HttpSession session) {
        CommonResponseVO responseResult = new CommonResponseVO();
        String resultCode = "";
        String resultMessage = "";
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        log.debug("captcha : " + captcha);
        try {
            String captchaAnswer = (String)session.getAttribute("SET_PASSWORD_USER_ID_PAGE_CAPTCHA");
            if (!captcha.equals(captchaAnswer)) {
                throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_ID_INVALID_CAPTCHA.getValue(), LogCode.USER_LOG_PASSWORD_SET_INVALID_CAPTCHA.getLogCode(), new String[0]);
            }
            UserVO userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), LogCode.USER_LOG_PASSWORD_SET_NO_EXIST_USER.getLogCode(), new String[0]);
            }
            this.securityQnaService.isExistSecurityQna(userVO.getSid());
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            UserLogDataVO userLogDataVO = new UserLogDataVO();
            userLogDataVO.setUserId(userId);
            userLogDataVO.setDttm(Utility.now());
            userLogDataVO.setAgentServiceId(agentId);
            userLogDataVO.setUserIp(clientIp);
            userLogDataVO.setLogCode(LogCode.USER_LOG_PASSWORD_SET_FAIL.getLogCode());
            userLogDataVO.setDetail(MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale()));
            this.loggerService.insertUserLog(userLogDataVO);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            UserLogDataVO userLogDataVO = new UserLogDataVO();
            userLogDataVO.setUserId(userId);
            userLogDataVO.setDttm(Utility.now());
            userLogDataVO.setAgentServiceId(agentId);
            userLogDataVO.setUserIp(clientIp);
            userLogDataVO.setLogCode(LogCode.USER_LOG_PASSWORD_SET_FAIL.getLogCode());
            userLogDataVO.setDetail(e.getMessage());
            this.loggerService.insertUserLog(userLogDataVO);
        }
        responseResult.setResultCode(resultCode);
        responseResult.setResultMessage(resultMessage);
        return responseResult;
    }

    @RequestMapping(value={"/passwordSet.html"})
    public String passwordSetPage(@RequestParam(value="agentId") Long agentId, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="question", required=false) String question, @RequestParam(value="answer", required=false) String answer, HttpServletRequest request, Model model) {
        if (StringUtil.isEmpty((CharSequence)userId) || StringUtil.isEmpty((CharSequence)question) || StringUtil.isEmpty((CharSequence)question)) {
            request.setAttribute("javax.servlet.error.status_code", (Object)200);
            request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.WRONG_REQUEST.getValue());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.WRONG_REQUEST.getValue()));
            return "forward:/error.html";
        }
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("question", (Object)question);
        model.addAttribute("answer", (Object)answer);
        return "password/passwordSet";
    }

    @ResponseBody
    @RequestMapping(value={"/passwordSetProcess"})
    public CommonResponseVO passwordSetProcess(@RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="userId") String userId, @RequestParam(value="question") String question, @RequestParam(value="answer") String answer, @RequestParam(value="newPw") String newPassword, @RequestParam(value="rePw") String rePassword, HttpServletRequest request) {
        CommonResponseVO responseResult = new CommonResponseVO();
        String resultCode = "";
        String resultMessage = "";
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        try {
            UserVO userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), LogCode.USER_LOG_PASSWORD_SET_NO_EXIST_USER.getLogCode(), new String[0]);
            }
            this.securityQnaService.isExistSecurityQna(userVO.getSid());
            this.securityQnaService.verifySecurityQna(userVO.getSid(), question, answer);
            boolean minLengthLimitUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_MIN_LENGTH_LIMIT_USE_B);
            int minLength = this.configService.getInt(ISignPlusConfigKey.PWD_POLICY_MIN_LENGTH_LIMIT_LENGTH_N);
            boolean lowerCaseUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_COMBINATION_LOWER_CASE_USE_B);
            boolean upperCaseUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_COMBINATION_UPPER_CASE_USE_B);
            boolean numberUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_COMBINATION_NUMBER_USE_B);
            boolean specialCharUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_COMBINATION_SPECIAL_CHAR_USE_B);
            boolean repeatCharUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_SAME_CHAR_USE_B);
            boolean qwertUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_QWERTY_CHAR_USE_B);
            boolean prevPasswordHistoryUse = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_PREVIOUS_HISTORY_USE_B);
            int prevPasswordHistoryCheckCount = this.configService.getInt(ISignPlusConfigKey.PWD_POLICY_PREVIOUS_HISTORY_CHECK_COUNT_N);
            this.passwordService.isValidPasswordPolicy(newPassword, rePassword, "", userVO.getPwd(), minLengthLimitUse, minLength, lowerCaseUse, upperCaseUse, numberUse, specialCharUse, repeatCharUse, qwertUse, prevPasswordHistoryUse, prevPasswordHistoryCheckCount, userVO.getSid(), false);
            this.passwordService.changePassword(userVO.getSid(), newPassword);
            UserLogDataVO userLogDataVO = new UserLogDataVO();
            userLogDataVO.setUserId(userId);
            userLogDataVO.setDttm(Utility.now());
            userLogDataVO.setAgentServiceId(agentId);
            userLogDataVO.setUserIp(clientIp);
            userLogDataVO.setLogCode(LogCode.USER_LOG_PASSWORD_SET_SUCCESS.getLogCode());
            this.loggerService.insertUserLog(userLogDataVO);
            resultCode = ISignPlusErrorCode.PASSWORD_CHANGE_SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            if (e.getLogCode() != null) {
                UserLogDataVO userLogDataVO = new UserLogDataVO();
                userLogDataVO.setUserId(userId);
                userLogDataVO.setDttm(Utility.now());
                userLogDataVO.setAgentServiceId(agentId);
                userLogDataVO.setUserIp(clientIp);
                userLogDataVO.setLogCode(LogCode.USER_LOG_PASSWORD_SET_FAIL.getLogCode());
                userLogDataVO.setDetail(MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale()));
                this.loggerService.insertUserLog(userLogDataVO);
            }
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            UserLogDataVO userLogDataVO = new UserLogDataVO();
            userLogDataVO.setUserId(userId);
            userLogDataVO.setDttm(Utility.now());
            userLogDataVO.setAgentServiceId(agentId);
            userLogDataVO.setUserIp(clientIp);
            userLogDataVO.setLogCode(LogCode.USER_LOG_PASSWORD_SET_FAIL.getLogCode());
            userLogDataVO.setDetail(e.getMessage());
            this.loggerService.insertUserLog(userLogDataVO);
        }
        responseResult.setResultCode(resultCode);
        responseResult.setResultMessage(resultMessage);
        return responseResult;
    }

    @ResponseBody
    @RequestMapping(value={"/getCaptcha"})
    public void captcha(HttpServletRequest request, HttpServletResponse response) {
        try {
            CaptchaUtil.makeTextImage((String)"SET_PASSWORD_USER_ID_PAGE_CAPTCHA", (HttpServletRequest)request, (HttpServletResponse)response);
        }
        catch (Exception e) {
            log.debug(e.getLocalizedMessage());
        }
    }

    @ResponseBody
    @RequestMapping(value={"/getCaptchaAudio"})
    public void getCaptchaAudio(HttpServletRequest request, HttpServletResponse response, HttpSession session) {
        try {
            String captcha = (String)session.getAttribute("SET_PASSWORD_USER_ID_PAGE_CAPTCHA");
            if (StringUtil.isNotEmpty((CharSequence)captcha)) {
                CaptchaUtil.makeTextAudio((String)captcha, (HttpServletResponse)response);
            }
        }
        catch (Exception e) {
            log.debug(e.getLocalizedMessage());
        }
    }

    @RequestMapping(value={"/securityQna.html"})
    public String securityQnaPage(@RequestParam(value="agentId") Long agentId, @RequestParam(value="userId") String userId, HttpServletRequest request, Model model) {
        UserVO userVO = this.userService.findUserById(userId);
        if (userVO == null) {
            request.setAttribute("javax.servlet.error.status_code", (Object)200);
            request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.WRONG_REQUEST.getValue());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.WRONG_REQUEST.getValue()));
            return "forward:/error.html";
        }
        SecurityQnaVO securityQnaVO = this.securityQnaService.findSecurityQnaBySid(userVO.getSid());
        if (securityQnaVO == null || StringUtil.isEmpty((CharSequence)securityQnaVO.getQuestion()) || StringUtil.isEmpty((CharSequence)securityQnaVO.getAnswer())) {
            request.setAttribute("javax.servlet.error.status_code", (Object)200);
            request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.WRONG_REQUEST.getValue());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.WRONG_REQUEST.getValue()));
            return "forward:/error.html";
        }
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("userId", (Object)userId);
        return "password/securityQna";
    }

    @ResponseBody
    @RequestMapping(value={"/verifySecurityQna"}, method={RequestMethod.POST})
    public CommonResponseVO verifySecurityQna(@RequestParam(value="userId") String userId, @RequestParam(value="question") String question, @RequestParam(value="answer") String answer, @RequestParam(value="agentId") Long agentId, HttpServletRequest request) {
        CommonResponseVO responseResult = new CommonResponseVO();
        String resultCode = "";
        String resultMessage = "";
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        try {
            UserVO userVO = this.userService.findUserById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), LogCode.USER_LOG_PASSWORD_SET_NO_EXIST_USER.getLogCode(), new String[0]);
            }
            this.securityQnaService.isExistSecurityQna(userVO.getSid());
            this.securityQnaService.verifySecurityQna(userVO.getSid(), question, answer);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
            UserLogDataVO userLogDataVO = new UserLogDataVO();
            userLogDataVO.setUserId(userId);
            userLogDataVO.setDttm(Utility.now());
            userLogDataVO.setAgentServiceId(agentId);
            userLogDataVO.setUserIp(clientIp);
            userLogDataVO.setLogCode(LogCode.USER_LOG_PASSWORD_SET_FAIL.getLogCode());
            userLogDataVO.setDetail(MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale()));
            this.loggerService.insertUserLog(userLogDataVO);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            UserLogDataVO userLogDataVO = new UserLogDataVO();
            userLogDataVO.setUserId(userId);
            userLogDataVO.setDttm(Utility.now());
            userLogDataVO.setAgentServiceId(agentId);
            userLogDataVO.setUserIp(clientIp);
            userLogDataVO.setLogCode(LogCode.USER_LOG_PASSWORD_SET_FAIL.getLogCode());
            userLogDataVO.setDetail(e.getMessage());
            this.loggerService.insertUserLog(userLogDataVO);
        }
        responseResult.setResultCode(resultCode);
        responseResult.setResultMessage(resultMessage);
        return responseResult;
    }
}
