/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.otp.model;

import java.io.Serializable;
import java.util.Date;

public class OtpInfoVO
implements Serializable {
    private static final long serialVersionUID = 8446230679020756708L;
    private long sid;
    private String motpKey;
    private String id;
    private Date inCorrectTime;
    private int inCorrectNum;
    private long lastVerified;
    private int isDefaultOtp;

    public long getSid() {
        return this.sid;
    }

    public String getMotpKey() {
        return this.motpKey;
    }

    public String getId() {
        return this.id;
    }

    public Date getInCorrectTime() {
        return this.inCorrectTime;
    }

    public int getInCorrectNum() {
        return this.inCorrectNum;
    }

    public long getLastVerified() {
        return this.lastVerified;
    }

    public int getIsDefaultOtp() {
        return this.isDefaultOtp;
    }

    public void setSid(long sid) {
        this.sid = sid;
    }

    public void setMotpKey(String motpKey) {
        this.motpKey = motpKey;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setInCorrectTime(Date inCorrectTime) {
        this.inCorrectTime = inCorrectTime;
    }

    public void setInCorrectNum(int inCorrectNum) {
        this.inCorrectNum = inCorrectNum;
    }

    public void setLastVerified(long lastVerified) {
        this.lastVerified = lastVerified;
    }

    public void setIsDefaultOtp(int isDefaultOtp) {
        this.isDefaultOtp = isDefaultOtp;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OtpInfoVO)) {
            return false;
        }
        OtpInfoVO other = (OtpInfoVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getSid() != other.getSid()) {
            return false;
        }
        String this$motpKey = this.getMotpKey();
        String other$motpKey = other.getMotpKey();
        if (this$motpKey == null ? other$motpKey != null : !this$motpKey.equals(other$motpKey)) {
            return false;
        }
        String this$id = this.getId();
        String other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) {
            return false;
        }
        Date this$inCorrectTime = this.getInCorrectTime();
        Date other$inCorrectTime = other.getInCorrectTime();
        if (this$inCorrectTime == null ? other$inCorrectTime != null : !((Object)this$inCorrectTime).equals(other$inCorrectTime)) {
            return false;
        }
        if (this.getInCorrectNum() != other.getInCorrectNum()) {
            return false;
        }
        if (this.getLastVerified() != other.getLastVerified()) {
            return false;
        }
        return this.getIsDefaultOtp() == other.getIsDefaultOtp();
    }

    protected boolean canEqual(Object other) {
        return other instanceof OtpInfoVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        long $sid = this.getSid();
        result = result * 59 + (int)($sid >>> 32 ^ $sid);
        String $motpKey = this.getMotpKey();
        result = result * 59 + ($motpKey == null ? 43 : $motpKey.hashCode());
        String $id = this.getId();
        result = result * 59 + ($id == null ? 43 : $id.hashCode());
        Date $inCorrectTime = this.getInCorrectTime();
        result = result * 59 + ($inCorrectTime == null ? 43 : ((Object)$inCorrectTime).hashCode());
        result = result * 59 + this.getInCorrectNum();
        long $lastVerified = this.getLastVerified();
        result = result * 59 + (int)($lastVerified >>> 32 ^ $lastVerified);
        result = result * 59 + this.getIsDefaultOtp();
        return result;
    }

    public String toString() {
        return "OtpInfoVO(sid=" + this.getSid() + ", motpKey=" + this.getMotpKey() + ", id=" + this.getId() + ", inCorrectTime=" + this.getInCorrectTime() + ", inCorrectNum=" + this.getInCorrectNum() + ", lastVerified=" + this.getLastVerified() + ", isDefaultOtp=" + this.getIsDefaultOtp() + ")";
    }
}
