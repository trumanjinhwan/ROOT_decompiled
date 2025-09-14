/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.penta.sdk.bs.IssacSDKException
 *  com.pentasecurity.isignplus.cipher.PkiUtil
 *  com.pentasecurity.isignplus.cipher.model.CertificationVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.pki;

import com.penta.sdk.bs.IssacSDKException;
import com.pentasecurity.isignplus.cipher.PkiUtil;
import com.pentasecurity.isignplus.cipher.model.CertificationVO;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.pki.CertificateVerification;
import com.pentasecurity.isignplus.pki.internal.PkiMapper;
import com.pentasecurity.isignplus.pki.model.PkiInfoVO;
import com.pentasecurity.isignplus.user.UserService;
import java.math.BigInteger;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PkiService {
    private static final Logger log = LoggerFactory.getLogger(PkiService.class);
    @Autowired
    private PkiMapper pkiMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private ConfigService configService;

    public PkiInfoVO findPkiInfoBySid(long sid) {
        return this.pkiMapper.findPkiInfoBySid(sid);
    }

    public PkiInfoVO findPkiInfoById(String id) {
        return this.pkiMapper.findPkiInfoById(id);
    }

    public void updatePki(PkiInfoVO pkiInfoVO) {
        this.pkiMapper.updatePki(pkiInfoVO);
    }

    public void initPkiInfo(long sid) {
        this.pkiMapper.initPkiInfo(sid);
    }

    public void registerPkiInfo(long sid, String userId, String challenge, String response) {
        CertificationVO certificationVo = this.getCertificationInformation(challenge, response);
        this.isValidExpirationDate(certificationVo);
        if (this.configService.getBoolean(ISignPlusConfigKey.VERIFY_CERT_USE_B)) {
            this.verifyUserCertificate(challenge, response);
        }
        if (userId == null || userId.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), LogCode.USER_LOG_LOGIN_USER_ID_EMPTY.getLogCode(), new String[0]);
        }
        UserVO userVo = null;
        userVo = this.userService.findUserByPkiDn(certificationVo.getDn());
        if (userVo == null) {
            CertificationVO noEncodingCertification = this.getCertificationInformationNoEncoding(challenge, response);
            userVo = this.userService.findUserByPkiDn(noEncodingCertification.getDn());
        }
        if (userVo != null && !userId.equals(userVo.getId())) {
            throw new ISignPlusException(ISignPlusErrorCode.PKI_REGISTER_FAIL_REGISTERED_BY_OTHER_USER.getValue(), LogCode.USER_LOG_CERTIFICATION_REGISTER_FAIL.getLogCode(), new String[0]);
        }
        try {
            new BigInteger(certificationVo.getSn(), 16);
        }
        catch (NumberFormatException ex) {
            throw new ISignPlusException(ISignPlusErrorCode.PKI_NO_HEXA_SN.getValue(), LogCode.USER_LOG_LOGIN_PKI_SN_NOT_HEXA_VALUE.getLogCode(), new String[0]);
        }
        try {
            PkiInfoVO pkiInfoVO = new PkiInfoVO();
            pkiInfoVO.setSid(sid);
            pkiInfoVO.setDn(certificationVo.getDn());
            pkiInfoVO.setSn(certificationVo.getSn());
            this.pkiMapper.updatePki(pkiInfoVO);
        }
        catch (Exception e) {
            throw new ISignPlusException(ISignPlusErrorCode.PKI_REGISTER_FAIL.getValue(), LogCode.USER_LOG_CERTIFICATION_REGISTER_FAIL.getLogCode(), new String[]{e.getMessage()});
        }
    }

    public CertificationVO getCertificationInformationNoEncoding(String challenge, String response) {
        CertificationVO certification = null;
        if (StringUtils.isEmpty((CharSequence)challenge)) {
            throw new ISignPlusException(ISignPlusErrorCode.PKI_EMPTY_CHALLENGE.getValue(), LogCode.USER_LOG_LOGIN_CHALLENGE_EMPTY.getLogCode(), new String[0]);
        }
        if (StringUtils.isEmpty((CharSequence)response)) {
            throw new ISignPlusException(ISignPlusErrorCode.PKI_EMPTY_RESPONSE.getValue(), LogCode.USER_LOG_LOGIN_RESPONSE_EMPTY.getLogCode(), new String[0]);
        }
        certification = PkiUtil.getCertificationInformationDecryptionByIssacWebNoEncoding((String)challenge, (String)response);
        if (certification == null || StringUtils.isEmpty((CharSequence)certification.getDn()) || StringUtils.isEmpty((CharSequence)certification.getSn())) {
            throw new ISignPlusException(ISignPlusErrorCode.PKI_FAIL_GET_CER.getValue(), LogCode.USER_LOG_LOGIN_CERTIFICATEION_EMPTY.getLogCode(), new String[0]);
        }
        this.isValidExpirationDate(certification);
        return certification;
    }

    private void isValidExpirationDate(CertificationVO certification) {
        try {
            Date today = new Date();
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMdd hhmmss");
            Date after = simpleDateFormat.parse(certification.getAfter());
            Date before = simpleDateFormat.parse(certification.getBefore());
            int result = today.compareTo(after);
            if (result > 0) {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_FAIL_EXPIRATION_DATE.getValue(), LogCode.USER_LOG_LOGIN_CERTIFICATEION_EMPTY.getLogCode(), new String[0]);
            }
            result = today.compareTo(before);
            if (result < 0) {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_FAIL_EXPIRATION_DATE.getValue(), LogCode.USER_LOG_LOGIN_CERTIFICATEION_EMPTY.getLogCode(), new String[0]);
            }
        }
        catch (ParseException e) {
            e.printStackTrace();
            throw new ISignPlusException(ISignPlusErrorCode.PKI_FAIL_INVALID_EXPIRATION_DATE.getValue(), LogCode.USER_LOG_LOGIN_CERTIFICATEION_EMPTY.getLogCode(), new String[0]);
        }
    }

    public void verifyUserCertificate(String pbChallenge, String pbResponse) {
        CertificateVerification certAuth = new CertificateVerification(pbChallenge, pbResponse, this.pkiMapper);
        if (this.configService.getBoolean(ISignPlusConfigKey.OCSP_CERT_AUTHENTICATION_METHOD_USE_B)) {
            String b64OcspCertificate = this.configService.get(ISignPlusConfigKey.OCSP_CERTIFICATE_T);
            String b64OcspPrivKey = this.configService.get(ISignPlusConfigKey.OCSP_PRIVATE_KEY_T);
            String hmacKey = this.configService.get(ISignPlusConfigKey.HMAC_KEY_T);
            try {
                certAuth.ocspAuthenticate(b64OcspCertificate, b64OcspPrivKey, hmacKey);
            }
            catch (ISignPlusException isignEx) {
                if (isignEx.getErrorCode().equals(ISignPlusErrorCode.PKI_OCSP_SERVER_CONNECTION_TIMEOUT_ERROR.getValue()) && this.configService.getBoolean(ISignPlusConfigKey.CRL_CERT_AUTHENTICATION_METHOD_USE_B)) {
                    boolean useVerifyCertCrl = this.configService.getBoolean(ISignPlusConfigKey.CRL_AND_CHAIN_VERIFICATION_B);
                    certAuth.crlAuthentcate(useVerifyCertCrl);
                }
                throw isignEx;
            }
            catch (IssacSDKException issacEx) {
                log.error("[CertificateVerification] verifyUserCertificate - return value : " + issacEx.returnedValue());
                issacEx.printStackTrace();
                throw new ISignPlusException(ISignPlusErrorCode.PKI_OCSP_AUTHENTICATE_FAIL.getValue(), LogCode.USER_LOG_LOGIN_PKI_OCSP_AUTHENTICATE_FAIL.getLogCode(), new String[]{"return value : " + issacEx.returnedValue()});
            }
            catch (Exception ex) {
                log.error("[CertificateVerification] verifyUserCertificate - " + ex.getMessage());
                ex.printStackTrace();
                throw new ISignPlusException(ISignPlusErrorCode.PKI_OCSP_AUTHENTICATE_FAIL.getValue(), LogCode.USER_LOG_LOGIN_PKI_OCSP_AUTHENTICATE_FAIL.getLogCode(), new String[]{ex.getMessage()});
            }
        } else if (this.configService.getBoolean(ISignPlusConfigKey.CRL_CERT_AUTHENTICATION_METHOD_USE_B)) {
            boolean useVerifyCertCrl = this.configService.getBoolean(ISignPlusConfigKey.CRL_AND_CHAIN_VERIFICATION_B);
            certAuth.crlAuthentcate(useVerifyCertCrl);
        }
    }

    public CertificationVO getCertificationInformation(String challenge, String response) {
        CertificationVO certification = null;
        if (StringUtils.isEmpty((CharSequence)challenge)) {
            throw new ISignPlusException(ISignPlusErrorCode.PKI_EMPTY_CHALLENGE.getValue(), LogCode.USER_LOG_LOGIN_CHALLENGE_EMPTY.getLogCode(), new String[0]);
        }
        if (StringUtils.isEmpty((CharSequence)response)) {
            throw new ISignPlusException(ISignPlusErrorCode.PKI_EMPTY_RESPONSE.getValue(), LogCode.USER_LOG_LOGIN_RESPONSE_EMPTY.getLogCode(), new String[0]);
        }
        certification = PkiUtil.getCertificationInformationDecryptionByIssacWeb((String)challenge, (String)response);
        if (certification == null || StringUtils.isEmpty((CharSequence)certification.getDn()) || StringUtils.isEmpty((CharSequence)certification.getSn())) {
            throw new ISignPlusException(ISignPlusErrorCode.PKI_FAIL_GET_CER.getValue(), LogCode.USER_LOG_LOGIN_CERTIFICATEION_EMPTY.getLogCode(), new String[0]);
        }
        return certification;
    }

    public void isValidCertification(CertificationVO certification, UserVO user) {
        this.isValidExpirationDate(certification);
        BigInteger certSerialNumberFromResponse = null;
        BigInteger certSerialNumberFromDb = null;
        try {
            certSerialNumberFromResponse = new BigInteger(certification.getSn(), 16);
            certSerialNumberFromDb = new BigInteger(user.getPkiSn(), 16);
        }
        catch (NumberFormatException ex) {
            throw new ISignPlusException(ISignPlusErrorCode.PKI_NO_HEXA_SN.getValue(), LogCode.USER_LOG_LOGIN_PKI_SN_NOT_HEXA_VALUE.getLogCode(), new String[0]);
        }
        if (certSerialNumberFromResponse.compareTo(certSerialNumberFromDb) != 0) {
            throw new ISignPlusException(ISignPlusErrorCode.PKI_NOT_EQUAL_SN.getValue(), LogCode.USER_LOG_LOGIN_PKI_SN_WRONG.getLogCode(), new String[0]);
        }
    }
}
