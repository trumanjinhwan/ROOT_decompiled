/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.UserAgent
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.tomcat.util.codec.binary.Base64
 *  org.jdom.Content
 *  org.jdom.Document
 *  org.jdom.Element
 *  org.jdom.Namespace
 *  org.jdom.filter.ElementFilter
 *  org.jdom.filter.Filter
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.RequestParam
 */
package com.pentasecurity.isignplus.authentication.saml;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.saml.SamlLoginService;
import com.pentasecurity.isignplus.authentication.saml.SamlUtil;
import com.pentasecurity.isignplus.authentication.saml.SamlVerifier;
import com.pentasecurity.isignplus.authentication.saml.model.SamlResponseVO;
import com.pentasecurity.isignplus.common.util.UserAgent;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.saml.SamlService;
import com.pentasecurity.isignplus.saml.model.SamlSpIdpVO;
import com.pentasecurity.isignplus.user.UserService;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.apache.tomcat.util.codec.binary.Base64;
import org.jdom.Content;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.Namespace;
import org.jdom.filter.ElementFilter;
import org.jdom.filter.Filter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping(value={"/authentication/saml2"})
public class SamlAcsController {
    private static final Logger log = LoggerFactory.getLogger(SamlAcsController.class);
    @Autowired
    private UserService userService;
    @Autowired
    private SamlLoginService samlLoginService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private AgentService agentService;

    @RequestMapping(value={"/acs"}, method={RequestMethod.GET, RequestMethod.POST})
    public String acsProcess(HttpServletRequest request, HttpSession session, @RequestParam(value="SAMLResponse", required=false) String samlResponse, @RequestParam(value="RelayState", required=false) String relayState, @RequestHeader(value="User-Agent", required=false) String userAgent, Model model) {
        if (samlResponse == null || relayState == null) {
            return "redirect:/authentication/saml2/sp";
        }
        Long agentId = (Long)session.getAttribute("agentId");
        String secureToken = (String)session.getAttribute("secureToken");
        String secureSessionId = (String)session.getAttribute("secureSessionId");
        String returnUrl = "";
        if (agentId == null) {
            agentId = 200000L;
        }
        SamlSpIdpVO spIdpVO = SamlService.getSpIdpInfo();
        try {
            String decodedSamlResponse = new String(Base64.decodeBase64((String)samlResponse));
            log.debug("samlResponse : " + decodedSamlResponse);
            Document doc = SamlUtil.createJdomDoc(decodedSamlResponse);
            String userLoginId = "";
            Iterator iterator = doc.getDescendants();
            iterator = doc.getDescendants((Filter)new ElementFilter());
            while (iterator.hasNext()) {
                Element e;
                Content c = (Content)iterator.next();
                if (!(c instanceof Element) || !"NameID".equals((e = (Element)c).getName())) continue;
                userLoginId = e.getText().trim();
                break;
            }
            if (userLoginId == null || StringUtils.isEmpty((CharSequence)userLoginId)) {
                throw new ISignPlusException(ISignPlusErrorCode.SAML_NOT_FOUND_RESPONSE_NAME_ID.getValue(), new String[0]);
            }
            Element issuerElement = doc.getRootElement().getChild("Issuer", Namespace.getNamespace((String)"saml", (String)"urn:oasis:names:tc:SAML:2.0:assertion"));
            if (issuerElement == null) {
                List elements = doc.getRootElement().getChildren();
                for (Element e : elements) {
                    if (!"Issuer".equals(e.getName())) continue;
                    issuerElement = e;
                    break;
                }
            }
            if (issuerElement == null || StringUtils.isEmpty((CharSequence)issuerElement.getValue())) {
                throw new ISignPlusException(ISignPlusErrorCode.SAML_NOT_FOUND_ENTITY_ID.getValue(), new String[0]);
            }
            String idpEntityId = issuerElement.getValue();
            if (!idpEntityId.equals(spIdpVO.getEntityId())) {
                throw new ISignPlusException(ISignPlusErrorCode.SAML_DIFFERENT_IDP_ENTITY_ID.getValue(), new String[0]);
            }
            boolean useNamedId = this.configService.getBoolean(ISignPlusConfigKey.SAML_NAMEDID_SP_USE_B);
            UserVO userVo = null;
            userVo = useNamedId ? this.userService.findUserBySamlNamId(userLoginId) : this.userService.findUserById(userLoginId);
            if (userVo == null) {
                if (useNamedId) {
                    log.error("[SamlAcsController] acsProcess - Not found SAML NAME ID.");
                    this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_FOUND_SMAL_NAME_ID.getValue(), null);
                    return "authentication/saml2/select";
                }
                log.error("[SamlAcsController] acsProcess - Not found user id.");
                this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_FOUND_USER.getValue(), null);
                return "authentication/saml2/select";
            }
            byte[] bytePublicKey = Base64.decodeBase64((String)spIdpVO.getPublicKeyValue());
            PublicKey publicKey = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(bytePublicKey));
            boolean isVerified = SamlVerifier.verifyXML(samlResponse, publicKey);
            if (isVerified) {
                if (secureToken != null || secureSessionId != null) {
                    log.info("[SamlAcsController] acsProcess - Already logined. sessionId : " + session.getId());
                    return "redirect:" + relayState;
                }
            } else {
                log.error("[SamlAcsController] acsProcess - Failed to verify SAMLResponse");
                this.setErrorResponse(model, ISignPlusErrorCode.SAML_FAIL_VERIFY_IDP.getValue(), null);
                return "authentication/saml2/select";
            }
            secureSessionId = session.getId();
            String clientIp = Utility.getClientIP((HttpServletRequest)request);
            String deviceName = UserAgent.getDeviceName((int)UserAgent.getDevice((String)userAgent));
            AgentVO agentVO = this.agentService.findAgent(agentId, true);
            LoginVO loginVO = new LoginVO(agentId.longValue(), AuthenticationType.SAML, clientIp, deviceName, secureSessionId, agentVO.getAuthType(), agentVO.getAuthType2(), agentVO.getAgentServiceFactor());
            loginVO.setUserId(userVo.getId());
            loginVO.setSamlUseIdpw(spIdpVO.getUseIdpw());
            loginVO.setSamlUsePki(spIdpVO.getUsePki());
            loginVO.setSamlUseIat(spIdpVO.getUseIat());
            secureToken = this.samlLoginService.loginProcess(loginVO);
            log.debug("[SamlAcsController] acsProcess - secureToken : " + secureToken);
            secureSessionId = loginVO.getSessionId();
            returnUrl = this.agentService.getReturnUrlAfterAuthSuccess(agentVO, AuthenticationType.SAML, loginVO.getAuthorizedAuthTypes());
            log.debug("[SamlAcsController] acsProcess - returnUrl : " + returnUrl);
        }
        catch (ISignPlusException e) {
            log.error("[SamlAcsController] acsProcess - ISignPlusException : " + e.getErrorCode());
            this.setErrorResponse(model, e.getErrorCode(), e.getArgs());
            return "authentication/saml2/select";
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error("[SamlAcsController] acsProcess - Exception : " + e.getMessage());
            this.setErrorResponse(model, ISignPlusErrorCode.SAML_INTERNAL_ERROR.getValue(), null);
            return "authentication/saml2/select";
        }
        String resultCode = ISignPlusErrorCode.SUCCESS.getValue();
        SamlResponseVO responseResult = new SamlResponseVO();
        responseResult.setRelayState(relayState);
        responseResult.setSecureToken(secureToken);
        responseResult.setSecureSessionId(secureSessionId);
        responseResult.setResultCode(resultCode);
        responseResult.setResultMessage(this.getRetCodeMessage(resultCode, null));
        responseResult.setReturnUrl(returnUrl);
        log.debug("[SamlAcsController] acsProcess - Response : " + responseResult);
        model.addAttribute("responseResult", (Object)responseResult);
        return "authentication/saml2/sp/acs";
    }

    private void setErrorResponse(Model model, String errCode, String[] args) {
        this.setErrorResponse(model, errCode, args, null);
    }

    private void setErrorResponse(Model model, String errCode, String[] args, ArrayList<String> idpList) {
        SamlResponseVO responseResult = new SamlResponseVO();
        responseResult.setIdpList(idpList);
        responseResult.setResultCode(errCode);
        responseResult.setResultMessage(this.getRetCodeMessage(errCode, args));
        model.addAttribute("responseResult", (Object)responseResult);
    }

    private String getRetCodeMessage(String retCode, String[] args) {
        return MessageUtil.get((String)retCode, (String[])args, (Locale)LocaleContextHolder.getLocale());
    }
}
