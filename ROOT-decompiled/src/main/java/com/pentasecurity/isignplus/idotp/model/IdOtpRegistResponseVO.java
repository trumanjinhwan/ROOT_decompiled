/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.idotp.model;

import java.io.Serializable;

public class IdOtpRegistResponseVO
implements Serializable {
    private static final long serialVersionUID = 9008722851425106755L;
    private String resultCode;
    private String resultMessage;
    private String returnUrl;

    public String getResultCode() {
        return this.resultCode;
    }

    public String getResultMessage() {
        return this.resultMessage;
    }

    public String getReturnUrl() {
        return this.returnUrl;
    }

    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public void setReturnUrl(String returnUrl) {
        this.returnUrl = returnUrl;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof IdOtpRegistResponseVO)) {
            return false;
        }
        IdOtpRegistResponseVO other = (IdOtpRegistResponseVO)o;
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
        if (this$resultMessage == null ? other$resultMessage != null : !this$resultMessage.equals(other$resultMessage)) {
            return false;
        }
        String this$returnUrl = this.getReturnUrl();
        String other$returnUrl = other.getReturnUrl();
        return !(this$returnUrl == null ? other$returnUrl != null : !this$returnUrl.equals(other$returnUrl));
    }

    protected boolean canEqual(Object other) {
        return other instanceof IdOtpRegistResponseVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $resultCode = this.getResultCode();
        result = result * 59 + ($resultCode == null ? 43 : $resultCode.hashCode());
        String $resultMessage = this.getResultMessage();
        result = result * 59 + ($resultMessage == null ? 43 : $resultMessage.hashCode());
        String $returnUrl = this.getReturnUrl();
        result = result * 59 + ($returnUrl == null ? 43 : $returnUrl.hashCode());
        return result;
    }

    public String toString() {
        return "IdOtpRegistResponseVO(resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ", returnUrl=" + this.getReturnUrl() + ")";
    }
}
