/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.context.annotation.PropertySource
 *  org.springframework.context.annotation.PropertySources
 *  org.springframework.stereotype.Component
 */
package com.pentasecurity.isignplus.kerberos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.PropertySources;
import org.springframework.stereotype.Component;

@Component
@PropertySources(value={@PropertySource(value={"classpath:properties/config.properties"}), @PropertySource(value={"file:/opt/penta/isign/ss-ath/conf/config.properties"}, ignoreResourceNotFound=true)})
public class AccountInfo {
    @Value(value="${KERBEROS_ID_T}")
    private String kerberosId;
    @Value(value="${KERBEROS_PW_T}")
    private String kerberosPw;

    public String getKerberosId() {
        return this.kerberosId;
    }

    public String getKerberosPw() {
        return this.kerberosPw;
    }
}
