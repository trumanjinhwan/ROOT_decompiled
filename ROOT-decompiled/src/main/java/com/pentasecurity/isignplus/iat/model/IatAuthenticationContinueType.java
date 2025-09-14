/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.iat.model;

public enum IatAuthenticationContinueType {
    EXIST("exist"),
    NOTEXIST("notExist");

    private String value;

    private IatAuthenticationContinueType(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
