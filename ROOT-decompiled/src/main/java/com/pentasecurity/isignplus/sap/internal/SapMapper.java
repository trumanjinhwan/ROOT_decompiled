/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.sap.internal;

import com.pentasecurity.isignplus.sap.model.SapExecuteInfoDTO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SapMapper {
    public SapExecuteInfoDTO searchServerInfo(String var1);

    public List<SapExecuteInfoDTO> searchUserMappingSapAccountInfo(String var1);
}
