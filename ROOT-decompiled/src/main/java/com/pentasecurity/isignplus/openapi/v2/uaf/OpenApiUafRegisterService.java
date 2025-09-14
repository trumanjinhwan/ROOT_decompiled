/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafUserStatus
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.openapi.v2.uaf;

import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO;
import com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData;
import com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafUserStatus;
import com.pentasecurity.isignplus.openapi.v2.uaf.model.UafServerResult;
import com.pentasecurity.isignplus.uaf.UafServerService;
import com.pentasecurity.isignplus.uaf.UafService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OpenApiUafRegisterService {
    private static final Logger log = LoggerFactory.getLogger(OpenApiUafRegisterService.class);
    @Autowired
    private UafService uafService;
    @Autowired
    private UafServerService uafServerService;

    public UafServerResult registerProcessUaf(String userId) throws ISignPlusException {
        String resultId = "";
        if (userId.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
        }
        UafUserStatus regStatus = this.uafServerService.getUafUserStatus(userId);
        UafServerResult uafServerPushResult = new UafServerResult();
        if (UafUserStatus.DEVICE_REGISTRATION_REQUIRED.equals((Object)regStatus)) {
            resultId = this.uafService.generatorRequestId();
            UafDeviceRegResponseVO uafDeviceRegResponseVO = this.uafServerService.requestUafDeviceReg(userId, resultId);
            uafServerPushResult.setAuthCode(uafDeviceRegResponseVO.getAuthCode());
            uafServerPushResult.setQrCode(uafDeviceRegResponseVO.getQrCode());
            uafServerPushResult.setUri(uafDeviceRegResponseVO.getUri());
            uafServerPushResult.setResultId(resultId);
            uafServerPushResult.setResultCode(ISignPlusErrorCode.UAF_SERVER_DEVICE_REG_REQUEST_SUCCESS.getValue());
            uafServerPushResult.setLogCode(LogCode.USER_LOG_UAF_DEVICE_REGISTRATION);
        } else if (UafUserStatus.UAF_REGISTRATION_REQUIRED.equals((Object)regStatus)) {
            resultId = this.uafService.generatorRequestId();
            this.uafServerService.pushUaf(UafPushRequestData.OpType.Reg, userId, resultId, "", UafAuthTypeVO.Auth_General);
            uafServerPushResult.setResultCode(ISignPlusErrorCode.UAF_SERVER_UAF_REG_REQUEST_SUCCESS.getValue());
            uafServerPushResult.setLogCode(LogCode.USER_LOG_UAF_FIDO_REGISTRATION);
        } else {
            throw new ISignPlusException(ISignPlusErrorCode.UAF_REGISTERED_USER_FAIL, LogCode.USER_LOG_UAF_EXIST, new String[0]);
        }
        return uafServerPushResult;
    }

    public UafServerResult registerDeviceCompleteUaf(String userId, String resultId) {
        UafServerResult uafServerPushResult = new UafServerResult();
        try {
            if (userId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            if (resultId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.FIDO_INVALID_TRANSACTION_ID, LogCode.USER_LOG_UAF_WRONG_PARAM, new String[0]);
            }
            this.uafServerService.getUafResult(UafResultResponseVO.OpType.UAF_REG, userId, resultId);
            uafServerPushResult.setResultCode(ISignPlusErrorCode.UAF_SERVER_RESULT_REG_COMPLETE.getValue());
            uafServerPushResult.setLogCode(LogCode.USER_LOG_UAF_REGISTRATION_CHECK_SUCCESS);
        }
        catch (ISignPlusException e) {
            uafServerPushResult.setResultCode(e.getErrorCode());
            uafServerPushResult.setLogCode(LogCode.USER_LOG_UAF_REGISTRATION_CHECK_FAIL);
        }
        catch (Exception e) {
            uafServerPushResult.setResultCode(ISignPlusErrorCode.UAF_REGISTER_FAIL.getValue());
            uafServerPushResult.setLogCode(LogCode.USER_LOG_UAF_REGISTRATION_CHECK_FAIL);
        }
        return uafServerPushResult;
    }
}
