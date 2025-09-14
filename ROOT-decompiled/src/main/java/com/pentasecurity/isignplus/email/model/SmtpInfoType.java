/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.email.model;

public enum SmtpInfoType {
    SMTP_AUTHENTICATION(0),
    SMTP_RELAY(1),
    SMTP_SSL(1),
    SMTP_TLS(2);

    private int value;

    private SmtpInfoType(int value) {
        this.value = value;
    }

    public String getKey() {
        return this.name();
    }

    public int getValue() {
        return this.value;
    }
}
