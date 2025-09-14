/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringUtils
 *  org.jdom.Document
 *  org.jdom.Element
 *  org.jdom.Namespace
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

import com.pentasecurity.isignplus.authentication.saml.SamlSigner;
import com.pentasecurity.isignplus.authentication.saml.SamlUtil;
import com.pentasecurity.isignplus.authentication.saml.model.SamlAuthnRequestVO;
import com.pentasecurity.isignplus.authentication.saml.model.SamlResponseVO;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.saml.SamlService;
import com.pentasecurity.isignplus.saml.model.SamlIdpIdpVO;
import com.pentasecurity.isignplus.saml.model.SamlIdpSpVO;
import com.pentasecurity.isignplus.session.SessionHelpService;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.user.UserService;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;
import java.util.zip.ZipException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.Namespace;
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
public class SamlIdpController {
    private static final Logger log = LoggerFactory.getLogger(SamlIdpController.class);
    private static final String SAML_RESPONSE_TEMPLATE = "/resources/xml/SamlResponseTemplate.xml";
    @Autowired
    private UserService userService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private SessionHelpService sessionHelpService;
    @Autowired
    private SamlService samlService;

    @RequestMapping(value={"/idp"}, method={RequestMethod.GET, RequestMethod.POST})
    public String idpProcess(HttpServletRequest request, HttpSession session, @RequestParam(value="SAMLRequest") String samlRequest, @RequestParam(value="RelayState") String relayState, Model model, RedirectAttributes redirectAttributes) {
        Long agentId = -100000L;
        session.setAttribute("SAMLRequest", (Object)samlRequest);
        session.setAttribute("RelayState", (Object)relayState);
        Boolean useIdP = this.configService.getBoolean(ISignPlusConfigKey.SAML_IDP_USE_B);
        Boolean useSp = this.configService.getBoolean(ISignPlusConfigKey.SAML_SP_USE_B);
        if (useIdP == null || useSp == null) {
            log.error("[SamlIdpController] idpProcess - Not set both IDP_USE, SP_USE configuration.");
            this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_SET_IDP_SP.getValue());
            return "authentication/saml2/select";
        }
        if (useIdP.booleanValue() && useSp.booleanValue()) {
            log.error("[SamlIdpController] idpProcess - Both IDP_USE, SP_USE are enabled.");
            this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_ENABLED_IDP_SP.getValue());
            return "authentication/saml2/select";
        }
        if (!useIdP.booleanValue()) {
            log.error("[SamlIdpController] idpProcess - IDP_USE aren't enabled.");
            this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_ENABLED_IDP.getValue());
            return "authentication/saml2/select";
        }
        SamlIdpIdpVO idpIdpVO = SamlService.getIdpIdpInfo();
        String authType = idpIdpVO.getAuthType();
        if (AuthenticationType.IDPW.getType().equals(authType) || AuthenticationType.ISSACWEB.getType().equals(authType) || AuthenticationType.PKI.getType().equals(authType) || AuthenticationType.IAT.getType().equals(authType)) {
            return "redirect:/login.html?agentId=" + agentId;
        }
        log.error("[SamlIdpController] idpProcess - Unknown authentication type : " + authType);
        this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_SUPPORT_AUTH_TYPE.getValue());
        return "authentication/saml2/idp/response";
    }

    @RequestMapping(value={"/idp/response"}, method={RequestMethod.GET, RequestMethod.POST})
    public String idpResponseProcess(HttpServletRequest request, @RequestParam(value="resultCode") String resultCode, @RequestParam(value="resultMessage") String resultMessage, @RequestParam(value="secureToken") String secureToken, @RequestParam(value="secureSessionId") String secureSessionId, Model model) {
        if (!resultCode.equals(ISignPlusErrorCode.SUCCESS.getValue())) {
            log.error("[SamlIdpController] idpResponseProcess - Failed to login process.");
            this.setErrorResponse(model, resultCode);
            return "authentication/saml2/idp/response";
        }
        HttpSession session = request.getSession();
        Long agentId = -100000L;
        String samlRequest = (String)session.getAttribute("SAMLRequest");
        String relayState = (String)session.getAttribute("RelayState");
        if (agentId == null || samlRequest == null || relayState == null) {
            log.error("[SamlIdpController] idpResponseProcess - Not exist SAML attributes.");
            this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_FOUND_ATTRIBUTES.getValue());
            return "authentication/saml2/idp/response";
        }
        String userLoginId = this.sessionService.findUserIdBySessionId(secureSessionId);
        String responseResultCode = "";
        String responseResultMessage = "";
        try {
            UserVO userVo;
            String requestXmlString = this.decodeAuthnRequestXML(samlRequest);
            SamlAuthnRequestVO samlAuthnRequestVO = this.getRequestAttributes(requestXmlString);
            String authnId = samlAuthnRequestVO.getAuthnId();
            String issueInstant = samlAuthnRequestVO.getIssueInstant();
            String providerName = samlAuthnRequestVO.getProviderName();
            String acsUrl = samlAuthnRequestVO.getAcsUrl();
            String entityId = samlAuthnRequestVO.getEntityId();
            log.debug("[SamlIdpController] idpResponseProcess - issueInstant : {}, providerName : {}, acsUrl : {}, entityId : {}", new Object[]{issueInstant, providerName, acsUrl, entityId});
            SamlIdpIdpVO idpIdpVO = SamlService.getIdpIdpInfo();
            SamlIdpSpVO idpSpVO = SamlService.getIdpSpInfoByEntityId(entityId);
            if (idpSpVO == null) {
                log.error("[SamlIdpController] idpResponseProcess - Not found ACS url.");
                this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_FOUND_SP_ENTITY_ID.getValue());
                return "authentication/saml2/idp/response";
            }
            if (StringUtils.isEmpty((CharSequence)idpSpVO.getAssertionConsumerService())) {
                log.error("[SamlIdpController] idpResponseProcess - Not found ACS url.");
                this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_FOUND_ACS_URL.getValue());
                return "authentication/saml2/idp/response";
            }
            acsUrl = idpSpVO.getAssertionConsumerService();
            PublicKey publicKey = idpIdpVO.getPublicKey();
            PrivateKey privateKey = idpIdpVO.getPrivateKey();
            if (publicKey == null) {
                log.error("[SamlIdpController] idpResponseProcess - Not exist publicKey.");
                this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_FOUND_PUBLIC_KEY.getValue());
                return "authentication/saml2/idp/response";
            }
            if (privateKey == null) {
                log.error("[SamlIdpController] idpResponseProcess - Not exist privateKey.");
                this.setErrorResponse(model, ISignPlusErrorCode.SAML_NOT_FOUND_PRIVATE_KEY.getValue());
                return "authentication/saml2/idp/response";
            }
            long now = System.currentTimeMillis();
            long nowafter = now + 86400000L;
            long nowbefore = now - 86400000L;
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'hh:mm:ss'Z'");
            Date pTime = new Date(nowbefore);
            Date aTime = new Date(nowafter);
            TimeZone tz = TimeZone.getTimeZone("GMT");
            dateFormat.setTimeZone(tz);
            String notBefore = dateFormat.format(pTime);
            String notOnOrAfter = dateFormat.format(aTime);
            request.setAttribute("notBefore", (Object)notBefore);
            request.setAttribute("notOnOrAfter", (Object)notOnOrAfter);
            if (!this.validSamlDateFormat(issueInstant)) {
                log.error("[SamlIdpController] idpResponseProcess - Invalid notBefore date specified. value : " + notBefore);
                this.setErrorResponse(model, ISignPlusErrorCode.SAML_INVALID_DATE.getValue());
                return "authentication/saml2/idp/response";
            }
            if (!this.validSamlDateFormat(notOnOrAfter)) {
                log.error("[SamlIdpController] idpResponseProcess - Invalid notOnOrAfter date specified. value : " + notOnOrAfter);
                this.setErrorResponse(model, ISignPlusErrorCode.SAML_INVALID_DATE.getValue());
                return "authentication/saml2/idp/response";
            }
            boolean useNamedId = this.configService.getBoolean(ISignPlusConfigKey.SAML_NAMEDID_IDP_USE_B);
            boolean useIdP = this.configService.getBoolean(ISignPlusConfigKey.SAML_IDP_USE_B);
            if (useNamedId && useIdP && StringUtils.isNotEmpty((CharSequence)(userVo = this.userService.findUserById(userLoginId)).getSamlNamId())) {
                userLoginId = userVo.getSamlNamId();
            }
            String responseXmlString = this.createSamlResponse(request.getSession().getServletContext().getRealPath(SAML_RESPONSE_TEMPLATE), userLoginId, notBefore, notOnOrAfter, acsUrl, authnId, idpIdpVO.getEntityId(), idpSpVO.getEntityId(), idpIdpVO.getDomainName());
            String signedSamlResponse = SamlSigner.signXML(responseXmlString, publicKey, privateKey);
            responseResultCode = ISignPlusErrorCode.SUCCESS.getValue();
            SamlResponseVO responseResult = new SamlResponseVO();
            responseResult.setSamlResponse(Base64.getEncoder().encodeToString(signedSamlResponse.getBytes()));
            responseResult.setRelayState(relayState);
            responseResult.setAcsUrl(acsUrl);
            responseResult.setResultCode(responseResultCode);
            responseResult.setResultMessage(this.getRetCodeMessage(responseResultCode));
            log.debug("[SamlIdpController] idpResponseProcess - Response : " + responseResult);
            model.addAttribute("responseResult", (Object)responseResult);
        }
        catch (ISignPlusException e) {
            responseResultCode = e.getErrorCode();
            responseResultMessage = MessageUtil.get((String)responseResultCode, (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale());
            log.error("[SamlIdpController] idpResponseProcess - Exception : " + responseResultMessage);
            this.setErrorResponse(model, responseResultCode);
            return "authentication/saml2/idp/response";
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error("[SamlIdpController] idpResponseProcess - Exception : " + e.getMessage());
            this.setErrorResponse(model, ISignPlusErrorCode.SAML_INTERNAL_ERROR.getValue());
            return "authentication/saml2/idp/response";
        }
        return "authentication/saml2/idp/response";
    }

    @RequestMapping(value={"/idp/logout"}, method={RequestMethod.GET, RequestMethod.POST})
    public String logout(HttpServletRequest request, HttpSession session, Model model, @RequestParam(value="SAMLRequest", required=false) String logoutRequest) {
        Long agentId = -100000L;
        session.setAttribute("SAMLLogoutRequest", (Object)logoutRequest);
        String sessionId = this.sessionHelpService.getSecureSessionId();
        if (StringUtils.isEmpty((CharSequence)sessionId)) {
            sessionId = session.getId();
        }
        String userId = this.sessionService.findUserIdBySessionId(sessionId);
        SamlIdpIdpVO samlIdpIdpVO = SamlService.getIdpIdpInfo();
        String spLogoutBatchUse = samlIdpIdpVO.getSpLogoutBatchUse();
        String spLogoutBatchDelayTime = samlIdpIdpVO.getSpLogoutBatchDelayTime();
        this.sessionHelpService.removeSecureSessionId();
        if (StringUtils.isNotEmpty((CharSequence)userId)) {
            UserLogDataVO userLogDataVO = new UserLogDataVO();
            userLogDataVO.setUserId(userId);
            userLogDataVO.setDttm(Utility.now());
            userLogDataVO.setAgentServiceId(agentId);
            userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
            userLogDataVO.setLogCode(LogCode.USER_LOG_LOGOUT_SUCCESS.getLogCode());
            userLogDataVO.setDetail(MessageUtil.get((Integer)LogCode.USER_LOG_LOGOUT_USER.getLogCode()));
            this.loggerService.insertUserLog(userLogDataVO);
            if (!"true".equals(spLogoutBatchUse)) {
                return "redirect:/authentication/saml2/idp/logout/response";
            }
        } else {
            return "redirect:/authentication/saml2/idp/logout/response";
        }
        int delayTime = StringUtils.isNotEmpty((CharSequence)spLogoutBatchDelayTime) ? Integer.valueOf(spLogoutBatchDelayTime) * 1000 : 1000;
        List<String> logoutUrlList = SamlService.getIdpSpLogoutList();
        model.addAttribute("delayTime", (Object)delayTime);
        model.addAttribute("logoutUrlList", logoutUrlList);
        model.addAttribute("totalLogout", (Object)spLogoutBatchUse);
        model.addAttribute("agentId", (Object)agentId);
        return "authentication/saml2/idp/logout";
    }

    @RequestMapping(value={"/idp/logout/response"}, method={RequestMethod.GET, RequestMethod.POST})
    public String logoutResponse(HttpServletRequest request, HttpSession session, Model model) {
        String resultCode = "";
        String resultMessage = "";
        String logoutRequest = (String)session.getAttribute("SAMLLogoutRequest");
        try {
            if (StringUtils.isEmpty((CharSequence)logoutRequest)) {
                throw new ISignPlusException(ISignPlusErrorCode.SAML_NOT_FOUND_REQUEST_DATA.getValue(), new String[0]);
            }
            SamlAuthnRequestVO samlAuthnRequestVO = this.getRequestAttributes(this.decodeAuthnRequestXML(logoutRequest));
            String entityId = samlAuthnRequestVO.getEntityId();
            if (entityId == null || entityId.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.SAML_NOT_FOUND_SP_ENTITY_ID.getValue(), new String[0]);
            }
            SamlIdpSpVO samlIdpSpVO = this.samlService.selectIdpSpInfo(entityId);
            String spLogoutUrl = samlIdpSpVO.getLogoutService();
            if (spLogoutUrl == null || spLogoutUrl.isEmpty()) {
                throw new ISignPlusException(ISignPlusErrorCode.SAML_NOT_FOUND_SP_LOGOUT_URL.getValue(), new String[0]);
            }
            model.addAttribute("entityId", (Object)entityId);
            model.addAttribute("logoutUrl", (Object)spLogoutUrl);
        }
        catch (ISignPlusException e) {
            request.setAttribute("javax.servlet.error.status_code", (Object)200);
            request.setAttribute("ERROR_CODE", (Object)e.getErrorCode());
            request.setAttribute("ERROR_MESSAGE", (Object)MessageUtil.get((String)e.getErrorCode(), (String[])e.getArgs(), (Locale)LocaleContextHolder.getLocale()));
            log.debug("[SamlIdpController] logoutResponse - Exception : " + resultMessage);
            return "forward:/error.html";
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.SAML_INTERNAL_ERROR.getValue();
            request.setAttribute("javax.servlet.error.status_code", (Object)200);
            request.setAttribute("ERROR_CODE", (Object)resultCode);
            request.setAttribute("ERROR_MESSAGE", (Object)this.getRetCodeMessage(resultCode));
            return "forward:/error.html";
        }
        return "authentication/saml2/idp/logoutResponse";
    }

    private String decodeAuthnRequestXML(String encodedRequestXmlString) {
        byte[] base64DecodedByteArray = null;
        try {
            byte[] xmlBytes = encodedRequestXmlString.getBytes("UTF-8");
            base64DecodedByteArray = Base64.getDecoder().decode(xmlBytes);
            try {
                Inflater inflater = new Inflater(true);
                inflater.setInput(base64DecodedByteArray);
                byte[] xmlMessageBytes = new byte[5000];
                int resultLength = inflater.inflate(xmlMessageBytes);
                if (!inflater.finished()) {
                    throw new RuntimeException("didn't allocate enough space to hold decompressed data");
                }
                inflater.end();
                return new String(xmlMessageBytes, 0, resultLength, "UTF-8");
            }
            catch (DataFormatException e) {
                ByteArrayInputStream bais = new ByteArrayInputStream(base64DecodedByteArray);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                InflaterInputStream iis = new InflaterInputStream(bais);
                byte[] buf = new byte[1024];
                int count = iis.read(buf);
                while (count != -1) {
                    baos.write(buf, 0, count);
                    count = iis.read(buf);
                }
                iis.close();
                return new String(baos.toByteArray());
            }
        }
        catch (ZipException e) {
            log.warn("[SamlIdpController] decodeAuthnRequestXML - Not zipped.");
            return new String(base64DecodedByteArray);
        }
        catch (Exception e) {
            log.error("[SamlIdpController] decodeAuthnRequestXML - Exception : " + e.getMessage());
            return null;
        }
    }

    private SamlAuthnRequestVO getRequestAttributes(String xmlString) {
        Document doc = SamlUtil.createJdomDoc(xmlString);
        SamlAuthnRequestVO samlAuthnRequestVO = new SamlAuthnRequestVO();
        if (doc != null) {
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
            String authnId = doc.getRootElement().getAttributeValue("ID");
            String issueInstant = doc.getRootElement().getAttributeValue("IssueInstant");
            String providerName = doc.getRootElement().getAttributeValue("ProviderName");
            String acsUrl = doc.getRootElement().getAttributeValue("AssertionConsumerServiceURL");
            String entityId = issuerElement.getValue();
            samlAuthnRequestVO.setAuthnId(authnId);
            samlAuthnRequestVO.setIssueInstant(issueInstant);
            samlAuthnRequestVO.setProviderName(providerName);
            samlAuthnRequestVO.setAcsUrl(acsUrl);
            samlAuthnRequestVO.setEntityId(entityId);
            return samlAuthnRequestVO;
        }
        return null;
    }

    private boolean validSamlDateFormat(String samlDate) {
        if (samlDate == null) {
            return false;
        }
        int indexT = samlDate.indexOf("T");
        int indexZ = samlDate.indexOf("Z");
        if (indexT != 10 || indexZ != 19 && indexZ != 23) {
            return false;
        }
        String dateString = samlDate.substring(0, indexT);
        String timeString = samlDate.substring(indexT + 1, indexZ);
        SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        ParsePosition pos = new ParsePosition(0);
        Date parsedDate = dayFormat.parse(dateString, pos);
        pos = new ParsePosition(0);
        Date parsedTime = timeFormat.parse(timeString, pos);
        return parsedDate != null && parsedTime != null;
    }

    private String createSamlResponse(String templatePath, String authenticatedUser, String notBefore, String notOnOrAfter, String acsURL, String authnId, String idpEntityId, String spEntityId, String domainName) {
        String samlResponse = SamlUtil.readFileContents(templatePath);
        samlResponse = samlResponse.replace("##USERNAME_STRING##", authenticatedUser);
        samlResponse = samlResponse.replace("##RESPONSE_ID##", SamlUtil.createID());
        samlResponse = samlResponse.replace("##ISSUE_INSTANT##", SamlUtil.getDateAndTime());
        samlResponse = samlResponse.replace("##AUTHN_INSTANT##", SamlUtil.getDateAndTime());
        samlResponse = samlResponse.replace("##NOT_BEFORE##", notBefore);
        samlResponse = samlResponse.replace("##NOT_ON_OR_AFTER##", notOnOrAfter);
        samlResponse = samlResponse.replace("##SP_ENTITYID##", spEntityId);
        samlResponse = samlResponse.replace("##ASSERTION_ID##", SamlUtil.createID());
        samlResponse = samlResponse.replace("##ACS_URL##", acsURL);
        samlResponse = samlResponse.replace("##AUTHN_ID##", authnId);
        samlResponse = samlResponse.replace("##ENTITYID##", idpEntityId);
        samlResponse = samlResponse.replace("##DOMAIN##", domainName);
        return samlResponse;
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
