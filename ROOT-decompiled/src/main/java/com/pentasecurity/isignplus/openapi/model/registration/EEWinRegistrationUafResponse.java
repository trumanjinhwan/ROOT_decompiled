/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model.registration;

import java.io.Serializable;

public class EEWinRegistrationUafResponse
implements Serializable {
    private static final long serialVersionUID = 1519605764218339232L;
    private String command = "";
    private String resultCode = "";
    private String resultMessage = "";
    private String resultEnMessage = "";
    private String authCode = "";
    private String qrCode = "";
    private String uri = "";
    private String requestId = "";

    public String getCommand() {
        return this.command;
    }

    public String getResultCode() {
        return this.resultCode;
    }

    public String getResultMessage() {
        return this.resultMessage;
    }

    public String getResultEnMessage() {
        return this.resultEnMessage;
    }

    public String getAuthCode() {
        return this.authCode;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public String getUri() {
        return this.uri;
    }

    public String getRequestId() {
        return this.requestId;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public void setResultEnMessage(String resultEnMessage) {
        this.resultEnMessage = resultEnMessage;
    }

    public void setAuthCode(String authCode) {
        this.authCode = authCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinRegistrationUafResponse)) {
            return false;
        }
        EEWinRegistrationUafResponse other = (EEWinRegistrationUafResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$command = this.getCommand();
        String other$command = other.getCommand();
        if (this$command == null ? other$command != null : !this$command.equals(other$command)) {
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
        String this$resultEnMessage = this.getResultEnMessage();
        String other$resultEnMessage = other.getResultEnMessage();
        if (this$resultEnMessage == null ? other$resultEnMessage != null : !this$resultEnMessage.equals(other$resultEnMessage)) {
            return false;
        }
        String this$authCode = this.getAuthCode();
        String other$authCode = other.getAuthCode();
        if (this$authCode == null ? other$authCode != null : !this$authCode.equals(other$authCode)) {
            return false;
        }
        String this$qrCode = this.getQrCode();
        String other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) {
            return false;
        }
        String this$uri = this.getUri();
        String other$uri = other.getUri();
        if (this$uri == null ? other$uri != null : !this$uri.equals(other$uri)) {
            return false;
        }
        String this$requestId = this.getRequestId();
        String other$requestId = other.getRequestId();
        return !(this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinRegistrationUafResponse;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $command = this.getCommand();
        result = result * 59 + ($command == null ? 43 : $command.hashCode());
        String $resultCode = this.getResultCode();
        result = result * 59 + ($resultCode == null ? 43 : $resultCode.hashCode());
        String $resultMessage = this.getResultMessage();
        result = result * 59 + ($resultMessage == null ? 43 : $resultMessage.hashCode());
        String $resultEnMessage = this.getResultEnMessage();
        result = result * 59 + ($resultEnMessage == null ? 43 : $resultEnMessage.hashCode());
        String $authCode = this.getAuthCode();
        result = result * 59 + ($authCode == null ? 43 : $authCode.hashCode());
        String $qrCode = this.getQrCode();
        result = result * 59 + ($qrCode == null ? 43 : $qrCode.hashCode());
        String $uri = this.getUri();
        result = result * 59 + ($uri == null ? 43 : $uri.hashCode());
        String $requestId = this.getRequestId();
        result = result * 59 + ($requestId == null ? 43 : $requestId.hashCode());
        return result;
    }

    public String toString() {
        return "EEWinRegistrationUafResponse(command=" + this.getCommand() + ", resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ", resultEnMessage=" + this.getResultEnMessage() + ", authCode=" + this.getAuthCode() + ", qrCode=" + this.getQrCode() + ", uri=" + this.getUri() + ", requestId=" + this.getRequestId() + ")";
    }
}
