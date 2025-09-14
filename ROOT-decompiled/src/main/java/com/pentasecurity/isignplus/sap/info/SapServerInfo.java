/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Component
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.sap.info;

import com.pentasecurity.isignplus.sap.internal.SapMapper;
import com.pentasecurity.isignplus.sap.model.SapExecuteInfoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SapServerInfo {
    private SapMapper sapMapper;

    @Autowired
    public SapServerInfo(SapMapper sapMapper) {
        this.sapMapper = sapMapper;
    }

    @Transactional(readOnly=true)
    public SapExecuteInfoDTO searchSapServerInfo(String systemId) {
        return this.sapMapper.searchServerInfo(systemId);
    }
}
