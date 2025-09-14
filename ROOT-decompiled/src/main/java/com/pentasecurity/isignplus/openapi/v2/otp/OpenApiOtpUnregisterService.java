/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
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

import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.otp.OtpService;
import com.pentasecurity.isignplus.otp.model.OtpInfoVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OpenApiOtpUnregisterService {
    private static final Logger log = LoggerFactory.getLogger(OpenApiOtpUnregisterService.class);
    @Autowired
    private OtpService otpService;

    public void removeOtpUserInfo(Long sid) throws Exception {
        this.otpService.deleteOtpTemporaryNumber(sid);
        this.otpService.updateOtpKey(sid, "");
    }

    public void removeDurationOtpInfo(UserVO userVO) throws Exception {
        OtpInfoVO otpHistoryVO = this.otpService.findOtpInfoById(userVO.getId());
        if (otpHistoryVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_FOUND_HISTORY.getValue(), LogCode.USER_LOG_LOGIN_USER_OTP_HISTORY_EMPTY.getLogCode(), new String[0]);
        }
        if (StringUtils.isEmpty((CharSequence)otpHistoryVO.getMotpKey())) {
            throw new ISignPlusException(ISignPlusErrorCode.OTP_NOT_REGISTER_USER.getValue(), LogCode.USER_LOG_LOGIN_OTP_FAIL.getLogCode(), new String[0]);
        }
        this.otpService.deleteDurationOtp(userVO.getSid());
    }
}
