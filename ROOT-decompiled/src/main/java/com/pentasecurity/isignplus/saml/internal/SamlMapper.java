/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.saml.internal;

import com.pentasecurity.isignplus.saml.model.SamlIdpIdpVO;
import com.pentasecurity.isignplus.saml.model.SamlIdpSpVO;
import com.pentasecurity.isignplus.saml.model.SamlSpIdpVO;
import com.pentasecurity.isignplus.saml.model.SamlSpSpVO;
import java.util.List;

public interface SamlMapper {
    public SamlIdpIdpVO selectIdpIdpInfo();

    public List<SamlIdpSpVO> selectIdpSpInfoList();

    public SamlIdpSpVO selectIdpSpInfo(String var1);

    public SamlSpSpVO selectSpSpInfo();

    public SamlSpIdpVO selectSpIdpInfo();
}
