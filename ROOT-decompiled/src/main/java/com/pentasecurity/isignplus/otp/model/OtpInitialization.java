/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.otp.model;

public enum OtpInitialization {
    NOT_INITIALIZED(0),
    INITIALIZED(1);

    private int value;

    private OtpInitialization(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }
}
