/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.penta.sdk.bs.IssacBASE64
 *  com.penta.sdk.easig.IssacEASIGCONTEXT
 *  com.pentasecurity.isignplus.cipher.PkiUtil
 *  com.pentasecurity.isignplus.cipher.model.CertificationVO
 *  com.pentasecurity.isignplus.common.util.AcceptLanguage
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.HttpServletRequest
 *  org.apache.commons.lang3.StringUtils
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
package com.pentasecurity.isignplus.openapi.v2.pki;

import com.penta.sdk.bs.IssacBASE64;
import com.penta.sdk.easig.IssacEASIGCONTEXT;
import com.pentasecurity.isignplus.cipher.PkiUtil;
import com.pentasecurity.isignplus.cipher.model.CertificationVO;
import com.pentasecurity.isignplus.common.util.AcceptLanguage;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;
import com.pentasecurity.isignplus.openapi.v2.pki.model.OpenApiPkiAuthenticateRequest;
import com.pentasecurity.isignplus.openapi.v2.pki.model.OpenApiPkiChallengeResponse;
import com.pentasecurity.isignplus.openapi.v2.pki.model.OpenApiPublicKeyResponse;
import com.pentasecurity.isignplus.pki.PkiService;
import com.pentasecurity.isignplus.pki.model.PkiInfoVO;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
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
@RequestMapping(value={"/openapi/v2"})
public class OpenApiPkiAuthenticateController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiPkiAuthenticateController.class);
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private UserService userService;
    @Autowired
    private IssacWebCrypto crypto;
    @Autowired
    private PkiService pkiService;
    @Autowired
    private ConfigService configService;

    @RequestMapping(value={"/authenticatePki"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonV2Response pkiAuthenticate(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestBody OpenApiPkiAuthenticateRequest openApiPkiAuthenticateRequest, HttpServletRequest request) {
        String logDetail = "";
        CertificationVO certification = null;
        String resultCode = "";
        String resultMessage = "";
        LogCode logCode = null;
        UserVO user = null;
        String userId = "";
        String userName = "";
        try {
            String challenge = openApiPkiAuthenticateRequest.getChallenge();
            String response = openApiPkiAuthenticateRequest.getResponse();
            if (StringUtil.isEmpty((CharSequence)challenge)) {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_EMPTY_CHALLENGE.getValue(), LogCode.USER_LOG_LOGIN_CHALLENGE_EMPTY.getLogCode(), new String[0]);
            }
            if (StringUtil.isEmpty((CharSequence)response)) {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_EMPTY_RESPONSE.getValue(), LogCode.USER_LOG_LOGIN_RESPONSE_EMPTY.getLogCode(), new String[0]);
            }
            certification = PkiUtil.getCertificationInformationDecryptionByIssacWeb((String)challenge, (String)response);
            if (certification == null) {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_FAIL_GET_CER.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            user = this.userService.findUserByPkiDn(certification.getDn());
            if (user == null) {
                CertificationVO noEncodingCertification = this.pkiService.getCertificationInformationNoEncoding(challenge, response);
                user = this.userService.findUserByPkiDn(noEncodingCertification.getDn());
                if (user == null) {
                    throw new ISignPlusException(ISignPlusErrorCode.PKI_FAIL_GET_USER.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
                }
                PkiInfoVO pkiInfoVO = new PkiInfoVO();
                pkiInfoVO.setSid(user.getSid());
                pkiInfoVO.setDn(certification.getDn());
                pkiInfoVO.setSn(certification.getSn());
                this.pkiService.updatePki(pkiInfoVO);
            }
            userId = user.getId();
            userName = user.getNameKor();
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = "";
            logCode = LogCode.USER_LOG_AUTH_PKI_SUCCESS;
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_AUTH_FAIL;
            log.error("ISignPlusException /openapi/v2/pkiauthenticate : ", (Throwable)e);
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = e.getMessage();
            logCode = LogCode.USER_LOG_AUTH_FAIL;
            log.error("Exception /openapi/v2/pkiauthenticate : ", (Throwable)e);
        }
        log.debug("/openapi/v2/pkiauthenticate : " + resultCode);
        log.debug("/openapi/v2/pkiauthenticate : " + resultMessage);
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(Utility.getClientIP((HttpServletRequest)request));
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        OpenApiCommonV2Response openApiCommonV2Response = new OpenApiCommonV2Response();
        openApiCommonV2Response.setResultCode(resultCode);
        openApiCommonV2Response.setResultMessage(resultMessage);
        return openApiCommonV2Response;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @RequestMapping(value={"/getPkiChallenge"}, method={RequestMethod.GET})
    @ResponseBody
    public OpenApiPkiChallengeResponse pkiValidate(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage) {
        OpenApiPkiChallengeResponse response = new OpenApiPkiChallengeResponse();
        String resultMessage = "";
        String resultCode = "";
        String challenge = "";
        IssacEASIGCONTEXT eaContext = new IssacEASIGCONTEXT();
        try {
            byte[] pbChallenge = null;
            pbChallenge = eaContext.MakeChallenge();
            IssacBASE64 issacBASE64 = new IssacBASE64();
            challenge = IssacBASE64.Encode((byte[])pbChallenge);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            log.error("ISignPlusException /openapi/v2/getpkichallenge detail : ", (Throwable)e);
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            log.error("Exception /openapi/v2/getpkichallenge detail : ", (Throwable)e);
        }
        finally {
            if (eaContext != null) {
                eaContext.Delete();
            }
        }
        log.debug("/openapi/v2/getpkichallenge code : " + resultCode);
        log.debug("/openapi/v2/getpkichallenge message : " + resultMessage);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setChallenge(challenge);
        return response;
    }

    @RequestMapping(value={"/getPublicKey"}, method={RequestMethod.GET})
    @ResponseBody
    public OpenApiPublicKeyResponse getPublicKeyInfo(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage) {
        OpenApiPublicKeyResponse response = new OpenApiPublicKeyResponse();
        String resultMessage = "";
        String resultCode = "";
        String publicKey = "";
        try {
            String configPublicKey = this.configService.get(ISignPlusConfigKey.ISSACWEB_PUBLIC_KEY_T);
            resultCode = StringUtils.isEmpty((CharSequence)configPublicKey) ? ISignPlusErrorCode.NO_ISSACWEB_PUBLIC_KEY.getValue() : ISignPlusErrorCode.SUCCESS.getValue();
            publicKey = configPublicKey;
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            log.error("ISignPlusException /openapi/v2/getpublickey detail : ", (Throwable)e);
        }
        catch (Exception e) {
            resultCode = ISignPlusErrorCode.OPENAPI_SIGNATURE_VERIFY_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            log.error("Exception /openapi/v2/getpublickey detail : ", (Throwable)e);
        }
        log.debug("/openapi/v2/getpublickey code : " + resultCode);
        log.debug("/openapi/v2/getpublickey message : " + resultMessage);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setPublicKey(publicKey);
        return response;
    }
}
