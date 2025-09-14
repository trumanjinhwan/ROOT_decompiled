/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.cipher.CipherUtil
 *  com.pentasecurity.isignplus.cipher.OpenApiUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.openapi;

import com.pentasecurity.isignplus.cipher.CipherUtil;
import com.pentasecurity.isignplus.cipher.OpenApiUtil;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.openapi.internal.OpenApiMapper;
import com.pentasecurity.isignplus.openapi.model.OpenApiUser;
import java.io.UnsupportedEncodingException;
import java.util.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OpenApiValidationProcessService {
    private static final Logger log = LoggerFactory.getLogger(OpenApiValidationProcessService.class);
    @Autowired
    private OpenApiMapper openApiMapper;
    @Autowired
    private ConfigService configService;

    public OpenApiValidationProcessService() {
        log.debug("load OpenApiValidationProcessService");
    }

    public void openApiAuthAndSignatureValidation(String command, String apiKey, String signature, String data) throws Exception {
        this.checkOpenApiSignature(command, apiKey, signature, data);
    }

    private void checkOpenApiAuth(String command, String userId) {
        boolean hasAuth = this.openApiMapper.hasApiAuth(userId, command);
        if (!hasAuth) {
            throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue(), new String[]{ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue()});
        }
    }

    private void checkOpenApiSignature(String command, String apiKey, String signature, String data) throws Exception {
        if (apiKey == null || apiKey.equals("")) {
            throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_NO_INPUT_API_KEY.getValue(), new String[0]);
        }
        if (signature == null || signature.equals("")) {
            throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_NO_INPUT_SIGNATURE.getValue(), new String[0]);
        }
        if (data == null || data.equals("")) {
            throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_NO_INPUT_DATA.getValue(), new String[0]);
        }
        apiKey = apiKey.trim();
        signature = signature.trim();
        data = data.trim();
        log.debug("API KEY : " + apiKey);
        log.debug("SIGNATURE : " + signature);
        log.debug("DATA : " + data);
        OpenApiUser openApiUser = this.openApiMapper.findOpenApiUserByApiKey(apiKey);
        if (openApiUser == null) {
            throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_NOT_FOUND_API_KEY.getValue(), new String[0]);
        }
        String apiUserPw = openApiUser.getApiSecretkey();
        byte[] apiUserPwDecode = Base64.getDecoder().decode(apiUserPw.getBytes());
        String key = this.configService.get(ISignPlusConfigKey.HMAC_KEY_T);
        String password = null;
        try {
            byte[] decPwd = CipherUtil.decryptSeed((byte[])apiUserPwDecode, (String)key);
            password = new String(decPwd, "UTF-8");
        }
        catch (UnsupportedEncodingException e) {
            throw new RuntimeException();
        }
        catch (Exception e) {
            e.printStackTrace();
            throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_KEY_DECRYPT_FAIL.getValue(), new String[0]);
        }
        String serverSignatureDataBase64 = OpenApiUtil.makeSignatureByApikey((String)password, (String)data);
        if (!serverSignatureDataBase64.equals(signature)) {
            log.error("INVALID SIGNATURE");
            throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue(), LogCode.USER_LOG_SIGNATURE_VERIFY_FAIL.getLogCode(), new String[0]);
        }
    }
}
