/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.iat.model;

import java.util.List;

public class RequestAuthenticationResponse {
    private String code;
    private String msg;
    private String requestId;
    private String authenticationQr;
    private List<String> availableAuthenticationType;
    private String qrCode;

    public String getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    public String getRequestId() {
        return this.requestId;
    }

    public String getAuthenticationQr() {
        return this.authenticationQr;
    }

    public List<String> getAvailableAuthenticationType() {
        return this.availableAuthenticationType;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public void setAuthenticationQr(String authenticationQr) {
        this.authenticationQr = authenticationQr;
    }

    public void setAvailableAuthenticationType(List<String> availableAuthenticationType) {
        this.availableAuthenticationType = availableAuthenticationType;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof RequestAuthenticationResponse)) {
            return false;
        }
        RequestAuthenticationResponse other = (RequestAuthenticationResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$code = this.getCode();
        String other$code = other.getCode();
        if (this$code == null ? other$code != null : !this$code.equals(other$code)) {
            return false;
        }
        String this$msg = this.getMsg();
        String other$msg = other.getMsg();
        if (this$msg == null ? other$msg != null : !this$msg.equals(other$msg)) {
            return false;
        }
        String this$requestId = this.getRequestId();
        String other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) {
            return false;
        }
        String this$authenticationQr = this.getAuthenticationQr();
        String other$authenticationQr = other.getAuthenticationQr();
        if (this$authenticationQr == null ? other$authenticationQr != null : !this$authenticationQr.equals(other$authenticationQr)) {
            return false;
        }
        List<String> this$availableAuthenticationType = this.getAvailableAuthenticationType();
        List<String> other$availableAuthenticationType = other.getAvailableAuthenticationType();
        if (this$availableAuthenticationType == null ? other$availableAuthenticationType != null : !((Object)this$availableAuthenticationType).equals(other$availableAuthenticationType)) {
            return false;
        }
        String this$qrCode = this.getQrCode();
        String other$qrCode = other.getQrCode();
        return !(this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode));
    }

    protected boolean canEqual(Object other) {
        return other instanceof RequestAuthenticationResponse;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $code = this.getCode();
        result = result * 59 + ($code == null ? 43 : $code.hashCode());
        String $msg = this.getMsg();
        result = result * 59 + ($msg == null ? 43 : $msg.hashCode());
        String $requestId = this.getRequestId();
        result = result * 59 + ($requestId == null ? 43 : $requestId.hashCode());
        String $authenticationQr = this.getAuthenticationQr();
        result = result * 59 + ($authenticationQr == null ? 43 : $authenticationQr.hashCode());
        List<String> $availableAuthenticationType = this.getAvailableAuthenticationType();
        result = result * 59 + ($availableAuthenticationType == null ? 43 : ((Object)$availableAuthenticationType).hashCode());
        String $qrCode = this.getQrCode();
        result = result * 59 + ($qrCode == null ? 43 : $qrCode.hashCode());
        return result;
    }

    public String toString() {
        return "RequestAuthenticationResponse(code=" + this.getCode() + ", msg=" + this.getMsg() + ", requestId=" + this.getRequestId() + ", authenticationQr=" + this.getAuthenticationQr() + ", availableAuthenticationType=" + this.getAvailableAuthenticationType() + ", qrCode=" + this.getQrCode() + ")";
    }
}
