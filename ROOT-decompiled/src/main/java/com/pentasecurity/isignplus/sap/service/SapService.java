/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.core.JsonProcessingException
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.pentasecurity.isignplus.core.cipher.IssacWebCrypto
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  javax.servlet.http.HttpServletRequest
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.sap.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.cipher.IssacWebCrypto;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.sap.info.SapAccountInfo;
import com.pentasecurity.isignplus.sap.info.SapServerInfo;
import com.pentasecurity.isignplus.sap.model.SapAccountInfoDTO;
import com.pentasecurity.isignplus.sap.model.SapExecuteInfoDTO;
import com.pentasecurity.isignplus.session.SessionService;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SapService {
    private static final Logger log = LoggerFactory.getLogger(SapService.class);
    private static final int REG_SAP_SERVER_ZERO = 0;
    private static final int REG_SAP_SERVER_ONLY_ONE = 1;
    private final SapServerInfo sapServerInfo;
    private final SapAccountInfo sapAccountInfo;
    private final SessionService sessionService;
    private final IssacWebCrypto issacWebCrypto;
    private final ConfigService configService;

    @Autowired
    public SapService(SapServerInfo sapServerInfo, SapAccountInfo sapAccountInfo, SessionService sessionService, IssacWebCrypto issacWebCrypto, ConfigService configService) {
        this.sapServerInfo = sapServerInfo;
        this.sapAccountInfo = sapAccountInfo;
        this.sessionService = sessionService;
        this.issacWebCrypto = issacWebCrypto;
        this.configService = configService;
    }

    public List<SapAccountInfoDTO> searchSapInfo(HttpServletRequest request, String systemId, String userId, String command, String publicKey, String secureSessionId, String secureToken) {
        SapExecuteInfoDTO serverInfo = this.searchSapServerInfo(systemId, command);
        List<SapExecuteInfoDTO> accountInfo = this.searchSapUserMappingSapAccountInfo(request, userId, secureSessionId);
        List<SapAccountInfoDTO> sapAccountInfoDTO = this.configSapAccountInfo(serverInfo, accountInfo, publicKey);
        return sapAccountInfoDTO;
    }

    private SapExecuteInfoDTO searchSapServerInfo(String systemId, String command) {
        SapExecuteInfoDTO sapServerInfo = new SapExecuteInfoDTO();
        try {
            sapServerInfo = this.sapServerInfo.searchSapServerInfo(systemId);
            if (sapServerInfo.getSystemIp().isEmpty() || sapServerInfo.getClientInfo().isEmpty()) {
                throw new ISignPlusException(LogCode.USER_LOG_SAP_EXECUTE_ERROR.getLogCode(), LogCode.USER_LOG_SAP_SYSTEM_ID_EMPTY_ERROR.getLogCode(), new String[0]);
            }
            if (StringUtils.isNotEmpty((CharSequence)command)) {
                sapServerInfo.setCommand(command);
            }
        }
        catch (ISignPlusException e) {
            throw e;
        }
        catch (Exception e) {
            log.debug("searchSapServerInfo Exception :" + e);
            throw new ISignPlusException(LogCode.USER_LOG_SAP_EXECUTE_ERROR.getLogCode(), LogCode.USER_LOG_SEARCH_SAP_SERVER_INFO_ERROR.getLogCode(), new String[0]);
        }
        return sapServerInfo;
    }

    private List<SapExecuteInfoDTO> searchSapUserMappingSapAccountInfo(HttpServletRequest request, String userId, String secureSessionId) {
        List<Object> userMappingAccountInfo = new ArrayList();
        try {
            if (userId == null || userId.isEmpty()) {
                String sessionId = "";
                boolean csMode = this.configService.getBoolean(ISignPlusConfigKey.CS_CONFIG_B);
                sessionId = csMode ? secureSessionId : request.getSession().getId();
                userId = this.sessionService.findSessionBySessionId(sessionId).getUserId();
            }
            if ((userMappingAccountInfo = this.sapAccountInfo.searchSapUserMappingSapAccountInfo(userId)).size() == 0) {
                throw new ISignPlusException(LogCode.USER_LOG_SAP_EXECUTE_ERROR.getLogCode(), LogCode.USER_LOG_SEARCH_SAP_ACCOUNT_ERROR.getLogCode(), new String[]{userId, ""});
            }
        }
        catch (ISignPlusException e) {
            throw new ISignPlusException(e.getLogType(), e.getLogCode(), new String[]{userId, ""});
        }
        catch (Exception e) {
            log.debug("searchSapUserMappingSapAccountInfo Exception :" + e);
            throw new ISignPlusException(LogCode.USER_LOG_SAP_EXECUTE_ERROR.getLogCode(), LogCode.USER_LOG_SEARCH_USER_MAPPING_SAP_ACCOUNT_INFO_ERROR.getLogCode(), new String[]{userId, ""});
        }
        return userMappingAccountInfo;
    }

    private List<SapAccountInfoDTO> configSapAccountInfo(SapExecuteInfoDTO serverInfo, List<SapExecuteInfoDTO> accountInfo, String publicKey) {
        ArrayList<SapAccountInfoDTO> responseSapInfoDTO = new ArrayList<SapAccountInfoDTO>();
        for (SapExecuteInfoDTO sapExecuteInfo : accountInfo) {
            SapExecuteInfoDTO sapInfo = new SapExecuteInfoDTO();
            sapInfo.setSapId(sapExecuteInfo.getSapId());
            sapInfo.setSapPassword(sapExecuteInfo.getSapPassword());
            sapInfo.setSystemId(serverInfo.getSystemId());
            sapInfo.setClientInfo(serverInfo.getClientInfo());
            sapInfo.setLanguage(serverInfo.getLanguage());
            sapInfo.setTitle(serverInfo.getTitle());
            sapInfo.setSystemIp(serverInfo.getSystemIp());
            sapInfo.setSystemNumber(serverInfo.getSystemNumber());
            sapInfo.setSystemName(serverInfo.getSystemName());
            sapInfo.setGroupName(serverInfo.getGroupName());
            sapInfo.setCommand(serverInfo.getCommand());
            sapInfo.setSncName(serverInfo.getSncName());
            sapInfo.setMessageServerName(serverInfo.getMessageServerName());
            sapInfo.setMessageServerPort(serverInfo.getMessageServerPort());
            sapInfo.setBase64EncodedCert(sapExecuteInfo.getBase64EncodedCert());
            sapInfo.setBase64EncodedPrivateKey(sapExecuteInfo.getBase64EncodedPrivateKey());
            responseSapInfoDTO.add(SapAccountInfoDTO.builder().userId(sapExecuteInfo.getSapId()).encData(this.hybridEncSapInfo(sapInfo, publicKey)).build());
        }
        return responseSapInfoDTO;
    }

    private String hybridEncSapInfo(SapExecuteInfoDTO sapInfo, String publicKey) {
        String issacwebData = null;
        try {
            String jsonSapInfo = new ObjectMapper().writeValueAsString((Object)sapInfo);
            issacwebData = this.issacWebCrypto.hybridEncryptByIssacweb(jsonSapInfo, publicKey);
        }
        catch (JsonProcessingException e) {
            log.debug("hybridEncSapInfo Exception :" + (Object)((Object)e));
            throw new ISignPlusException(LogCode.USER_LOG_SAP_EXECUTE_ERROR.getLogCode(), LogCode.USER_LOG_SEARCH_USER_MAPPING_SAP_ACCOUNT_INFO_ERROR.getLogCode(), new String[0]);
        }
        return issacwebData;
    }
}
