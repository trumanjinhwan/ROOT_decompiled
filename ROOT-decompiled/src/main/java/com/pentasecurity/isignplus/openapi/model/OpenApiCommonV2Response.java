/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model;

import java.io.Serializable;

public class OpenApiCommonV2Response
implements Serializable {
    protected static final long serialVersionUID = 3320487473484672072L;
    protected String resultCode;
    protected String resultMessage;

    public String getResultCode() {
        return this.resultCode;
    }

    public String getResultMessage() {
        return this.resultMessage;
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
        if (!(o instanceof OpenApiCommonV2Response)) {
            return false;
        }
        OpenApiCommonV2Response other = (OpenApiCommonV2Response)o;
        if (!other.canEqual(this)) {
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
        return other instanceof OpenApiCommonV2Response;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $resultCode = this.getResultCode();
        result = result * 59 + ($resultCode == null ? 43 : $resultCode.hashCode());
        String $resultMessage = this.getResultMessage();
        result = result * 59 + ($resultMessage == null ? 43 : $resultMessage.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiCommonV2Response(resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ")";
    }
}
