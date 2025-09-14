/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.eewin;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.eewin.EEWinService;
import com.pentasecurity.isignplus.eewin.model.EEWinAuthenticationInfo;
import com.pentasecurity.isignplus.openapi.model.EEWinAuthenticationListResponse;
import com.pentasecurity.isignplus.openapi.model.EEWinAuthenticationResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/eewin/config"})
public class EEWinConfigController {
    private static final Logger log = LoggerFactory.getLogger(EEWinConfigController.class);
    @Autowired
    private EEWinService eeWinService;
    @Autowired
    private ConfigService configService;

    @RequestMapping(value={"/getAuthList"}, method={RequestMethod.GET})
    @ResponseBody
    public EEWinAuthenticationListResponse getAuthList(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature) {
        String command = "getEeWinAuthList";
        EEWinAuthenticationListResponse response = new EEWinAuthenticationListResponse();
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        ArrayList<EEWinAuthenticationResponse> authList = new ArrayList<EEWinAuthenticationResponse>();
        response.setCommand(command);
        try {
            boolean eeWinLicense = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_B);
            log.debug("eeWinLicense : " + eeWinLicense);
            if (!eeWinLicense) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_LICENSE.getValue(), new String[0]);
            }
            List<EEWinAuthenticationInfo> list = this.eeWinService.findEnableEEWinAuthenticationList();
            for (EEWinAuthenticationInfo info : list) {
                EEWinAuthenticationResponse auth = new EEWinAuthenticationResponse();
                auth.setAuthenticationId(String.valueOf(info.getAuthenticationId()));
                auth.setAuthenticationType(info.getAuthenticationType());
                authList.add(auth);
            }
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            log.error("Exception /openapi/eewin/config/getAuthList detail : ", (Throwable)e);
        }
        log.debug("/openapi/eewin/config/getAuthList code : " + resultCode);
        log.debug("/openapi/eewin/config/getAuthList message : " + resultMessage);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        response.setAuthList(authList);
        return response;
    }
}
