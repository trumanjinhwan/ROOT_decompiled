/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.cipher.model.CertificationVO
 *  com.pentasecurity.isignplus.core.authentication.LoginTemplate
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.authentication.pki;

import com.pentasecurity.isignplus.authentication.pki.PkiUserService;
import com.pentasecurity.isignplus.cipher.model.CertificationVO;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.authentication.LoginTemplate;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.pki.PkiService;
import com.pentasecurity.isignplus.pki.model.PkiInfoVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PkiLoginService
extends LoginTemplate {
    private static final Logger log = LoggerFactory.getLogger(PkiLoginService.class);
    @Autowired
    private PkiService pkiService;
    @Autowired
    private PkiUserService pkiUserService;
    @Autowired
    private ConfigService configService;

    public void verifyUserAccount(LoginVO loginVO) {
        String challenge = loginVO.getChallenge();
        String response = loginVO.getResponse();
        log.debug("challenge : " + challenge);
        log.debug("response : " + response);
        UserVO user = null;
        CertificationVO certification = this.pkiService.getCertificationInformation(challenge, response);
        user = this.pkiUserService.findUserByPkiDn(certification.getDn());
        if (user == null) {
            CertificationVO noEncodingCertification = this.pkiService.getCertificationInformationNoEncoding(challenge, response);
            user = this.pkiUserService.findUserByPkiDn(noEncodingCertification.getDn());
            if (user == null) {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_FAIL_GET_USER.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
            }
            PkiInfoVO pkiInfoVO = new PkiInfoVO();
            pkiInfoVO.setSid(user.getSid());
            pkiInfoVO.setDn(certification.getDn());
            pkiInfoVO.setSn(certification.getSn());
            this.pkiService.updatePki(pkiInfoVO);
            certification = noEncodingCertification;
        }
        this.pkiService.isValidCertification(certification, user);
        loginVO.setUserId(user.getId());
        if (this.configService.getBoolean(ISignPlusConfigKey.VERIFY_CERT_USE_B)) {
            this.pkiService.verifyUserCertificate(challenge, response);
        }
    }
}
