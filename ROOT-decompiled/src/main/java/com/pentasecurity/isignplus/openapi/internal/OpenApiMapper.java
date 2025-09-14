/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.openapi.internal;

import com.pentasecurity.isignplus.openapi.model.OpenApiUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OpenApiMapper {
    public boolean hasApiAuth(String var1, String var2);

    public OpenApiUser findOpenApiUserByApiKey(String var1);

    public int dbCheck();
}
