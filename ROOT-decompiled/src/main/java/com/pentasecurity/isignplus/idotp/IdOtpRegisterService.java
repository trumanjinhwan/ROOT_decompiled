/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.model.CommonResponseVO
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.idotp;

import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.model.CommonResponseVO;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.idotp.model.IdOtpGenerateServerKeyResponseVO;
import com.pentasecurity.isignplus.idotp.model.IdOtpRegistResponseVO;
import com.pentasecurity.isignplus.idotp.util.IdOtpRegisterUtil;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class IdOtpRegisterService {
    private static final Logger log = LoggerFactory.getLogger(IdOtpRegisterService.class);
    @Autowired
    private UserService userService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private IdOtpRegisterUtil idOtpRegistUtil;

    public IdOtpRegistResponseVO registerOtp(String serverKey, String clientKey, Long agentId, String userId, String clientIp) {
        String resultCode = "";
        String resultMessage = "";
        String returnUrl = "/login.html?agentId=" + agentId;
        String userName = "";
        String logDetail = "";
        LogCode logCode = LogCode.USER_LOG_OTP_REGISTER_SUCCESS;
        log.debug("serverKey : " + serverKey);
        log.debug("clientKey : " + clientKey);
        log.debug("agentId : " + agentId);
        try {
            UserVO userVO = this.userService.findUserForOtpById(userId);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), new String[0]);
            }
            userName = userVO.getNameKor();
            String otpKey = this.idOtpRegistUtil.combineOtpKey(serverKey, clientKey);
            log.debug("otpKey : " + otpKey);
            this.idOtpRegistUtil.registerOtp(userVO.getSid(), otpKey);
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
        IdOtpRegistResponseVO response = new IdOtpRegistResponseVO();
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setReturnUrl(returnUrl);
        return response;
    }

    public IdOtpGenerateServerKeyResponseVO generateServerKey(String userId, String userPw) {
        IdOtpGenerateServerKeyResponseVO responseVO = new IdOtpGenerateServerKeyResponseVO();
        String resultCode = "";
        String resultMessage = "";
        String serialNumber = "";
        try {
            serialNumber = this.idOtpRegistUtil.generateSerialNumber(userPw);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            log.error(e.getMessage(), (Throwable)e);
            resultCode = ISignPlusErrorCode.OTP_FAIL_GENERATE_SERVER_KEY.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        responseVO.setResultCode(resultCode);
        responseVO.setResultMessage(resultMessage);
        responseVO.setServerKey(serialNumber);
        return responseVO;
    }

    public CommonResponseVO verifyOtpNumber(String serverKey, String clientKey, String otpNumber) {
        String otpKey = this.idOtpRegistUtil.combineOtpKey(serverKey, clientKey);
        String resultCode = "";
        String resultMessage = "";
        if (otpNumber.indexOf(32) > -1) {
            otpNumber = otpNumber.replace(" ", "");
        }
        try {
            boolean valid = this.idOtpRegistUtil.verifyOtpNumber(otpKey, 0L, otpNumber);
            resultCode = valid ? ISignPlusErrorCode.OTP_SUCCESS_VERIFY_OTP_NUMBER.getValue() : ISignPlusErrorCode.OTP_INVALID_OTP_NUMBER.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
        }
        CommonResponseVO responseVO = new CommonResponseVO();
        responseVO.setResultCode(resultCode);
        responseVO.setResultMessage(resultMessage);
        log.error("verify OtpNumber resultMEssage : " + resultMessage);
        return responseVO;
    }
}
