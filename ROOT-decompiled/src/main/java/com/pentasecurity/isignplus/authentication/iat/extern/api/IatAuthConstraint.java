/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.extern.api;

public class IatAuthConstraint {
    public static final String API_BASE_URL = "/api/v1";
    public static final String EMAIL_AUTHENTICATION = "/email/authenticate";
    public static final String OTP_AUTHENTICATION = "/otp/authenticate";
    public static final String MANUAL_OTP_AUTHENTICATION = "/manualOtp/authenticate";
    public static final String MANUAL_OTP_CHECK_REGISTRATION = "/manualOtp/checkRegistration";
    public static final String MANUAL_OTP_REGISTRATION = "/manualOtp/register";
    public static final String MANUAL_OTP_REQUEST_AUTHENTICATE = "/manualOtp/requestAuthenticate";
    public static final String MANUAL_OTP_REQUEST_REGISTRATION = "/manualOtp/requestRegistration";
    public static final String GET_AUTHENTICATION_CHECK = "/authenticate";
    public static final String GET_AUTHENTICATION_LIST = "/getAuthenticationType";
    public static final String REGISTER_DEVICE_QR = "/getDeviceRegistrationQr";
    public static final String REGISTER_DEVICE_RESULT = "/getDeviceRegistrationResult";
    public static final String REQUEST_AUTHENTICATION = "/app/requestAuthentication";
    public static final String GET_AUTHENTICATION_RESULT = "/app/getAuthenticationResult";
    public static final String REQUEST_EMAIL_AUTHENTICATION = "/email/requestAuthentication";
}
