/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.penta.sdk.bs.IssacInitialize
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.boot.SpringApplication
 *  org.springframework.boot.autoconfigure.SpringBootApplication
 *  org.springframework.boot.builder.SpringApplicationBuilder
 *  org.springframework.boot.web.support.SpringBootServletInitializer
 *  org.springframework.scheduling.annotation.EnableScheduling
 */
package com.pentasecurity.isignplus;

import com.penta.sdk.bs.IssacInitialize;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class IsignplusSsoV3Application
extends SpringBootServletInitializer {
    private static final Logger log = LoggerFactory.getLogger(IsignplusSsoV3Application.class);

    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(new Class[]{IsignplusSsoV3Application.class});
    }

    public static void main(String[] args) {
        SpringApplication.run(IsignplusSsoV3Application.class, (String[])args);
    }

    static {
        IssacInitialize.initializeModule();
    }
}
