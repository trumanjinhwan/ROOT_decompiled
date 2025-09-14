/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.eewin.internal;

import com.pentasecurity.isignplus.eewin.model.EEWinAuthenticationInfo;
import com.pentasecurity.isignplus.eewin.model.EEWinInfo;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EEWinMapper {
    public List<EEWinAuthenticationInfo> findEnableEEWinAuthenticationList();

    public EEWinAuthenticationInfo findEnableEEWinAuthentication(Long var1);

    public EEWinInfo findEEWinInfo(String var1);

    public int findEEWinInfoAllCount();

    public void insertEEWinInfo(EEWinInfo var1);

    public void updateEEWinVersionInfo(EEWinInfo var1);

    public void updateEEWinLoginInfo(EEWinInfo var1);

    public void deleteEEWinInfo(String var1);
}
