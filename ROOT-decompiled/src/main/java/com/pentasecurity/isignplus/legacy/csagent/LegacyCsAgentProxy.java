/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  javax.servlet.http.HttpServletRequest
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.context.support.ResourceBundleMessageSource
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.legacy.csagent;

import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonRequest;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonResponse;
import com.pentasecurity.isignplus.openapi.service.authentication.OpenApiAuthenticationController;
import java.util.HashMap;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Service;

@Service
public class LegacyCsAgentProxy {
    private static final Logger log = LoggerFactory.getLogger(LegacyCsAgentProxy.class);
    @Autowired
    private OpenApiAuthenticationController openApiAuthenticationController;
    @Autowired
    private ResourceBundleMessageSource messageSource;
    @Autowired
    private IssacWebCrypto crypto;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public String legacyCsAgentLogin(HttpServletRequest request) {
        String responseString = "";
        String resultCode = "";
        String resultMessage = "";
        String secureToken = "";
        String secureSessionId = "";
        String loginResultCode = "";
        try {
            String[] decDataList = new String[]{"id", "pw"};
            HashMap decryptValue = this.crypto.getDataDecryptionByIssacweb(request.getParameter("issacweb_data"), decDataList);
            HashMap<String, String> csAgentUserInfo = new HashMap<String, String>();
            csAgentUserInfo.put("userId", (String)decryptValue.get("id"));
            csAgentUserInfo.put("userPw", (String)decryptValue.get("pw"));
            OpenApiCommonRequest openApiCommonRequest = new OpenApiCommonRequest();
            openApiCommonRequest.setCommand("idpwLogin");
            openApiCommonRequest.setServiceId(Long.valueOf(request.getParameter("ssid")));
            openApiCommonRequest.setSecureSessionId("");
            openApiCommonRequest.setClientIp("");
            openApiCommonRequest.setRequestData(csAgentUserInfo);
            log.debug("decrypt id : " + csAgentUserInfo.get("id"));
            log.debug("decrypt pw  : " + csAgentUserInfo.get("pw"));
            OpenApiCommonResponse loginResult = this.openApiAuthenticationController.login("", "", "User-Agent: Mozilla/4.0 (compatible; MSIE 5.0;* Windows NT)", openApiCommonRequest, request);
            secureToken = loginResult.getResultData().get("secureToken");
            secureSessionId = loginResult.getResultData().get("secureSessionId");
            loginResultCode = loginResult.getResultCode();
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = this.messageSource.getMessage(resultCode, (Object[])e.getArgs(), LocaleContextHolder.getLocale());
            log.error("ISignPlusException CS Agent Login fail Message : ", (Object)resultMessage);
        }
        catch (Exception e) {
            log.error("CS Agent Login fail (UnKnown error) :", (Throwable)e);
        }
        finally {
            responseString = "\"secureToken\" value= " + secureToken + "\"secureSessionId\" value= " + secureSessionId;
            responseString = loginResultCode.equals("000000") ? responseString + "\"isToken\" value= Y" : responseString + "\"isToken\" value= N";
        }
        log.debug("legacyCsAgentLogin result : " + responseString);
        return responseString;
    }

    public String legacyCsAgentLogout(HttpServletRequest request) {
        OpenApiCommonRequest openApiCommonRequest = new OpenApiCommonRequest();
        openApiCommonRequest.setCommand("logout");
        openApiCommonRequest.setClientIp("");
        openApiCommonRequest.setSecureSessionId(request.getParameter("secureSessionId"));
        log.debug("Cs Agent Logout param [Command]  : " + openApiCommonRequest.getCommand());
        log.debug("Cs Agent Logout param [ClientIp]  : " + openApiCommonRequest.getClientIp());
        log.debug("Cs Agent Logout param [SecureSessionId]  : " + openApiCommonRequest.getSecureSessionId());
        OpenApiCommonResponse logoutResult = this.openApiAuthenticationController.logout("", "", "User-Agent: Mozilla/4.0 (compatible; MSIE 5.0;* Windows NT)", openApiCommonRequest, request);
        String responseString = "";
        responseString = logoutResult.getResultCode().equals("000000") ? "" : "";
        return responseString;
    }
}
