/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.service.checkserver;

import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.openapi.internal.OpenApiMapper;
import com.pentasecurity.isignplus.openapi.service.checkserver.model.OpenApiCheckServerResponse;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi"})
public class OpenApiCheckServerController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiCheckServerController.class);
    private static final String COMMAND = "checkserver";
    @Autowired
    private OpenApiMapper openApiMapper;

    public OpenApiCheckServerController() {
        log.debug("load OpenApiCheckServerController");
    }

    @RequestMapping(value={"/checkserver"}, method={RequestMethod.GET})
    @ResponseBody
    public OpenApiCheckServerResponse getServerStatus() {
        String resultCode = ISignPlusErrorCode.SUCCESS.getValue();
        String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        try {
            this.openApiMapper.dbCheck();
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        OpenApiCheckServerResponse response = new OpenApiCheckServerResponse();
        response.setCommand(COMMAND);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }
}
