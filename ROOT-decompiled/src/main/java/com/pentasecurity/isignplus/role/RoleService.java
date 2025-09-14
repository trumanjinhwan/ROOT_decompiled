/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.role;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.role.internal.RoleMapper;
import com.pentasecurity.isignplus.role.model.RoleParamVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RoleService {
    private static final Logger log = LoggerFactory.getLogger(RoleService.class);
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private ConfigService configService;

    private int countRoleByUserIdAndAgentServiceId(String userId, long agentServiceId) {
        RoleParamVO roleParamVO = new RoleParamVO();
        roleParamVO.setUserId(userId);
        roleParamVO.setAgentServiceId(agentServiceId);
        return this.roleMapper.countRoleByUserIdAndAgentServiceId(roleParamVO);
    }

    public void isValidAgentServiceAccessRole(Long ssid, String userId) {
        int roleCount;
        if (this.configService.getBoolean(ISignPlusConfigKey.SERVICE_ACCESS_ROLE_USE_B) && (roleCount = this.countRoleByUserIdAndAgentServiceId(userId, ssid)) == 0) {
            throw new ISignPlusException(ISignPlusErrorCode.TOKEN_ROLE_VERIFY_FAIL.getValue(), LogCode.USER_LOG_LOGIN_NO_SERVICE_PERMISSIONS.getLogCode(), new String[0]);
        }
    }
}
