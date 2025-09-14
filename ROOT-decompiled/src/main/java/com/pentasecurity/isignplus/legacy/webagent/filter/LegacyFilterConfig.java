/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.Filter
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.boot.web.servlet.FilterRegistrationBean
 *  org.springframework.context.annotation.Bean
 *  org.springframework.context.annotation.Configuration
 */
package com.pentasecurity.isignplus.legacy.webagent.filter;

import com.pentasecurity.isignplus.legacy.webagent.filter.LegacyFilter;
import javax.servlet.Filter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LegacyFilterConfig {
    private static final Logger log = LoggerFactory.getLogger(LegacyFilterConfig.class);
    final LegacyFilter legacyFilter;

    public LegacyFilterConfig(LegacyFilter legacyFilter) {
        this.legacyFilter = legacyFilter;
    }

    @Bean
    public FilterRegistrationBean legacyFilterBean() {
        FilterRegistrationBean filterRegistrationBean = new FilterRegistrationBean();
        filterRegistrationBean.setFilter((Filter)this.legacyFilter);
        filterRegistrationBean.addUrlPatterns(new String[]{"*.jsp", "/LoginServlet"});
        log.debug("FilterRegistrationBean : legacyFilterBean");
        return filterRegistrationBean;
    }
}
