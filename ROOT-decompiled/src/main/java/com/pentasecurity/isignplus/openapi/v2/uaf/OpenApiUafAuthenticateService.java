/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushResponseVO
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.openapi.v2.uaf;

import com.pentasecurity.isignplus.authentication.uaf.UafLoginService;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData;
import com.pentasecurity.isignplus.core.uaf.model.UafPushResponseVO;
import com.pentasecurity.isignplus.openapi.v2.uaf.model.UafAuthenticateResult;
import com.pentasecurity.isignplus.uaf.UafServerService;
import com.pentasecurity.isignplus.uaf.UafService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OpenApiUafAuthenticateService {
    private static final Logger log = LoggerFactory.getLogger(OpenApiUafAuthenticateService.class);
    @Autowired
    private ConfigService configService;
    @Autowired
    private UafServerService uafServerService;
    @Autowired
    private UafService uafService;
    @Autowired
    private UafLoginService uafLoginService;

    public UafAuthenticateResult uafAuthenticate(String userId, String authType) {
        LogCode logCode;
        String resultCode = "";
        String requestId = "";
        String authCode = "";
        String qrCode = "";
        String authenticationCode = "";
        String logDetail = "";
        String userName = "";
        try {
            if (userId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_LOGIN_USER_ID_EMPTY, new String[0]);
            }
            requestId = this.uafService.generatorRequestId();
            boolean useAuthCode = this.configService.getBoolean(ISignPlusConfigKey.FIDO_UAF_AUTH_CODE_TRANSACTION_B);
            log.debug("useAuthCode : " + useAuthCode);
            if (useAuthCode && authType.equals("general")) {
                authCode = this.uafService.createPushCode(userId, requestId);
            }
            UafAuthTypeVO uafAuthType = authType.equals("qr") ? UafAuthTypeVO.Auth_QR : UafAuthTypeVO.Auth_General;
            UafPushResponseVO uafResponse = this.uafServerService.pushUaf(UafPushRequestData.OpType.Auth, userId, requestId, authCode, uafAuthType);
            if (authType.equals("qr")) {
                qrCode = uafResponse.getQrCode();
            } else {
                authenticationCode = authCode;
            }
            resultCode = ISignPlusErrorCode.UAF_SERVER_AUTH_PUSH_SUCCESS.getValue();
            logCode = LogCode.USER_LOG_UAF_AUTH_REQUEST_SUCCESS;
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            if (e.getLogCode() != null) {
                logDetail = MessageUtil.get((Integer)e.getLogCode());
            }
            logCode = LogCode.USER_LOG_UAF_AUTH_REQUEST_FAIL;
            requestId = "";
            authenticationCode = "";
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.UAF_SERVER_AUTH_PUSH_FAIL.getValue();
            log.debug("Authenticate Uaf By General Service Exception : " + e.getMessage());
            logCode = LogCode.USER_LOG_UAF_AUTH_REQUEST_FAIL;
            logDetail = e.getMessage();
            requestId = "";
            authenticationCode = "";
        }
        UafAuthenticateResult UafAuthenticateResult2 = new UafAuthenticateResult();
        UafAuthenticateResult2.setAuthenticationCode(authenticationCode);
        UafAuthenticateResult2.setResultId(requestId);
        UafAuthenticateResult2.setResultCode(resultCode);
        UafAuthenticateResult2.setLogCode(logCode);
        UafAuthenticateResult2.setLogDetail(logDetail);
        UafAuthenticateResult2.setUserName(userName);
        UafAuthenticateResult2.setQrCode(qrCode);
        return UafAuthenticateResult2;
    }

    public UafAuthenticateResult uafLoginProcess(String userId, String requestId) {
        LogCode logCode;
        String resultCode = "";
        String logDetail = "";
        try {
            if (StringUtils.isEmpty((CharSequence)userId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            LoginVO loginVO = new LoginVO();
            loginVO.setUserId(userId);
            loginVO.setRequestId(requestId);
            this.uafLoginService.verifyUserAccount(loginVO);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            logCode = LogCode.USER_LOG_AUTH_FIDO_SUCCESS;
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            logCode = LogCode.USER_LOG_AUTH_FAIL;
            if (e.getLogCode() != null) {
                logDetail = MessageUtil.get((Integer)e.getLogCode());
            }
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
            logCode = LogCode.USER_LOG_AUTH_FAIL;
            logDetail = e.getMessage();
        }
        UafAuthenticateResult UafAuthenticateResult2 = new UafAuthenticateResult();
        UafAuthenticateResult2.setResultCode(resultCode);
        UafAuthenticateResult2.setLogCode(logCode);
        UafAuthenticateResult2.setLogDetail(logDetail);
        return UafAuthenticateResult2;
    }
}
