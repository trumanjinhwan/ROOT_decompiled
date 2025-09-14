/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.model.CommonResponseVO
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.HttpServletRequest
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.context.support.ResourceBundleMessageSource
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.service.iat;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAuthPolicy;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatDeviceRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatReqDeviceRegResult;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.model.CommonResponseVO;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.eewin.EEWinService;
import com.pentasecurity.isignplus.eewin.model.EEWinAuthenticationInfo;
import com.pentasecurity.isignplus.iat.IatAuthenticationType;
import com.pentasecurity.isignplus.iat.model.IatCommonResponseVO;
import com.pentasecurity.isignplus.openapi.service.iat.OpenApiIatLoginService;
import com.pentasecurity.isignplus.openapi.service.iat.OpenApiIatService;
import com.pentasecurity.isignplus.openapi.service.iat.model.OpenApiIatRequestVO;
import com.pentasecurity.isignplus.openapi.service.iat.model.OpenApiIatResponseVO;
import java.util.HashMap;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/iat"})
public class OpenApiIatController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiIatController.class);
    @Autowired
    private OpenApiIatService openApiIatService;
    @Autowired
    private OpenApiIatLoginService openApiIatLoginService;
    @Autowired
    private AgentService agentService;
    @Autowired
    private ResourceBundleMessageSource messageSource;
    @Autowired
    private EEWinService eeWinService;

    @ResponseBody
    @RequestMapping(value={"/deviceCheck"}, method={RequestMethod.POST, RequestMethod.GET})
    public OpenApiIatResponseVO deviceResigsterCheck(@RequestBody OpenApiIatRequestVO OpenApiIatRequestVO2) {
        OpenApiIatResponseVO OpenApiIatResponseVO2 = new OpenApiIatResponseVO();
        IatAuthPolicy result = this.openApiIatService.getAuthenticationPolicy(OpenApiIatRequestVO2.getUserId());
        boolean deviceRegisterCheck = result.isDeviceRegistered();
        if (deviceRegisterCheck) {
            OpenApiIatResponseVO2.setCode(ISignPlusErrorCode.SUCCESS.toString());
            OpenApiIatResponseVO2.setMsg(MessageUtil.get((String)ISignPlusErrorCode.SUCCESS.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
        } else {
            OpenApiIatResponseVO2.setCode(ISignPlusErrorCode.IAT_DEVICE_REGISTOR_NOTFOUND.toString());
            OpenApiIatResponseVO2.setMsg(MessageUtil.get((String)ISignPlusErrorCode.IAT_DEVICE_REGISTOR_NOTFOUND.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
        }
        return OpenApiIatResponseVO2;
    }

    @ResponseBody
    @RequestMapping(value={"/deviceQrRequest"}, method={RequestMethod.POST, RequestMethod.GET})
    public IatReqDeviceRegResult getDeviceQrRequest(@RequestBody OpenApiIatRequestVO OpenApiIatRequestVO2) {
        return this.openApiIatService.requestDeviceRegistration(OpenApiIatRequestVO2.getUserId());
    }

    @ResponseBody
    @RequestMapping(value={"/deviceQrResult"}, method={RequestMethod.POST, RequestMethod.GET})
    public OpenApiIatResponseVO getDeviceQrResult(@RequestBody OpenApiIatRequestVO OpenApiIatRequestVO2) {
        OpenApiIatResponseVO OpenApiIatResponseVO2 = new OpenApiIatResponseVO();
        IatDeviceRegResult result = this.openApiIatService.registerDevice(OpenApiIatRequestVO2.getUserId(), OpenApiIatRequestVO2.getRequestId());
        OpenApiIatResponseVO2.setCode(result.getCode());
        OpenApiIatResponseVO2.setMsg(result.getMsg());
        return OpenApiIatResponseVO2;
    }

    @ResponseBody
    @RequestMapping(value={"/authenticationList"}, method={RequestMethod.POST, RequestMethod.GET})
    public OpenApiIatResponseVO getAuthenticationList(@RequestBody OpenApiIatRequestVO OpenApiIatRequestVO2) {
        OpenApiIatResponseVO openApiIatResponseVO = new OpenApiIatResponseVO();
        IatAuthPolicy authPolicy = this.openApiIatService.getAuthenticationPolicy(OpenApiIatRequestVO2.getUserId());
        boolean deviceRegisterCheck = authPolicy.isDeviceRegistered();
        return openApiIatResponseVO;
    }

    @ResponseBody
    @RequestMapping(value={"/authenticationRegister"}, method={RequestMethod.POST, RequestMethod.GET})
    public IatCommonResponseVO getAuthenticationRegister(@RequestBody OpenApiIatRequestVO OpenApiIatRequestVO2) {
        IatCommonResponseVO iatCommonResponseVO = new IatCommonResponseVO();
        try {
            IatAuthenticationType iatAuthenticationType = this.openApiIatService.getAuthenticationType(OpenApiIatRequestVO2.getAuthenticationType());
            if (iatAuthenticationType == null) {
                iatCommonResponseVO.setResultCode(ISignPlusErrorCode.IAT_SERVER_REQUEST_REGISTRATION_FAILURE.getValue());
                iatCommonResponseVO.setResultMessage(MessageUtil.get((String)ISignPlusErrorCode.IAT_SERVER_REQUEST_REGISTRATION_FAILURE.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
            }
        }
        catch (Exception e) {
            iatCommonResponseVO.setResultCode(ISignPlusErrorCode.IAT_SERVER_REQUEST_REGISTRATION_FAILURE.getValue());
            iatCommonResponseVO.setResultMessage(MessageUtil.get((String)ISignPlusErrorCode.IAT_SERVER_REQUEST_REGISTRATION_FAILURE.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
        }
        return iatCommonResponseVO;
    }

    @ResponseBody
    @RequestMapping(value={"/authenticationRegisterResult"}, method={RequestMethod.POST, RequestMethod.GET})
    public IatCommonResponseVO getAuthenticationRegisterResult(@RequestBody OpenApiIatRequestVO OpenApiIatRequestVO2) {
        IatCommonResponseVO iatCommonResponseVO = new IatCommonResponseVO();
        try {
            IatAuthenticationType iatAuthenticationType = this.openApiIatService.getAuthenticationType(OpenApiIatRequestVO2.getAuthenticationType());
            if (iatAuthenticationType == null) {
                iatCommonResponseVO.setResultCode(ISignPlusErrorCode.IAT_SERVER_GET_REGISTRATION_RESULT_FAILURE.getValue());
                iatCommonResponseVO.setResultMessage(MessageUtil.get((String)ISignPlusErrorCode.IAT_SERVER_GET_REGISTRATION_RESULT_FAILURE.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
            }
        }
        catch (Exception e) {
            iatCommonResponseVO.setResultCode(ISignPlusErrorCode.IAT_SERVER_GET_REGISTRATION_RESULT_FAILURE.getValue());
            iatCommonResponseVO.setResultMessage(MessageUtil.get((String)ISignPlusErrorCode.IAT_SERVER_GET_REGISTRATION_RESULT_FAILURE.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
        }
        return iatCommonResponseVO;
    }

    @ResponseBody
    @RequestMapping(value={"/authenticationRequest"}, method={RequestMethod.POST, RequestMethod.GET})
    public IatCommonResponseVO getAuthenticationRequest(@RequestBody OpenApiIatRequestVO OpenApiIatRequestVO2) {
        IatCommonResponseVO iatCommonResponseVO = new IatCommonResponseVO();
        try {
            IatAuthenticationType iatAuthenticationType = this.openApiIatService.getAuthenticationType(OpenApiIatRequestVO2.getAuthenticationType());
            if (iatAuthenticationType == null) {
                iatCommonResponseVO.setResultCode(ISignPlusErrorCode.IAT_SERVER_REQUEST_AUTHENTICATION_FAILURE.getValue());
                iatCommonResponseVO.setResultMessage(MessageUtil.get((String)ISignPlusErrorCode.IAT_SERVER_REQUEST_AUTHENTICATION_FAILURE.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
            }
        }
        catch (Exception e) {
            iatCommonResponseVO.setResultCode(ISignPlusErrorCode.IAT_SERVER_REQUEST_AUTHENTICATION_FAILURE.getValue());
            iatCommonResponseVO.setResultMessage(MessageUtil.get((String)ISignPlusErrorCode.IAT_SERVER_REQUEST_AUTHENTICATION_FAILURE.getValue(), null, (Locale)LocaleContextHolder.getLocale()));
        }
        return iatCommonResponseVO;
    }

    @ResponseBody
    @RequestMapping(value={"/authenticationRequestResult"}, method={RequestMethod.POST, RequestMethod.GET})
    public HashMap<String, String> getAuthenticationRequestResult(@RequestBody OpenApiIatRequestVO openApiIatRequestVO, @RequestHeader(value="User-Agent", required=false) String userAgent, HttpServletRequest request) {
        String secureSessionId = openApiIatRequestVO.getSecureSessionId();
        String clientIp = Utility.getClientIP((HttpServletRequest)request);
        String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
        String sessionId = secureSessionId;
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = request.getSession().getId();
        }
        AgentVO agentVO = this.agentService.findAgent(openApiIatRequestVO.getServiceId(), true);
        Long serviceId = 0L;
        EEWinAuthenticationInfo authenticationInfo = null;
        if (openApiIatRequestVO.getAuthenticationId() != null) {
            serviceId = -1L;
            authenticationInfo = this.eeWinService.findEnableEEWinAuthentication(openApiIatRequestVO.getAuthenticationId());
            if (authenticationInfo == null) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_AUTHENTICATION_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
        } else {
            serviceId = openApiIatRequestVO.getServiceId();
        }
        LoginVO loginVO = new LoginVO(serviceId.longValue(), AuthenticationType.IAT, clientIp, deviceName, sessionId, serviceId < 0L ? authenticationInfo.getAuthenticationType1() : agentVO.getAuthType(), serviceId < 0L ? authenticationInfo.getAuthenticationType2() : agentVO.getAuthType2(), serviceId < 0L ? authenticationInfo.getFactor() : agentVO.getAgentServiceFactor());
        loginVO.setUserId(openApiIatRequestVO.getUserId());
        loginVO.setRequestId(openApiIatRequestVO.getRequestId());
        loginVO.setAuthorizedAuthTypes(openApiIatRequestVO.getAuthenticationType());
        String secureToken = this.openApiIatLoginService.loginProcess(loginVO);
        log.debug("secureToken : " + secureToken);
        sessionId = loginVO.getSessionId();
        String resultCode = ISignPlusErrorCode.SUCCESS.getValue();
        String resultMessage = this.messageSource.getMessage(resultCode, null, LocaleContextHolder.getLocale());
        HashMap<String, String> result = new HashMap<String, String>();
        result.put("resultCode", resultCode);
        result.put("resultMessage", resultMessage);
        result.put("secureSessionId", sessionId);
        result.put("secureToken", secureToken);
        return result;
    }

    @ResponseBody
    @RequestMapping(value={"/verifyIdPw"}, method={RequestMethod.POST, RequestMethod.GET})
    public CommonResponseVO verifyIdPw(@RequestParam(value="userId") String userId, @RequestParam(value="pw") String pw) {
        String resultCode = "";
        String resultMessage = "";
        log.debug("userId : " + userId);
        try {
            if (StringUtil.isEmpty((CharSequence)userId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
            }
            if (StringUtil.isEmpty((CharSequence)pw)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW.getValue(), new String[0]);
            }
            UserVO userVO = this.openApiIatService.verifyUser(userId, pw);
            if (userVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
            }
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
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
        }
        CommonResponseVO response = new CommonResponseVO();
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        return response;
    }
}
