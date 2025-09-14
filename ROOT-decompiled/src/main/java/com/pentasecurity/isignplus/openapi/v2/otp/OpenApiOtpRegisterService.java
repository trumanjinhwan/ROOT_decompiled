/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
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
package com.pentasecurity.isignplus.openapi.v2.otp;

import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.otp.OtpService;
import com.pentasecurity.isignplus.otp.model.DurationOtpVO;
import com.pentasecurity.isignplus.otp.model.OtpInfoVO;
import java.util.Date;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OpenApiOtpRegisterService {
    private static final Logger log = LoggerFactory.getLogger(OpenApiOtpRegisterService.class);
    @Autowired
    private OtpService otpService;
    @Autowired
    private IssacWebCrypto crypto;

    public String combineOtpKey(String serverKey, String clientKey) throws ISignPlusException {
        if (serverKey.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NO_INPUT_ID_SERVER_KEY.getValue(), new String[0]);
        }
        if (clientKey.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NO_INPUT_ID_CLIENT_KEY.getValue(), new String[0]);
        }
        return this.otpService.combineOtpKey(serverKey, clientKey);
    }

    public void verifyTempOtp(String otpKey, String testOtpNumber) throws ISignPlusException {
        if (otpKey.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NO_INPUT_ID_CLIENT_KEY.getValue(), new String[0]);
        }
        if (testOtpNumber.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NO_TEST_OTP_NUMBER.getValue(), new String[0]);
        }
        if (!this.otpService.verifyOtpNumber(otpKey, 0L, testOtpNumber)) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_INVALID_OTP_NUMBER.getValue(), new String[0]);
        }
    }

    public void registerOtp(UserVO userVO, String otpKey) throws Exception {
        if (userVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), new String[0]);
        }
        if (otpKey.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NO_INPUT_ID_CLIENT_KEY.getValue(), new String[0]);
        }
        this.otpService.registOtp(userVO.getSid(), otpKey);
    }

    public String generateDurationOtp(UserVO userVO, long timeStep) throws ISignPlusException {
        if (userVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), LogCode.USER_LOG_LOGIN_USER_ID_EMPTY.getLogCode(), new String[0]);
        }
        if (timeStep <= 0L) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_TEMP_EFFECTIVE_TIME_EMPTY.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
        }
        OtpInfoVO otpHistoryVO = this.otpService.findOtpInfoById(userVO.getId());
        if (otpHistoryVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_FOUND_HISTORY.getValue(), LogCode.USER_LOG_LOGIN_USER_OTP_HISTORY_EMPTY.getLogCode(), new String[0]);
        }
        if (StringUtils.isEmpty((CharSequence)otpHistoryVO.getMotpKey())) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_REGISTER_USER.getValue(), LogCode.USER_LOG_LOGIN_OTP_FAIL.getLogCode(), new String[0]);
        }
        String DurationOtp = "";
        try {
            this.otpService.deleteDurationOtp(userVO.getSid());
            long effectiveTime = System.currentTimeMillis() + 60000L * timeStep;
            DurationOtp = this.otpService.generatorNumber(8);
            DurationOtpVO durationOtpVO = new DurationOtpVO();
            durationOtpVO.setSid(userVO.getSid());
            durationOtpVO.setDurationOtp(this.crypto.hash(DurationOtp));
            durationOtpVO.setEffectiveTime(new Date(effectiveTime));
            this.otpService.insertDurationOtp(durationOtpVO);
        }
        catch (Exception e) {
            log.debug("generateDurationOtp => failed to generate Duration Otp");
        }
        return DurationOtp;
    }
}
