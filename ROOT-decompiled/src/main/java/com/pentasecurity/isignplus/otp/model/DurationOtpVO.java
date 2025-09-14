/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.otp.model;

import java.io.Serializable;
import java.util.Date;

public class DurationOtpVO
implements Serializable {
    private static final long serialVersionUID = -256466412453632873L;
    private Long sid;
    private String DurationOtp;
    private Date lastVerifyTime;
    private Date effectiveTime;

    public Long getSid() {
        return this.sid;
    }

    public String getDurationOtp() {
        return this.DurationOtp;
    }

    public Date getLastVerifyTime() {
        return this.lastVerifyTime;
    }

    public Date getEffectiveTime() {
        return this.effectiveTime;
    }

    public void setSid(Long sid) {
        this.sid = sid;
    }

    public void setDurationOtp(String DurationOtp) {
        this.DurationOtp = DurationOtp;
    }

    public void setLastVerifyTime(Date lastVerifyTime) {
        this.lastVerifyTime = lastVerifyTime;
    }

    public void setEffectiveTime(Date effectiveTime) {
        this.effectiveTime = effectiveTime;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof DurationOtpVO)) {
            return false;
        }
        DurationOtpVO other = (DurationOtpVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$sid = this.getSid();
        Long other$sid = other.getSid();
        if (this$sid == null ? other$sid != null : !((Object)this$sid).equals(other$sid)) {
            return false;
        }
        String this$DurationOtp = this.getDurationOtp();
        String other$DurationOtp = other.getDurationOtp();
        if (this$DurationOtp == null ? other$DurationOtp != null : !this$DurationOtp.equals(other$DurationOtp)) {
            return false;
        }
        Date this$lastVerifyTime = this.getLastVerifyTime();
        Date other$lastVerifyTime = other.getLastVerifyTime();
        if (this$lastVerifyTime == null ? other$lastVerifyTime != null : !((Object)this$lastVerifyTime).equals(other$lastVerifyTime)) {
            return false;
        }
        Date this$effectiveTime = this.getEffectiveTime();
        Date other$effectiveTime = other.getEffectiveTime();
        return !(this$effectiveTime == null ? other$effectiveTime != null : !((Object)this$effectiveTime).equals(other$effectiveTime));
    }

    protected boolean canEqual(Object other) {
        return other instanceof DurationOtpVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $sid = this.getSid();
        result = result * 59 + ($sid == null ? 43 : ((Object)$sid).hashCode());
        String $DurationOtp = this.getDurationOtp();
        result = result * 59 + ($DurationOtp == null ? 43 : $DurationOtp.hashCode());
        Date $lastVerifyTime = this.getLastVerifyTime();
        result = result * 59 + ($lastVerifyTime == null ? 43 : ((Object)$lastVerifyTime).hashCode());
        Date $effectiveTime = this.getEffectiveTime();
        result = result * 59 + ($effectiveTime == null ? 43 : ((Object)$effectiveTime).hashCode());
        return result;
    }

    public String toString() {
        return "DurationOtpVO(sid=" + this.getSid() + ", DurationOtp=" + this.getDurationOtp() + ", lastVerifyTime=" + this.getLastVerifyTime() + ", effectiveTime=" + this.getEffectiveTime() + ")";
    }
}
