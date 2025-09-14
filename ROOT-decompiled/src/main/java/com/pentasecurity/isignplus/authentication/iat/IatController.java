/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.model.CommonResponseVO
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  io.jsonwebtoken.Claims
 *  io.jsonwebtoken.Jwts
 *  io.jsonwebtoken.SignatureAlgorithm
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.authentication.iat;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.extern.model.DeviceRegResult;
import com.pentasecurity.isignplus.authentication.iat.IatService;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAppReqAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatAuthPolicy;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpCheckedAuthRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpReqAuthRegResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatManualOtpReqAuthResult;
import com.pentasecurity.isignplus.authentication.iat.extern.model.IatReqDeviceRegResult;
import com.pentasecurity.isignplus.authentication.iat.model.AuthenticationResultAthConfig;
import com.pentasecurity.isignplus.authentication.iat.model.CertificationPolicyVO;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.model.CommonResponseVO;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.session.SessionHelpService;
import com.pentasecurity.isignplus.session.SessionService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/authentication/iat"})
public class IatController {
    private static final Logger log = LoggerFactory.getLogger(IatController.class);
    private final SessionService sessionService;
    private final SessionHelpService sessionHelpService;
    private final AgentService agentService;
    private final IatService iatService;
    private final ConfigService configService;
    private static final String IAT_LOGIN_URL = "authentication/iat/iatLogin";
    private static final String DEVICE_REGISTER_LOGIN_URL = "authentication/iat/deviceRegisterLogin";
    private static final String DEVICE_REGISTER_URL = "authentication/iat/deviceRegister";
    private static final String AUTHENTICATION_REGISTER_URL = "authentication/iat/authenticationRegister";
    private static final String AUTHENTICATION_REGISTER_LOGIN_URL = "authentication/iat/authenticationRegisterLogin";
    private static final String AUTHENTICATION_LIST_URL = "authentication/iat/authenticationList";
    private static final String EMAIL_AUTHENTICATION_URL = "authentication/iat/emailAuthentication";
    private static final String MANUAL_OTP_AUTHENTICATION_URL = "authentication/iat/manualOtpAuthentication";
    private static final String EMAIL_REQUEST_URL = "authentication/iat/emailRequest";
    private static final String TYPE_SELECTION_SCREEN = "authentication/iat/typeSelectionScreen";
    private static final String REQUEST_DEVICE_REGISTER_URL = "authentication/iat/requestDeviceRegister";
    private static final String REQUEST_AUTHENTICATION = "authentication/iat/requestAuthentication";
    private static final String REQUEST_MANUAL_OTP_REGISTER = "authentication/iat/requestManualOtpRegister";
    private static final String REQUEST_MANUAL_OTP = "authentication/iat/requestManualOtp";
    private static final String MANUAL_OTP_REGISTER_IDENTIFICATION_URL = "authentication/iat/manualOtpRegisterIdentification";
    private static final String DEVICE_REGISTER_IDENTIFICATION_URL = "authentication/iat/deviceRegisterIdentification";
    private static final String MANUAL_OTP_REGISTER_URL = "authentication/iat/manualOtpRegister";
    private static final String FORWARD_ERROR_URL = "forward:/error.html";
    private static final String IAT_LOGIN_SECRET_KEY = "IAT_LOGIN_SECRET_KEY";
    private static final String IAT_LOGIN_SECRET_SESSION_ID = "IAT_LOGIN_SECRET_SESSION_ID";
    private static final String IAT_LOGIN_TOKEN = "IAT_LOGIN_TOKEN";
    private static final String FORWARD_TYPE_SELECTION_SCREEN_URL = "forward:typeSelectionScreen.html";
    private static final String FORWARD_DEVICE_REGISTER_URL = "forward:deviceRegister.html";
    private static final String FORWARD_MANUAL_OTP_REGISTER_URL = "forward:manualOtpRegister.html";
    private static final String REQUEST_MANUAL_OTP_RETURN_URL = "/authentication/iat/requestManualOtp.html";
    private static final String MANUAL_OTP_AUTHENTICATION_RETURN_URL = "/authentication/iat/manualOtpAuthentication.html";
    private static final String REQUEST_MANUAL_OTP_REGISTER_RETURN_URL = "/authentication/iat/requestManualOtpRegister.html";
    private static final String MANUAL_OTP_REGISTER_IDENTIFICATION_RETURN_URL = "/authentication/iat/manualOtpRegisterIdentification.html";
    private static final String REQUEST_AUTHENTICATION_RETURN_URL = "/authentication/iat/requestAuthentication.html";
    private static final String AUTHENTICATION_LIST_RETURN_URL = "/authentication/iat/authenticationList.html";
    private static final String REQUEST_DEVICE_REGISTER_RETURN_URL = "/authentication/iat/requestDeviceRegister.html";
    private static final String DEVICE_REGISTER_IDENTIFICATION_RETURN_URL = "/authentication/iat/deviceRegisterIdentification.html";

    public IatController(SessionService sessionService, SessionHelpService sessionHelpService, AgentService agentService, IatService iatService, ConfigService configService) {
        this.sessionService = sessionService;
        this.sessionHelpService = sessionHelpService;
        this.agentService = agentService;
        this.iatService = iatService;
        this.configService = configService;
    }

    @RequestMapping(value={"/iatLogin.html"})
    public String iatLogin(HttpServletRequest request, HttpSession session, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="agentId", required=false) Long agentId, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        boolean authorizedAuthTypeCheck = this.iatService.getAuthorizedAuthTypeCheck(agentId);
        if (authorizedAuthTypeCheck) {
            if (sessionVO == null) {
                request.setAttribute("javax.servlet.error.status_code", (Object)200);
                request.setAttribute("ERROR_CODE", (Object)ISignPlusErrorCode.WRONG_REQUEST.getValue());
                request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)ISignPlusErrorCode.WRONG_REQUEST.getValue()));
                return FORWARD_ERROR_URL;
            }
            model.addAttribute("userId", (Object)userId);
            model.addAttribute("agentId", (Object)agentId);
            return FORWARD_TYPE_SELECTION_SCREEN_URL;
        }
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        return IAT_LOGIN_URL;
    }

    @RequestMapping(value={"/requestDeviceRegister.html"}, method={RequestMethod.POST})
    public String requestDeviceRegister(HttpServletRequest request, HttpSession session, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="agentId", required=false) Long agentId, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        return REQUEST_DEVICE_REGISTER_URL;
    }

    @RequestMapping(value={"/requestAuthentication.html"}, method={RequestMethod.POST})
    public String requestAuthentication(HttpServletRequest request, HttpSession session, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="authenticationList", required=false) List<String> authenticationList, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("authenticationList", authenticationList);
        return REQUEST_AUTHENTICATION;
    }

    @RequestMapping(value={"/requestManualOtpRegister.html"}, method={RequestMethod.POST})
    public String requestManualOtpRegister(HttpSession session, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="agentId", required=false) Long agentId, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        return REQUEST_MANUAL_OTP_REGISTER;
    }

    @RequestMapping(value={"/requestManualOtp.html"}, method={RequestMethod.POST})
    public String requestManualOtp(HttpServletRequest request, HttpSession session, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="agentId", required=false) Long agentId, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        return REQUEST_MANUAL_OTP;
    }

    @RequestMapping(value={"/manualOtpRegisterIdentification.html"}, method={RequestMethod.POST})
    public String manualOtpRegisterIdentification(HttpServletRequest request, HttpSession session, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="agentId", required=false) Long agentId, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        boolean authorizedAuthTypeCheck = this.iatService.getAuthorizedAuthTypeCheck(agentId);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        if (authorizedAuthTypeCheck) {
            return FORWARD_MANUAL_OTP_REGISTER_URL;
        }
        String sessionId = this.sessionHelpService.getSecureSessionId();
        String token = (String)session.getAttribute(IAT_LOGIN_TOKEN);
        boolean tokenCheck = this.checkIatUserValid(token, userId, sessionId);
        if (tokenCheck) {
            return FORWARD_MANUAL_OTP_REGISTER_URL;
        }
        this.sessionHelpService.setPageMovePermission(MANUAL_OTP_REGISTER_IDENTIFICATION_URL);
        return MANUAL_OTP_REGISTER_IDENTIFICATION_URL;
    }

    @RequestMapping(value={"/deviceRegisterIdentification.html"}, method={RequestMethod.POST})
    public String deviceRegisterIdentification(HttpServletRequest request, HttpSession session, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="agentId", required=false) Long agentId, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        boolean authorizedAuthTypeCheck = this.iatService.getAuthorizedAuthTypeCheck(agentId);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        if (authorizedAuthTypeCheck) {
            return FORWARD_DEVICE_REGISTER_URL;
        }
        String sessionId = this.sessionHelpService.getSecureSessionId();
        String token = (String)session.getAttribute(IAT_LOGIN_TOKEN);
        boolean tokenCheck = this.checkIatUserValid(token, userId, sessionId);
        if (tokenCheck) {
            return FORWARD_DEVICE_REGISTER_URL;
        }
        this.sessionHelpService.setPageMovePermission(DEVICE_REGISTER_IDENTIFICATION_URL);
        return DEVICE_REGISTER_IDENTIFICATION_URL;
    }

    @RequestMapping(value={"/deviceRegister.html"}, method={RequestMethod.POST})
    public String deviceRegister(HttpServletRequest request, HttpSession session, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="agentId", required=false) Long agentId, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        IatReqDeviceRegResult result = this.iatService.requestDeviceRegistration(userId);
        model.addAttribute("requestId", (Object)result.getRequestId());
        model.addAttribute("registerQr", (Object)result.getRegisterQr());
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        this.sessionHelpService.setPageMovePermission(DEVICE_REGISTER_URL);
        return DEVICE_REGISTER_URL;
    }

    @RequestMapping(value={"/authenticationList.html"}, method={RequestMethod.POST})
    public String authenticationList(HttpServletRequest request, HttpSession session, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="authenticationList", required=false) List<String> authenticationList, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (authenticationList == null) {
            authenticationList = (List)request.getAttribute("authenticationList");
        }
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        IatAppReqAuthResult response = this.iatService.requestAuthentication(userId, authenticationList);
        AuthenticationResultAthConfig authenticationResultAthConfig = this.getAuthenticationResultAthConfig();
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("requestId", (Object)response.getRequestId());
        model.addAttribute("authenticationQr", (Object)response.getAuthenticationQr());
        model.addAttribute("availableAuthenticationType", response.getAvailableAuthenticationType());
        model.addAttribute("qrCode", (Object)response.getQrCode());
        model.addAttribute("authenticationList", (Object)authenticationList);
        model.addAttribute("authenticationResultCycle", (Object)authenticationResultAthConfig.getAuthenticationResultCycle());
        model.addAttribute("authenticationResultCnt", (Object)authenticationResultAthConfig.getAuthenticationResultCnt());
        this.sessionHelpService.setPageMovePermission(AUTHENTICATION_LIST_URL);
        return AUTHENTICATION_LIST_URL;
    }

    private AuthenticationResultAthConfig getAuthenticationResultAthConfig() {
        AuthenticationResultAthConfig authenticationResultAthConfig = new AuthenticationResultAthConfig();
        String authenticationResultCycle = this.configService.get(ISignPlusConfigKey.IAT_AUTHENTICATION_RESULT_CYCLE);
        String authenticationResultCnt = this.configService.get(ISignPlusConfigKey.IAT_AUTHENTICATION_RESULT_CNT);
        if ("".equals(authenticationResultCycle) || authenticationResultCycle == null) {
            authenticationResultAthConfig.setAuthenticationResultCycle(5);
        } else {
            authenticationResultAthConfig.setAuthenticationResultCycle(Integer.parseInt(authenticationResultCycle));
        }
        if ("".equals(authenticationResultCnt) || authenticationResultCnt == null) {
            authenticationResultAthConfig.setAuthenticationResultCnt(100);
        } else {
            authenticationResultAthConfig.setAuthenticationResultCnt(Integer.parseInt(authenticationResultCnt));
        }
        return authenticationResultAthConfig;
    }

    @RequestMapping(value={"/manualOtpRegister.html"}, method={RequestMethod.POST})
    public String manualOtpRegister(HttpServletRequest request, HttpSession session, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="agentId", required=false) Long agentId, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        IatManualOtpReqAuthRegResult response = this.iatService.requestManualOtpRegistration(userId);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("otpKey", (Object)response.getOtpKey());
        model.addAttribute("requestId", (Object)response.getRequestId());
        model.addAttribute("qrCode", (Object)response.getQrCode());
        this.sessionHelpService.setPageMovePermission(MANUAL_OTP_REGISTER_URL);
        return MANUAL_OTP_REGISTER_URL;
    }

    @RequestMapping(value={"/emailAuthentication.html"}, method={RequestMethod.POST})
    public String emailAuthentication(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="requestId", required=false) String requestId, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("requestId", (Object)requestId);
        this.sessionHelpService.setPageMovePermission(EMAIL_AUTHENTICATION_URL);
        return EMAIL_AUTHENTICATION_URL;
    }

    @RequestMapping(value={"/manualOtpAuthentication.html"}, method={RequestMethod.POST})
    public String manualOtpAuthentication(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="userId", required=false) String userId, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        IatManualOtpReqAuthResult result = this.iatService.requestManualOtpAuthentication(userId);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("requestId", (Object)result.getRequestId());
        this.sessionHelpService.setPageMovePermission(MANUAL_OTP_AUTHENTICATION_URL);
        return MANUAL_OTP_AUTHENTICATION_URL;
    }

    @RequestMapping(value={"/emailRequest.html"}, method={RequestMethod.POST})
    public String emailRequest(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="userId", required=false) String userId, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("userId", (Object)userId);
        this.sessionHelpService.setPageMovePermission(EMAIL_REQUEST_URL);
        return EMAIL_REQUEST_URL;
    }

    @RequestMapping(value={"/typeSelectionScreen.html"}, method={RequestMethod.POST})
    public String typeSelectionScreen(HttpServletRequest request, HttpSession session, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="userId", required=false) String userId, Model model) {
        agentId = this.getAgentId(agentId);
        SessionVO sessionVO = this.getSessionInfo(session);
        if (userId == null) {
            if (sessionVO != null) {
                userId = sessionVO.getUserId();
            } else {
                AgentVO agentVO = this.agentService.findAgent(agentId, true);
                if (agentVO != null) {
                    String resultCode = ISignPlusErrorCode.LOGIN_FAIL.getValue();
                    String resultMessage = MessageUtil.get((String)resultCode, null, (Locale)LocaleContextHolder.getLocale());
                    return "redirect:" + this.agentService.getErrorReturnUrl(agentVO, AuthenticationType.IAT);
                }
            }
        }
        IatAuthPolicy authPolicy = this.iatService.getAuthenticationType(userId);
        CertificationPolicyVO certificationPolicyVO = this.getCerificationPolicy(userId, authPolicy.isPossibleSendMailForEmailAuth(), authPolicy.isDeviceRegistered());
        String returnUrl = this.getReturnUrl(certificationPolicyVO);
        model.addAttribute("agentId", (Object)agentId);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("returnUrl", (Object)returnUrl);
        model.addAttribute("authenticationList", authPolicy.getAuthenticationTypeList());
        this.sessionHelpService.setPageMovePermission(TYPE_SELECTION_SCREEN);
        return TYPE_SELECTION_SCREEN;
    }

    private CertificationPolicyVO getCerificationPolicy(String userId, boolean possibleSendMailForEmailAuth, boolean deviceRegistered) {
        CertificationPolicyVO certificationPolicyVO = new CertificationPolicyVO();
        String useManualOtp = this.configService.get(ISignPlusConfigKey.IAT_IS_USE_MANUAL_OTP);
        if ("".equals(useManualOtp) || useManualOtp == null) {
            useManualOtp = "false";
        }
        certificationPolicyVO.setUseManualOtp(Boolean.parseBoolean(useManualOtp));
        if (certificationPolicyVO.isUseManualOtp()) {
            certificationPolicyVO.setRegisterManualOtp(this.getRegisterManualOtpCheck(userId));
        }
        certificationPolicyVO.setRegisterEmail(possibleSendMailForEmailAuth);
        certificationPolicyVO.setRegisterDevice(deviceRegistered);
        return certificationPolicyVO;
    }

    private boolean getRegisterManualOtpCheck(String userId) {
        boolean isRegisteredManualOtp = false;
        IatManualOtpCheckedAuthRegResult result = this.iatService.checkAuthRegistration(userId);
        if ("Y".equalsIgnoreCase(result.getIsRegistered())) {
            isRegisteredManualOtp = true;
        }
        return isRegisteredManualOtp;
    }

    private String getReturnUrl(CertificationPolicyVO certificationPolicyVO) {
        String url = "";
        url = certificationPolicyVO.isUseManualOtp() ? (certificationPolicyVO.isRegisterManualOtp() ? (certificationPolicyVO.isRegisterEmail() ? REQUEST_MANUAL_OTP_RETURN_URL : MANUAL_OTP_AUTHENTICATION_RETURN_URL) : (certificationPolicyVO.isRegisterEmail() ? REQUEST_MANUAL_OTP_REGISTER_RETURN_URL : MANUAL_OTP_REGISTER_IDENTIFICATION_RETURN_URL)) : (certificationPolicyVO.isRegisterDevice() ? (certificationPolicyVO.isRegisterEmail() ? REQUEST_AUTHENTICATION_RETURN_URL : AUTHENTICATION_LIST_RETURN_URL) : (certificationPolicyVO.isRegisterEmail() ? REQUEST_DEVICE_REGISTER_RETURN_URL : DEVICE_REGISTER_IDENTIFICATION_RETURN_URL));
        return url;
    }

    @RequestMapping(value={"/iatLogout.html"}, method={RequestMethod.GET, RequestMethod.POST})
    public String saveToken(HttpServletRequest request, HttpSession session, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="agentId", required=false) Long agentId) {
        if (!this.iatService.getAuthType1IdPwAndAuthType2IatCheck(agentId)) {
            session.invalidate();
        }
        return "redirect:/logout.html?agentId=" + agentId + "&userId=" + userId;
    }

    @ResponseBody
    @RequestMapping(value={"/verifyIdPw"})
    public CommonResponseVO verifyIdPw(HttpSession session, @RequestParam(value="userId") String userId, @RequestParam(value="pw") String pw) {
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
            UserVO userVO = this.iatService.verifyUser(userId, pw);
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

    @RequestMapping(value={"/saveSession.html"}, method={RequestMethod.POST})
    public String saveToken(HttpServletRequest request, HttpSession session, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="agentId", required=false) Long agentId, @RequestParam(value="pw", required=false) String pw, @RequestParam(value="authenticationType", required=false) String authenticationType, @RequestParam(value="returnUrl", required=true) String returnUrl, Model model) {
        AgentVO agentVO = this.agentService.findAgent(agentId, true);
        agentId = agentVO.getSid();
        if (StringUtil.isEmpty((CharSequence)userId)) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), new String[0]);
        }
        if (StringUtil.isEmpty((CharSequence)pw)) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_PW.getValue(), new String[0]);
        }
        UserVO userVO = this.iatService.verifyUser(userId, pw);
        if (userVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
        }
        String sessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = session.getId();
        }
        this.sessionHelpService.setSecureSessionId(sessionId);
        String token = this.createTokenToJwt(userId, sessionId);
        session.removeAttribute(IAT_LOGIN_TOKEN);
        session.setAttribute(IAT_LOGIN_TOKEN, (Object)token);
        session.setMaxInactiveInterval(180);
        model.addAttribute("userId", (Object)userId);
        model.addAttribute("agentId", (Object)agentId);
        return "forward:" + returnUrl;
    }

    private String createTokenToJwt(String userId, String sessionId) {
        try {
            String jwt = "";
            SignatureAlgorithm algo = SignatureAlgorithm.HS256;
            long iat = System.currentTimeMillis() / 1000L;
            long exp = iat + 120L;
            HashMap<String, Object> payloadMap = new HashMap<String, Object>();
            payloadMap.put("iat", iat);
            payloadMap.put("exp", exp);
            payloadMap.put(IAT_LOGIN_SECRET_KEY, userId);
            payloadMap.put(IAT_LOGIN_SECRET_SESSION_ID, sessionId);
            jwt = Jwts.builder().setHeaderParam("typ", (Object)"JWT").setExpiration(new Date(exp)).setIssuedAt(new Date(iat)).setClaims(payloadMap).signWith(algo, userId.getBytes(StandardCharsets.UTF_8)).compact();
            log.debug("generated SessionLogin JWT : {}", (Object)jwt);
            return jwt;
        }
        catch (Exception ex) {
            log.debug(ex.getMessage());
            ex.printStackTrace();
            return null;
        }
    }

    private boolean checkIatUserValid(String token, String userId, String sessionId) {
        String tokenUserId = "";
        String tokenSessionId = "";
        try {
            tokenUserId = (String)this.getClaims(token, userId).get((Object)IAT_LOGIN_SECRET_KEY);
            tokenSessionId = (String)this.getClaims(token, userId).get((Object)IAT_LOGIN_SECRET_SESSION_ID);
            if (tokenUserId == null || tokenSessionId == null) {
                return false;
            }
            return userId.equals(tokenUserId) && sessionId.equals(tokenSessionId);
        }
        catch (Exception e) {
            log.debug(e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private Claims getClaims(String token, String userId) {
        try {
            return (Claims)Jwts.parser().setSigningKey(userId.getBytes(StandardCharsets.UTF_8)).parseClaimsJws(token).getBody();
        }
        catch (Exception e) {
            log.debug(e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    @RequestMapping(value={"/deviceRegisterCheck"}, produces={"application/json"})
    @ResponseBody
    public DeviceRegResult deviceRegisterCheck(@RequestParam(value="requestId", required=false) String requestId, @RequestParam(value="userId", required=false) String userId) {
        return this.iatService.getDeviceRegistrationResult(userId, requestId);
    }

    private Long getAgentId(Long agentId) {
        AgentVO agentVO = this.agentService.findAgent(agentId, true);
        agentId = agentVO.getSid();
        return agentId;
    }

    private SessionVO getSessionInfo(HttpSession session) {
        String sessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = session.getId();
        }
        SessionVO sessionVO = this.sessionService.findSessionBySessionId(sessionId);
        return sessionVO;
    }
}
