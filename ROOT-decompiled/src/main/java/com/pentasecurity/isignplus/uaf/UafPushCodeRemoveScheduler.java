/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  org.apache.commons.lang3.exception.ExceptionUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.scheduling.annotation.Scheduled
 *  org.springframework.stereotype.Component
 */
package com.pentasecurity.isignplus.uaf;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.uaf.UafService;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class UafPushCodeRemoveScheduler {
    private static final Logger log = LoggerFactory.getLogger(UafPushCodeRemoveScheduler.class);
    @Autowired
    private UafService uafService;
    @Autowired
    private ConfigService configService;
    private static final int UAF_DUMMY_PUSH_CODE_REMOVE_SLEEP_TIME = 300000;

    @Scheduled(fixedDelay=300000L)
    public void runScheduledJob() {
        try {
            if (this.configService.getBoolean(ISignPlusConfigKey.LICENSE_FIDO_UAF_B)) {
                this.uafService.deleteDummyUafPushCode();
            }
        }
        catch (Exception e) {
            log.error("exception stactrace > {}", (Object)ExceptionUtils.getStackTrace((Throwable)e));
        }
    }
}
