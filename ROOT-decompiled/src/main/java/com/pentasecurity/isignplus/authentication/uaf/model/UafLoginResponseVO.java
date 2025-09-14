/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.uaf.model;

import java.io.Serializable;

public class UafLoginResponseVO
implements Serializable {
    private static final long serialVersionUID = -4647057827379504737L;
    private String resultCode;
    private String resultMessage;
    private String secureToken;
    private String secureSessionId;
    private String returnUrl;
    private String isToken;

    public String getResultCode() {
        return this.resultCode;
    }

    public String getResultMessage() {
        return this.resultMessage;
    }

    public String getSecureToken() {
        return this.secureToken;
    }

    public String getSecureSessionId() {
        return this.secureSessionId;
    }

    public String getReturnUrl() {
        return this.returnUrl;
    }

    public String getIsToken() {
        return this.isToken;
    }

    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public void setSecureToken(String secureToken) {
        this.secureToken = secureToken;
    }

    public void setSecureSessionId(String secureSessionId) {
        this.secureSessionId = secureSessionId;
    }

    public void setReturnUrl(String returnUrl) {
        this.returnUrl = returnUrl;
    }

    public void setIsToken(String isToken) {
        this.isToken = isToken;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof UafLoginResponseVO)) {
            return false;
        }
        UafLoginResponseVO other = (UafLoginResponseVO)o;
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
        String this$secureToken = this.getSecureToken();
        String other$secureToken = other.getSecureToken();
        if (this$secureToken == null ? other$secureToken != null : !this$secureToken.equals(other$secureToken)) {
            return false;
        }
        String this$secureSessionId = this.getSecureSessionId();
        String other$secureSessionId = other.getSecureSessionId();
        if (this$secureSessionId == null ? other$secureSessionId != null : !this$secureSessionId.equals(other$secureSessionId)) {
            return false;
        }
        String this$returnUrl = this.getReturnUrl();
        String other$returnUrl = other.getReturnUrl();
        if (this$returnUrl == null ? other$returnUrl != null : !this$returnUrl.equals(other$returnUrl)) {
            return false;
        }
        String this$isToken = this.getIsToken();
        String other$isToken = other.getIsToken();
        return !(this$isToken == null ? other$isToken != null : !this$isToken.equals(other$isToken));
    }

    protected boolean canEqual(Object other) {
        return other instanceof UafLoginResponseVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $resultCode = this.getResultCode();
        result = result * 59 + ($resultCode == null ? 43 : $resultCode.hashCode());
        String $resultMessage = this.getResultMessage();
        result = result * 59 + ($resultMessage == null ? 43 : $resultMessage.hashCode());
        String $secureToken = this.getSecureToken();
        result = result * 59 + ($secureToken == null ? 43 : $secureToken.hashCode());
        String $secureSessionId = this.getSecureSessionId();
        result = result * 59 + ($secureSessionId == null ? 43 : $secureSessionId.hashCode());
        String $returnUrl = this.getReturnUrl();
        result = result * 59 + ($returnUrl == null ? 43 : $returnUrl.hashCode());
        String $isToken = this.getIsToken();
        result = result * 59 + ($isToken == null ? 43 : $isToken.hashCode());
        return result;
    }

    public String toString() {
        return "UafLoginResponseVO(resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ", secureToken=" + this.getSecureToken() + ", secureSessionId=" + this.getSecureSessionId() + ", returnUrl=" + this.getReturnUrl() + ", isToken=" + this.getIsToken() + ")";
    }
}
