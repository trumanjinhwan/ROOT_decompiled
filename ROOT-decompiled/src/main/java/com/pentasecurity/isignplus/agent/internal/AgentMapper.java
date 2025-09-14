/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.agent.model.AgentAccessIpVO
 *  com.pentasecurity.isignplus.core.agent.model.AgentVO
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.agent.internal;

import com.pentasecurity.isignplus.core.agent.model.AgentAccessIpVO;
import com.pentasecurity.isignplus.core.agent.model.AgentVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AgentMapper {
    public AgentVO findAgent(long var1);

    public AgentVO findDefaultAgent();

    public List<AgentVO> findAgentList();

    public List<AgentVO> findAuthorizedAgentListByUserSid(long var1);

    public List<String> findLogoutUrlList();

    public List<AgentAccessIpVO> findAgentAccessIpList(AgentAccessIpVO var1);

    public String findAfterLogoutUrl(Long var1);
}
