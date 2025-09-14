/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.securityqna.internal;

import com.pentasecurity.isignplus.securityqna.model.SecurityQnaVO;

public interface SecurityQnaMapper {
    public SecurityQnaVO findSecurityQnaBySid(long var1);

    public void saveSecurityQna(SecurityQnaVO var1);
}
