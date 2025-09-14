/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.externaldb.external;

import com.pentasecurity.isignplus.core.user.model.UserVO;
import java.util.HashMap;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ExternaldbMapper {
    public UserVO findUser(String var1);

    public UserVO findUserByPkiDn(String var1);

    public HashMap<String, Object> getUserInfo(String var1);
}
