/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.cipher.CipherUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.sap.info;

import com.pentasecurity.isignplus.cipher.CipherUtil;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.sap.internal.SapMapper;
import com.pentasecurity.isignplus.sap.model.SapExecuteInfoDTO;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SapAccountInfo {
    private static final Logger log = LoggerFactory.getLogger(SapAccountInfo.class);
    private SapMapper sapMapper;
    private ConfigService configService;

    @Autowired
    public SapAccountInfo(SapMapper sapMapper, ConfigService configService) {
        this.sapMapper = sapMapper;
        this.configService = configService;
    }

    @Transactional(readOnly=true)
    public List<SapExecuteInfoDTO> searchSapUserMappingSapAccountInfo(String userId) throws Exception {
        List<SapExecuteInfoDTO> accountInfo = this.sapMapper.searchUserMappingSapAccountInfo(userId);
        for (int count = 0; count < accountInfo.size(); ++count) {
            String sapPrivateKey;
            String sapAccountPassword = accountInfo.get(count).getSapPassword();
            if (StringUtils.isNotEmpty((CharSequence)sapAccountPassword)) {
                try {
                    String decryptPassword = CipherUtil.decryptSeedForBase64Encoded((String)sapAccountPassword, (String)this.configService.get(ISignPlusConfigKey.HMAC_KEY_T));
                    accountInfo.get(count).setSapPassword(decryptPassword);
                }
                catch (Exception e) {
                    log.debug("searchSapUserMappingSapAccountInfo Exception :" + e);
                    throw new ISignPlusException(LogCode.USER_LOG_SAP_EXECUTE_ERROR.getLogCode(), LogCode.USER_LOG_DECRYPT_SAP_ACCOUNT_PASSWORD_INFO_ERROR.getLogCode(), new String[0]);
                }
            }
            if (!StringUtils.isNotEmpty((CharSequence)(sapPrivateKey = accountInfo.get(count).getBase64EncodedPrivateKey()))) continue;
            try {
                String decryptPrivateKey = CipherUtil.decryptSeedForBase64Encoded((String)sapPrivateKey, (String)this.configService.get(ISignPlusConfigKey.HMAC_KEY_T));
                accountInfo.get(count).setBase64EncodedPrivateKey(decryptPrivateKey);
                continue;
            }
            catch (Exception e) {
                log.debug("searchSapUserMappingSapAccountInfo Exception :" + e);
                throw new ISignPlusException(LogCode.USER_LOG_SAP_EXECUTE_ERROR.getLogCode(), LogCode.USER_LOG_DECRYPT_SAP_ACCOUNT_PRIVATE_INFO_ERROR.getLogCode(), new String[0]);
            }
        }
        return accountInfo;
    }
}
