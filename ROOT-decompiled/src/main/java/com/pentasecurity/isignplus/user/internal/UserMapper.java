/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.user.model.UserAccessIpVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.apache.ibatis.annotations.Mapper
 *  org.apache.ibatis.annotations.Param
 */
package com.pentasecurity.isignplus.user.internal;

import com.pentasecurity.isignplus.core.user.model.UserAccessIpVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import java.util.HashMap;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    public UserVO findUserBySid(long var1);

    public UserVO findUserById(String var1);

    public UserVO findUserBySamlNamId(String var1);

    public List<UserAccessIpVO> findUserAccessIpListById(String var1);

    public UserVO findUserByPkiDn(String var1);

    public List<UserVO> findUserListByPkiDn(@Param(value="pkiDn") String var1, @Param(value="userId") String var2);

    public void updatePassword(UserVO var1);

    public void updateLastLoginDate(UserVO var1);

    public void insertUserForExternalDb(UserVO var1);

    public void insertOtpInfoForExternalDb(long var1);

    public Long getSidById(String var1);

    public HashMap<String, Object> getUserInfo(String var1);

    public void insertOAuthUser(UserVO var1);

    public boolean checkOAuthUser(String var1);
}
