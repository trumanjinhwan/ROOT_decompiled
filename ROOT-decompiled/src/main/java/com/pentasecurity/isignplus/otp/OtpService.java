/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  TOTP.TOTP
 *  TOTP.TOTP_Exception
 *  com.penta.sdk.se.IssacSECONTEXT
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  org.apache.commons.lang3.RandomStringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.otp;

import TOTP.TOTP;
import TOTP.TOTP_Exception;
import com.penta.sdk.se.IssacSECONTEXT;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.idotp.util.IdOtpPolicy;
import com.pentasecurity.isignplus.otp.internal.OtpMapper;
import com.pentasecurity.isignplus.otp.model.DurationOtpVO;
import com.pentasecurity.isignplus.otp.model.OtpInfoVO;
import com.pentasecurity.isignplus.otp.model.OtpTemporaryNumberVO;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.RandomStringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OtpService {
    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    @Autowired
    private OtpMapper otpMapper;
    @Autowired
    private ConfigService configService;

    @Transactional(readOnly=true)
    public OtpInfoVO findOtpInfoBySid(long sid) {
        return this.otpMapper.findOtpInfoBySid(sid);
    }

    @Transactional(readOnly=true)
    public OtpInfoVO findOtpInfoById(String id) {
        return this.otpMapper.findOtpInfoById(id);
    }

    @Transactional
    public void updateOtpKey(long sid, String otpKey) {
        OtpInfoVO otpInfoVO = new OtpInfoVO();
        otpInfoVO.setSid(sid);
        otpInfoVO.setMotpKey(otpKey);
        this.otpMapper.updateOtpKey(otpInfoVO);
    }

    public void updateIncorrectNum(long userSid, int inCorrectNum, long lastVerified) {
        OtpInfoVO otpInfoVO = new OtpInfoVO();
        otpInfoVO.setSid(userSid);
        otpInfoVO.setInCorrectNum(inCorrectNum);
        otpInfoVO.setLastVerified(lastVerified);
        this.otpMapper.updateIncorrectNum(otpInfoVO);
    }

    public int countValidOtpTemporaryNumberListBySid(long sid) {
        return this.otpMapper.countValidOtpTemporaryNumberListBySid(sid);
    }

    public List<OtpTemporaryNumberVO> findValidOtpTemporaryNumberListBySid(long sid) {
        return this.otpMapper.findValidOtpTemporaryNumberListBySid(sid);
    }

    public List<OtpTemporaryNumberVO> findValidOtpTemporaryNumberListById(String userId) {
        return this.otpMapper.findValidOtpTemporaryNumberListById(userId);
    }

    public OtpTemporaryNumberVO findValidOtpTemporaryNumberById(String userId) {
        return this.otpMapper.findValidOtpTemporaryNumberById(userId);
    }

    public DurationOtpVO findValidDurationOtpVOById(long sid) {
        return this.otpMapper.findDurationOtpBySid(sid);
    }

    @Transactional
    public void resetUserTemporaryOtpNumber(long userSid) {
        this.deleteOtpTemporaryNumber(userSid);
        for (int i = 1; i <= 5; ++i) {
            String tempNumber = this.generatorNumber(8);
            OtpTemporaryNumberVO otpTemporaryNumber = new OtpTemporaryNumberVO();
            otpTemporaryNumber.setSid(userSid);
            otpTemporaryNumber.setTemporaryMotpNumber(tempNumber);
            otpTemporaryNumber.setUsed("0");
            otpTemporaryNumber.setNo(i);
            this.insertOtpTemporaryNumber(otpTemporaryNumber);
        }
    }

    public void insertOtpTemporaryNumber(OtpTemporaryNumberVO otpTemporaryNumberVO) {
        this.otpMapper.insertOtpTemporaryNumber(otpTemporaryNumberVO);
    }

    public void insertDurationOtp(DurationOtpVO durationOtpVO) {
        this.otpMapper.insertDurationOtp(durationOtpVO);
    }

    public void updateDurationOtpLastVerifyTime(DurationOtpVO durationOtpVO) {
        this.otpMapper.updateDurationOtpLastVerifyTime(durationOtpVO);
    }

    public void updateOtpTemporaryNumberUsed(OtpTemporaryNumberVO otpTemporaryNumberVO) {
        this.otpMapper.updateOtpTemporaryNumberUsed(otpTemporaryNumberVO);
    }

    public void deleteOtpTemporaryNumber(long sid) {
        this.otpMapper.deleteOtpTemporaryNumber(sid);
    }

    public void deleteDurationOtp(long sid) {
        this.otpMapper.deleteDurationOtp(sid);
    }

    public String generateServerKey() {
        int timeStep = 0;
        String serverKey = "";
        String baseRandomValue = UUID.randomUUID().toString();
        try {
            timeStep = this.configService.getInt(ISignPlusConfigKey.OTP_POLICY_TIME_STEP_N);
        }
        catch (Exception e) {
            timeStep = 30;
        }
        try {
            String random_s = "";
            byte[] random_b = IssacSECONTEXT.MakeRandom((int)3);
            for (int i = 0; i < random_b.length; ++i) {
                byte c = random_b[i];
                random_s = random_s + String.format("%02X", c);
            }
            byte[] serial = IssacSECONTEXT.PBKDF_PKCS12_GetKey((int)3, (String)(baseRandomValue + random_s));
            for (int i = 0; i < serial.length; ++i) {
                byte c = serial[i];
                serverKey = serverKey + String.format("%02X", c);
            }
            if (timeStep > 0 && timeStep < 100) {
                serverKey = serverKey + "0";
            }
            serverKey = serverKey + timeStep;
            log.debug("serverkey : " + serverKey);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            throw new ISignPlusException(ISignPlusErrorCode.OTP_FAIL_GENERATE_SERVER_KEY);
        }
        return serverKey;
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

    public boolean verifyOtpNumber(String otpKey, long lastVerified, String otpNumber) {
        int timeStep = 0;
        int timeStepWindow = 0;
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
        return this.verifyOtpNumber(otpKey, lastVerified, otpNumber, timeStep, timeStepWindow);
    }

    public boolean verifyOtpNumber(String otpKey, long lastVerified, String otpNumber, int timeStep, int timeStepWindow) {
        boolean isValidOtpNumber = false;
        List<Long> possibleDateTimeList = this.getPossibleDateTimeList(lastVerified, timeStep, timeStepWindow);
        try {
            for (Long possibleDateTime : possibleDateTimeList) {
                String serverOtp = this.generateOtp(otpKey, possibleDateTime);
                if (!otpNumber.equals(serverOtp)) continue;
                isValidOtpNumber = true;
                break;
            }
        }
        catch (TOTP_Exception e) {
            log.debug("TOTP_Exception : " + e.getMessage());
            e.printStackTrace();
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
        log.debug("possibleDateTimeList.size() : " + possibleDateTimeList.size());
        return possibleDateTimeList;
    }

    public String generateOtp(String key, Long dateTime) throws TOTP_Exception {
        String hexEncodedKey = "";
        byte[] hexKey = IssacSECONTEXT.PBKDF_PKCS12_GetKey((int)128, (String)key);
        for (int i = 0; i < hexKey.length; ++i) {
            byte c = hexKey[i];
            hexEncodedKey = hexEncodedKey + String.format("%02X", c);
        }
        return TOTP.generateTOTP((String)hexEncodedKey, (String)Long.toString(dateTime), (String)"8", (String)"HmacSHA256");
    }

    public void registOtp(long sid, String otpKey) {
        this.updateOtpKey(sid, otpKey);
    }

    public String combineOtpKey(String serverKey, String clientKey) {
        String otpKey = serverKey.length() > 6 ? serverKey.substring(0, 6) + clientKey : serverKey + clientKey;
        return otpKey.toUpperCase();
    }

    public String generatorNumber(int length) {
        return RandomStringUtils.random((int)length, (String)"0123456789");
    }

    public void isValidClippingLevel(long incorrectNum) {
        int clippingLevelCount = 0;
        try {
            clippingLevelCount = this.configService.getInt(ISignPlusConfigKey.OTP_POLICY_CLIPPING_LEVEL_INVALID_COUNT_N.toString());
        }
        catch (Exception e) {
            clippingLevelCount = 5;
        }
        if (incorrectNum >= (long)clippingLevelCount) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_BLOCK.getValue(), LogCode.USER_LOG_LOGIN_OTP_WRONG_DENY.getLogCode(), new String[0]);
        }
    }

    public boolean isValidTemporaryOtpNumber(Long sid, String otpNumber) {
        List<OtpTemporaryNumberVO> tempNumberList = null;
        try {
            tempNumberList = this.findValidOtpTemporaryNumberListBySid(sid);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        if (tempNumberList != null && tempNumberList.size() > 0) {
            for (OtpTemporaryNumberVO temp : tempNumberList) {
                if (!otpNumber.equals(temp.getTemporaryMotpNumber())) continue;
                return true;
            }
        }
        return false;
    }

    public void loginPostProcess(LoginVO loginVO) {
        if (loginVO.isTemporaryOtpNumber()) {
            OtpTemporaryNumberVO otpTemporaryNumberVO = new OtpTemporaryNumberVO();
            otpTemporaryNumberVO.setSid(loginVO.getSid());
            otpTemporaryNumberVO.setTemporaryMotpNumber(loginVO.getOtpNumber());
            this.updateOtpTemporaryNumberUsed(otpTemporaryNumberVO);
        } else {
            this.updateIncorrectNum(loginVO.getSid(), 0, loginVO.getLastVerified());
        }
    }
}
