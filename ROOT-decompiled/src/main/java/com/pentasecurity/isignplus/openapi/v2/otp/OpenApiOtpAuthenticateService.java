/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  TOTP.TOTP_Exception
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafServerPushResultVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.openapi.v2.otp;

import TOTP.TOTP_Exception;
import com.pentasecurity.isignplus.authentication.otp.OtpLoginService;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.uaf.model.UafServerPushResultVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.otp.OtpService;
import com.pentasecurity.isignplus.otp.model.DurationOtpVO;
import com.pentasecurity.isignplus.otp.model.OtpInfoVO;
import com.pentasecurity.isignplus.otp.model.OtpTemporaryNumberVO;
import com.pentasecurity.isignplus.uaf.UafServerOtpPushService;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Date;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OpenApiOtpAuthenticateService {
    private static final Logger log = LoggerFactory.getLogger(OpenApiOtpAuthenticateService.class);
    @Autowired
    private OtpService otpService;
    @Autowired
    private OtpLoginService otpLoginService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private UserService userService;
    @Autowired
    private UafServerOtpPushService uafServerOtpPushService;
    private final int DEFAULT_OTP_POLICY_TIME_STEP = 30;
    private final int DEFAULT_OTP_POLICY_TIME_STEP_WINDOW = 1;

    public void verify(String userId, String otpNumber) throws Exception {
        int timeStep = 0;
        int timeStepWindow = 0;
        long lastVerified = 0L;
        UserVO userVO = this.userService.findUserById(userId);
        try {
            timeStep = this.configService.getInt(ISignPlusConfigKey.OTP_POLICY_TIME_STEP_N.toString());
        }
        catch (Exception e) {
            timeStep = 30;
        }
        try {
            timeStepWindow = this.configService.getInt(ISignPlusConfigKey.OTP_POLICY_TIME_STEP_WINDOW_N.toString());
        }
        catch (Exception e) {
            timeStepWindow = 1;
        }
        OtpInfoVO otpHistoryVO = this.otpService.findOtpInfoById(userId);
        if (otpHistoryVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_FOUND_HISTORY.getValue(), LogCode.USER_LOG_LOGIN_USER_OTP_HISTORY_EMPTY.getLogCode(), new String[0]);
        }
        if (StringUtils.isEmpty((CharSequence)otpHistoryVO.getMotpKey())) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_REGISTER_USER.getValue(), LogCode.USER_LOG_LOGIN_OTP_FAIL.getLogCode(), new String[0]);
        }
        this.otpService.isValidClippingLevel(otpHistoryVO.getInCorrectNum());
        if (this.otpService.isValidTemporaryOtpNumber(userVO.getSid(), otpNumber)) {
            OtpTemporaryNumberVO otpTemporaryNumberVO = new OtpTemporaryNumberVO();
            otpTemporaryNumberVO.setSid(userVO.getSid());
            otpTemporaryNumberVO.setTemporaryMotpNumber(otpNumber);
            this.otpService.updateOtpTemporaryNumberUsed(otpTemporaryNumberVO);
            log.debug("Verify Temporary Otp => Success ");
            return;
        }
        if (this.otpLoginService.verifyDurationOtp(userVO.getSid(), otpNumber)) {
            DurationOtpVO LastVerifyTimeVO = new DurationOtpVO();
            LastVerifyTimeVO.setSid(userVO.getSid());
            LastVerifyTimeVO.setLastVerifyTime(new Date());
            this.otpService.updateDurationOtpLastVerifyTime(LastVerifyTimeVO);
            log.debug("Verify Duration Otp => Success ");
            return;
        }
        List<Long> possibleDateTimeList = this.otpService.getPossibleDateTimeList(otpHistoryVO.getLastVerified(), timeStep, timeStepWindow);
        boolean valid = false;
        try {
            for (Long possibleDateTime : possibleDateTimeList) {
                String serverOtp = this.otpService.generateOtp(otpHistoryVO.getMotpKey(), possibleDateTime);
                if (!otpNumber.equals(serverOtp)) continue;
                valid = true;
                lastVerified = possibleDateTime * 1000L * (long)timeStep;
                break;
            }
        }
        catch (TOTP_Exception e) {
            log.debug("TOTP_Exception : " + e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.OTP_FAIL_VERIFY_OTP_NUMBER.getValue(), LogCode.USER_LOG_LOGIN_OTP_FAIL.getLogCode(), new String[0]);
        }
        if (!valid) {
            this.otpService.updateIncorrectNum(userVO.getSid(), otpHistoryVO.getInCorrectNum() + 1, 0L);
            throw new ISignPlusException(ISignPlusErrorCode.OTP_INVALID_OTP_NUMBER_OR_REUSE.getValue(), LogCode.USER_LOG_LOGIN_OTP_FAIL.getLogCode(), new String[0]);
        }
        this.otpService.updateIncorrectNum(otpHistoryVO.getSid(), 0, lastVerified);
    }

    public void unlockOtp(String userId) {
        OtpInfoVO otpHistoryVO = this.otpService.findOtpInfoById(userId);
        if (otpHistoryVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_FOUND_HISTORY.getValue(), LogCode.USER_LOG_LOGIN_USER_OTP_HISTORY_EMPTY.getLogCode(), new String[0]);
        }
        if (StringUtils.isEmpty((CharSequence)otpHistoryVO.getMotpKey())) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_REGISTER_USER.getValue(), LogCode.USER_LOG_LOGIN_OTP_FAIL.getLogCode(), new String[0]);
        }
        this.otpService.updateIncorrectNum(otpHistoryVO.getSid(), 0, 0L);
    }

    public UafServerPushResultVO pushDeviceMessage(String userId) throws ISignPlusException {
        if (userId.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
        }
        String OtpType = this.configService.get(ISignPlusConfigKey.OTP_DEVICE_PUSH_TYPE_T);
        String pushTitle = this.configService.get(ISignPlusConfigKey.OTP_DEVICE_PUSH_TITLE_T);
        String pushMessage = this.configService.get(ISignPlusConfigKey.OTP_DEVICE_PUSH_MESSAGE_T);
        if (OtpType.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_PUSH_TYPE_NOT_EXIST.getValue(), new String[0]);
        }
        if (pushTitle.isEmpty()) {
            pushTitle = "OTP Login.";
        }
        if (pushMessage.isEmpty()) {
            pushMessage = "Click Sign in to OTP.";
        }
        return this.uafServerOtpPushService.pushUafForOtpDevice(pushTitle, pushMessage, OtpType, userId);
    }
}
