/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model.authentication;

import java.io.Serializable;

public class EEWinVerifyOtpNumberRequest
implements Serializable {
    private static final long serialVersionUID = -7060427250721491220L;
    private String serverKey = "";
    private String clientKey = "";
    private String otpNumber = "";

    public String getServerKey() {
        return this.serverKey;
    }

    public String getClientKey() {
        return this.clientKey;
    }

    public String getOtpNumber() {
        return this.otpNumber;
    }

    public void setServerKey(String serverKey) {
        this.serverKey = serverKey;
    }

    public void setClientKey(String clientKey) {
        this.clientKey = clientKey;
    }

    public void setOtpNumber(String otpNumber) {
        this.otpNumber = otpNumber;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinVerifyOtpNumberRequest)) {
            return false;
        }
        EEWinVerifyOtpNumberRequest other = (EEWinVerifyOtpNumberRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$serverKey = this.getServerKey();
        String other$serverKey = other.getServerKey();
        if (this$serverKey == null ? other$serverKey != null : !this$serverKey.equals(other$serverKey)) {
            return false;
        }
        String this$clientKey = this.getClientKey();
        String other$clientKey = other.getClientKey();
        if (this$clientKey == null ? other$clientKey != null : !this$clientKey.equals(other$clientKey)) {
            return false;
        }
        String this$otpNumber = this.getOtpNumber();
        String other$otpNumber = other.getOtpNumber();
        return !(this$otpNumber == null ? other$otpNumber != null : !this$otpNumber.equals(other$otpNumber));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinVerifyOtpNumberRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $serverKey = this.getServerKey();
        result = result * 59 + ($serverKey == null ? 43 : $serverKey.hashCode());
        String $clientKey = this.getClientKey();
        result = result * 59 + ($clientKey == null ? 43 : $clientKey.hashCode());
        String $otpNumber = this.getOtpNumber();
        result = result * 59 + ($otpNumber == null ? 43 : $otpNumber.hashCode());
        return result;
    }

    public String toString() {
        return "EEWinVerifyOtpNumberRequest(serverKey=" + this.getServerKey() + ", clientKey=" + this.getClientKey() + ", otpNumber=" + this.getOtpNumber() + ")";
    }
}
