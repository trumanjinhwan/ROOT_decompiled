/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.securityqna;

import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.securityqna.internal.SecurityQnaMapper;
import com.pentasecurity.isignplus.securityqna.model.SecurityQnaVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SecurityQnaService {
    private static final Logger log = LoggerFactory.getLogger(SecurityQnaService.class);
    @Autowired
    private SecurityQnaMapper securityQnaMapper;
    @Autowired
    private IssacWebCrypto crypto;

    public SecurityQnaVO findSecurityQnaBySid(long sid) {
        return this.securityQnaMapper.findSecurityQnaBySid(sid);
    }

    @Transactional
    public void saveSecurityQna(SecurityQnaVO securityQnaVO) {
        this.securityQnaMapper.saveSecurityQna(securityQnaVO);
    }

    public boolean isExistSecurityQna(long sid) throws ISignPlusException {
        SecurityQnaVO securityQnaVO = this.findSecurityQnaBySid(sid);
        if (securityQnaVO == null || StringUtil.isEmpty((CharSequence)securityQnaVO.getQuestion()) || StringUtil.isEmpty((CharSequence)securityQnaVO.getAnswer())) {
            throw new ISignPlusException(ISignPlusErrorCode.SECURITY_QNA_NOT_FOUND_QA.getValue(), LogCode.USER_LOG_PASSWORD_SET_NO_EXIST_QA.getLogCode(), new String[0]);
        }
        return true;
    }

    public void verifySecurityQna(long sid, String securityQuestion, String securityAnswer) throws ISignPlusException {
        try {
            SecurityQnaVO verifySecurityQnaVO = this.findSecurityQnaBySid(sid);
            if (verifySecurityQnaVO != null && !StringUtil.isEmpty((CharSequence)verifySecurityQnaVO.getQuestion()) && !StringUtil.isEmpty((CharSequence)verifySecurityQnaVO.getAnswer())) {
                if (StringUtil.isEmpty((CharSequence)securityQuestion)) {
                    throw new ISignPlusException(ISignPlusErrorCode.SECURITY_QNA_NO_INPUT_QUESTION.getValue(), new String[0]);
                }
                if (StringUtil.isEmpty((CharSequence)securityAnswer)) {
                    throw new ISignPlusException(ISignPlusErrorCode.SECURITY_QNA_NO_INPUT_ANSWER.getValue(), new String[0]);
                }
                if (!verifySecurityQnaVO.getQuestion().equals(securityQuestion) || !verifySecurityQnaVO.getAnswer().equals(this.crypto.hash(securityAnswer))) {
                    throw new ISignPlusException(ISignPlusErrorCode.SECURITY_QNA_INVALID_QA.getValue(), LogCode.USER_LOG_PASSWORD_SET_INVALID_QA.getLogCode(), new String[0]);
                }
            }
        }
        catch (ISignPlusException e) {
            throw e;
        }
        catch (Exception e) {
            log.error(e.getMessage());
            throw new ISignPlusException(ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue(), new String[0]);
        }
    }
}
