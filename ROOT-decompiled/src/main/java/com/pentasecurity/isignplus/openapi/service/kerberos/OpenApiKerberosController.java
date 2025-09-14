/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  javax.servlet.http.HttpServletRequest
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.service.kerberos;

import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonRequest;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonResponse;
import com.pentasecurity.isignplus.openapi.service.kerberos.OpenApiKerberosService;
import com.pentasecurity.isignplus.openapi.service.kerberos.model.KerberosLoginProcessResult;
import java.util.HashMap;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/kerberos"})
public class OpenApiKerberosController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiKerberosController.class);
    @Autowired
    private OpenApiKerberosService openApiKerberosService;

    @RequestMapping(value={"/login"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse kerberosLogin(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody OpenApiCommonRequest openApiCommonRequest, HttpServletRequest request) {
        KerberosLoginProcessResult kerberosLoginProcessResult = new KerberosLoginProcessResult();
        try {
            kerberosLoginProcessResult = this.openApiKerberosService.kerberosLoginProcess(openApiCommonRequest.getServiceId(), openApiCommonRequest.getClientIp(), request.getRemoteUser(), userAgent, openApiCommonRequest.getSecureSessionId());
        }
        catch (Exception e) {
            String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
            kerberosLoginProcessResult.setResultCode(resultCode);
            kerberosLoginProcessResult.setResultMessage(MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale()));
        }
        HashMap<String, String> resultData = new HashMap<String, String>();
        resultData.put("secureToken", kerberosLoginProcessResult.getSecureToken());
        resultData.put("secureSessionId", kerberosLoginProcessResult.getSecureSessionId());
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        response.setResultCode(kerberosLoginProcessResult.getResultCode());
        response.setResultMessage(kerberosLoginProcessResult.getResultMessage());
        response.setResultData(resultData);
        return response;
    }
}
