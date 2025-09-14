/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.password.internal;

import com.pentasecurity.isignplus.password.model.PasswordInfoVO;
import java.util.HashMap;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PasswordMapper {
    public PasswordInfoVO findPasswordInfoBySid(long var1);

    public PasswordInfoVO findPasswordInfoById(String var1);

    public void updateIncorrectNumAndDate(PasswordInfoVO var1);

    public void updatePassword(long var1);

    public void insertPasswordInfoForExternalDb(long var1);

    public void updateLastChangePasswordForExternalDb(PasswordInfoVO var1);

    public void insertPrevPasswordHistory(HashMap<String, Object> var1);

    public List<String> findPrevPasswordHistory(long var1);

    public void deletePrevPasswordHistory(HashMap<String, Object> var1);
}
