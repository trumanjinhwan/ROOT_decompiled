/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 */
package com.pentasecurity.isignplus.openapi.v2.uaf.model;

import com.pentasecurity.isignplus.core.logger.model.LogCode;
import java.io.Serializable;

public class UafServerResult
implements Serializable {
    private String authCode;
    private String resultId;
    private String qrCode;
    private String uri;
    private String resultCode;
    private LogCode logCode;

    public String getAuthCode() {
        return this.authCode;
    }

    public String getResultId() {
        return this.resultId;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public String getUri() {
        return this.uri;
    }

    public String getResultCode() {
        return this.resultCode;
    }

    public LogCode getLogCode() {
        return this.logCode;
    }

    public void setAuthCode(String authCode) {
        this.authCode = authCode;
    }

    public void setResultId(String resultId) {
        this.resultId = resultId;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    public void setLogCode(LogCode logCode) {
        this.logCode = logCode;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof UafServerResult)) {
            return false;
        }
        UafServerResult other = (UafServerResult)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$authCode = this.getAuthCode();
        String other$authCode = other.getAuthCode();
        if (this$authCode == null ? other$authCode != null : !this$authCode.equals(other$authCode)) {
            return false;
        }
        String this$resultId = this.getResultId();
        String other$resultId = other.getResultId();
        if (this$resultId == null ? other$resultId != null : !this$resultId.equals(other$resultId)) {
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
        String this$resultCode = this.getResultCode();
        String other$resultCode = other.getResultCode();
        if (this$resultCode == null ? other$resultCode != null : !this$resultCode.equals(other$resultCode)) {
            return false;
        }
        LogCode this$logCode = this.getLogCode();
        LogCode other$logCode = other.getLogCode();
        return !(this$logCode == null ? other$logCode != null : !this$logCode.equals(other$logCode));
    }

    protected boolean canEqual(Object other) {
        return other instanceof UafServerResult;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $authCode = this.getAuthCode();
        result = result * 59 + ($authCode == null ? 43 : $authCode.hashCode());
        String $resultId = this.getResultId();
        result = result * 59 + ($resultId == null ? 43 : $resultId.hashCode());
        String $qrCode = this.getQrCode();
        result = result * 59 + ($qrCode == null ? 43 : $qrCode.hashCode());
        String $uri = this.getUri();
        result = result * 59 + ($uri == null ? 43 : $uri.hashCode());
        String $resultCode = this.getResultCode();
        result = result * 59 + ($resultCode == null ? 43 : $resultCode.hashCode());
        LogCode $logCode = this.getLogCode();
        result = result * 59 + ($logCode == null ? 43 : $logCode.hashCode());
        return result;
    }

    public String toString() {
        return "UafServerResult(authCode=" + this.getAuthCode() + ", resultId=" + this.getResultId() + ", qrCode=" + this.getQrCode() + ", uri=" + this.getUri() + ", resultCode=" + this.getResultCode() + ", logCode=" + this.getLogCode() + ")";
    }
}
