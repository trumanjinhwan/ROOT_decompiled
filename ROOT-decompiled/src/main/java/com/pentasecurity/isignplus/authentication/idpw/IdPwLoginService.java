/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.core.authentication.LoginTemplate
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.authentication.idpw;

import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.core.authentication.LoginTemplate;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.password.PasswordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class IdPwLoginService
extends LoginTemplate {
    private static final Logger log = LoggerFactory.getLogger(IdPwLoginService.class);
    @Autowired
    private PasswordService passwordService;

    public void verifyUserAccount(LoginVO loginVO) {
        String userId = loginVO.getUserId();
        String userPw = loginVO.getUserPw();
        log.debug("userId : " + userId);
        try {
            if (StringUtil.isEmpty((CharSequence)userId) || StringUtil.isEmpty((CharSequence)userPw)) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_ID_OR_PW.getValue(), LogCode.USER_LOG_LOGIN_USER_ID_EMPTY.getLogCode(), new String[0]);
            }
            if (StringUtil.isEmpty((CharSequence)userPw)) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_ID_OR_PW.getValue(), LogCode.USER_LOG_LOGIN_USER_PASSWORD_EMPTY.getLogCode(), new String[0]);
            }
            this.passwordService.verifyLogin(userId, userPw);
        }
        catch (ISignPlusException e) {
            if (e.getCode().equals(ISignPlusErrorCode.NOTIFY_PASSWORD_CHANGE.getValue())) {
                loginVO.setNotifyChangePassword(true);
            }
            throw e;
        }
        catch (Exception e) {
            e.printStackTrace();
            throw new ISignPlusException(ISignPlusErrorCode.DB_INTERNAL_USER_ACCOUNT_FAIL.getValue(), LogCode.USER_LOG_LOGIN_FAIL.getLogCode(), new String[]{e.getMessage()});
        }
    }
}
