/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.role.internal;

import com.pentasecurity.isignplus.role.model.RoleParamVO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RoleMapper {
    public int countRoleByUserIdAndAgentServiceId(RoleParamVO var1);
}
