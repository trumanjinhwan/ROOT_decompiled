/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.Filter
 *  net.sourceforge.spnego.SpnegoHttpFilter
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.boot.web.servlet.FilterRegistrationBean
 *  org.springframework.context.annotation.Bean
 *  org.springframework.context.annotation.Configuration
 */
package com.pentasecurity.isignplus.kerberos.config;

import com.pentasecurity.isignplus.kerberos.config.AccountInfo;
import javax.servlet.Filter;
import net.sourceforge.spnego.SpnegoHttpFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {
    @Autowired
    private AccountInfo accountInfo;

    @Bean
    public FilterRegistrationBean getFilterRegistrationBean() {
        SpnegoHttpFilter spnegoHttpFilter = new SpnegoHttpFilter();
        FilterRegistrationBean registrationBean = new FilterRegistrationBean();
        registrationBean.setFilter((Filter)spnegoHttpFilter);
        registrationBean.addInitParameter("spnego.allow.basic", "true");
        registrationBean.addInitParameter("spnego.allow.localhost", "false");
        registrationBean.addInitParameter("spnego.allow.unsecure.basic", "true");
        registrationBean.addInitParameter("spnego.login.client.module", "spnego-client");
        registrationBean.addInitParameter("spnego.krb5.conf", "/etc/krb5.conf");
        registrationBean.addInitParameter("spnego.login.conf", "/opt/penta/isign/ss-ath/conf/login.conf");
        registrationBean.addInitParameter("spnego.preauth.username", this.accountInfo.getKerberosId());
        registrationBean.addInitParameter("spnego.preauth.password", this.accountInfo.getKerberosPw());
        registrationBean.addInitParameter("spnego.login.server.module", "spnego-server");
        registrationBean.addInitParameter("spnego.prompt.ntlm", "true");
        registrationBean.addUrlPatterns(new String[]{"/authentication/kerberos/*", "/openapi/eewin/authentication/login/kerberos", "/openapi/kerberos/login"});
        return registrationBean;
    }
}
