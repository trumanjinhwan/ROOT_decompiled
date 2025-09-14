/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.PostConstruct
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.config;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.config.ConfigTcpThread;
import com.pentasecurity.isignplus.logger.LoggerService;
import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ConfigTcpService {
    private static final Logger log = LoggerFactory.getLogger(ConfigTcpService.class);
    @Autowired
    private ConfigService configService;
    @Autowired
    private LoggerService loggerService;

    @PostConstruct
    public void init() {
        new Thread(new ConfigTcpThread(this.configService, this.loggerService)).start();
    }
}
