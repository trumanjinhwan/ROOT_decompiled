/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafServerPushResultVO
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.uaf;

import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.uaf.model.UafServerPushResultVO;
import org.springframework.stereotype.Service;

@Service
public class UafServerResultCode {
    public UafServerPushResultVO getUafServerResponseResult(String resutlCode) {
        if (resutlCode.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_INPUT_DATA.getValue(), LogCode.USER_LOG_UAF_INVALID_INPUT_DATA.getLogCode(), new String[0]);
        }
        UafServerPushResultVO pushResult = new UafServerPushResultVO();
        if (resultCode.DEVICE_REG_REQUEST_SUCCESS.name().equals(resutlCode)) {
            pushResult.resultCode = ISignPlusErrorCode.UAF_SERVER_UAF_REG_REQUEST_SUCCESS.getValue();
            pushResult.logCode = LogCode.USER_LOG_UAF_REGISTRATION_REQUEST_SUCCESS;
        } else if (resultCode.INVALID_INPUT_DATA.name().equals(resutlCode)) {
            pushResult.resultCode = ISignPlusErrorCode.UAF_SERVER_INVALID_INPUT_DATA.getValue();
            pushResult.logCode = LogCode.USER_LOG_UAF_INVALID_INPUT_DATA;
        } else if (!resultCode.REQUEST_ID_NEEDED.name().equals(resutlCode) && !resultCode.USER_EXIST.name().equals(resutlCode)) {
            if (resultCode.REQUEST_EXIST.name().equals(resutlCode)) {
                pushResult.resultCode = ISignPlusErrorCode.UAF_SERVER_REQUEST_EXIST.getValue();
                pushResult.logCode = LogCode.USER_LOG_UAF_REQUEST_EXIST;
            } else if (resultCode.INVALID_LICENSE.name().equals(resutlCode)) {
                pushResult.resultCode = ISignPlusErrorCode.UAF_SERVER_INVALID_LICENSE.getValue();
                pushResult.logCode = LogCode.USER_LOG_UAF_INVALID_LICENSE;
            } else if (resultCode.INVALID_SIGNATURE.name().equals(resutlCode)) {
                pushResult.resultCode = ISignPlusErrorCode.UAF_SERVER_INVALID_SIGNATURE.getValue();
                pushResult.logCode = LogCode.USER_LOG_UAF_INVALID_SIGNATURE;
            } else if (!resultCode.DEVICE_DEREG_REQUEST_SUCCESS.name().equals(resutlCode)) {
                if (resultCode.USER_DOES_NOT_EXIST.name().equals(resutlCode)) {
                    pushResult.resultCode = ISignPlusErrorCode.UAF_SERVER_USER_DOES_NOT_EXIST.getValue();
                    pushResult.logCode = LogCode.USER_LOG_UAF_USER_DOES_NOT_EXIST;
                } else if (resultCode.PUSH_SUCCESS.name().equals(resutlCode)) {
                    pushResult.resultCode = ISignPlusErrorCode.PUSH_DEVICE_SUCCESS.getValue();
                    pushResult.logCode = LogCode.USER_LOG_PUSH_SUCCESS;
                } else if (resultCode.USER_INACTIVATE.name().equals(resutlCode)) {
                    pushResult.resultCode = ISignPlusErrorCode.UAF_SERVER_USER_INACTIVATE.getValue();
                    pushResult.logCode = LogCode.USER_LOG_UAF_USER_INACTIVATE;
                } else if (resultCode.PUSH_FAILED.name().equals(resutlCode)) {
                    pushResult.resultCode = ISignPlusErrorCode.PUSH_DEVICE_FAIL.getValue();
                    pushResult.logCode = LogCode.USER_LOG_PUSH_FAIL;
                } else if (resultCode.PUSH_FAILED_INVALID_SETTING.name().equals(resutlCode)) {
                    pushResult.resultCode = ISignPlusErrorCode.UAF_SERVER_PUSH_FAILED_INVALID_SETTING.getValue();
                    pushResult.logCode = LogCode.USER_LOG_UAF_PUSH_FAILED_INVALID_SETTING;
                } else if (resultCode.PUSH_FAILED_DEVICE_UNREGISTERED.name().equals(resutlCode)) {
                    pushResult.resultCode = ISignPlusErrorCode.UAF_SERVER_PUSH_FAILED_DEVICE_UNREGISTERED.getValue();
                    pushResult.logCode = LogCode.USER_LOG_UAF_PUSH_FAILED_DEVICE_UNREGISTERED;
                } else if (resultCode.UAF_KEY_EXIST.name().equals(resutlCode) || resultCode.UAF_KEY_DOES_NOT_EXIST.name().equals(resutlCode) || resultCode.INVALID_OPERATION.name().equals(resutlCode) || resultCode.PRE_UAF_REQUEST_SUCCESS.name().equals(resutlCode) || resultCode.REQUEST_SUCCESS.name().equals(resutlCode) || resultCode.REQUEST_FAIL.name().equals(resutlCode) || resultCode.REQUEST_PROCEEDING.name().equals(resutlCode) || resultCode.RESULT_NOT_FOUND.name().equals(resutlCode) || resultCode.TIME_OUT.name().equals(resutlCode) || resultCode.DEVICE_REGISTRATION_REQUIRED.name().equals(resutlCode) || resultCode.UAF_REGISTRATION_REQUIRED.name().equals(resutlCode) || resultCode.UAF_REGISTRATION_COMPLETED.name().equals(resutlCode) || resultCode.LOG_VERIFY_REQUEST_SUCCESS.name().equals(resutlCode) || resultCode.INVALID_LOG_TYPE.name().equals(resutlCode)) {
                    // empty if block
                }
            }
        }
        return pushResult;
    }

    public static enum resultCode {
        DEVICE_REG_REQUEST_SUCCESS,
        INVALID_INPUT_DATA,
        REQUEST_ID_NEEDED,
        USER_EXIST,
        REQUEST_EXIST,
        INVALID_LICENSE,
        INVALID_SIGNATURE,
        DEVICE_DEREG_REQUEST_SUCCESS,
        USER_DOES_NOT_EXIST,
        PUSH_SUCCESS,
        USER_INACTIVATE,
        PUSH_FAILED,
        PUSH_FAILED_INVALID_SETTING,
        PUSH_FAILED_DEVICE_UNREGISTERED,
        UAF_KEY_EXIST,
        UAF_KEY_DOES_NOT_EXIST,
        INVALID_OPERATION,
        PRE_UAF_REQUEST_SUCCESS,
        REQUEST_SUCCESS,
        REQUEST_FAIL,
        REQUEST_PROCEEDING,
        RESULT_NOT_FOUND,
        TIME_OUT,
        DEVICE_REGISTRATION_REQUIRED,
        UAF_REGISTRATION_REQUIRED,
        UAF_REGISTRATION_COMPLETED,
        LOG_VERIFY_REQUEST_SUCCESS,
        INVALID_LOG_TYPE;

    }
}
