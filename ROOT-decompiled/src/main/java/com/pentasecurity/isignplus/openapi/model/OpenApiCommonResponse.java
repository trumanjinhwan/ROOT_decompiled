/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model;

import java.io.Serializable;
import java.util.Map;

public class OpenApiCommonResponse
implements Serializable {
    private static final long serialVersionUID = 3320487473484672072L;
    private String command;
    private String resultCode;
    private String resultMessage = "";
    private String resultEnMessage = "";
    private Map<String, String> resultData;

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

    public Map<String, String> getResultData() {
        return this.resultData;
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

    public void setResultData(Map<String, String> resultData) {
        this.resultData = resultData;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiCommonResponse)) {
            return false;
        }
        OpenApiCommonResponse other = (OpenApiCommonResponse)o;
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
        Map<String, String> this$resultData = this.getResultData();
        Map<String, String> other$resultData = other.getResultData();
        return !(this$resultData == null ? other$resultData != null : !((Object)this$resultData).equals(other$resultData));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiCommonResponse;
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
        Map<String, String> $resultData = this.getResultData();
        result = result * 59 + ($resultData == null ? 43 : ((Object)$resultData).hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiCommonResponse(command=" + this.getCommand() + ", resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ", resultEnMessage=" + this.getResultEnMessage() + ", resultData=" + this.getResultData() + ")";
    }
}
