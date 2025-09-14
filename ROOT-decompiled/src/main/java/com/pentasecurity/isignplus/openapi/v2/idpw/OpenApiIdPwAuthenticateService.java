/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  org.apache.commons.lang3.StringUtils
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.openapi.v2.idpw;

import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.password.PasswordService;
import java.util.HashMap;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OpenApiIdPwAuthenticateService {
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private IssacWebCrypto crypto;

    public HashMap<String, String> decryptIssacwebData(String issacwebData) throws Exception {
        if (StringUtils.isEmpty((CharSequence)issacwebData)) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ISSACWEB_DATA);
        }
        String[] decDataList = new String[]{"id", "pw"};
        return this.crypto.getDataDecryptionByIssacweb(issacwebData, decDataList);
    }

    public void authenticateUserAccount(String userId, String userPassword) throws Exception {
        if (userId.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
        }
        if (userPassword.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW.getValue(), new String[0]);
        }
        this.passwordService.verifyLogin(userId, userPassword);
    }
}
