/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.openapi.eewin;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.password.PasswordService;
import com.pentasecurity.isignplus.password.model.PasswordInfoVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EEWinPasswordService {
    private static final Logger log = LoggerFactory.getLogger(EEWinPasswordService.class);
    @Autowired
    PasswordService passwordService;
    @Autowired
    private ConfigService configService;

    public void isValidAccountAndPasswordStatus(UserVO userVO, PasswordInfoVO passwordInfoVO, Integer databaseMode) throws Exception {
        this.passwordService.isValidClippingLevelOfNonPermanent(passwordInfoVO.getIncorrectNum(), passwordInfoVO.getIncorrectTime());
        if (passwordInfoVO.getIsDefaultPwd() > 0L) {
            throw new ISignPlusException(ISignPlusErrorCode.RESET_PW.getValue(), LogCode.USER_LOG_LOGIN_TEMPORARY_PASSWORD.getLogCode(), new String[0]);
        }
        this.passwordService.isValidPasswordPeriod(userVO.getPwd(), passwordInfoVO, databaseMode);
    }

    public void changePassword(UserVO userVO, String oldPassword, String newPassword) throws Exception {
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
        this.passwordService.isValidPasswordPolicy(newPassword, newPassword, oldPassword, userVO.getPwd(), minLengthLimitUse, minLength, lowerCaseUse, upperCaseUse, numberUse, specialCharUse, repeatCharUse, qwertUse, prevPasswordHistoryUse, prevPasswordHistoryCheckCount, userVO.getSid(), true);
        this.passwordService.changePassword(userVO.getSid(), newPassword);
    }

    public void setPassword(UserVO userVO, String newPassword) throws Exception {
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
        this.passwordService.isValidPasswordPolicy(newPassword, newPassword, "", userVO.getPwd(), minLengthLimitUse, minLength, lowerCaseUse, upperCaseUse, numberUse, specialCharUse, repeatCharUse, qwertUse, prevPasswordHistoryUse, prevPasswordHistoryCheckCount, userVO.getSid(), false);
        this.passwordService.changePassword(userVO.getSid(), newPassword);
    }
}
