/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpSession
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.servlet.mvc.support.RedirectAttributes
 */
package com.pentasecurity.isignplus.authentication.saml;

import com.pentasecurity.isignplus.agent.AgentService;
import com.pentasecurity.isignplus.authentication.saml.SamlUtil;
import com.pentasecurity.isignplus.authentication.saml.model.SamlResponseVO;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.saml.SamlService;
import com.pentasecurity.isignplus.saml.model.SamlSpIdpVO;
import com.pentasecurity.isignplus.saml.model.SamlSpSpVO;
import java.net.URISyntaxException;
import java.util.Base64;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping(value={"/authentication/saml2"})
public class SamlSpController {
    private static final Logger log = LoggerFactory.getLogger(SamlSpController.class);
    private static final String SAML_AUTHNREQUEST_TEMPLATE = "/resources/xml/AuthnRequestTemplate.xml";
    @Autowired
    private ConfigService configService;
    @Autowired
    private AgentService agentService;

    @RequestMapping(value={"/sp"}, method={RequestMethod.GET, RequestMethod.POST})
    public String spProcess(HttpServletRequest request, @RequestParam(value="agentId", required=false) Long agentId, Model model, RedirectAttributes redirectAttributes) {
        if (agentId == null || agentId < 1L) {
            log.error("[SamlIdpController] spProcess - Not found agent service information. agentId : " + agentId);
            this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_FOUND_AGENT_INFO.getValue());
            return "authentication/saml2/select";
        }
        HttpSession session = request.getSession();
        session.setAttribute("agentId", (Object)agentId);
        Boolean useIdP = this.configService.getBoolean(ISignPlusConfigKey.SAML_IDP_USE_B);
        Boolean useSp = this.configService.getBoolean(ISignPlusConfigKey.SAML_SP_USE_B);
        if (useIdP == null || useSp == null) {
            log.error("[SamlSpController] spProcess - Not set both IDP_USE, SP_USE configuration.");
            this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_SET_IDP_SP.getValue());
            return "authentication/saml2/select";
        }
        if (useIdP.booleanValue() && useSp.booleanValue()) {
            log.error("[SamlSpController] spProcess - Both IDP_USE, SP_USE are enabled.");
            this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_ENABLED_IDP_SP.getValue());
            return "authentication/saml2/select";
        }
        if (!useSp.booleanValue()) {
            log.error("[SamlSpController] spProcess - SP_USE aren't enabled.");
            this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_ENABLED_SP.getValue());
            return "authentication/saml2/select";
        }
        SamlSpIdpVO spIdpVO = SamlService.getSpIdpInfo();
        if (spIdpVO == null) {
            log.error("[SamlSpController] spProcess - Not exist idp list.");
            this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_FOUND_IDP_LIST.getValue());
            return "authentication/saml2/select";
        }
        redirectAttributes.addAttribute("sid", (Object)spIdpVO.getSid());
        redirectAttributes.addAttribute("agentId", (Object)agentId);
        return "redirect:/authentication/saml2/sp/authnrequest";
    }

    @RequestMapping(value={"/sp/authnrequest"}, method={RequestMethod.GET, RequestMethod.POST})
    public String spAuthnRequestProcess(HttpServletRequest request, @RequestParam(value="sid") String sid, @RequestParam(value="agentId") Long agentId, Model model) {
        SamlSpIdpVO spIdpVO = SamlService.getSpIdpInfo();
        SamlSpSpVO spSpVO = SamlService.getSpSpInfo();
        String authnRequest = "";
        try {
            authnRequest = this.createAuthnRequest(request.getSession().getServletContext().getRealPath(SAML_AUTHNREQUEST_TEMPLATE), spSpVO.getAssertionConsumerService(), spSpVO.getProviderName(), SamlUtil.createID(), spSpVO.getEntityId());
        }
        catch (Exception e) {
            log.error("[SamlSpController] spAuthnRequestProcess - Exception : " + e.getMessage());
            this.setErrorResponse(model, ISignPlusErrorCode.SAML_INTERNAL_ERROR.getValue());
            return "authentication/saml2/select";
        }
        AgentVO agentVO = this.agentService.findAgent(agentId, true);
        String resultCode = ISignPlusErrorCode.SUCCESS.getValue();
        SamlResponseVO responseResult = new SamlResponseVO();
        responseResult.setSamlRequest(Base64.getEncoder().encodeToString(authnRequest.getBytes()));
        responseResult.setRelayState(agentVO.getAuthorizationUrl());
        responseResult.setIdpLoginUrl(spIdpVO.getLoginService());
        responseResult.setResultCode(resultCode);
        responseResult.setResultMessage(this.getRetCodeMessage(resultCode));
        log.debug("[SamlSpController] spProcess - Response : " + responseResult);
        model.addAttribute("responseResult", (Object)responseResult);
        return "authentication/saml2/sp/authnrequest";
    }

    private String createAuthnRequest(String templatePath, String acsURL, String providerName, String uniqueId, String entityID) throws URISyntaxException {
        String authnRequest = SamlUtil.readFileContents(templatePath);
        authnRequest = authnRequest.replace("##PROVIDER_NAME##", providerName);
        authnRequest = authnRequest.replace("##ACS_URL##", acsURL);
        authnRequest = authnRequest.replace("##ENTITYID##", entityID);
        authnRequest = authnRequest.replace("##AUTHN_ID##", uniqueId);
        authnRequest = authnRequest.replace("##ISSUE_INSTANT##", SamlUtil.getDateAndTime());
        return authnRequest;
    }

    private void setErrorResponse(Model model, String errCode) {
        SamlResponseVO responseResult = new SamlResponseVO();
        responseResult.setResultCode(errCode);
        responseResult.setResultMessage(this.getRetCodeMessage(errCode));
        model.addAttribute("responseResult", (Object)responseResult);
    }

    private String getRetCodeMessage(String retCode) {
        return MessageUtil.get((String)retCode, null, (Locale)LocaleContextHolder.getLocale());
    }
}
