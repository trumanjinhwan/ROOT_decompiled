/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.pentasecurity.isignplus.cipher.OpenApiUtil
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafDeviceDeregResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafDeviceDeregResponseVO$ResultCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO$ResultCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafPreRequestData
 *  com.pentasecurity.isignplus.core.uaf.model.UafPreRequestData$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafPreRequestVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPreResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPreResponseVO$ResultCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushRequestVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafPushResponseVO$ResultCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO$OpType
 *  com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO$ResultCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafServerPushResultVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafUserStatus
 *  com.pentasecurity.isignplus.core.uaf.model.UafUserStatusResponseVO
 *  com.pentasecurity.isignplus.core.uaf.model.UafUserStatusResponseVO$ResultCode
 *  org.apache.http.HttpEntity
 *  org.apache.http.client.methods.CloseableHttpResponse
 *  org.apache.http.client.methods.HttpPost
 *  org.apache.http.client.methods.HttpUriRequest
 *  org.apache.http.entity.StringEntity
 *  org.apache.http.impl.client.CloseableHttpClient
 *  org.apache.http.util.EntityUtils
 *  org.json.simple.JSONObject
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.uaf;

import com.google.gson.Gson;
import com.pentasecurity.isignplus.cipher.OpenApiUtil;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.uaf.model.UafAuthTypeVO;
import com.pentasecurity.isignplus.core.uaf.model.UafDeviceDeregResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafDeviceRegResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPreRequestData;
import com.pentasecurity.isignplus.core.uaf.model.UafPreRequestVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPreResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPushRequestData;
import com.pentasecurity.isignplus.core.uaf.model.UafPushRequestVO;
import com.pentasecurity.isignplus.core.uaf.model.UafPushResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO;
import com.pentasecurity.isignplus.core.uaf.model.UafServerPushResultVO;
import com.pentasecurity.isignplus.core.uaf.model.UafUserStatus;
import com.pentasecurity.isignplus.core.uaf.model.UafUserStatusResponseVO;
import com.pentasecurity.isignplus.uaf.UafServerSupport;
import java.io.IOException;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.util.EntityUtils;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UafServerService {
    private static final Logger log = LoggerFactory.getLogger(UafServerService.class);
    @Autowired
    UafServerSupport uafServerSupport;

    public UafUserStatus getUafUserStatusExcludeException(String userId) {
        UafUserStatus uafUserStatus = UafUserStatus.FAILED_TO_CHECK;
        try {
            uafUserStatus = this.getUafUserStatus(userId);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
        }
        return uafUserStatus;
    }

    public UafUserStatus getUafUserStatus(String userId) {
        UafUserStatus status = UafUserStatus.UAF_REGISTRATION_COMPLETED;
        UafUserStatusResponseVO response = this.uafServerSupport.getUserStatusToUafServer(userId);
        log.debug("UafUserStatus response resultCode : " + response.getResultCode());
        log.debug("UafUserStatus response resultMessage : " + response.getResultMessage());
        if (UafUserStatusResponseVO.ResultCode.DEVICE_REGISTRATION_REQUIRED.name().equals(response.getResultCode())) {
            status = UafUserStatus.DEVICE_REGISTRATION_REQUIRED;
        } else if (UafUserStatusResponseVO.ResultCode.UAF_REGISTRATION_REQUIRED.name().equals(response.getResultCode())) {
            status = UafUserStatus.UAF_REGISTRATION_REQUIRED;
        } else if (UafUserStatusResponseVO.ResultCode.UAF_REGISTRATION_COMPLETED.name().equals(response.getResultCode())) {
            status = UafUserStatus.UAF_REGISTRATION_COMPLETED;
        } else {
            if (UafUserStatusResponseVO.ResultCode.INVALID_LICENSE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_LICENSE, LogCode.USER_LOG_UAF_INVALID_LICENSE, new String[0]);
            }
            if (UafUserStatusResponseVO.ResultCode.INVALID_SIGNATURE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_SIGNATURE, LogCode.USER_LOG_UAF_INVALID_SIGNATURE, new String[0]);
            }
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_GET_STATUS_NOT_DEFINED, LogCode.USER_LOG_UAF_USER_STATUS_NOT_DEFINED, new String[0]);
        }
        return status;
    }

    public UafDeviceRegResponseVO requestUafDeviceReg(String userId, String requestId) {
        UafDeviceRegResponseVO response = this.reqeustDeviceRegistrationToUafServer(userId, requestId);
        log.debug("DeviceReg response resultCode : " + response.getResultCode());
        log.debug("DeviceReg response resultMessage : " + response.getResultMessage());
        log.debug("DeviceReg response authCode : " + response.getAuthCode());
        log.debug("DeviceReg response qrCode : " + response.getQrCode());
        log.debug("DeviceReg response uri : " + response.getUri());
        if (!UafDeviceRegResponseVO.ResultCode.DEVICE_REG_REQUEST_SUCCESS.name().equals(response.getResultCode())) {
            if (UafDeviceRegResponseVO.ResultCode.INVALID_INPUT_DATA.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_INPUT_DATA, LogCode.USER_LOG_UAF_INVALID_INPUT_DATA, new String[0]);
            }
            if (UafDeviceRegResponseVO.ResultCode.REQUEST_ID_NEEDED.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_REQUEST_ID_NEEDED, LogCode.USER_LOG_UAF_REQUEST_ID_NEEDED, new String[0]);
            }
            if (UafDeviceRegResponseVO.ResultCode.USER_EXIST.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_DEVICE_REG_REQUEST_USER_EXIST, LogCode.USER_LOG_UAF_USER_EXIST, new String[0]);
            }
            if (UafDeviceRegResponseVO.ResultCode.REQUEST_EXIST.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_REQUEST_EXIST, LogCode.USER_LOG_UAF_REQUEST_EXIST, new String[0]);
            }
            if (UafDeviceRegResponseVO.ResultCode.INVALID_LICENSE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_LICENSE, LogCode.USER_LOG_UAF_INVALID_LICENSE, new String[0]);
            }
            if (UafDeviceRegResponseVO.ResultCode.INVALID_SIGNATURE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_SIGNATURE, LogCode.USER_LOG_UAF_INVALID_SIGNATURE, new String[0]);
            }
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_DEVICE_REG_REQUEST_FAIL, LogCode.USER_LOG_UAF_NOT_DEFINED, new String[0]);
        }
        return response;
    }

    public UafDeviceDeregResponseVO removeUafDevice(String userId) {
        UafDeviceDeregResponseVO response = this.removeDeviceToUafServer(userId);
        log.debug("Remove Device response resultCode : " + response.getResultCode());
        log.debug("Remove Device response resultMessage : " + response.getResultMessage());
        if (!UafDeviceDeregResponseVO.ResultCode.DEVICE_DEREG_REQUEST_SUCCESS.name().equals(response.getResultCode())) {
            if (UafDeviceDeregResponseVO.ResultCode.USER_DOES_NOT_EXIST.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_USER_DOES_NOT_EXIST, LogCode.USER_LOG_UAF_USER_DOES_NOT_EXIST, new String[0]);
            }
            if (UafDeviceDeregResponseVO.ResultCode.INVALID_INPUT_DATA.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_INPUT_DATA, LogCode.USER_LOG_UAF_INVALID_INPUT_DATA, new String[0]);
            }
            if (UafDeviceDeregResponseVO.ResultCode.INVALID_LICENSE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_LICENSE, LogCode.USER_LOG_UAF_INVALID_LICENSE, new String[0]);
            }
            if (UafDeviceDeregResponseVO.ResultCode.INVALID_SIGNATURE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_SIGNATURE, LogCode.USER_LOG_UAF_INVALID_SIGNATURE, new String[0]);
            }
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_UAF_DEVICE_DEREG_FAIL, LogCode.USER_LOG_UAF_NOT_DEFINED, new String[0]);
        }
        return response;
    }

    public UafPushResponseVO pushUaf(UafPushRequestData.OpType op, String userId, String requestId, String transaction, UafAuthTypeVO authType) {
        UafPushRequestData data = new UafPushRequestData();
        data.setOp(op.name());
        data.setUserName(userId);
        data.setTransaction(StringUtil.nullToWhiteSpace((String)transaction));
        UafPushRequestVO request = new UafPushRequestVO();
        request.setRequestId(requestId);
        request.setData(data);
        request.setUafAuthType(authType);
        UafPushResponseVO response = this.pushToUafServer(request);
        log.debug("UafPush response resultCode : " + response.getResultCode());
        log.debug("UafPush response resultMessage : " + response.getResultMessage());
        if (!UafPushResponseVO.ResultCode.PUSH_SUCCESS.name().equals(response.getResultCode())) {
            if (UafPushResponseVO.ResultCode.INVALID_INPUT_DATA.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_INPUT_DATA, LogCode.USER_LOG_UAF_INVALID_INPUT_DATA, new String[0]);
            }
            if (UafPushResponseVO.ResultCode.USER_DOES_NOT_EXIST.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_USER_DOES_NOT_EXIST, LogCode.USER_LOG_UAF_USER_DOES_NOT_EXIST, new String[0]);
            }
            if (UafPushResponseVO.ResultCode.USER_INACTIVATE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_USER_INACTIVATE, LogCode.USER_LOG_UAF_USER_INACTIVATE, new String[0]);
            }
            if (UafPushResponseVO.ResultCode.PUSH_FAILED.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_PUSH_FAILED, LogCode.USER_LOG_UAF_PUSH_FAILED, new String[0]);
            }
            if (UafPushResponseVO.ResultCode.PUSH_FAILED_INVALID_SETTING.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_PUSH_FAILED_INVALID_SETTING, LogCode.USER_LOG_UAF_PUSH_FAILED_INVALID_SETTING, new String[0]);
            }
            if (UafPushResponseVO.ResultCode.PUSH_FAILED_DEVICE_UNREGISTERED.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_PUSH_FAILED_DEVICE_UNREGISTERED, LogCode.USER_LOG_UAF_PUSH_FAILED_DEVICE_UNREGISTERED, new String[0]);
            }
            if (UafPushResponseVO.ResultCode.REQUEST_EXIST.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_REQUEST_EXIST, LogCode.USER_LOG_UAF_REQUEST_EXIST, new String[0]);
            }
            if (UafPushResponseVO.ResultCode.UAF_KEY_EXIST.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_USER_UAF_KEY_EXIST, LogCode.USER_LOG_UAF_USER_EXIST, new String[0]);
            }
            if (UafPushResponseVO.ResultCode.UAF_KEY_DOES_NOT_EXIST.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_UAF_KEY_DOES_NOT_EXIST, LogCode.USER_LOG_UAF_KEY_DOES_NOT_EXIST, new String[0]);
            }
            if (UafPushResponseVO.ResultCode.INVALID_OPERATION.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_UAF_INVALID_OPERATION, LogCode.USER_LOG_UAF_INVALID_OPERATION, new String[0]);
            }
            if (UafPushResponseVO.ResultCode.INVALID_LICENSE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_LICENSE, LogCode.USER_LOG_UAF_INVALID_LICENSE, new String[0]);
            }
            if (UafPushResponseVO.ResultCode.INVALID_SIGNATURE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_SIGNATURE, LogCode.USER_LOG_UAF_INVALID_SIGNATURE, new String[0]);
            }
            if (UafPushRequestData.OpType.Reg.equals((Object)op)) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_UAF_REG_REQUEST_FAIL, LogCode.USER_LOG_UAF_NOT_DEFINED, new String[0]);
            }
            if (UafPushRequestData.OpType.Auth.equals((Object)op)) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_AUTH_PUSH_FAIL, LogCode.USER_LOG_UAF_NOT_DEFINED, new String[0]);
            }
            if (UafPushRequestData.OpType.Dereg.equals((Object)op)) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_UAF_DEREG_REQUEST_FAIL, LogCode.USER_LOG_UAF_NOT_DEFINED, new String[0]);
            }
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_DEVICE_REG_REQUEST_FAIL, LogCode.USER_LOG_UAF_NOT_DEFINED, new String[0]);
        }
        return response;
    }

    public UafPreResponseVO requestPreUaf(UafPreRequestData.OpType op, String userId, String requestId) {
        UafPreRequestData data = new UafPreRequestData();
        data.setOp(op.name());
        data.setUserName(userId);
        UafPreRequestVO request = new UafPreRequestVO();
        request.setRequestId(requestId);
        request.setData(data);
        UafPreResponseVO response = this.uafServerSupport.requestPreUaf(request);
        log.debug("UafPre response resultCode : " + response.getResultCode());
        log.debug("UafPre response resultMessage : " + response.getResultMessage());
        if (!UafPreResponseVO.ResultCode.PRE_UAF_REQUEST_SUCCESS.name().equals(response.getResultCode())) {
            if (UafPreResponseVO.ResultCode.INVALID_INPUT_DATA.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_INPUT_DATA, LogCode.USER_LOG_UAF_INVALID_INPUT_DATA, new String[0]);
            }
            if (UafPreResponseVO.ResultCode.USER_DOES_NOT_EXIST.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_USER_DOES_NOT_EXIST, LogCode.USER_LOG_UAF_USER_DOES_NOT_EXIST, new String[0]);
            }
            if (UafPreResponseVO.ResultCode.USER_INACTIVATE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_USER_INACTIVATE, LogCode.USER_LOG_UAF_USER_INACTIVATE, new String[0]);
            }
            if (UafPreResponseVO.ResultCode.REQUEST_EXIST.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_REQUEST_EXIST, LogCode.USER_LOG_UAF_REQUEST_EXIST, new String[0]);
            }
            if (UafPreResponseVO.ResultCode.UAF_KEY_EXIST.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_USER_UAF_KEY_EXIST, LogCode.USER_LOG_UAF_USER_EXIST, new String[0]);
            }
            if (UafPreResponseVO.ResultCode.UAF_KEY_DOES_NOT_EXIST.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_UAF_KEY_DOES_NOT_EXIST, LogCode.USER_LOG_UAF_KEY_DOES_NOT_EXIST, new String[0]);
            }
            if (UafPreResponseVO.ResultCode.INVALID_OPERATION.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_UAF_INVALID_OPERATION, LogCode.USER_LOG_UAF_INVALID_OPERATION, new String[0]);
            }
            if (UafPreResponseVO.ResultCode.INVALID_LICENSE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_LICENSE, LogCode.USER_LOG_UAF_INVALID_LICENSE, new String[0]);
            }
            if (UafPreResponseVO.ResultCode.INVALID_SIGNATURE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_SIGNATURE, LogCode.USER_LOG_UAF_INVALID_SIGNATURE, new String[0]);
            }
            if (UafPreRequestData.OpType.Reg.equals((Object)op)) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_UAF_REG_REQUEST_FAIL, LogCode.USER_LOG_UAF_NOT_DEFINED, new String[0]);
            }
            if (UafPreRequestData.OpType.Dereg.equals((Object)op)) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_UAF_DEREG_REQUEST_FAIL, LogCode.USER_LOG_UAF_NOT_DEFINED, new String[0]);
            }
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_UAF_REG_REQUEST_FAIL, LogCode.USER_LOG_UAF_NOT_DEFINED, new String[0]);
        }
        return response;
    }

    public UafResultResponseVO getUafResult(UafResultResponseVO.OpType op, String userId, String requestId) {
        UafResultResponseVO response = this.uafServerSupport.getResultToUafServer(userId, requestId);
        log.debug("UafResult response resultCode : " + response.getResultCode());
        log.debug("UafResult response message : " + response.getResultMessage());
        if (!UafResultResponseVO.ResultCode.REQUEST_SUCCESS.name().equals(response.getResultCode())) {
            if (UafResultResponseVO.ResultCode.REQUEST_FAIL.name().equals(response.getResultCode())) {
                if (UafResultResponseVO.OpType.DEVICE_REG.equals((Object)op) || UafResultResponseVO.OpType.UAF_REG.equals((Object)op)) {
                    throw new ISignPlusException(ISignPlusErrorCode.UAF_REGISTER_FAIL, LogCode.USER_LOG_UAF_FAIL, new String[0]);
                }
                if (UafResultResponseVO.OpType.UAF_AUTH.equals((Object)op)) {
                    throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_AUTH_RESULT_FAIL, LogCode.USER_LOG_UAF_FAIL, new String[0]);
                }
                if (UafResultResponseVO.OpType.UAF_DEREG.equals((Object)op)) {
                    throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_DEREG_RESULT_PROCEEDING, LogCode.USER_LOG_UAF_FAIL, new String[0]);
                }
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_GET_RESULT_FAIL, LogCode.USER_LOG_UAF_FAIL, new String[0]);
            }
            if (UafResultResponseVO.ResultCode.REQUEST_PROCEEDING.name().equals(response.getResultCode())) {
                if (UafResultResponseVO.OpType.DEVICE_REG.equals((Object)op) || UafResultResponseVO.OpType.UAF_REG.equals((Object)op)) {
                    throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_REG_RESULT_PROCEEDING, LogCode.USER_LOG_UAF_PROCEEDING, new String[0]);
                }
                if (UafResultResponseVO.OpType.UAF_AUTH.equals((Object)op)) {
                    throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_AUTH_RESULT_PROCEEDING, LogCode.USER_LOG_UAF_PROCEEDING, new String[0]);
                }
                if (UafResultResponseVO.OpType.UAF_DEREG.equals((Object)op)) {
                    throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_DEREG_RESULT_PROCEEDING, LogCode.USER_LOG_UAF_PROCEEDING, new String[0]);
                }
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_REG_RESULT_PROCEEDING, LogCode.USER_LOG_UAF_PROCEEDING, new String[0]);
            }
            if (UafResultResponseVO.ResultCode.INVALID_INPUT_DATA.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_GET_RESULT_INVALID_INPUT_DATA, LogCode.USER_LOG_UAF_INVALID_INPUT_DATA, new String[0]);
            }
            if (UafResultResponseVO.ResultCode.RESULT_NOT_FOUND.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_GET_RESULT_RESULT_NOT_FOUND, LogCode.USER_LOG_UAF_RESULT_NOT_FOUND, new String[0]);
            }
            if (UafResultResponseVO.ResultCode.TIME_OUT.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_GET_RESULT_TIME_OUT, LogCode.USER_LOG_UAF_TIME_OUT, new String[0]);
            }
            if (UafResultResponseVO.ResultCode.INVALID_LICENSE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_LICENSE, LogCode.USER_LOG_UAF_INVALID_LICENSE, new String[0]);
            }
            if (UafResultResponseVO.ResultCode.INVALID_SIGNATURE.name().equals(response.getResultCode())) {
                throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_INVALID_SIGNATURE, LogCode.USER_LOG_UAF_INVALID_SIGNATURE, new String[0]);
            }
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_GET_RESULT_FAIL, LogCode.USER_LOG_UAF_NOT_DEFINED, new String[0]);
        }
        return response;
    }

    private UafDeviceRegResponseVO reqeustDeviceRegistrationToUafServer(String userId, String requestId) {
        UafDeviceRegResponseVO response = new UafDeviceRegResponseVO();
        CloseableHttpClient httpClient = null;
        log.debug("DeviceRegistration userId  : " + userId);
        log.debug("DeviceRegistration requestId : " + requestId);
        try {
            String url = this.uafServerSupport.getApiUrl(ISignPlusConfigKey.UAF_URI_DEVICE_REG_T);
            log.debug("API URL : " + url);
            String uafApiId = this.uafServerSupport.getUafApiAccountId();
            String uafApiKey = this.uafServerSupport.getUafApiAccountPw();
            JSONObject pushJson = new JSONObject();
            pushJson.put((Object)"title", (Object)"");
            pushJson.put((Object)"message", (Object)"");
            JSONObject requestDataJson = new JSONObject();
            requestDataJson.put((Object)"userName", (Object)userId);
            requestDataJson.put((Object)"push", (Object)pushJson);
            requestDataJson.put((Object)"requestId", (Object)requestId);
            String requestData = requestDataJson.toJSONString();
            log.debug("requestData Data : " + requestData);
            String signature = OpenApiUtil.makeSignatureByApikey((String)uafApiKey, (String)requestData);
            httpClient = this.uafServerSupport.createHttpClient();
            HttpPost httpPost = new HttpPost(url);
            StringEntity postingString = new StringEntity(requestData);
            httpPost.setEntity((HttpEntity)postingString);
            httpPost.setHeader("Content-type", "application/json");
            httpPost.setHeader("APIKey", uafApiId);
            httpPost.setHeader("Signature", signature);
            httpPost.setHeader("APIVersion", "1");
            CloseableHttpResponse result = httpClient.execute((HttpUriRequest)httpPost);
            String json = EntityUtils.toString((HttpEntity)result.getEntity(), (String)"UTF-8");
            log.debug("DeviceRegistration response json : " + json);
            Gson gson = new Gson();
            response = (UafDeviceRegResponseVO)gson.fromJson(json, UafDeviceRegResponseVO.class);
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getErrorCode());
            throw e;
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_ACCESS_FAIL, LogCode.USER_LOG_UAF_SERVER_ACCESS_FAIL, new String[0]);
        }
        finally {
            if (httpClient != null) {
                try {
                    httpClient.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return response;
    }

    private UafDeviceDeregResponseVO removeDeviceToUafServer(String userId) {
        UafDeviceDeregResponseVO response = new UafDeviceDeregResponseVO();
        CloseableHttpClient httpClient = null;
        log.debug("DeviceRegistration userId  : " + userId);
        try {
            String url = this.uafServerSupport.getApiUrl(ISignPlusConfigKey.UAF_URI_DEVICE_DEL_T);
            log.debug("API URL : " + url);
            String uafApiId = this.uafServerSupport.getUafApiAccountId();
            String uafApiKey = this.uafServerSupport.getUafApiAccountPw();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put((Object)"userName", (Object)userId);
            String requestData = jsonObject.toString();
            log.debug("requestData Data : " + requestData);
            String signature = OpenApiUtil.makeSignatureByApikey((String)uafApiKey, (String)requestData);
            httpClient = this.uafServerSupport.createHttpClient();
            HttpPost httpPost = new HttpPost(url);
            StringEntity postingString = new StringEntity(requestData);
            httpPost.setEntity((HttpEntity)postingString);
            httpPost.setHeader("Content-type", "application/json");
            httpPost.setHeader("APIKey", uafApiId);
            httpPost.setHeader("Signature", signature);
            httpPost.setHeader("APIVersion", "1");
            CloseableHttpResponse result = httpClient.execute((HttpUriRequest)httpPost);
            String json = EntityUtils.toString((HttpEntity)result.getEntity(), (String)"UTF-8");
            log.debug("DeviceRegistration response json : " + json);
            Gson gson = new Gson();
            response = (UafDeviceDeregResponseVO)gson.fromJson(json, UafDeviceDeregResponseVO.class);
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getErrorCode());
            throw e;
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_ACCESS_FAIL, LogCode.USER_LOG_UAF_SERVER_ACCESS_FAIL, new String[0]);
        }
        finally {
            if (httpClient != null) {
                try {
                    httpClient.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return response;
    }

    public UafPushResponseVO pushToUafServer(UafPushRequestVO pushRequestVO) {
        UafPushResponseVO response = new UafPushResponseVO();
        CloseableHttpClient httpClient = null;
        if (pushRequestVO.getData() != null) {
            log.debug("push userId  : " + pushRequestVO.getData().getUserName());
        }
        log.debug("push requestId : " + pushRequestVO.getRequestId());
        try {
            String url = "";
            if (pushRequestVO.getUafAuthType() == UafAuthTypeVO.Auth_General) {
                url = this.uafServerSupport.getApiUrl(ISignPlusConfigKey.UAF_URI_PUSH_T);
            } else if (pushRequestVO.getUafAuthType() == UafAuthTypeVO.Auth_QR) {
                url = this.uafServerSupport.getApiUrl(ISignPlusConfigKey.UAF_URI_PUSH_QR_T);
            }
            log.debug("UAF Server API URL : " + url);
            String uafApiId = this.uafServerSupport.getUafApiAccountId();
            String uafApiKey = this.uafServerSupport.getUafApiAccountPw();
            JSONObject dataJson = new JSONObject();
            if (pushRequestVO.getData() != null) {
                dataJson.put((Object)"op", (Object)pushRequestVO.getData().getOp());
                dataJson.put((Object)"userName", (Object)pushRequestVO.getData().getUserName());
                dataJson.put((Object)"transaction", (Object)pushRequestVO.getData().getTransaction());
            }
            JSONObject requestDataJson = new JSONObject();
            requestDataJson.put((Object)"title", (Object)pushRequestVO.getTitle());
            requestDataJson.put((Object)"message", (Object)pushRequestVO.getMessage());
            requestDataJson.put((Object)"data", (Object)dataJson);
            requestDataJson.put((Object)"requestId", (Object)pushRequestVO.getRequestId());
            String requestData = requestDataJson.toString();
            log.debug("requestData Data : " + requestData);
            String signature = OpenApiUtil.makeSignatureByApikey((String)uafApiKey, (String)requestData);
            httpClient = this.uafServerSupport.createHttpClient();
            HttpPost httpPost = new HttpPost(url);
            StringEntity postingString = new StringEntity(requestData);
            log.debug("Push request json : " + postingString);
            httpPost.setEntity((HttpEntity)postingString);
            httpPost.setHeader("Content-type", "application/json");
            httpPost.setHeader("APIKey", uafApiId);
            httpPost.setHeader("Signature", signature);
            httpPost.setHeader("APIVersion", "1");
            CloseableHttpResponse result = httpClient.execute((HttpUriRequest)httpPost);
            String json = EntityUtils.toString((HttpEntity)result.getEntity(), (String)"UTF-8");
            log.debug("Push response json : " + json);
            Gson gson = new Gson();
            response = (UafPushResponseVO)gson.fromJson(json, UafPushResponseVO.class);
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getErrorCode());
            throw e;
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_ACCESS_FAIL, LogCode.USER_LOG_UAF_SERVER_ACCESS_FAIL, new String[0]);
        }
        finally {
            if (httpClient != null) {
                try {
                    httpClient.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return response;
    }

    public UafServerPushResultVO pushUafForOtpDevice(String pushTitle, String pushMessage, String pushType, String userId) {
        return null;
    }
}
