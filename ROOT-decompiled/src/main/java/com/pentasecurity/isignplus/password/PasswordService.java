/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.apache.commons.lang3.StringUtils
 *  org.passay.CharacterData
 *  org.passay.CharacterRule
 *  org.passay.EnglishCharacterData
 *  org.passay.EnglishSequenceData
 *  org.passay.IllegalSequenceRule
 *  org.passay.LengthRule
 *  org.passay.PasswordData
 *  org.passay.RepeatCharacterRegexRule
 *  org.passay.RuleResult
 *  org.passay.SequenceData
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Propagation
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.password;

import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.externaldb.ExternaldbService;
import com.pentasecurity.isignplus.ldap.LdapService;
import com.pentasecurity.isignplus.password.internal.PasswordMapper;
import com.pentasecurity.isignplus.password.model.PasswordInfoVO;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.passay.CharacterData;
import org.passay.CharacterRule;
import org.passay.EnglishCharacterData;
import org.passay.EnglishSequenceData;
import org.passay.IllegalSequenceRule;
import org.passay.LengthRule;
import org.passay.PasswordData;
import org.passay.RepeatCharacterRegexRule;
import org.passay.RuleResult;
import org.passay.SequenceData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordService {
    private static final Logger log = LoggerFactory.getLogger(PasswordService.class);
    @Autowired
    private PasswordMapper passwordMapper;
    @Autowired
    private IssacWebCrypto crypto;
    @Autowired
    private LdapService ldapUserService;
    @Autowired
    private ExternaldbService externaldbUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private ConfigService configService;

    public PasswordService() {
        log.debug("load PasswordService");
    }

    @Transactional(readOnly=true)
    public PasswordInfoVO findPasswordInfoBySid(long sid) {
        return this.passwordMapper.findPasswordInfoBySid(sid);
    }

    @Transactional(readOnly=true)
    public PasswordInfoVO findPasswordInfoById(String id) {
        return this.passwordMapper.findPasswordInfoById(id);
    }

    @Transactional(propagation=Propagation.REQUIRES_NEW, noRollbackFor={ISignPlusException.class})
    public void verifyLogin(String id, String password) throws Exception {
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        boolean enableAccessDeniedPermanent = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_ENABLE_ACCESS_DENIED_PERMANENT_B.name());
        boolean enableAccessDeniedTimeLimit = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_ENABLE_ACCESS_DENIED_B.name());
        UserVO userVO = null;
        UserVO tempVO = this.userService.findUserById(id);
        if (databaseMode == 0 || databaseMode == 3) {
            userVO = tempVO;
        } else {
            if (databaseMode == 1 || databaseMode == 4) {
                userVO = this.externaldbUserService.findUser(id);
            } else if (databaseMode == 2) {
                userVO = this.ldapUserService.verifyUser(id, password);
            }
            if (userVO != null) {
                if (tempVO == null) {
                    userVO.setSid(-1L);
                } else {
                    userVO.setSid(tempVO.getSid());
                    userVO.setUseIpControl(tempVO.getUseIpControl());
                }
            }
        }
        if (userVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.INVALID_ID_OR_PW.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
        }
        PasswordInfoVO passwordHistoryVO = this.findPasswordInfoBySid(userVO.getSid());
        if (passwordHistoryVO == null) {
            if (databaseMode == 0 || databaseMode == 3) {
                throw new ISignPlusException(ISignPlusErrorCode.NOT_FOUND_PASSWORD_HISTORY.getValue(), LogCode.USER_LOG_LOGIN_USER_PASSWORD_HISTORY_EMPTY.getLogCode(), new String[0]);
            }
            long userSid = this.userService.insertUserForExternalDb(userVO);
            this.insertPasswordInfoForExternalDb(userSid);
            this.userService.insertOtpInfoForExternalDb(userSid);
            passwordHistoryVO = this.findPasswordInfoBySid(userSid);
        }
        if (enableAccessDeniedPermanent) {
            this.isValidClippingLevelOfPermanent(passwordHistoryVO.getIncorrectNum());
        }
        if (enableAccessDeniedTimeLimit) {
            this.isValidClippingLevelOfNonPermanent(passwordHistoryVO.getIncorrectNum(), passwordHistoryVO.getIncorrectTime());
        }
        boolean validPassword = false;
        validPassword = databaseMode != 2 ? this.isValidPassword(password, userVO.getPwd()) : this.ldapUserService.verifyUser(id, password) != null;
        if (validPassword) {
            if (passwordHistoryVO.getIncorrectNum() > 0L) {
                this.updateIncorrectNumAndDate(userVO.getSid(), 0L);
            }
        } else {
            long remainIncorrectCount = 0L;
            long incorrectCount = passwordHistoryVO.getIncorrectNum() + 1L;
            this.updateIncorrectNumAndDate(userVO.getSid(), incorrectCount);
            if (enableAccessDeniedPermanent || enableAccessDeniedTimeLimit) {
                long maxIncorrectCount = 0L;
                if (enableAccessDeniedPermanent) {
                    maxIncorrectCount = this.configService.getInt(ISignPlusConfigKey.PWD_POLICY_CLIPPING_LEVEL_INVALID_COUNT_PERMANENT_N);
                }
                if (enableAccessDeniedTimeLimit) {
                    maxIncorrectCount = this.configService.getInt(ISignPlusConfigKey.PWD_POLICY_CLIPPING_LEVEL_INVALID_COUNT_N);
                }
                if ((remainIncorrectCount = maxIncorrectCount - incorrectCount) == 0L) {
                    int limitTime = this.configService.getInt(ISignPlusConfigKey.PWD_POLICY_CLIPPING_LEVEL_NO_SIGN_MINUTE_N);
                    if (enableAccessDeniedTimeLimit) {
                        throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_LOGIN.getValue(), LogCode.USER_LOG_LOGIN_PASSWORD_WRONG_DENY.getLogCode(), new String[]{String.valueOf(limitTime)});
                    }
                    if (enableAccessDeniedPermanent) {
                        throw new ISignPlusException(ISignPlusErrorCode.DO_ENABLE_ACCOUNT_LOCK.getValue(), LogCode.USER_LOG_LOGIN_PASSWORD_WRONG_DENY.getLogCode(), new String[0]);
                    }
                }
            }
            throw new ISignPlusException(ISignPlusErrorCode.INVALID_ID_OR_PW.getValue(), LogCode.USER_LOG_LOGIN_USER_PASSWORD_WRONG.getLogCode(), new String[]{String.valueOf(remainIncorrectCount)});
        }
        if (passwordHistoryVO.getIsDefaultPwd() > 0L) {
            throw new ISignPlusException(ISignPlusErrorCode.RESET_PW.getValue(), new String[0]);
        }
        this.isValidPasswordPeriod(this.crypto.hash(password), passwordHistoryVO, databaseMode);
    }

    public void isValidPasswordPeriod(String hashPassword, PasswordInfoVO passwordInfoVO, Integer databaseMode) throws Exception {
        if (passwordInfoVO.getIsDefaultPwd() > 0L) {
            throw new ISignPlusException(ISignPlusErrorCode.RESET_PW.getValue(), new String[0]);
        }
        int changeNotifyPeriod = this.configService.getInt(ISignPlusConfigKey.PWD_POLICY_CHANGE_PERIOD_N);
        if (this.doesNeedChangePassword(passwordInfoVO.getLastChangeDate(), new Date(), changeNotifyPeriod)) {
            if (databaseMode == 1 || databaseMode == 4 || databaseMode == 2) {
                if (StringUtils.isEmpty((CharSequence)passwordInfoVO.getLastChangePw())) {
                    passwordInfoVO.setLastChangePw(hashPassword);
                    this.passwordMapper.updateLastChangePasswordForExternalDb(passwordInfoVO);
                } else if (!hashPassword.equals(passwordInfoVO.getLastChangePw())) {
                    this.passwordMapper.updatePassword(passwordInfoVO.getSid());
                    return;
                }
            }
            if (this.doesMovePasswordChangePage()) {
                throw new ISignPlusException(ISignPlusErrorCode.MOVE_PASSWORD_CHANGE_PAGE.getValue(), LogCode.USER_LOG_LOGIN_EXPIRATION_PASSWORD.getLogCode(), new String[0]);
            }
            throw new ISignPlusException(ISignPlusErrorCode.NOTIFY_PASSWORD_CHANGE.getValue(), LogCode.USER_LOG_LOGIN_EXPIRATION_PASSWORD.getLogCode(), new String[0]);
        }
    }

    void updateIncorrectNumAndDate(long sid, long incorrectNum) {
        PasswordInfoVO passwordInfoVO = new PasswordInfoVO();
        passwordInfoVO.setSid(sid);
        passwordInfoVO.setIncorrectNum(incorrectNum);
        this.passwordMapper.updateIncorrectNumAndDate(passwordInfoVO);
    }

    private int getAccountLockingDuration() {
        return this.configService.getInt(ISignPlusConfigKey.PWD_POLICY_CLIPPING_LEVEL_NO_SIGN_MINUTE_N.toString());
    }

    void isValidClippingLevelOfPermanent(long incorrectNum) {
        if (incorrectNum < 1L) {
            return;
        }
        boolean countLimitExceeded = false;
        try {
            countLimitExceeded = this.isIncorrectPasswordCountLimitExceeded(incorrectNum);
        }
        catch (Exception e) {
            log.error(e.getMessage(), (Throwable)e);
            throw e;
        }
        if (countLimitExceeded) {
            throw new ISignPlusException(ISignPlusErrorCode.DO_ENABLE_ACCOUNT_LOCK.getValue(), LogCode.USER_LOG_LOGIN_PASSWORD_WRONG_DENY.getLogCode(), new String[0]);
        }
    }

    public void isValidClippingLevelOfNonPermanent(long incorrectNum, Date incorrectTime) {
        if (incorrectNum < 1L || incorrectTime == null) {
            return;
        }
        boolean countLimit = false;
        boolean timeLimit = false;
        try {
            countLimit = this.isIncorrectPasswordCountLimitExceeded(incorrectNum);
            timeLimit = this.isIncorrectPasswordLimitTime(incorrectTime);
        }
        catch (Exception e) {
            log.error(e.getMessage(), (Throwable)e);
            throw e;
        }
        if (countLimit && timeLimit) {
            throw new ISignPlusException(ISignPlusErrorCode.DO_NOT_LOGIN.getValue(), LogCode.USER_LOG_LOGIN_PASSWORD_WRONG_DENY.getLogCode(), new String[]{String.valueOf(this.getAccountLockingDuration())});
        }
    }

    private boolean isIncorrectPasswordCountLimitExceeded(long incorrectPasswordCount) {
        long limitCount = this.configService.getInt(ISignPlusConfigKey.PWD_POLICY_CLIPPING_LEVEL_INVALID_COUNT_N.toString());
        return incorrectPasswordCount >= limitCount;
    }

    private boolean isIncorrectPasswordLimitTime(Date incorrectTime) {
        int limitTime = this.getAccountLockingDuration();
        Calendar cal = Calendar.getInstance();
        cal.setTime(incorrectTime);
        cal.add(12, limitTime);
        Date loginLimitTime = cal.getTime();
        Date currentTime = Calendar.getInstance().getTime();
        return loginLimitTime.compareTo(currentTime) > 0;
    }

    public boolean isValidPassword(String inputPassword, String dbPassword) throws Exception {
        String encryptPassword = this.crypto.hash(inputPassword);
        log.debug("userPw : " + encryptPassword);
        return dbPassword.toUpperCase().equals(encryptPassword.toUpperCase());
    }

    boolean doesNeedChangePassword(Date lastChangeDate, Date currentDate, int changeNotifyPeriod) {
        if (changeNotifyPeriod <= 0) {
            return false;
        }
        boolean doesNeedPasswordChange = false;
        Calendar cal = Calendar.getInstance();
        cal.setTime(lastChangeDate);
        cal.add(2, changeNotifyPeriod);
        Date limitDate = cal.getTime();
        doesNeedPasswordChange = currentDate.compareTo(limitDate) > 0;
        return doesNeedPasswordChange;
    }

    boolean doesMovePasswordChangePage() {
        boolean automaticPasswordChangePage = this.configService.getBoolean(ISignPlusConfigKey.PWD_POLICY_CHANGE_PAGE_USE_B);
        return automaticPasswordChangePage;
    }

    public void isValidPasswordPolicy(String password, String rePassword, String oldPassword, String dbPassword, boolean minLengthLimitUse, int minLength, boolean lowerCaseUse, boolean upperCaseUse, boolean numberUse, boolean specialCharUse, boolean repeatCharUse, boolean qwertUse, boolean prevPasswordHistoryUse, int prevPasswordHistoryCheckCount, long userSid, boolean isCheckOldPassword) throws Exception {
        RuleResult ruleResult;
        LengthRule rule;
        int maxLength = 20;
        int sequencelimit = 4;
        boolean charcterLimit = true;
        if (isCheckOldPassword && StringUtil.isEmpty((CharSequence)oldPassword)) {
            throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_NO_INPUT_NOW.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
        }
        if (StringUtil.isEmpty((CharSequence)password)) {
            throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_NO_INPUT_NEW.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
        }
        if (StringUtil.isEmpty((CharSequence)rePassword)) {
            throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_NO_INPUT_REPEAT.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
        }
        if (!password.equals(rePassword)) {
            throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_NEW_NO_EQUAL_REPEAT.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
        }
        if (this.isValidPassword(password, dbPassword)) {
            throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_NOW_EQUAL_NEW.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
        }
        if (isCheckOldPassword && !this.isValidPassword(oldPassword, dbPassword)) {
            throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_INVALID_NOW.getValue(), LogCode.USER_LOG_LOGIN_USER_PASSWORD_WRONG.getLogCode(), new String[0]);
        }
        PasswordData passwordData = new PasswordData(password);
        if (minLengthLimitUse) {
            rule = new LengthRule(minLength, 20);
            ruleResult = rule.validate(passwordData);
            if (!ruleResult.isValid()) {
                throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_POLICY_LEGNTH.getValue(), LogCode.USER_LOG_USER_PASSWORD_CHANGE_POLICY_VIOLATION.getLogCode(), new String[]{String.valueOf(minLength), String.valueOf(20)});
            }
        } else {
            rule = new LengthRule(8, 20);
            ruleResult = rule.validate(passwordData);
            if (!ruleResult.isValid()) {
                throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_POLICY_LEGNTH.getValue(), LogCode.USER_LOG_USER_PASSWORD_CHANGE_POLICY_VIOLATION.getLogCode(), new String[]{String.valueOf(8), String.valueOf(20)});
            }
        }
        if (lowerCaseUse && !(ruleResult = (rule = new CharacterRule((CharacterData)EnglishCharacterData.LowerCase, 1)).validate(passwordData)).isValid()) {
            throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_POLICY_LOWERCASE.getValue(), LogCode.USER_LOG_USER_PASSWORD_CHANGE_POLICY_VIOLATION.getLogCode(), new String[0]);
        }
        if (upperCaseUse && !(ruleResult = (rule = new CharacterRule((CharacterData)EnglishCharacterData.UpperCase, 1)).validate(passwordData)).isValid()) {
            throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_POLICY_UPPERCASE.getValue(), LogCode.USER_LOG_USER_PASSWORD_CHANGE_POLICY_VIOLATION.getLogCode(), new String[0]);
        }
        if (numberUse && !(ruleResult = (rule = new CharacterRule((CharacterData)EnglishCharacterData.Digit, 1)).validate(passwordData)).isValid()) {
            throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_POLICY_NUMBER.getValue(), LogCode.USER_LOG_USER_PASSWORD_CHANGE_POLICY_VIOLATION.getLogCode(), new String[0]);
        }
        if (specialCharUse && !(ruleResult = (rule = new CharacterRule((CharacterData)EnglishCharacterData.Special, 1)).validate(passwordData)).isValid()) {
            throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_POLICY_SPECIAL.getValue(), LogCode.USER_LOG_USER_PASSWORD_CHANGE_POLICY_VIOLATION.getLogCode(), new String[0]);
        }
        if (repeatCharUse && !(ruleResult = (rule = new RepeatCharacterRegexRule(4)).validate(passwordData)).isValid()) {
            throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_POLICY_REPEAT.getValue(), LogCode.USER_LOG_USER_PASSWORD_CHANGE_POLICY_VIOLATION.getLogCode(), new String[0]);
        }
        if (qwertUse && !(ruleResult = (rule = new IllegalSequenceRule((SequenceData)EnglishSequenceData.USQwerty, 4, false)).validate(passwordData)).isValid()) {
            throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_POLICY_QWERT.getValue(), LogCode.USER_LOG_USER_PASSWORD_CHANGE_POLICY_VIOLATION.getLogCode(), new String[0]);
        }
        if (prevPasswordHistoryUse) {
            String hashPassword = this.crypto.hash(password);
            List<String> prevPasswordList = this.passwordMapper.findPrevPasswordHistory(userSid);
            HashMap<String, Object> hashMap = new HashMap<String, Object>();
            hashMap.put("sid", userSid);
            if (prevPasswordList != null && prevPasswordList.size() > 0) {
                int loopCount = 0;
                int prevPasswordListCount = prevPasswordList.size();
                loopCount = prevPasswordListCount > prevPasswordHistoryCheckCount ? prevPasswordHistoryCheckCount : prevPasswordListCount;
                for (int i = 0; i < loopCount; ++i) {
                    String hashPrevPassword = prevPasswordList.get(i);
                    if (!hashPrevPassword.equals(hashPassword)) continue;
                    throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_NEW_EQUAL_PREV.getValue(), LogCode.USER_LOG_USER_PASSWORD_CHANGE_EQUAL_PREV.getLogCode(), new String[0]);
                }
                if (prevPasswordListCount >= prevPasswordHistoryCheckCount) {
                    int deleteCount = prevPasswordListCount - prevPasswordHistoryCheckCount + 1;
                    hashMap.put("deleteCount", deleteCount);
                    this.passwordMapper.deletePrevPasswordHistory(hashMap);
                }
            }
            hashMap.put("password", dbPassword);
            this.passwordMapper.insertPrevPasswordHistory(hashMap);
        }
    }

    @Transactional
    public void changePassword(long sid, String password) throws Exception {
        this.userService.updatePassword(sid, this.crypto.hash(password));
        this.passwordMapper.updatePassword(sid);
    }

    public void insertPasswordInfoForExternalDb(long userSid) {
        this.passwordMapper.insertPasswordInfoForExternalDb(userSid);
    }

    public String getPasswordChangePageUrl() {
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        String passwordChangePageUrl = "";
        if (databaseMode == 1 || databaseMode == 2 || databaseMode == 4) {
            passwordChangePageUrl = this.configService.get(ISignPlusConfigKey.EXTERNAL_PASSWORD_CHANGE_PAGE_URL_T);
        }
        return passwordChangePageUrl;
    }

    public void verifyPassword(String savedHashPassword, String inputUserPw) throws ISignPlusException {
        try {
            if (StringUtil.isEmpty((CharSequence)inputUserPw)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW.getValue(), new String[0]);
            }
            String hashPassword = this.crypto.hash(inputUserPw);
            if (!hashPassword.toUpperCase().equals(savedHashPassword.toUpperCase())) {
                throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_INVALID_PW.getValue(), new String[0]);
            }
        }
        catch (ISignPlusException e) {
            throw e;
        }
        catch (Exception e) {
            throw new ISignPlusException(ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue(), new String[0]);
        }
    }

    public void verifyPasswordWithLdap(String userId, String savedHashPassword, String inputUserPw) {
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        if (databaseMode == 2) {
            if (this.ldapUserService.verifyUser(userId, inputUserPw) == null) {
                throw new ISignPlusException(ISignPlusErrorCode.PASSWORD_INVALID_PW.getValue(), new String[0]);
            }
        } else {
            this.verifyPassword(savedHashPassword, inputUserPw);
        }
    }
}
