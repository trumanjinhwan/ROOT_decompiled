/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.openapi.v2.uaf;

import com.pentasecurity.isignplus.uaf.internal.UafMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OpenApiUafUnregisterService {
    private static final Logger log = LoggerFactory.getLogger(OpenApiUafUnregisterService.class);
    @Autowired
    private UafMapper uafMapper;

    public void removeUafDevice(String userId) throws Exception {
        this.uafMapper.removeFidoInfo(userId);
        this.uafMapper.removeUafDevice(userId);
    }
}
