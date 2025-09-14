/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.service.checkserver.model;

public class OpenApiCheckServerResponse {
    public String command;
    public String resultCode;
    public String resultMessage;

    public String getCommand() {
        return this.command;
    }

    public String getResultCode() {
        return this.resultCode;
    }

    public String getResultMessage() {
        return this.resultMessage;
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

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiCheckServerResponse)) {
            return false;
        }
        OpenApiCheckServerResponse other = (OpenApiCheckServerResponse)o;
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
        return !(this$resultMessage == null ? other$resultMessage != null : !this$resultMessage.equals(other$resultMessage));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiCheckServerResponse;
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
        return result;
    }

    public String toString() {
        return "OpenApiCheckServerResponse(command=" + this.getCommand() + ", resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ")";
    }
}
