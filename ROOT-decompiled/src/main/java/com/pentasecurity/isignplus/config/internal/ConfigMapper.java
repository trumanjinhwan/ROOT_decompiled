/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.config.model.ConfigVO
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.config.internal;

import com.pentasecurity.isignplus.core.config.model.ConfigVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ConfigMapper {
    public List<ConfigVO> findAll();

    public List<ConfigVO> findAeAddress();

    public ConfigVO findOne(String var1);

    public List<String> findTableNameListWhereTableNamePrefix(String var1);

    public int save(ConfigVO var1);

    public void deleteOne(String var1);
}
