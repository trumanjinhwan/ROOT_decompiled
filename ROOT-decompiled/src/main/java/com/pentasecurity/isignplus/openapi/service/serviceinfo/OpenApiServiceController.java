/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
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
package com.pentasecurity.isignplus.openapi.service.serviceinfo;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonResponse;
import com.pentasecurity.isignplus.openapi.service.serviceinfo.model.OpenApiServiceInfoRequest;
import java.util.HashMap;
import java.util.Locale;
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
@RequestMapping(value={"/openapi/service"})
public class OpenApiServiceController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiServiceController.class);
    @Autowired
    private AgentService agentService;

    @RequestMapping(value={"/info/get"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse getServiceInfo(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody OpenApiServiceInfoRequest openApiServiceInfoRequest) {
        String command = openApiServiceInfoRequest.getCommand();
        long agentId = openApiServiceInfoRequest.getServiceId();
        HashMap<String, String> resultData = new HashMap<String, String>();
        String resultCode = "";
        String resultMessage = "";
        try {
            AgentVO agentVO = this.agentService.findAgent(agentId, true);
            String authType1 = agentVO.getAuthType();
            String authType2 = agentVO.getAuthType2();
            if (authType2 == null) {
                authType2 = "";
            }
            resultData.put("authType1", authType1);
            resultData.put("authType2", authType2);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
            log.error("Exception /openapi/service/info/get detail ", (Throwable)e);
        }
        log.debug("/openapi/service/info/get code : " + resultCode);
        log.debug("/openapi/service/info/get message : " + resultMessage);
        OpenApiCommonResponse openApiCommonResponse = new OpenApiCommonResponse();
        openApiCommonResponse.setCommand(command);
        openApiCommonResponse.setResultCode(resultCode);
        openApiCommonResponse.setResultMessage(resultMessage);
        openApiCommonResponse.setResultData(resultData);
        return openApiCommonResponse;
    }
}
