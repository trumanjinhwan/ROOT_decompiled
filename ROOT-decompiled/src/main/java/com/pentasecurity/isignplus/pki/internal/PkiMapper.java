/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.pki.internal;

import com.pentasecurity.isignplus.pki.model.PkiCertificateVO;
import com.pentasecurity.isignplus.pki.model.PkiInfoVO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PkiMapper {
    public PkiInfoVO findPkiInfoBySid(long var1);

    public PkiInfoVO findPkiInfoById(String var1);

    public void updatePki(PkiInfoVO var1);

    public void initPkiInfo(long var1);

    public PkiCertificateVO findCertificateByCertInfo(PkiCertificateVO var1);

    public void insertCertificateInfo(PkiCertificateVO var1);
}
