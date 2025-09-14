/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.iat.model;

public class IatCommonResponseVO {
    private String code;
    private String msg;
    private String requestId;
    private String registerQr;
    private String authenticationQr;
    private String authorization;
    private String resultCode;
    private String resultMessage;
    private String authCode;
    private String relayUrl;
    private String qrCode;
    private String isManualOtpRegistered;
    private String otpKey;

    public String getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    public String getRequestId() {
        return this.requestId;
    }

    public String getRegisterQr() {
        return this.registerQr;
    }

    public String getAuthenticationQr() {
        return this.authenticationQr;
    }

    public String getAuthorization() {
        return this.authorization;
    }

    public String getResultCode() {
        return this.resultCode;
    }

    public String getResultMessage() {
        return this.resultMessage;
    }

    public String getAuthCode() {
        return this.authCode;
    }

    public String getRelayUrl() {
        return this.relayUrl;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public String getIsManualOtpRegistered() {
        return this.isManualOtpRegistered;
    }

    public String getOtpKey() {
        return this.otpKey;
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

    public void setRegisterQr(String registerQr) {
        this.registerQr = registerQr;
    }

    public void setAuthenticationQr(String authenticationQr) {
        this.authenticationQr = authenticationQr;
    }

    public void setAuthorization(String authorization) {
        this.authorization = authorization;
    }

    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public void setAuthCode(String authCode) {
        this.authCode = authCode;
    }

    public void setRelayUrl(String relayUrl) {
        this.relayUrl = relayUrl;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public void setIsManualOtpRegistered(String isManualOtpRegistered) {
        this.isManualOtpRegistered = isManualOtpRegistered;
    }

    public void setOtpKey(String otpKey) {
        this.otpKey = otpKey;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof IatCommonResponseVO)) {
            return false;
        }
        IatCommonResponseVO other = (IatCommonResponseVO)o;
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
        String this$registerQr = this.getRegisterQr();
        String other$registerQr = other.getRegisterQr();
        if (this$registerQr == null ? other$registerQr != null : !this$registerQr.equals(other$registerQr)) {
            return false;
        }
        String this$authenticationQr = this.getAuthenticationQr();
        String other$authenticationQr = other.getAuthenticationQr();
        if (this$authenticationQr == null ? other$authenticationQr != null : !this$authenticationQr.equals(other$authenticationQr)) {
            return false;
        }
        String this$authorization = this.getAuthorization();
        String other$authorization = other.getAuthorization();
        if (this$authorization == null ? other$authorization != null : !this$authorization.equals(other$authorization)) {
            return false;
        }
        String this$resultCode = this.getResultCode();
        String other$resultCode = other.getResultCode();
        if (this$resultCode == null ? other$resultCode != null : !this$resultCode.equals(other$resultCode)) {
            return false;
        }
        String this$resultMessage = this.getResultMessage();
        String other$resultMessage = other.getResultMessage();
        if (this$resultMessage == null ? other$resultMessage != null : !this$resultMessage.equals(other$resultMessage)) {
            return false;
        }
        String this$authCode = this.getAuthCode();
        String other$authCode = other.getAuthCode();
        if (this$authCode == null ? other$authCode != null : !this$authCode.equals(other$authCode)) {
            return false;
        }
        String this$relayUrl = this.getRelayUrl();
        String other$relayUrl = other.getRelayUrl();
        if (this$relayUrl == null ? other$relayUrl != null : !this$relayUrl.equals(other$relayUrl)) {
            return false;
        }
        String this$qrCode = this.getQrCode();
        String other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) {
            return false;
        }
        String this$isManualOtpRegistered = this.getIsManualOtpRegistered();
        String other$isManualOtpRegistered = other.getIsManualOtpRegistered();
        if (this$isManualOtpRegistered == null ? other$isManualOtpRegistered != null : !this$isManualOtpRegistered.equals(other$isManualOtpRegistered)) {
            return false;
        }
        String this$otpKey = this.getOtpKey();
        String other$otpKey = other.getOtpKey();
        return !(this$otpKey == null ? other$otpKey != null : !this$otpKey.equals(other$otpKey));
    }

    protected boolean canEqual(Object other) {
        return other instanceof IatCommonResponseVO;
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
        String $registerQr = this.getRegisterQr();
        result = result * 59 + ($registerQr == null ? 43 : $registerQr.hashCode());
        String $authenticationQr = this.getAuthenticationQr();
        result = result * 59 + ($authenticationQr == null ? 43 : $authenticationQr.hashCode());
        String $authorization = this.getAuthorization();
        result = result * 59 + ($authorization == null ? 43 : $authorization.hashCode());
        String $resultCode = this.getResultCode();
        result = result * 59 + ($resultCode == null ? 43 : $resultCode.hashCode());
        String $resultMessage = this.getResultMessage();
        result = result * 59 + ($resultMessage == null ? 43 : $resultMessage.hashCode());
        String $authCode = this.getAuthCode();
        result = result * 59 + ($authCode == null ? 43 : $authCode.hashCode());
        String $relayUrl = this.getRelayUrl();
        result = result * 59 + ($relayUrl == null ? 43 : $relayUrl.hashCode());
        String $qrCode = this.getQrCode();
        result = result * 59 + ($qrCode == null ? 43 : $qrCode.hashCode());
        String $isManualOtpRegistered = this.getIsManualOtpRegistered();
        result = result * 59 + ($isManualOtpRegistered == null ? 43 : $isManualOtpRegistered.hashCode());
        String $otpKey = this.getOtpKey();
        result = result * 59 + ($otpKey == null ? 43 : $otpKey.hashCode());
        return result;
    }

    public String toString() {
        return "IatCommonResponseVO(code=" + this.getCode() + ", msg=" + this.getMsg() + ", requestId=" + this.getRequestId() + ", registerQr=" + this.getRegisterQr() + ", authenticationQr=" + this.getAuthenticationQr() + ", authorization=" + this.getAuthorization() + ", resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ", authCode=" + this.getAuthCode() + ", relayUrl=" + this.getRelayUrl() + ", qrCode=" + this.getQrCode() + ", isManualOtpRegistered=" + this.getIsManualOtpRegistered() + ", otpKey=" + this.getOtpKey() + ")";
    }
}
