/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.openapi.service.kerberos;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.kerberos.KerberosService;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.openapi.service.kerberos.model.KerberosLoginProcessResult;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class OpenApiKerberosService {
    private static final Logger log = LoggerFactory.getLogger(OpenApiKerberosService.class);
    @Autowired
    private KerberosService kerberosService;
    @Autowired
    private AgentService agentService;

    public KerberosLoginProcessResult kerberosLoginProcess(Long serviceId, String clientIp, String userId, String userAgent, String secureSessionId) {
        String resultCode = "";
        String resultMessage = "";
        String secureToken = "";
        String sessionId = "";
        try {
            AgentVO agentVO = this.agentService.findAgent(serviceId, true);
            LoginVO loginVO = new LoginVO(serviceId.longValue(), AuthenticationType.KERBEROS, clientIp, UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent)), secureSessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
            loginVO.setUserId(userId);
            secureToken = this.kerberosService.loginProcess(loginVO);
            sessionId = loginVO.getSessionId();
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.debug("ISignPlusException : " + resultMessage);
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        KerberosLoginProcessResult kerberosLoginResult = new KerberosLoginProcessResult();
        kerberosLoginResult.setResultCode(resultCode);
        kerberosLoginResult.setResultMessage(resultMessage);
        kerberosLoginResult.setSecureToken(secureToken);
        kerberosLoginResult.setSecureSessionId(sessionId);
        return kerberosLoginResult;
    }
}
