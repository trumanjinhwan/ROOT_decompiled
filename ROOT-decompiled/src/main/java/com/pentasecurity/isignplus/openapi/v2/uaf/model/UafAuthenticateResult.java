/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 */
package com.pentasecurity.isignplus.openapi.v2.uaf.model;

import com.pentasecurity.isignplus.core.logger.model.LogCode;
import java.io.Serializable;

public class UafAuthenticateResult
implements Serializable {
    private String resultCode;
    private String resultMessage;
    private String resultId;
    private String qrCode;
    private String authenticationCode;
    private String userName;
    private LogCode logCode;
    private String logDetail;

    public String getResultCode() {
        return this.resultCode;
    }

    public String getResultMessage() {
        return this.resultMessage;
    }

    public String getResultId() {
        return this.resultId;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public String getAuthenticationCode() {
        return this.authenticationCode;
    }

    public String getUserName() {
        return this.userName;
    }

    public LogCode getLogCode() {
        return this.logCode;
    }

    public String getLogDetail() {
        return this.logDetail;
    }

    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public void setResultId(String resultId) {
        this.resultId = resultId;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public void setAuthenticationCode(String authenticationCode) {
        this.authenticationCode = authenticationCode;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setLogCode(LogCode logCode) {
        this.logCode = logCode;
    }

    public void setLogDetail(String logDetail) {
        this.logDetail = logDetail;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof UafAuthenticateResult)) {
            return false;
        }
        UafAuthenticateResult other = (UafAuthenticateResult)o;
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
        String this$authenticationCode = this.getAuthenticationCode();
        String other$authenticationCode = other.getAuthenticationCode();
        if (this$authenticationCode == null ? other$authenticationCode != null : !this$authenticationCode.equals(other$authenticationCode)) {
            return false;
        }
        String this$userName = this.getUserName();
        String other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) {
            return false;
        }
        LogCode this$logCode = this.getLogCode();
        LogCode other$logCode = other.getLogCode();
        if (this$logCode == null ? other$logCode != null : !this$logCode.equals(other$logCode)) {
            return false;
        }
        String this$logDetail = this.getLogDetail();
        String other$logDetail = other.getLogDetail();
        return !(this$logDetail == null ? other$logDetail != null : !this$logDetail.equals(other$logDetail));
    }

    protected boolean canEqual(Object other) {
        return other instanceof UafAuthenticateResult;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $resultCode = this.getResultCode();
        result = result * 59 + ($resultCode == null ? 43 : $resultCode.hashCode());
        String $resultMessage = this.getResultMessage();
        result = result * 59 + ($resultMessage == null ? 43 : $resultMessage.hashCode());
        String $resultId = this.getResultId();
        result = result * 59 + ($resultId == null ? 43 : $resultId.hashCode());
        String $qrCode = this.getQrCode();
        result = result * 59 + ($qrCode == null ? 43 : $qrCode.hashCode());
        String $authenticationCode = this.getAuthenticationCode();
        result = result * 59 + ($authenticationCode == null ? 43 : $authenticationCode.hashCode());
        String $userName = this.getUserName();
        result = result * 59 + ($userName == null ? 43 : $userName.hashCode());
        LogCode $logCode = this.getLogCode();
        result = result * 59 + ($logCode == null ? 43 : $logCode.hashCode());
        String $logDetail = this.getLogDetail();
        result = result * 59 + ($logDetail == null ? 43 : $logDetail.hashCode());
        return result;
    }

    public String toString() {
        return "UafAuthenticateResult(resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ", resultId=" + this.getResultId() + ", qrCode=" + this.getQrCode() + ", authenticationCode=" + this.getAuthenticationCode() + ", userName=" + this.getUserName() + ", logCode=" + this.getLogCode() + ", logDetail=" + this.getLogDetail() + ")";
    }
}
