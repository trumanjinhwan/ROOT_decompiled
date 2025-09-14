/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.iat;

import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.iat.model.IatServerResultVO;
import org.springframework.stereotype.Service;

@Service
public class IatServerResultCode {
    public static IatServerResultVO getIatServerResponseResult(String code) {
        if (code.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_INPUT_DATA.getValue(), LogCode.USER_LOG_UAF_INVALID_INPUT_DATA.getLogCode(), new String[0]);
        }
        IatServerResultVO result = new IatServerResultVO();
        if (resultCode.SUCCESS.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_SUCCESS;
        } else if (resultCode.UNKNOWN.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_UNKNOWN.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_UNKNOWN;
        } else if (resultCode.DEVICE_NOTFOUND.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_DEVICE_NOTFOUND.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_DEVICE_NOTFOUND;
        } else if (resultCode.SERVICE_NOTFOUND.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_SERVICE_NOTFOUND.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_SERVICE_NOTFOUND;
        } else if (resultCode.REGISTOR_NOTFOUND.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_REGISTOR_NOTFOUND.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_REGISTOR_NOTFOUND;
        } else if (resultCode.INCORRECT_AUTHTYPE_INFO.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_INCORRECT_AUTHTYPE_INFO.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_INCORRECT_AUTHTYPE_INFO;
        } else if (resultCode.HASH_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_HASH_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_HASH_FAILURE;
        } else if (resultCode.AUTHTYPE_REGISTER_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_AUTHTYPE_REGISTER_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_AUTHTYPE_REGISTER_FAILURE;
        } else if (resultCode.AUTHENTICATE_PUSH_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_AUTHENTICATE_PUSH_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_AUTHENTICATE_PUSH_FAILURE;
        } else if (resultCode.ALREADY_REGISTERED_AUTHTYPE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_ALREADY_REGISTERED_AUTHTYPE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_ALREADY_REGISTERED_AUTHTYPE;
        } else if (resultCode.AUTHTYPE_NOTFOUND.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_AUTHTYPE_NOTFOUND.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_AUTHTYPE_NOTFOUND;
        } else if (resultCode.DEVICE_REGISTER_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_DEVICE_REGISTER_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_DEVICE_REGISTER_FAILURE;
        } else if (resultCode.ALREADY_REGISTERED_DEVICE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_ALREADY_REGISTERED_DEVICE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_ALREADY_REGISTERED_DEVICE;
        } else if (resultCode.GENERATE_QR_CODE_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_GENERATE_QR_CODE_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_GENERATE_QR_CODE_FAILURE;
        } else if (resultCode.REQUEST_RESULT_NOTFOUND.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_REQUEST_RESULT_NOTFOUND.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_REQUEST_RESULT_NOTFOUND;
        } else if (resultCode.EXPIRED_REQUEST_RESULT.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_EXPIRED_REQUEST_RESULT.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_EXPIRED_REQUEST_RESULT;
        } else if (resultCode.UNCOMPLETED_REQUEST_RESULT.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_UNCOMPLETED_REQUEST_RESULT.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_UNCOMPLETED_REQUEST_RESULT;
        } else if (resultCode.INVALID_REQUEST_RESULT.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_INVALID_REQUEST_RESULT.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_INVALID_REQUEST_RESULT;
        } else if (resultCode.AUTHENTICATION_NOT_COMPLETION.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_AUTHENTICATION_NOT_COMPLETION.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_AUTHENTICATION_NOT_COMPLETION;
        } else if (resultCode.REGISTRATION_NOT_COMPLETION.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_REGISTRATION_NOT_COMPLETION.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_REGISTRATION_NOT_COMPLETION;
        } else if (resultCode.PUSH_FAILURE_INVALID_SETTING.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_PUSH_FAILURE_INVALID_SETTING.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_PUSH_FAILURE_INVALID_SETTING;
        } else if (resultCode.PUSH_FAILURE_DEVICE_UNREGISTERED.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_PUSH_FAILURE_DEVICE_UNREGISTERED.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_PUSH_FAILURE_DEVICE_UNREGISTERED;
        } else if (resultCode.PUSH_FAILURE_SERVER_ERROR.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_PUSH_FAILURE_SERVER_ERROR.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_PUSH_FAILURE_SERVER_ERROR;
        } else if (resultCode.AUTHENTICATE_REQUEST_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_AUTHENTICATE_REQUEST_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_AUTHENTICATE_REQUEST_FAILURE;
        } else if (resultCode.INVALID_METHOD_ARGUMENT.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_INVALID_METHOD_ARGUMENT.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_INVALID_METHOD_ARGUMENT;
        } else if (resultCode.AUTHENTICATE_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_AUTHENTICATE_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_AUTHENTICATE_FAILURE;
        } else if (resultCode.AUTHENTICATION_SUCCESS.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_AUTHENTICATION_SUCCESS.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_AUTHENTICATION_SUCCESS;
        } else if (resultCode.AUTHENTICATION_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_AUTHENTICATION_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_AUTHENTICATION_FAILURE;
        } else if (resultCode.REQUEST_AUTHENTICATION_SUCCESS.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_REQUEST_AUTHENTICATION_SUCCESS.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_REQUEST_AUTHENTICATION_SUCCESS;
        } else if (resultCode.REQUEST_AUTHENTICATION_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_REQUEST_AUTHENTICATION_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_REQUEST_AUTHENTICATION_FAILURE;
        } else if (resultCode.PRE_AUTHENTICATION_SUCCESS.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_PRE_AUTHENTICATION_SUCCESS.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_PRE_AUTHENTICATION_SUCCESS;
        } else if (resultCode.PRE_AUTHENTICATION_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_PRE_AUTHENTICATION_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_PRE_AUTHENTICATION_FAILURE;
        } else if (resultCode.REGISTRATION_SUCCESS.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_REGISTRATION_SUCCESS.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_REGISTRATION_SUCCESS;
        } else if (resultCode.REGISTRATION_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_REGISTRATION_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_REGISTRATION_FAILURE;
        } else if (resultCode.PRE_REGISTRATION_SUCCESS.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_PRE_REGISTRATION_SUCCESS.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_PRE_REGISTRATION_SUCCESS;
        } else if (resultCode.PRE_REGISTRATION_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_PRE_REGISTRATION_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_PRE_REGISTRATION_FAILURE;
        } else if (resultCode.REQUEST_REGISTRATION_SUCCESS.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_REQUEST_REGISTRATION_SUCCESS.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_REQUEST_REGISTRATION_SUCCESS;
        } else if (resultCode.REQUEST_REGISTRATION_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_REQUEST_REGISTRATION_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_REQUEST_REGISTRATION_FAILURE;
        } else if (resultCode.GET_REGISTRATION_RESULT_SUCCESS.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_GET_REGISTRATION_RESULT_SUCCESS.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_GET_REGISTRATION_RESULT_SUCCESS;
        } else if (resultCode.GET_REGISTRATION_RESULT_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_GET_REGISTRATION_RESULT_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_GET_REGISTRATION_RESULT_FAILURE;
        } else if (resultCode.GET_AUTHENTICATION_RESULT_SUCCESS.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_GET_AUTHENTICATION_RESULT_SUCCESS.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_GET_AUTHENTICATION_RESULT_SUCCESS;
        } else if (resultCode.GET_AUTHENTICATION_RESULT_FAILURE.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_GET_AUTHENTICATION_RESULT_FAILURE.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_GET_AUTHENTICATION_RESULT_FAILURE;
        } else if (resultCode.LOCK_AUTHENTICATION.name().equals(code)) {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_LOCK_AUTHENTICATION.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_LOCK_AUTHENTICATION;
        } else {
            result.resultCode = ISignPlusErrorCode.IAT_SERVER_UNKNOWN.getValue();
            result.logCode = LogCode.USER_LOG_IAT_SERVER_UNKNOWN;
        }
        return result;
    }

    public static enum resultCode {
        SUCCESS,
        UNKNOWN,
        DEVICE_NOTFOUND,
        SERVICE_NOTFOUND,
        REGISTOR_NOTFOUND,
        MEMBER_NOTFOUND,
        ALREADY_REGISTERED_MEMBER,
        INCORRECT_AUTHTYPE_INFO,
        HASH_FAILURE,
        AUTHTYPE_REGISTER_FAILURE,
        AUTHENTICATE_PUSH_FAILURE,
        ALREADY_REGISTERED_AUTHTYPE,
        AUTHTYPE_NOTFOUND,
        DEVICE_REGISTER_FAILURE,
        DEVICE_ALREADY_EXISTS,
        ALREADY_REGISTERED_DEVICE,
        USER_WITH_ALREADY_REGISTERED_ELSE_DEVICE,
        GENERATE_QR_CODE_FAILURE,
        REQUEST_RESULT_NOTFOUND,
        EXPIRED_REQUEST_RESULT,
        UNCOMPLETED_REQUEST_RESULT,
        INVALID_REQUEST_RESULT,
        AUTHENTICATION_NOT_COMPLETION,
        REGISTRATION_NOT_COMPLETION,
        PUSH_FAILURE_INVALID_SETTING,
        PUSH_FAILURE_DEVICE_UNREGISTERED,
        PUSH_FAILURE_SERVER_ERROR,
        AUTHENTICATE_REQUEST_FAILURE,
        REQUEST_RESULT_CHECK_FAILURE,
        INVALID_METHOD_ARGUMENT,
        AUTHENTICATE_FAILURE,
        AUTHENTICATION_SUCCESS,
        AUTHENTICATION_FAILURE,
        REQUEST_AUTHENTICATION_SUCCESS,
        REQUEST_AUTHENTICATION_FAILURE,
        PRE_AUTHENTICATION_SUCCESS,
        PRE_AUTHENTICATION_FAILURE,
        REGISTRATION_SUCCESS,
        REGISTRATION_FAILURE,
        PRE_REGISTRATION_SUCCESS,
        PRE_REGISTRATION_FAILURE,
        REQUEST_REGISTRATION_SUCCESS,
        REQUEST_REGISTRATION_FAILURE,
        GET_REGISTRATION_RESULT_SUCCESS,
        GET_REGISTRATION_RESULT_FAILURE,
        GET_AUTHENTICATION_RESULT_SUCCESS,
        GET_AUTHENTICATION_RESULT_FAILURE,
        LOCK_AUTHENTICATION,
        AUTH_GROUP_NOTFOUND,
        AUTH_USER_NOTFOUND;

    }
}
