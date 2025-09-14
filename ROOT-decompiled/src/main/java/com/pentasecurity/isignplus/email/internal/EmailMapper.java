/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.email.internal;

import com.pentasecurity.isignplus.email.model.SmtpInfoVO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EmailMapper {
    public SmtpInfoVO findSmtpInfo();
}
