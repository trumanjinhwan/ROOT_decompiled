/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.cipher.CipherUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  javax.mail.Authenticator
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.commons.mail.DefaultAuthenticator
 *  org.apache.commons.mail.HtmlEmail
 *  org.bouncycastle.util.encoders.Base64
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.email;

import com.pentasecurity.isignplus.cipher.CipherUtil;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.email.internal.EmailMapper;
import com.pentasecurity.isignplus.email.model.SmtpInfoType;
import com.pentasecurity.isignplus.email.model.SmtpInfoVO;
import javax.mail.Authenticator;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.mail.DefaultAuthenticator;
import org.apache.commons.mail.HtmlEmail;
import org.bouncycastle.util.encoders.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    @Autowired
    private EmailMapper emailMapper;
    @Autowired
    private ConfigService configService;

    public boolean enableEmailSend() {
        SmtpInfoVO smtpInfo = this.emailMapper.findSmtpInfo();
        if (smtpInfo == null) {
            return false;
        }
        if (smtpInfo.getSmtpConfig().intValue() == SmtpInfoType.SMTP_AUTHENTICATION.getValue() && (StringUtils.isEmpty((CharSequence)smtpInfo.getSmtpAddr()) || StringUtils.isEmpty((CharSequence)smtpInfo.getEmailID()) || StringUtils.isEmpty((CharSequence)smtpInfo.getEmailPWD()))) {
            return false;
        }
        if (smtpInfo.getSmtpConfig().intValue() == SmtpInfoType.SMTP_RELAY.getValue() && (StringUtils.isEmpty((CharSequence)smtpInfo.getSmtpAddr()) || StringUtils.isEmpty((CharSequence)smtpInfo.getEmailID()))) {
            return false;
        }
        return smtpInfo.isSMTPEnable() != false;
    }

    public void sendMail(String subject, String bodyMsg, String to) throws ISignPlusException {
        try {
            SmtpInfoVO smtpInfo = this.findSmtpInfo();
            HtmlEmail email = new HtmlEmail();
            email.setHostName(smtpInfo.getSmtpAddr());
            email.setSmtpPort(smtpInfo.getSmtpPort().intValue());
            if (smtpInfo.getSmtpConfig().intValue() != SmtpInfoType.SMTP_RELAY.getValue()) {
                byte[] decodeEnc = Base64.decode((String)smtpInfo.getEmailPWD());
                String key = this.configService.get(ISignPlusConfigKey.HMAC_KEY_T);
                byte[] decPwd = CipherUtil.decryptSeed((byte[])decodeEnc, (String)key);
                email.setAuthenticator((Authenticator)new DefaultAuthenticator(smtpInfo.getEmailID(), new String(decPwd)));
            }
            if (smtpInfo.getSmtpMethod().intValue() == SmtpInfoType.SMTP_SSL.getValue()) {
                email.setSSLOnConnect(true);
            } else if (smtpInfo.getSmtpMethod().intValue() == SmtpInfoType.SMTP_TLS.getValue()) {
                email.setStartTLSEnabled(true);
            }
            email.setDebug(true);
            email.setFrom(smtpInfo.getEmailID());
            email.setSubject(subject);
            email.setHtmlMsg(bodyMsg);
            email.addTo(to);
            email.send();
        }
        catch (ISignPlusException e) {
            throw e;
        }
        catch (Exception e) {
            e.printStackTrace();
            throw new ISignPlusException(ISignPlusErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    private SmtpInfoVO findSmtpInfo() {
        SmtpInfoVO smtpInfo = this.emailMapper.findSmtpInfo();
        if (smtpInfo == null) {
            throw new ISignPlusException(ISignPlusErrorCode.NOT_SMTP_INFO);
        }
        if (smtpInfo.getSmtpConfig().intValue() == SmtpInfoType.SMTP_AUTHENTICATION.getValue() && (StringUtils.isEmpty((CharSequence)smtpInfo.getSmtpAddr()) || StringUtils.isEmpty((CharSequence)smtpInfo.getEmailID()) || StringUtils.isEmpty((CharSequence)smtpInfo.getEmailPWD()))) {
            throw new ISignPlusException(ISignPlusErrorCode.NOT_SMTP_INFO);
        }
        if (smtpInfo.getSmtpConfig().intValue() == SmtpInfoType.SMTP_RELAY.getValue() && (StringUtils.isEmpty((CharSequence)smtpInfo.getSmtpAddr()) || StringUtils.isEmpty((CharSequence)smtpInfo.getEmailID()))) {
            throw new ISignPlusException(ISignPlusErrorCode.NOT_SMTP_INFO);
        }
        if (!smtpInfo.isSMTPEnable().booleanValue()) {
            throw new ISignPlusException(ISignPlusErrorCode.SMTP_DISABLED);
        }
        return smtpInfo;
    }
}
