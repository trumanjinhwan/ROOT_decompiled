/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model;

import com.pentasecurity.isignplus.openapi.model.EEWinAuthenticationResponse;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class EEWinAuthenticationListResponse
implements Serializable {
    private static final long serialVersionUID = 6040079763849272073L;
    private String command = "";
    private String resultCode = "";
    private String resultMessage = "";
    private String resultEnMessage = "";
    private List<EEWinAuthenticationResponse> authList = new ArrayList<EEWinAuthenticationResponse>();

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

    public List<EEWinAuthenticationResponse> getAuthList() {
        return this.authList;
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

    public void setAuthList(List<EEWinAuthenticationResponse> authList) {
        this.authList = authList;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinAuthenticationListResponse)) {
            return false;
        }
        EEWinAuthenticationListResponse other = (EEWinAuthenticationListResponse)o;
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
        List<EEWinAuthenticationResponse> this$authList = this.getAuthList();
        List<EEWinAuthenticationResponse> other$authList = other.getAuthList();
        return !(this$authList == null ? other$authList != null : !((Object)this$authList).equals(other$authList));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinAuthenticationListResponse;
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
        List<EEWinAuthenticationResponse> $authList = this.getAuthList();
        result = result * 59 + ($authList == null ? 43 : ((Object)$authList).hashCode());
        return result;
    }

    public String toString() {
        return "EEWinAuthenticationListResponse(command=" + this.getCommand() + ", resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ", resultEnMessage=" + this.getResultEnMessage() + ", authList=" + this.getAuthList() + ")";
    }
}
