/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.cipher.CipherUtil
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.config.model.ConfigVO
 *  com.pentasecurity.license.License
 *  com.pentasecurity.license.exception.LicenseExpiredDateException
 *  com.pentasecurity.license.isignplus.ISignplusLicense
 *  javax.annotation.PostConstruct
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.annotation.DependsOn
 *  org.springframework.core.io.ClassPathResource
 *  org.springframework.core.io.FileSystemResource
 *  org.springframework.stereotype.Component
 */
package com.pentasecurity.isignplus.config;

import com.pentasecurity.isignplus.cipher.CipherUtil;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.config.internal.ConfigMapper;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.config.model.ConfigVO;
import com.pentasecurity.isignplus.saml.SamlService;
import com.pentasecurity.license.License;
import com.pentasecurity.license.exception.LicenseExpiredDateException;
import com.pentasecurity.license.isignplus.ISignplusLicense;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import javax.annotation.PostConstruct;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Component;

@Component
@DependsOn(value={"migrationComponent"})
public class ConfigService {
    private static final Logger log = LoggerFactory.getLogger(ConfigService.class);
    public static final String SYSTEM_CONFIG_PROPERITES_PATH = "/opt/penta/isign/ss-ath/conf/config.properties";
    private final String UAF_TABLES_PREFIX = "uaf";
    private static volatile Map<String, String> map;
    @Autowired
    private ConfigMapper configMapper;
    @Autowired
    private SamlService samlService;

    public ConfigService() {
        map = new HashMap<String, String>();
    }

    @PostConstruct
    public void init() {
        this.refreshAllConfig();
    }

    public String findValue(ISignPlusConfigKey key) {
        String value = "";
        ConfigVO configVO = this.configMapper.findOne(key.name());
        if (configVO != null) {
            value = StringUtil.nullToWhiteSpace((String)configVO.getConfigValue());
        }
        return value;
    }

    public String get(String key) {
        if (!map.containsKey(key)) {
            return "";
        }
        String value = map.get(key);
        return value;
    }

    public String get(ISignPlusConfigKey key) {
        return this.get(key.name());
    }

    public int getInt(String key) {
        if (key == null || !key.endsWith("_N")) {
            throw new ISignPlusException(ISignPlusErrorCode.IS_NOT_NUMBER_VALUE.getValue(), new String[]{"is not number value > " + key});
        }
        String value = this.get(key).trim();
        if (StringUtil.isEmpty((CharSequence)value)) {
            return 0;
        }
        return Integer.parseInt(value);
    }

    public int getInt(ISignPlusConfigKey key) {
        return this.getInt(key.name());
    }

    public boolean getBoolean(String key) {
        if (key == null || !key.endsWith("_B")) {
            throw new ISignPlusException(ISignPlusErrorCode.IS_NOT_BOOLEAN_VALUE.getValue(), new String[]{"is not boolean value > " + key});
        }
        String value = this.get(key).trim();
        if (StringUtil.isEmpty((CharSequence)value)) {
            return false;
        }
        return Boolean.valueOf(value);
    }

    public boolean getBoolean(ISignPlusConfigKey key) {
        return this.getBoolean(key.name());
    }

    public List<String> getList(String key) {
        if (!key.endsWith("_L")) {
            throw new ISignPlusException(ISignPlusErrorCode.IS_NOT_LIST_VALUE.getValue(), new String[]{"is not list value > " + key});
        }
        String value = this.get(key);
        value = StringUtil.deleteWhitespace((String)value);
        String[] values = value.split(",");
        return Arrays.asList(values);
    }

    public void set(ISignPlusConfigKey key, String value) {
        if (key != null) {
            map.put(key.name(), StringUtil.nullToWhiteSpace((String)value));
        }
    }

    public void refreshAllConfig() {
        map = new HashMap<String, String>();
        this.loadFileConfig();
        this.loadDatabaseConfig();
        if (log.isDebugEnabled()) {
            log.debug("total configs >> {}", (Object)map.size());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void loadFileConfig() {
        InputStream is = null;
        try {
            is = new ClassPathResource("properties/config.properties").getInputStream();
            Properties prop = new Properties();
            prop.load(is);
            for (Map.Entry<Object, Object> e : prop.entrySet()) {
                String key = String.valueOf(e.getKey());
                String string = String.valueOf(e.getValue());
                map.put(key, StringUtil.nullToWhiteSpace((String)string));
                if (!log.isTraceEnabled()) continue;
                log.trace((String)key + "=" + string);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        finally {
            if (is != null) {
                try {
                    is.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        FileSystemResource fileSystemResource = new FileSystemResource(SYSTEM_CONFIG_PROPERITES_PATH);
        InputStream systemConfigPropInputStream = null;
        if (fileSystemResource.exists()) {
            Properties systemProp = new Properties();
            try {
                systemConfigPropInputStream = fileSystemResource.getInputStream();
                systemProp.load(systemConfigPropInputStream);
                for (Map.Entry entry : systemProp.entrySet()) {
                    String key = String.valueOf(entry.getKey());
                    String value = String.valueOf(entry.getValue());
                    map.put(key, StringUtil.nullToWhiteSpace((String)value));
                }
            }
            catch (IOException e) {
                e.printStackTrace();
            }
            finally {
                if (systemConfigPropInputStream != null) {
                    try {
                        systemConfigPropInputStream.close();
                    }
                    catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void decryptUafApiPassword() {
        try {
            String encryptedUafApiPassword = map.get(ISignPlusConfigKey.UAF_API_PW_T.name());
            String key = map.get(ISignPlusConfigKey.HMAC_KEY_T.name());
            if (StringUtils.isNotEmpty((CharSequence)encryptedUafApiPassword)) {
                String decryptUafApiPassword = CipherUtil.decryptSeedForBase64Encoded((String)encryptedUafApiPassword, (String)key);
                map.put(ISignPlusConfigKey.UAF_API_PW_T.name(), decryptUafApiPassword);
            } else {
                map.put(ISignPlusConfigKey.UAF_API_PW_T.name(), "");
                log.error("UAF API PW is EMPTY!!");
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error("UAF API PW DECRYPT ERROR!!");
            log.error("reason : " + e.toString());
            map.put(ISignPlusConfigKey.UAF_API_PW_T.name(), "");
        }
    }

    private void decryptIssacWebPrivateKey() {
        try {
            String encryptedPrivateKey = map.get(ISignPlusConfigKey.ISSACWEB_PRIVATE_KEY_T.name());
            String key = map.get(ISignPlusConfigKey.HMAC_KEY_T.name());
            if (StringUtils.isNotEmpty((CharSequence)encryptedPrivateKey)) {
                String decryptPrivateKey = CipherUtil.decryptSeedForBase64Encoded((String)encryptedPrivateKey, (String)key);
                map.put(ISignPlusConfigKey.ISSACWEB_PRIVATE_KEY_T.name(), decryptPrivateKey);
            } else {
                log.error("ISSACWEB PRIVATE KEY is EMPTY!!");
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error("ISSACWEB PRIVATE KEY DECRYPT ERROR!!");
            log.error("reason : " + e.toString());
        }
    }

    private void setLicenseInfo() {
        Boolean isIdpw = false;
        Boolean isPka = false;
        Boolean isKbr = false;
        Boolean isSmlSp = false;
        Boolean isNts = false;
        Boolean isSap = false;
        Boolean isIrs = false;
        Boolean isUaf = false;
        Boolean isU2f = false;
        Boolean isCsi = false;
        Boolean isMbl = false;
        Boolean isEEWin = false;
        int eeWinAgentCount = 0;
        Boolean isSmlIdp = true;
        Boolean isOtp = true;
        Boolean isIat = false;
        String licenseFile = this.get(ISignPlusConfigKey.LICENSE_FILE_T);
        if (StringUtil.isNotEmpty((CharSequence)licenseFile)) {
            try {
                byte[] licenseData = Base64.getDecoder().decode(licenseFile);
                License pentaLicense = new License();
                ISignplusLicense isignplusLicense = (ISignplusLicense)pentaLicense.getLicenseData(licenseData);
                try {
                    pentaLicense.verify(licenseData, "ISign+");
                }
                catch (LicenseExpiredDateException e) {
                    log.error("License Expired!");
                }
                if ("ATH".equalsIgnoreCase(isignplusLicense.getProductType())) {
                    isIdpw = isignplusLicense.getAuthentication().isIdpw();
                    isPka = isignplusLicense.getAuthentication().isPka();
                    isKbr = isignplusLicense.getAuthentication().isKbr();
                    isSmlSp = isignplusLicense.getAuthentication().isSml();
                    isIat = isignplusLicense.getAuthentication().isIat();
                    isNts = isignplusLicense.getSupportService().isNts();
                    isSap = isignplusLicense.getSupportService().isSap();
                    if (isignplusLicense.getAgent().getCsi() > 0) {
                        isCsi = true;
                        log.info("Csi License : " + isignplusLicense.getAgent().getCsi());
                    }
                    if (isignplusLicense.getAgent().getMbl() > 0) {
                        isMbl = true;
                        log.info("Mbl License : " + isignplusLicense.getAgent().getMbl());
                    }
                    if (isignplusLicense.getAgent().getEewin() > 0) {
                        isEEWin = true;
                        log.info("EE-WIN License : " + isignplusLicense.getAgent().getEewin());
                        eeWinAgentCount = isignplusLicense.getAgent().getEewin();
                    }
                } else {
                    log.error("Not SS-ATH license");
                }
            }
            catch (Exception e) {
                e.printStackTrace();
                log.error("License Error : " + e.getMessage());
            }
        }
        isUaf = this.existUafTables();
        log.info("Idpw License : " + isIdpw);
        log.info("Pka License : " + isPka);
        log.info("Kbr License : " + isKbr);
        log.info("Sml Sp License : " + isSmlSp);
        log.info("Nts License : " + isNts);
        log.info("Sap License : " + isSap);
        log.info("CSI License : " + isCsi);
        log.info("MBL License : " + isMbl);
        log.info("EE-WIN License : " + isEEWin);
        log.info("Irs License : " + isIrs);
        log.info("Uaf License : " + isUaf);
        log.info("U2f License : " + isU2f);
        log.info("Sml Idp License : " + isSmlIdp);
        log.info("Otp License : " + isOtp);
        log.info("Iat License : " + isIat);
        map.put(ISignPlusConfigKey.LICENSE_IDPW_B.name(), isIdpw.toString());
        map.put(ISignPlusConfigKey.LICENSE_PKI_B.name(), isPka.toString());
        map.put(ISignPlusConfigKey.LICENSE_KERBEROS_B.name(), isKbr.toString());
        map.put(ISignPlusConfigKey.LICENSE_SAML_SP_B.name(), isSmlSp.toString());
        map.put(ISignPlusConfigKey.LICENSE_NOTES_AGENT_B.name(), isNts.toString());
        map.put(ISignPlusConfigKey.LICENSE_SAP_AGENT_B.name(), isSap.toString());
        map.put(ISignPlusConfigKey.LICENSE_CSI_B.name(), isCsi.toString());
        map.put(ISignPlusConfigKey.LICENSE_MBL_B.name(), isMbl.toString());
        map.put(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_B.name(), isEEWin.toString());
        map.put(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_COUNT_N.name(), String.valueOf(eeWinAgentCount));
        map.put(ISignPlusConfigKey.LICENSE_IRS_B.name(), isIrs.toString());
        map.put(ISignPlusConfigKey.LICENSE_FIDO_UAF_B.name(), isUaf.toString());
        map.put(ISignPlusConfigKey.LICENSE_FIDO_U2F_B.name(), isU2f.toString());
        map.put(ISignPlusConfigKey.LICENSE_SAML_IDP_B.name(), isSmlIdp.toString());
        map.put(ISignPlusConfigKey.LICENSE_OTP_B.name(), isOtp.toString());
        map.put(ISignPlusConfigKey.LICENSE_IAT_B.name(), isIat.toString());
    }

    private boolean existUafTables() {
        boolean existUafTables = false;
        List<String> tableNameList = this.configMapper.findTableNameListWhereTableNamePrefix("uaf");
        log.debug("Uaf tables count : " + tableNameList.size());
        if (tableNameList.size() > 0) {
            existUafTables = true;
        }
        return existUafTables;
    }

    private void loadDatabaseConfig() {
        List<ConfigVO> savedConfigList = this.configMapper.findAll();
        savedConfigList.forEach(c -> map.put(c.getConfigKey(), c.getConfigValue()));
        List<ConfigVO> savedAddressConfigList = this.configMapper.findAeAddress();
        savedAddressConfigList.forEach(c -> map.put(c.getConfigKey(), c.getConfigValue()));
        this.decryptIssacWebPrivateKey();
        this.decryptUafApiPassword();
        this.setLicenseInfo();
        this.samlService.loadSamlConfig(this.get(ISignPlusConfigKey.HMAC_KEY_T));
    }
}
