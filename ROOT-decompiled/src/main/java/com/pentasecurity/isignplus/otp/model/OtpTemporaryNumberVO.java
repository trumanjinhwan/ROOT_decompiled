/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.otp.model;

import java.io.Serializable;

public class OtpTemporaryNumberVO
implements Serializable {
    private static final long serialVersionUID = -256466412453632873L;
    private Long sid;
    private String temporaryMotpNumber;
    private String used;
    private int no;

    public Long getSid() {
        return this.sid;
    }

    public String getTemporaryMotpNumber() {
        return this.temporaryMotpNumber;
    }

    public String getUsed() {
        return this.used;
    }

    public int getNo() {
        return this.no;
    }

    public void setSid(Long sid) {
        this.sid = sid;
    }

    public void setTemporaryMotpNumber(String temporaryMotpNumber) {
        this.temporaryMotpNumber = temporaryMotpNumber;
    }

    public void setUsed(String used) {
        this.used = used;
    }

    public void setNo(int no) {
        this.no = no;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OtpTemporaryNumberVO)) {
            return false;
        }
        OtpTemporaryNumberVO other = (OtpTemporaryNumberVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$sid = this.getSid();
        Long other$sid = other.getSid();
        if (this$sid == null ? other$sid != null : !((Object)this$sid).equals(other$sid)) {
            return false;
        }
        String this$temporaryMotpNumber = this.getTemporaryMotpNumber();
        String other$temporaryMotpNumber = other.getTemporaryMotpNumber();
        if (this$temporaryMotpNumber == null ? other$temporaryMotpNumber != null : !this$temporaryMotpNumber.equals(other$temporaryMotpNumber)) {
            return false;
        }
        String this$used = this.getUsed();
        String other$used = other.getUsed();
        if (this$used == null ? other$used != null : !this$used.equals(other$used)) {
            return false;
        }
        return this.getNo() == other.getNo();
    }

    protected boolean canEqual(Object other) {
        return other instanceof OtpTemporaryNumberVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $sid = this.getSid();
        result = result * 59 + ($sid == null ? 43 : ((Object)$sid).hashCode());
        String $temporaryMotpNumber = this.getTemporaryMotpNumber();
        result = result * 59 + ($temporaryMotpNumber == null ? 43 : $temporaryMotpNumber.hashCode());
        String $used = this.getUsed();
        result = result * 59 + ($used == null ? 43 : $used.hashCode());
        result = result * 59 + this.getNo();
        return result;
    }

    public String toString() {
        return "OtpTemporaryNumberVO(sid=" + this.getSid() + ", temporaryMotpNumber=" + this.getTemporaryMotpNumber() + ", used=" + this.getUsed() + ", no=" + this.getNo() + ")";
    }
}
