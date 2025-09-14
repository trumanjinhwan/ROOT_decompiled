/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model;

import java.io.Serializable;

public class EEWinTokenAuthorizationResponse
implements Serializable {
    private static final long serialVersionUID = -4792191248210927134L;
    private String command = "";
    private String resultCode = "";
    private String resultMessage = "";
    private String resultEnMessage = "";
    private String secureToken = "";
    private String tokenUpdateInterval = "";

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

    public String getSecureToken() {
        return this.secureToken;
    }

    public String getTokenUpdateInterval() {
        return this.tokenUpdateInterval;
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

    public void setSecureToken(String secureToken) {
        this.secureToken = secureToken;
    }

    public void setTokenUpdateInterval(String tokenUpdateInterval) {
        this.tokenUpdateInterval = tokenUpdateInterval;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinTokenAuthorizationResponse)) {
            return false;
        }
        EEWinTokenAuthorizationResponse other = (EEWinTokenAuthorizationResponse)o;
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
        String this$secureToken = this.getSecureToken();
        String other$secureToken = other.getSecureToken();
        if (this$secureToken == null ? other$secureToken != null : !this$secureToken.equals(other$secureToken)) {
            return false;
        }
        String this$tokenUpdateInterval = this.getTokenUpdateInterval();
        String other$tokenUpdateInterval = other.getTokenUpdateInterval();
        return !(this$tokenUpdateInterval == null ? other$tokenUpdateInterval != null : !this$tokenUpdateInterval.equals(other$tokenUpdateInterval));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinTokenAuthorizationResponse;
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
        String $secureToken = this.getSecureToken();
        result = result * 59 + ($secureToken == null ? 43 : $secureToken.hashCode());
        String $tokenUpdateInterval = this.getTokenUpdateInterval();
        result = result * 59 + ($tokenUpdateInterval == null ? 43 : $tokenUpdateInterval.hashCode());
        return result;
    }

    public String toString() {
        return "EEWinTokenAuthorizationResponse(command=" + this.getCommand() + ", resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ", resultEnMessage=" + this.getResultEnMessage() + ", secureToken=" + this.getSecureToken() + ", tokenUpdateInterval=" + this.getTokenUpdateInterval() + ")";
    }
}
