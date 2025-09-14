/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.authentication.LoginTemplate
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.authentication.iat.authentication.manualotp;

import com.pentasecurity.isignplus.authentication.iat.IatService;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpAuthResult;
import com.pentasecurity.isignplus.core.authentication.LoginTemplate;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.iat.IatServerResultCode;
import com.pentasecurity.isignplus.iat.model.IatServerResultVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class IatManualOtpLoginService
extends LoginTemplate {
    private static final Logger log = LoggerFactory.getLogger(IatManualOtpLoginService.class);
    @Autowired
    private IatService iatService;

    public void verifyUserAccount(LoginVO loginVO) {
        String otpNumber = loginVO.getOtpNumber();
        String requestId = loginVO.getRequestId();
        log.debug("otpNumber : " + otpNumber);
        log.debug("requestId : " + requestId);
        if (StringUtils.isEmpty((CharSequence)otpNumber)) {
            throw new ISignPlusException(ISignPlusErrorCode.IAT_EMPTY_OTP_NUMBER.getValue(), LogCode.USER_LOG_IAT_EMPTY_OTP_NUMBER.getLogCode(), new String[0]);
        }
        if (StringUtils.isEmpty((CharSequence)requestId)) {
            throw new ISignPlusException(ISignPlusErrorCode.IAT_EMPTY_REQUEST_ID.getValue(), LogCode.USER_LOG_IAT_EMPTY_REQUEST_ID.getLogCode(), new String[0]);
        }
        IatManualOtpAuthResult result = this.iatService.authenticateManualOtp(otpNumber, requestId);
        IatServerResultCode iatServerResultCode = new IatServerResultCode();
        IatServerResultVO iatServerResultVO = IatServerResultCode.getIatServerResponseResult(result.getCode());
        if (!iatServerResultVO.resultCode.equals(ISignPlusErrorCode.SUCCESS.getValue())) {
            throw new ISignPlusException(iatServerResultVO.resultCode, iatServerResultVO.logCode.getLogCode(), new String[0]);
        }
    }
}
