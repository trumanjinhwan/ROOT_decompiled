/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.penta.sdk.bs.IssacCERTIFICATE
 *  com.pentasecurity.isignplus.common.util.AcceptLanguage
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.HttpServletRequest
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.transaction.annotation.Propagation
 *  org.springframework.transaction.annotation.Transactional
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.v2.pki;

import com.penta.sdk.bs.IssacCERTIFICATE;
import com.pentasecurity.isignplus.common.util.AcceptLanguage;
import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.externaldb.ExternaldbService;
import com.pentasecurity.isignplus.ldap.LdapService;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.OpenApiValidationProcessService;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;
import com.pentasecurity.isignplus.openapi.v2.pki.model.OpenApiPkiRegisterRequest;
import com.pentasecurity.isignplus.password.PasswordService;
import com.pentasecurity.isignplus.pki.PkiService;
import com.pentasecurity.isignplus.pki.model.PkiInfoVO;
import com.pentasecurity.isignplus.user.UserService;
import java.math.BigInteger;
import java.util.Base64;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/v2"})
public class OpenApiPkiRegisterController {
    private static final Logger log = LoggerFactory.getLogger(OpenApiPkiRegisterController.class);
    @Autowired
    private PkiService pkiService;
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private OpenApiValidationProcessService openApiValidationProcessService;
    @Autowired
    private ExternaldbService externaldbService;
    @Autowired
    private LdapService ldapUserService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private UserService userService;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @ResponseBody
    @RequestMapping(value={"/registerPki"}, method={RequestMethod.POST})
    public OpenApiCommonV2Response registerPki(@RequestHeader(value="Accept-Language", required=false) String acceptLanguage, @RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestBody OpenApiPkiRegisterRequest openApiPkiRegisterRequest, HttpServletRequest request) {
        String resultCode = "";
        String resultMessage = "";
        String userName = "";
        String logDetail = "";
        String certDN = "";
        String certSN = "";
        String clientIP = Utility.getClientIP((HttpServletRequest)request);
        String userId = openApiPkiRegisterRequest.getUserId();
        String userCert = openApiPkiRegisterRequest.getUserCert();
        IssacCERTIFICATE clientCert = new IssacCERTIFICATE();
        LogCode logCode = LogCode.USER_LOG_CERTIFICATION_REGISTER_SUCCESS;
        try {
            if (StringUtil.isEmpty((CharSequence)userId)) {
                throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            if (StringUtil.isEmpty((CharSequence)userCert)) {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_FAIL_GET_CER.getValue(), LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode(), new String[0]);
            }
            StringBuffer data = new StringBuffer();
            data.append(userId).append(userCert);
            this.openApiValidationProcessService.openApiAuthAndSignatureValidation("", apiKey, signature, data.toString());
            byte[] encodedCert = Base64.getDecoder().decode(openApiPkiRegisterRequest.getUserCert());
            clientCert.Read_Memory(encodedCert);
            certDN = clientCert.GetSubjectName();
            certSN = clientCert.GetSerialNumber();
            UserVO findUser = this.findUserInfoForIdPw(userId);
            UserVO checkUserCert = this.userService.findUserByPkiDn(clientCert.GetSubjectName());
            if (checkUserCert != null && !userId.equals(checkUserCert.getId())) {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_REGISTER_FAIL_REGISTERED_BY_OTHER_USER.getValue(), LogCode.USER_LOG_CERTIFICATION_REGISTER_FAIL.getLogCode(), new String[0]);
            }
            PkiInfoVO pkiInfoVO = new PkiInfoVO();
            pkiInfoVO.setSid(findUser.getSid());
            pkiInfoVO.setDn(certDN);
            pkiInfoVO.setSn(certSN);
            userName = findUser.getNameKor();
            try {
                new BigInteger(certSN, 16);
            }
            catch (NumberFormatException ex) {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_NO_HEXA_SN.getValue(), LogCode.USER_LOG_LOGIN_PKI_SN_NOT_HEXA_VALUE.getLogCode(), new String[0]);
            }
            this.pkiService.updatePki(pkiInfoVO);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((String)"PKI\ub4f1\ub85d_\uc778\uc99d\uc11cDN", null, (Locale)LocaleContextHolder.getLocale()) + " : " + certDN;
        }
        catch (ISignPlusException e) {
            log.debug("ISignPlusException : " + e.getMessage());
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
            logCode = LogCode.USER_LOG_CERTIFICATION_REGISTER_FAIL;
        }
        catch (Exception e) {
            log.debug("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.PKI_REGISTER_FAIL.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)AcceptLanguage.getLanguage((String)acceptLanguage));
            logDetail = e.getMessage();
            logCode = LogCode.USER_LOG_CERTIFICATION_REGISTER_FAIL;
        }
        finally {
            if (clientCert != null) {
                clientCert.Delete();
            }
        }
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(clientIP);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
        OpenApiCommonV2Response responseResult = new OpenApiCommonV2Response();
        responseResult.setResultCode(resultCode);
        responseResult.setResultMessage(resultMessage);
        log.debug("resultResponse : " + responseResult);
        return responseResult;
    }

    @Transactional(propagation=Propagation.REQUIRES_NEW, noRollbackFor={ISignPlusException.class})
    UserVO findUserInfoForIdPw(String userId) {
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        UserVO tempVO = this.userService.findUserById(userId);
        UserVO userVO = null;
        if (databaseMode == 0 || databaseMode == 3) {
            userVO = tempVO;
        } else {
            if (databaseMode == 1 || databaseMode == 4) {
                userVO = this.externaldbService.findUser(userId);
            }
            if (userVO != null) {
                if (tempVO == null) {
                    userVO.setSid(-1L);
                } else {
                    userVO.setSid(tempVO.getSid());
                    userVO.setUseIpControl(tempVO.getUseIpControl());
                }
            }
        }
        if (userVO == null) {
            throw new ISignPlusException(ISignPlusErrorCode.USER_DOES_NOT_EXIST.getValue(), LogCode.USER_LOG_LOGIN_USER_NO_EXIST.getLogCode(), new String[0]);
        }
        if (tempVO == null) {
            try {
                long userSid = this.userService.insertUserForExternalDb(userVO);
                this.userService.insertOtpInfoForExternalDb(userSid);
                this.passwordService.insertPasswordInfoForExternalDb(userSid);
            }
            catch (Exception e) {
                log.debug("insertUserInfoForExternalDb Exception : " + e.getMessage());
                throw e;
            }
        }
        return userVO;
    }
}
