/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.otp.model;

import java.io.Serializable;

public class TemporaryOtpNumberResponseVO
implements Serializable {
    private static final long serialVersionUID = -1462490036181875408L;
    private String resultCode;
    private String resultMessage;
    private String tempOtpNumber;
    private int tempOtpNumberCnt;

    public String getResultCode() {
        return this.resultCode;
    }

    public String getResultMessage() {
        return this.resultMessage;
    }

    public String getTempOtpNumber() {
        return this.tempOtpNumber;
    }

    public int getTempOtpNumberCnt() {
        return this.tempOtpNumberCnt;
    }

    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public void setTempOtpNumber(String tempOtpNumber) {
        this.tempOtpNumber = tempOtpNumber;
    }

    public void setTempOtpNumberCnt(int tempOtpNumberCnt) {
        this.tempOtpNumberCnt = tempOtpNumberCnt;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof TemporaryOtpNumberResponseVO)) {
            return false;
        }
        TemporaryOtpNumberResponseVO other = (TemporaryOtpNumberResponseVO)o;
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
        String this$tempOtpNumber = this.getTempOtpNumber();
        String other$tempOtpNumber = other.getTempOtpNumber();
        if (this$tempOtpNumber == null ? other$tempOtpNumber != null : !this$tempOtpNumber.equals(other$tempOtpNumber)) {
            return false;
        }
        return this.getTempOtpNumberCnt() == other.getTempOtpNumberCnt();
    }

    protected boolean canEqual(Object other) {
        return other instanceof TemporaryOtpNumberResponseVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $resultCode = this.getResultCode();
        result = result * 59 + ($resultCode == null ? 43 : $resultCode.hashCode());
        String $resultMessage = this.getResultMessage();
        result = result * 59 + ($resultMessage == null ? 43 : $resultMessage.hashCode());
        String $tempOtpNumber = this.getTempOtpNumber();
        result = result * 59 + ($tempOtpNumber == null ? 43 : $tempOtpNumber.hashCode());
        result = result * 59 + this.getTempOtpNumberCnt();
        return result;
    }

    public String toString() {
        return "TemporaryOtpNumberResponseVO(resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ", tempOtpNumber=" + this.getTempOtpNumber() + ", tempOtpNumberCnt=" + this.getTempOtpNumberCnt() + ")";
    }
}
