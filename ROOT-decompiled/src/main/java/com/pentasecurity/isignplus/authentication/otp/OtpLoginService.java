/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  TOTP.TOTP_Exception
 *  com.pentasecurity.isignplus.core.authentication.LoginTemplate
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.authentication.otp;

import TOTP.TOTP_Exception;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.authentication.LoginTemplate;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.otp.OtpService;
import com.pentasecurity.isignplus.otp.model.DurationOtpVO;
import com.pentasecurity.isignplus.otp.model.OtpInfoVO;
import com.pentasecurity.isignplus.otp.model.OtpTemporaryNumberVO;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Date;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OtpLoginService
extends LoginTemplate {
    private static final Logger log = LoggerFactory.getLogger(OtpLoginService.class);
    @Autowired
    private OtpService otpService;
    @Autowired
    private UserService userService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private IssacWebCrypto crypto;

    public void verifyUserAccount(LoginVO loginVO) {
        int timeStep = 0;
        int timeStepWindow = 0;
        long lastVerified = 0L;
        try {
            timeStep = this.configService.getInt(ISignPlusConfigKey.OTP_POLICY_TIME_STEP_N);
        }
        catch (Exception e) {
            timeStep = 30;
        }
        try {
            timeStepWindow = this.configService.getInt(ISignPlusConfigKey.OTP_POLICY_TIME_STEP_WINDOW_N);
        }
        catch (Exception e) {
            timeStepWindow = 1;
        }
        if (StringUtils.isEmpty((CharSequence)loginVO.getOtpNumber())) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NO_INPUT_OTP_NUMBER.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
        }
        if (StringUtils.isEmpty((CharSequence)loginVO.getUserId())) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
        }
        UserVO userVO = this.userService.findUserById(loginVO.getUserId());
        if (userVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_USER.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
        }
        OtpInfoVO otpInfoVO = this.otpService.findOtpInfoById(loginVO.getUserId());
        if (otpInfoVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_FOUND_HISTORY.getValue(), LogCode.USER_LOG_LOGIN_USER_OTP_HISTORY_EMPTY.getLogCode(), new String[0]);
        }
        if (StringUtils.isEmpty((CharSequence)otpInfoVO.getMotpKey())) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_REGISTER_USER.getValue(), LogCode.USER_LOG_LOGIN_USER_OTP_HISTORY_EMPTY.getLogCode(), new String[0]);
        }
        this.otpService.isValidClippingLevel(otpInfoVO.getInCorrectNum());
        if (this.isValidTemporayOtpNumber(userVO.getSid(), loginVO.getOtpNumber())) {
            loginVO.setTemporaryOtpNumber(true);
            loginVO.setSid(userVO.getSid());
        } else {
            if (this.verifyDurationOtp(userVO.getSid(), loginVO.getOtpNumber())) {
                loginVO.setTemporaryOtpNumber(true);
                loginVO.setSid(userVO.getSid());
                return;
            }
            loginVO.setTemporaryOtpNumber(false);
            List<Long> possibleDateTimeList = this.otpService.getPossibleDateTimeList(otpInfoVO.getLastVerified(), timeStep, timeStepWindow);
            boolean isValidOtpNumber = false;
            try {
                for (Long possibleDateTime : possibleDateTimeList) {
                    String serverOtp = this.otpService.generateOtp(otpInfoVO.getMotpKey(), possibleDateTime);
                    if (!loginVO.getOtpNumber().equals(serverOtp)) continue;
                    isValidOtpNumber = true;
                    lastVerified = possibleDateTime * 1000L * (long)timeStep;
                    break;
                }
            }
            catch (TOTP_Exception e) {
                log.debug("TOTP_Exception : " + e.getMessage());
                e.printStackTrace();
                throw new ISignPlusException(ISignPlusErrorCode.OTP_FAIL_VERIFY_OTP_NUMBER.getValue(), LogCode.USER_LOG_LOGIN_OTP_FAIL.getLogCode(), new String[0]);
            }
            if (isValidOtpNumber) {
                loginVO.setSid(userVO.getSid());
                loginVO.setLastVerified(lastVerified);
            } else {
                this.otpService.updateIncorrectNum(userVO.getSid(), otpInfoVO.getInCorrectNum() + 1, 0L);
                throw new ISignPlusException(ISignPlusErrorCode.OTP_INVALID_OTP_NUMBER_OR_REUSE.getValue(), LogCode.USER_LOG_LOGIN_OTP_FAIL.getLogCode(), new String[0]);
            }
        }
    }

    private boolean isValidTemporayOtpNumber(Long sid, String otpNumber) {
        List<OtpTemporaryNumberVO> tempNumberList = this.otpService.findValidOtpTemporaryNumberListBySid(sid);
        if (tempNumberList != null && tempNumberList.size() > 0) {
            for (OtpTemporaryNumberVO temp : tempNumberList) {
                if (!otpNumber.equals(temp.getTemporaryMotpNumber())) continue;
                return true;
            }
        }
        return false;
    }

    public boolean verifyDurationOtp(long userSid, String otpNumber) throws ISignPlusException {
        DurationOtpVO durationOtpVO = this.otpService.findValidDurationOtpVOById(userSid);
        if (durationOtpVO == null) {
            log.debug("verifyDurationOtp => durationOtpVO empty");
            return false;
        }
        boolean resultVerify = false;
        try {
            String durationOtp = durationOtpVO.getDurationOtp();
            Date currentTime = new Date();
            Date effectiveTime = durationOtpVO.getEffectiveTime();
            long diffTime = effectiveTime.getTime() - currentTime.getTime();
            if (diffTime > 0L) {
                String inputOtpHmac = this.crypto.hash(otpNumber);
                if (durationOtp.toUpperCase().equals(inputOtpHmac.toUpperCase())) {
                    resultVerify = true;
                }
            } else {
                log.debug("verifyDurationOtp => diffTime : " + diffTime);
            }
        }
        catch (Exception e) {
            log.debug("verifyDurationOtp => Exception error : " + e);
        }
        return resultVerify;
    }
}
