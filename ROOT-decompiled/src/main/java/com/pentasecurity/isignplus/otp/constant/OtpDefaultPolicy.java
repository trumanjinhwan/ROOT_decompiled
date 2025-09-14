/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.otp.constant;

public class OtpDefaultPolicy {
    public static final int DEFAULT_OTP_POLICY_TIME_STEP = 30;
    public static final int DEFAULT_OTP_POLICY_TIME_STEP_WINDOW = 1;
    public static final int DEFAULT_OTP_POLICY_CLIPPING_LEVEL_INVALID_COUNT = 5;
    public static final String DEFAULT_OTP_POLICY_TOTP_CRYPTO = "HmacSHA256";
    public static final String DEFAULT_OTP_POLICY_TOTP_RETURN_DIGITS = "8";
    public static final int TEMPORARY_MOTP_NUMBER_COUNT = 5;
    public static final int TEMPORARY_MOTP_NUMBER_LENGTH = 8;
}
