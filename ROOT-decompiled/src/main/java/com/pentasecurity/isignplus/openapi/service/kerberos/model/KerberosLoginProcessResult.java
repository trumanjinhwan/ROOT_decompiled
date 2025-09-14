/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.service.kerberos.model;

public class KerberosLoginProcessResult {
    private String resultCode;
    private String resultMessage;
    private String secureToken;
    private String secureSessionId;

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

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof KerberosLoginProcessResult)) {
            return false;
        }
        KerberosLoginProcessResult other = (KerberosLoginProcessResult)o;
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
        return !(this$secureSessionId == null ? other$secureSessionId != null : !this$secureSessionId.equals(other$secureSessionId));
    }

    protected boolean canEqual(Object other) {
        return other instanceof KerberosLoginProcessResult;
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
        return result;
    }

    public String toString() {
        return "KerberosLoginProcessResult(resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ", secureToken=" + this.getSecureToken() + ", secureSessionId=" + this.getSecureSessionId() + ")";
    }
}
