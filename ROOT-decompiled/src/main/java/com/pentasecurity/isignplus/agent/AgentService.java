/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.agent.model.AgentAccessIpType
 *  com.pentasecurity.isignplus.core.agent.model.AgentAccessIpVO
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.agent;

import com.pentasecurity.isignplus.agent.internal.AgentMapper;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.agent.model.AgentAccessIpType;
import com.pentasecurity.isignplus.core.agent.model.AgentAccessIpVO;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.saml.SamlService;
import com.pentasecurity.isignplus.saml.model.SamlIdpIdpVO;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgentService {
    private static final Logger log = LoggerFactory.getLogger(AgentService.class);
    @Autowired
    private AgentMapper agentMapper;
    @Autowired
    private ConfigService configService;

    @Transactional(readOnly=true)
    public AgentVO findAgent(Long agentId, boolean findDefaultAgent) {
        AgentVO agentVO = null;
        if (agentId != null && agentId == -100000L) {
            SamlIdpIdpVO samlIdpIdpVO = SamlService.getIdpIdpInfo();
            agentVO = new AgentVO();
            agentVO.setSid(-100000L);
            agentVO.setName("SAML IdP");
            agentVO.setAuthType(samlIdpIdpVO.getAuthType());
            agentVO.setAuthType2(samlIdpIdpVO.getAuthType2());
            agentVO.setUseIsignPage(1);
            agentVO.setUseIsignPage2(1);
            agentVO.setAuthorizationUrl("/authentication/saml2/idp/response");
        } else if (findDefaultAgent) {
            if (agentId == null) {
                agentVO = this.findDefaultAgent();
            } else {
                agentVO = this.agentMapper.findAgent(agentId);
                if (agentVO == null) {
                    agentVO = this.findDefaultAgent();
                }
            }
        } else {
            agentVO = this.agentMapper.findAgent(agentId);
        }
        return agentVO;
    }

    @Transactional(readOnly=true)
    public AgentVO findDefaultAgent() {
        return this.agentMapper.findDefaultAgent();
    }

    @Transactional(readOnly=true)
    public List<AgentVO> findAgentList() {
        return this.agentMapper.findAgentList();
    }

    @Transactional(readOnly=true)
    public List<AgentVO> findAuthorizedAgentListByUserSid(long userSid) {
        return this.agentMapper.findAuthorizedAgentListByUserSid(userSid);
    }

    @Transactional(readOnly=true)
    public List<AgentAccessIpVO> findAgentAccessIpList(Long agentId, AgentAccessIpType type) {
        AgentAccessIpVO agentAccessIpVO = new AgentAccessIpVO();
        agentAccessIpVO.setSsid(agentId.longValue());
        agentAccessIpVO.setType(type.getValue());
        return this.agentMapper.findAgentAccessIpList(agentAccessIpVO);
    }

    @Transactional(readOnly=true)
    public List<String> findLogoutUrlList() {
        return this.agentMapper.findLogoutUrlList();
    }

    @Transactional(readOnly=true)
    public String findAfterLogoutUrl(Long agentId) {
        return this.agentMapper.findAfterLogoutUrl(agentId);
    }

    public String getReturnUrl(Long agentId, String authorizedAuthTypes, String secureToken) {
        AgentVO agentVO = this.findAgent(agentId, true);
        return this.getReturnUrl(agentVO, authorizedAuthTypes, secureToken);
    }

    public String getReturnUrl(AgentVO agentVO, String authorizedAuthTypes, String secureToken) {
        AuthenticationType firstAuth = agentVO.getFirstAuthenticationType();
        AuthenticationType secondAuth = agentVO.getSecoundAuthenticationType();
        int agentServiceFactor = agentVO.getAgentServiceFactor();
        String returnUrl = "";
        boolean authTypeByServiceUse = this.configService.getBoolean(ISignPlusConfigKey.AUTHENTICATION_TYPE_BY_SERVICE_USE_B);
        if (!StringUtils.isEmpty((CharSequence)secureToken) && !authTypeByServiceUse) {
            return agentVO.getAuthorizationUrl();
        }
        String tempAuthType = agentVO.getAuthType();
        if (tempAuthType.equals("ssl")) {
            tempAuthType = "idpw";
        }
        returnUrl = agentServiceFactor == 1 ? (StringUtils.isEmpty((CharSequence)secureToken) || !this.isIncludedInAuthenticationTypes(authorizedAuthTypes, tempAuthType) ? (agentVO.doesIntegrationLogin() ? firstAuth.getUrl() + "?agentId=" + agentVO.getSid() + "&useOauth=" + agentVO.getUseOauth() : agentVO.getAuthUrl()) : agentVO.getAuthorizationUrl()) : (StringUtils.isEmpty((CharSequence)secureToken) || !this.isIncludedInAuthenticationTypes(authorizedAuthTypes, agentVO.getAuthType()) ? (agentVO.doesIntegrationLogin() ? firstAuth.getUrl() + "?agentId=" + agentVO.getSid() + "&useOauth=0" : agentVO.getAuthUrl()) : (!this.isIncludedInAuthenticationTypes(authorizedAuthTypes, agentVO.getAuthType2()) ? (agentVO.doesIntegrationLogin2() ? secondAuth.getUrl() + "?agentId=" + agentVO.getSid() : agentVO.getAuthUrl2()) : agentVO.getAuthorizationUrl()));
        return returnUrl;
    }

    public String getReturnUrlAfterAuthSuccess(AgentVO agentVO, AuthenticationType authType, String authorizedAuthTypes) {
        AuthenticationType firstAuth = agentVO.getFirstAuthenticationType();
        AuthenticationType secondAuth = agentVO.getSecoundAuthenticationType();
        int agentServiceFactor = agentVO.getAgentServiceFactor();
        String returnUrl = "";
        returnUrl = agentServiceFactor == 1 ? (firstAuth.equals((Object)authType) ? agentVO.getAuthorizationUrl() : (agentVO.doesIntegrationLogin() ? firstAuth.getUrl() + "?agentId=" + agentVO.getSid() : agentVO.getAuthUrl())) : (firstAuth.equals((Object)authType) ? (!this.isIncludedInAuthenticationTypes(authorizedAuthTypes, agentVO.getAuthType2()) ? (agentVO.doesIntegrationLogin2() ? secondAuth.getUrl() + "?agentId=" + agentVO.getSid() : agentVO.getAuthUrl2()) : agentVO.getAuthorizationUrl()) : (secondAuth.equals((Object)authType) ? agentVO.getAuthorizationUrl() : (agentVO.doesIntegrationLogin() ? firstAuth.getUrl() + "?agentId=" + agentVO.getSid() : agentVO.getAuthUrl())));
        return returnUrl;
    }

    public String getErrorReturnUrl(AgentVO agentVO, AuthenticationType authType) {
        AuthenticationType firstAuth = agentVO.getFirstAuthenticationType();
        AuthenticationType secondAuth = agentVO.getSecoundAuthenticationType();
        String returnUrl = "";
        returnUrl = firstAuth.equals((Object)authType) ? (agentVO.doesIntegrationLogin() ? firstAuth.getUrl() + "?agentId=" + agentVO.getSid() + "&useOauth=" + agentVO.getUseOauth() : agentVO.getAuthUrl()) : (secondAuth.equals((Object)authType) ? (agentVO.doesIntegrationLogin2() ? secondAuth.getUrl() + "?agentId=" + agentVO.getSid() : agentVO.getAuthUrl2()) : (agentVO.doesIntegrationLogin() ? firstAuth.getUrl() + "?agentId=" + agentVO.getSid() : agentVO.getAuthUrl()));
        return returnUrl;
    }

    private boolean isIncludedInAuthenticationTypes(String authorizedAuthTypes, String authType) {
        if (StringUtils.isEmpty((CharSequence)authorizedAuthTypes)) {
            return false;
        }
        return authorizedAuthTypes.indexOf(authType) > -1;
    }
}
