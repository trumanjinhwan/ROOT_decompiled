/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.uaf.internal;

import com.pentasecurity.isignplus.uaf.model.UafPushCodeVO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UafMapper {
    public int countUafPushCodeListByCode(String var1);

    public void insertUafPushCode(UafPushCodeVO var1);

    public void deleteDummyUafPushCode();

    public void removeFidoInfo(String var1);

    public void removeUafDevice(String var1);
}
