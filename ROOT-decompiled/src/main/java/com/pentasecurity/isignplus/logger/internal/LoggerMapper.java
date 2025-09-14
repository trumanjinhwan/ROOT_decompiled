/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.logger.model.EEWinLogDataVO
 *  com.pentasecurity.isignplus.core.logger.model.ManagerLogDataVO
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.logger.internal;

import com.pentasecurity.isignplus.core.logger.model.EEWinLogDataVO;
import com.pentasecurity.isignplus.core.logger.model.ManagerLogDataVO;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LoggerMapper {
    public void insertUserLog(UserLogDataVO var1);

    public void insertManagerLog(ManagerLogDataVO var1);

    public void insertEEWinLog(EEWinLogDataVO var1);

    public List<String> findLastLoginDateList(String var1);
}
