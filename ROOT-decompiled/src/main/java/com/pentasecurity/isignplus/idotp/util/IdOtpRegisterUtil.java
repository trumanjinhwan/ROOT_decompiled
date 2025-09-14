/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  TOTP.TOTP
 *  TOTP.TOTP_Exception
 *  com.penta.sdk.se.IssacSECONTEXT
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.idotp.IdOtpUtil
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Component
 */
package com.pentasecurity.isignplus.idotp.util;

import TOTP.TOTP;
import TOTP.TOTP_Exception;
import com.penta.sdk.se.IssacSECONTEXT;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.idotp.IdOtpUtil;
import com.pentasecurity.isignplus.idotp.model.IdOtpGenerateServerKeyResponseVO;
import com.pentasecurity.isignplus.idotp.util.IdOtpPolicy;
import com.pentasecurity.isignplus.otp.OtpService;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

@Component
public class IdOtpRegisterUtil
extends IdOtpUtil {
    private static final Logger log = LoggerFactory.getLogger(IdOtpRegisterUtil.class);
    private static final String DEFAULT_OTP_POLICY_TOTP_CRYPTO = "HmacSHA256";
    private static final String DEFAULT_OTP_POLICY_TOTP_RETURN_DIGITS = "8";
    @Autowired
    private OtpService otpService;
    @Autowired
    private ConfigService configService;

    public Object generateServerKey(String userId, String userPw) {
        IdOtpGenerateServerKeyResponseVO responseVO = new IdOtpGenerateServerKeyResponseVO();
        String resultCode = "";
        String resultMessage = "";
        String serialNumber = "";
        try {
            serialNumber = this.generateSerialNumber(userPw);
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

    public String generateSerialNumber(String key) throws Exception {
        IdOtpPolicy otpPolicy = IdOtpPolicy.createInstance(this.configService);
        String serialNumber = "";
        String randomString = "";
        byte[] buffer = IssacSECONTEXT.MakeRandom((int)3);
        for (int i = 0; i < buffer.length; ++i) {
            byte c = buffer[i];
            randomString = randomString + String.format("%02X", c);
        }
        byte[] serial = IssacSECONTEXT.PBKDF_PKCS12_GetKey((int)3, (String)(key + randomString));
        for (int i = 0; i < serial.length; ++i) {
            byte c = serial[i];
            serialNumber = serialNumber + String.format("%02X", c);
        }
        if (otpPolicy.getTimeStep() > 0 && otpPolicy.getTimeStep() < 100) {
            serialNumber = serialNumber + "0";
        }
        serialNumber = serialNumber + otpPolicy.getTimeStep();
        return serialNumber;
    }

    public boolean verifyOtpNumber(String otpKey, long lastVerified, String otpNumber) throws ISignPlusException {
        IdOtpPolicy otpPolicy = IdOtpPolicy.createInstance(this.configService);
        boolean isValidOtpNumber = false;
        List<Long> possibleDateTimeList = this.getPossibleDateTimeList(lastVerified, otpPolicy.getTimeStep(), otpPolicy.getTimeStepWindow());
        try {
            for (Long possibleDateTime : possibleDateTimeList) {
                String serverOtp = this.generateOtp(otpKey, possibleDateTime);
                if (!otpNumber.equals(serverOtp)) continue;
                isValidOtpNumber = true;
                break;
            }
        }
        catch (TOTP_Exception e) {
            log.debug(e.getMessage(), (Throwable)e);
            throw new ISignPlusException(ISignPlusErrorCode.OTP_FAIL_VERIFY_OTP_NUMBER.getValue(), new String[0]);
        }
        return isValidOtpNumber;
    }

    public List<Long> getPossibleDateTimeList(long lastVerified, int timeStep, int timeStepWindow) {
        ArrayList<Long> dateTimeList = new ArrayList<Long>();
        ArrayList<Long> possibleDateTimeList = new ArrayList<Long>();
        long currentTime = System.currentTimeMillis() / 1000L / (long)timeStep;
        dateTimeList.add(currentTime);
        for (int i = 0; i < timeStepWindow; ++i) {
            long beforeTime = currentTime - (long)(i + 1);
            long afterTime = currentTime + (long)(i + 1);
            dateTimeList.add(beforeTime);
            dateTimeList.add(afterTime);
        }
        if (lastVerified != 0L) {
            long lastVerifiedDateTime = lastVerified / 1000L / (long)timeStep;
            Iterator iterator = dateTimeList.iterator();
            while (iterator.hasNext()) {
                long dateTime = (Long)iterator.next();
                if (lastVerifiedDateTime >= dateTime) continue;
                possibleDateTimeList.add(dateTime);
            }
        } else {
            possibleDateTimeList = dateTimeList;
        }
        return possibleDateTimeList;
    }

    public String generateOtp(String key, Long dateTime) throws TOTP_Exception {
        String hexEncodedKey = "";
        byte[] hexKey = IssacSECONTEXT.PBKDF_PKCS12_GetKey((int)128, (String)key);
        for (int i = 0; i < hexKey.length; ++i) {
            byte c = hexKey[i];
            hexEncodedKey = hexEncodedKey + String.format("%02X", c);
        }
        return TOTP.generateTOTP((String)hexEncodedKey, (String)Long.toString(dateTime), (String)DEFAULT_OTP_POLICY_TOTP_RETURN_DIGITS, (String)DEFAULT_OTP_POLICY_TOTP_CRYPTO);
    }

    public void registerOtp(long sid, String otpKey) {
        this.otpService.updateOtpKey(sid, otpKey);
    }
}
