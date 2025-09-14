/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.session.internal;

import com.pentasecurity.isignplus.core.session.model.SessionVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SessionMapper {
    public SessionVO findSession(SessionVO var1);

    public String findSessionKeyBySessionId(String var1);

    public List<SessionVO> findValidSessionListByUserId(String var1);

    public List<SessionVO> findTimeoutSessionList(int var1);

    public void insertSession(SessionVO var1);

    public void saveSession(SessionVO var1);

    public void updateUpdateDttm(String var1);

    public void deleteSession(SessionVO var1);

    public int deleteSessionBySessionId(String var1);

    public void deleteSessionByUserId(String var1);

    public SessionVO findSessionBySessionId(String var1);

    public String findUserIdBySessionId(String var1);
}
