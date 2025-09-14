/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  javax.servlet.http.HttpServletRequest
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.commons.lang3.time.DateFormatUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.dao.DuplicateKeyException
 *  org.springframework.stereotype.Controller
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.openapi.eewin;

import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.eewin.EEWinService;
import com.pentasecurity.isignplus.eewin.model.EEWinInfo;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.openapi.model.EEWinInfoRequest;
import com.pentasecurity.isignplus.openapi.model.OpenApiCommonResponse;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/openapi/eewin/info"})
public class EEWinInfoController {
    private static final Logger log = LoggerFactory.getLogger(EEWinInfoController.class);
    @Autowired
    private EEWinService eeWinService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private ConfigService configService;

    @RequestMapping(value={"/insert"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse insert(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody EEWinInfoRequest eeWinInfoRequest, HttpServletRequest request) {
        String command = "eeWinInsert";
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> resultData = new HashMap<String, String>();
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        try {
            boolean eeWinLicense = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_B);
            log.debug("eeWinLicense : " + eeWinLicense);
            if (!eeWinLicense) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_LICENSE.getValue(), LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY.getLogCode(), new String[0]);
            }
            log.debug("EEWinId : " + eeWinInfoRequest.getEeWinId());
            log.debug("Vsersion : " + eeWinInfoRequest.getVersion());
            log.debug("ClientIP : " + eeWinInfoRequest.getClientIP());
            if (StringUtils.isEmpty((CharSequence)eeWinInfoRequest.getEeWinId())) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NO_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)eeWinInfoRequest.getVersion())) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NO_EE_WIN_VERSION, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)eeWinInfoRequest.getClientIP())) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_CLIENT_IP, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            int eeWinLicenseAgentCount = this.configService.getInt(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_COUNT_N);
            log.debug("eeWinLicenseAgentCount : " + eeWinLicenseAgentCount);
            int eeWinAllCount = this.eeWinService.findEEWinInfoAllCount();
            if (eeWinAllCount >= eeWinLicenseAgentCount) {
                log.debug("eeWinAllCount : " + eeWinAllCount);
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_EXCEEDED_NUMBER_OF_INSTALLS, LogCode.EE_WIN_LOG_EXCEEDED_NUMBER_OF_INSTALLS, new String[0]);
            }
            EEWinInfo eeWinInfo = new EEWinInfo();
            eeWinInfo.setEeWinId(eeWinInfoRequest.getEeWinId());
            eeWinInfo.setVersion(eeWinInfoRequest.getVersion());
            eeWinInfo.setClientIP(eeWinInfoRequest.getClientIP());
            this.eeWinService.insertEEWinInfo(eeWinInfo);
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            String detail = MessageUtil.get((String)"EE_WIN_\ub85c\uadf8\uc0c1\uc138_version") + " : " + eeWinInfo.getVersion();
            this.loggerService.insertEEWinLog(LogCode.EE_WIN_LOG_INSERT_INFO_SUCCESS, detail, eeWinInfo.getEeWinId(), eeWinInfo.getClientIP());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            String detail = "";
            if (e.getLogCode() != null) {
                detail = e.getLogCode() >= LogCode.EE_WIN_LOG_INSERT_INFO_SUCCESS.getLogCode() ? MessageUtil.get((String)("LOG_" + e.getLogCode())) : MessageUtil.get((Integer)e.getLogCode());
            }
            this.loggerService.insertEEWinLog(LogCode.EE_WIN_LOG_INSERT_INFO_FAIL, detail, eeWinInfoRequest.getEeWinId(), eeWinInfoRequest.getClientIP());
        }
        catch (DuplicateKeyException e) {
            resultCode = ISignPlusErrorCode.EE_WIN_DUPLICATE_EE_WIN_ID.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            String detail = MessageUtil.get((Integer)LogCode.USER_LOG_LOGIN_WRONG_PARAM.getLogCode());
            this.loggerService.insertEEWinLog(LogCode.EE_WIN_LOG_INSERT_INFO_FAIL, detail, eeWinInfoRequest.getEeWinId(), eeWinInfoRequest.getClientIP());
        }
        catch (Exception e) {
            log.error("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            String detail = e.getMessage();
            this.loggerService.insertEEWinLog(LogCode.EE_WIN_LOG_INSERT_INFO_FAIL, detail, eeWinInfoRequest.getEeWinId(), eeWinInfoRequest.getClientIP());
        }
        response.setCommand(command);
        response.setResultData(resultData);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        return response;
    }

    @RequestMapping(value={"/delete"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse delete(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody EEWinInfoRequest eeWinInfoRequest, HttpServletRequest request) {
        String command = "eeWinDelete";
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> resultData = new HashMap<String, String>();
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        try {
            boolean eeWinLicense = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_B);
            log.debug("eeWinLicense : " + eeWinLicense);
            if (!eeWinLicense) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_LICENSE.getValue(), LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY.getLogCode(), new String[0]);
            }
            log.debug("EEWinId : " + eeWinInfoRequest.getEeWinId());
            log.debug("ClientIP : " + eeWinInfoRequest.getClientIP());
            if (StringUtils.isEmpty((CharSequence)eeWinInfoRequest.getEeWinId())) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NO_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)eeWinInfoRequest.getClientIP())) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_CLIENT_IP, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            EEWinInfo eeWinInfo = this.eeWinService.findEEWinInfo(eeWinInfoRequest.getEeWinId());
            if (eeWinInfo == null) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            this.eeWinService.deleteEEWinInfo(eeWinInfoRequest.getEeWinId());
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            this.loggerService.insertEEWinLog(LogCode.EE_WIN_LOG_DELETE_INFO_SUCCESS, "", eeWinInfoRequest.getEeWinId(), eeWinInfoRequest.getClientIP());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            String detail = "";
            if (e.getLogCode() != null) {
                detail = e.getLogCode() >= LogCode.EE_WIN_LOG_INSERT_INFO_SUCCESS.getLogCode() ? MessageUtil.get((String)("LOG_" + e.getLogCode())) : MessageUtil.get((Integer)e.getLogCode());
            }
            this.loggerService.insertEEWinLog(LogCode.EE_WIN_LOG_DELETE_INFO_FAIL, detail, eeWinInfoRequest.getEeWinId(), eeWinInfoRequest.getClientIP());
        }
        catch (Exception e) {
            log.error("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            String detail = e.getMessage();
            this.loggerService.insertEEWinLog(LogCode.EE_WIN_LOG_DELETE_INFO_FAIL, detail, eeWinInfoRequest.getEeWinId(), eeWinInfoRequest.getClientIP());
        }
        response.setCommand(command);
        response.setResultData(resultData);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        return response;
    }

    @RequestMapping(value={"/update"}, method={RequestMethod.POST})
    @ResponseBody
    public OpenApiCommonResponse update(@RequestHeader(value="APIKey", required=false) String apiKey, @RequestHeader(value="Signature", required=false) String signature, @RequestHeader(value="User-Agent", required=false) String userAgent, @RequestBody EEWinInfoRequest eeWinInfoRequest, HttpServletRequest request) {
        OpenApiCommonResponse response = new OpenApiCommonResponse();
        HashMap<String, String> resultData = new HashMap<String, String>();
        String resultCode = "";
        String resultMessage = "";
        String resultEnMessage = "";
        try {
            boolean eeWinLicense = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_EE_WIN_AGENT_B);
            log.debug("eeWinLicense : " + eeWinLicense);
            if (!eeWinLicense) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_LICENSE, LogCode.USER_LOG_LOGIN_LICENSE_APPLY_AGENT_DENY, new String[0]);
            }
            log.debug("Command : " + eeWinInfoRequest.getCommand());
            log.debug("EEWinId : " + eeWinInfoRequest.getEeWinId());
            log.debug("ClientIP : " + eeWinInfoRequest.getClientIP());
            log.debug("UserId : " + eeWinInfoRequest.getUserId());
            log.debug("Version : " + eeWinInfoRequest.getVersion());
            if (StringUtils.isEmpty((CharSequence)eeWinInfoRequest.getCommand()) || !"versionUpdate".equals(eeWinInfoRequest.getCommand()) && !"loginUpdate".equals(eeWinInfoRequest.getCommand())) {
                throw new ISignPlusException(ISignPlusErrorCode.OPENAPI_INVALID_COMMAND, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)eeWinInfoRequest.getEeWinId())) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NO_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if (StringUtils.isEmpty((CharSequence)eeWinInfoRequest.getClientIP())) {
                throw new ISignPlusException(ISignPlusErrorCode.NONE_CLIENT_IP, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if ("versionUpdate".equals(eeWinInfoRequest.getCommand()) && StringUtils.isEmpty((CharSequence)eeWinInfoRequest.getVersion())) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NO_EE_WIN_VERSION, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if ("loginUpdate".equals(eeWinInfoRequest.getCommand()) && StringUtils.isEmpty((CharSequence)eeWinInfoRequest.getUserId())) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NO_USER_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            EEWinInfo eeWinInfo = this.eeWinService.findEEWinInfo(eeWinInfoRequest.getEeWinId());
            if (eeWinInfo == null) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_INVALID_EE_WIN_ID, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            Date newLastLoginDttm = new Date();
            String detail = this.getUpdateLogDetail(eeWinInfo, eeWinInfoRequest, newLastLoginDttm);
            if (StringUtils.isEmpty((CharSequence)detail)) {
                throw new ISignPlusException(ISignPlusErrorCode.EE_WIN_NOTHING_HAS_CHANGED, LogCode.USER_LOG_LOGIN_WRONG_PARAM, new String[0]);
            }
            if ("versionUpdate".equals(eeWinInfoRequest.getCommand())) {
                EEWinInfo info = new EEWinInfo();
                info.setEeWinId(eeWinInfoRequest.getEeWinId());
                info.setVersion(eeWinInfoRequest.getVersion());
                info.setClientIP(eeWinInfoRequest.getClientIP());
                this.eeWinService.updateEEWinVersionInfo(info);
            } else if ("loginUpdate".equals(eeWinInfoRequest.getCommand())) {
                EEWinInfo info = new EEWinInfo();
                info.setEeWinId(eeWinInfoRequest.getEeWinId());
                info.setLastLoginUserId(eeWinInfoRequest.getUserId());
                info.setLastLoginDttm(newLastLoginDttm);
                info.setClientIP(eeWinInfoRequest.getClientIP());
                this.eeWinService.updateEEWinLoginInfo(info);
            }
            resultCode = ISignPlusErrorCode.SUCCESS.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            this.loggerService.insertEEWinLog(LogCode.EE_WIN_LOG_UPDATE_INFO_SUCCESS, detail, eeWinInfoRequest.getEeWinId(), eeWinInfoRequest.getClientIP());
        }
        catch (ISignPlusException e) {
            resultCode = e.getErrorCode();
            resultMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, (String[])e.getArgs(), (Locale)Locale.US);
            log.debug("ISignPlusException : " + resultMessage);
            String detail = "";
            if (e.getLogCode() != null) {
                detail = e.getLogCode() >= LogCode.EE_WIN_LOG_INSERT_INFO_SUCCESS.getLogCode() ? MessageUtil.get((String)("LOG_" + e.getLogCode())) : MessageUtil.get((Integer)e.getLogCode());
            }
            this.loggerService.insertEEWinLog(LogCode.EE_WIN_LOG_UPDATE_INFO_FAIL, detail, eeWinInfoRequest.getEeWinId(), eeWinInfoRequest.getClientIP());
        }
        catch (Exception e) {
            log.error("Exception : " + e.getMessage());
            e.printStackTrace();
            resultCode = ISignPlusErrorCode.INTERNAL_SERVER_ERROR.getValue();
            resultMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.KOREA);
            resultEnMessage = MessageUtil.get((String)resultCode, null, (Locale)Locale.US);
            String detail = e.getMessage();
            this.loggerService.insertEEWinLog(LogCode.EE_WIN_LOG_UPDATE_INFO_FAIL, detail, eeWinInfoRequest.getEeWinId(), eeWinInfoRequest.getClientIP());
        }
        response.setCommand(eeWinInfoRequest.getCommand());
        response.setResultData(resultData);
        response.setResultCode(resultCode);
        response.setResultMessage(resultMessage);
        response.setResultEnMessage(resultEnMessage);
        return response;
    }

    private String getUpdateLogDetail(EEWinInfo eeWinInfo, EEWinInfoRequest eeWinInfoRequest, Date newLastLoginDttm) {
        String detail = "";
        if ("versionUpdate".equals(eeWinInfoRequest.getCommand())) {
            String oldVersion = StringUtil.nullToWhiteSpace((String)eeWinInfo.getVersion());
            if (!oldVersion.equals(eeWinInfoRequest.getVersion())) {
                detail = MessageUtil.get((String)"EE_WIN_\ub85c\uadf8\uc0c1\uc138_version") + " : " + oldVersion + " -> " + eeWinInfoRequest.getVersion();
            }
            String oldClientIP = StringUtil.nullToWhiteSpace((String)eeWinInfo.getClientIP());
            if (StringUtil.isNotEmpty((CharSequence)detail) && !oldClientIP.equals(eeWinInfoRequest.getClientIP())) {
                detail = detail + ", " + MessageUtil.get((String)"EE_WIN_\ub85c\uadf8\uc0c1\uc138_ip") + " : " + oldClientIP + " -> " + eeWinInfoRequest.getClientIP();
            }
        } else if ("loginUpdate".equals(eeWinInfoRequest.getCommand())) {
            String oldLastLoginUserId = StringUtil.nullToWhiteSpace((String)eeWinInfo.getLastLoginUserId());
            if (!oldLastLoginUserId.equals(eeWinInfoRequest.getUserId())) {
                detail = MessageUtil.get((String)"EE_WIN_\ub85c\uadf8\uc0c1\uc138_\ub9c8\uc9c0\ub9c9\ub85c\uadf8\uc778\uc0ac\uc6a9\uc790ID") + " : " + oldLastLoginUserId + " -> " + eeWinInfoRequest.getUserId();
            }
            if (StringUtils.isNotEmpty((CharSequence)detail)) {
                detail = detail + ", ";
            }
            detail = detail + MessageUtil.get((String)"EE_WIN_\ub85c\uadf8\uc0c1\uc138_\ub9c8\uc9c0\ub9c9\ub85c\uadf8\uc778\uc77c\uc2dc") + " : ";
            if (eeWinInfo.getLastLoginDttm() != null) {
                detail = detail + DateFormatUtils.format((Date)eeWinInfo.getLastLoginDttm(), (String)"yyyy-MM-dd HH:mm:ss");
            }
            detail = detail + " -> " + DateFormatUtils.format((Date)newLastLoginDttm, (String)"yyyy-MM-dd HH:mm:ss");
            String oldClientIP = StringUtil.nullToWhiteSpace((String)eeWinInfo.getClientIP());
            if (StringUtil.isNotEmpty((CharSequence)detail) && !oldClientIP.equals(eeWinInfoRequest.getClientIP())) {
                detail = detail + ", " + MessageUtil.get((String)"EE_WIN_\ub85c\uadf8\uc0c1\uc138_ip") + " : " + oldClientIP + " -> " + eeWinInfoRequest.getClientIP();
            }
        }
        return detail;
    }
}
