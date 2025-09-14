/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.idotp.model;

import java.io.Serializable;

public class IdOtpGenerateServerKeyResponseVO
implements Serializable {
    private static final long serialVersionUID = -3753223704770575300L;
    private String resultCode;
    private String resultMessage;
    private String serverKey;

    public String getResultCode() {
        return this.resultCode;
    }

    public String getResultMessage() {
        return this.resultMessage;
    }

    public String getServerKey() {
        return this.serverKey;
    }

    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public void setServerKey(String serverKey) {
        this.serverKey = serverKey;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof IdOtpGenerateServerKeyResponseVO)) {
            return false;
        }
        IdOtpGenerateServerKeyResponseVO other = (IdOtpGenerateServerKeyResponseVO)o;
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
        String this$serverKey = this.getServerKey();
        String other$serverKey = other.getServerKey();
        return !(this$serverKey == null ? other$serverKey != null : !this$serverKey.equals(other$serverKey));
    }

    protected boolean canEqual(Object other) {
        return other instanceof IdOtpGenerateServerKeyResponseVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $resultCode = this.getResultCode();
        result = result * 59 + ($resultCode == null ? 43 : $resultCode.hashCode());
        String $resultMessage = this.getResultMessage();
        result = result * 59 + ($resultMessage == null ? 43 : $resultMessage.hashCode());
        String $serverKey = this.getServerKey();
        result = result * 59 + ($serverKey == null ? 43 : $serverKey.hashCode());
        return result;
    }

    public String toString() {
        return "IdOtpGenerateServerKeyResponseVO(resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ", serverKey=" + this.getServerKey() + ")";
    }
}
