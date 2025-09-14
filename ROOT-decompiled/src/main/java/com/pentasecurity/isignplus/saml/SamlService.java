/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.cipher.CipherUtil
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.saml;

import com.pentasecurity.isignplus.cipher.CipherUtil;
import com.pentasecurity.isignplus.saml.internal.SamlMapper;
import com.pentasecurity.isignplus.saml.model.SamlIdpIdpVO;
import com.pentasecurity.isignplus.saml.model.SamlIdpSpVO;
import com.pentasecurity.isignplus.saml.model.SamlSpIdpVO;
import com.pentasecurity.isignplus.saml.model.SamlSpSpVO;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SamlService {
    private static final Logger log = LoggerFactory.getLogger(SamlService.class);
    private static volatile SamlIdpIdpVO samlIdpIdpInfo;
    private static volatile Map<String, SamlIdpSpVO> samlIdpSpMap;
    private static volatile List<String> samlIdpSpLogoutList;
    private static volatile SamlSpSpVO samlSpSpInfo;
    private static volatile SamlSpIdpVO samlSpIdpInfo;
    @Autowired
    private SamlMapper samlMapper;

    public SamlIdpIdpVO selectIdpIdpInfo() {
        return this.samlMapper.selectIdpIdpInfo();
    }

    public List<SamlIdpSpVO> selectIdpSpInfoList() {
        return this.samlMapper.selectIdpSpInfoList();
    }

    public SamlIdpSpVO selectIdpSpInfo(String entityId) {
        return this.samlMapper.selectIdpSpInfo(entityId);
    }

    public SamlSpSpVO selectSpSpInfo() {
        return this.samlMapper.selectSpSpInfo();
    }

    public SamlSpIdpVO selectSpIdpInfo() {
        return this.samlMapper.selectSpIdpInfo();
    }

    public void loadSamlConfig(String hmacKey) {
        String algorithm;
        samlIdpIdpInfo = this.samlMapper.selectIdpIdpInfo();
        if (samlIdpIdpInfo != null && StringUtils.isNotEmpty((CharSequence)samlIdpIdpInfo.getKeyAlgorithm()) && StringUtils.isNoneEmpty((CharSequence[])new CharSequence[]{samlIdpIdpInfo.getPublicKeyValue()})) {
            algorithm = samlIdpIdpInfo.getKeyAlgorithm();
            String publicKeyValue = samlIdpIdpInfo.getPublicKeyValue();
            byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyValue);
            try {
                PublicKey publicKey = KeyFactory.getInstance(algorithm).generatePublic(new X509EncodedKeySpec(publicKeyBytes));
                samlIdpIdpInfo.setPublicKey(publicKey);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (samlIdpIdpInfo != null && StringUtils.isNotEmpty((CharSequence)samlIdpIdpInfo.getKeyAlgorithm()) && StringUtils.isNoneEmpty((CharSequence[])new CharSequence[]{samlIdpIdpInfo.getPrivateKeyValue()})) {
            algorithm = samlIdpIdpInfo.getKeyAlgorithm();
            String encodedPrivateKeyValue = samlIdpIdpInfo.getPrivateKeyValue();
            try {
                String dncodedPrivateKeyValue = CipherUtil.decryptSeedForBase64Encoded((String)encodedPrivateKeyValue, (String)hmacKey);
                byte[] privateKeyBytes = Base64.getDecoder().decode(dncodedPrivateKeyValue);
                KeyFactory keyFactory = KeyFactory.getInstance(algorithm);
                PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
                PrivateKey privateKey = keyFactory.generatePrivate(privateKeySpec);
                samlIdpIdpInfo.setPrivateKey(privateKey);
            }
            catch (Exception e) {
                e.printStackTrace();
                log.error(e.toString());
            }
        }
        List<SamlIdpSpVO> idpSpInfoList = this.samlMapper.selectIdpSpInfoList();
        samlIdpSpMap = new HashMap<String, SamlIdpSpVO>();
        samlIdpSpLogoutList = new ArrayList<String>();
        for (SamlIdpSpVO idpSpInfo : idpSpInfoList) {
            samlIdpSpMap.put(idpSpInfo.getEntityId(), idpSpInfo);
            if (!StringUtils.isNotEmpty((CharSequence)idpSpInfo.getLogoutService())) continue;
            samlIdpSpLogoutList.add(idpSpInfo.getLogoutService());
        }
        samlSpSpInfo = this.samlMapper.selectSpSpInfo();
        samlSpIdpInfo = this.samlMapper.selectSpIdpInfo();
    }

    public static SamlIdpIdpVO getIdpIdpInfo() {
        return samlIdpIdpInfo;
    }

    public static SamlIdpSpVO getIdpSpInfoByEntityId(String entityId) {
        if (samlIdpSpMap != null) {
            return samlIdpSpMap.get(entityId);
        }
        return null;
    }

    public static SamlSpSpVO getSpSpInfo() {
        return samlSpSpInfo;
    }

    public static List<String> getIdpSpLogoutList() {
        return samlIdpSpLogoutList;
    }

    public static SamlSpIdpVO getSpIdpInfo() {
        return samlSpIdpInfo;
    }
}
