/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.password.model;

import java.io.Serializable;
import java.util.Date;

public class PasswordInfoVO
implements Serializable {
    private static final long serialVersionUID = 2500843897946189606L;
    private long sid;
    private Date lastChangeDate;
    private Date incorrectTime;
    private long isDefaultPwd;
    private long incorrectNum;
    private String lastChangePw;

    public long getSid() {
        return this.sid;
    }

    public Date getLastChangeDate() {
        return this.lastChangeDate;
    }

    public Date getIncorrectTime() {
        return this.incorrectTime;
    }

    public long getIsDefaultPwd() {
        return this.isDefaultPwd;
    }

    public long getIncorrectNum() {
        return this.incorrectNum;
    }

    public String getLastChangePw() {
        return this.lastChangePw;
    }

    public void setSid(long sid) {
        this.sid = sid;
    }

    public void setLastChangeDate(Date lastChangeDate) {
        this.lastChangeDate = lastChangeDate;
    }

    public void setIncorrectTime(Date incorrectTime) {
        this.incorrectTime = incorrectTime;
    }

    public void setIsDefaultPwd(long isDefaultPwd) {
        this.isDefaultPwd = isDefaultPwd;
    }

    public void setIncorrectNum(long incorrectNum) {
        this.incorrectNum = incorrectNum;
    }

    public void setLastChangePw(String lastChangePw) {
        this.lastChangePw = lastChangePw;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof PasswordInfoVO)) {
            return false;
        }
        PasswordInfoVO other = (PasswordInfoVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getSid() != other.getSid()) {
            return false;
        }
        Date this$lastChangeDate = this.getLastChangeDate();
        Date other$lastChangeDate = other.getLastChangeDate();
        if (this$lastChangeDate == null ? other$lastChangeDate != null : !((Object)this$lastChangeDate).equals(other$lastChangeDate)) {
            return false;
        }
        Date this$incorrectTime = this.getIncorrectTime();
        Date other$incorrectTime = other.getIncorrectTime();
        if (this$incorrectTime == null ? other$incorrectTime != null : !((Object)this$incorrectTime).equals(other$incorrectTime)) {
            return false;
        }
        if (this.getIsDefaultPwd() != other.getIsDefaultPwd()) {
            return false;
        }
        if (this.getIncorrectNum() != other.getIncorrectNum()) {
            return false;
        }
        String this$lastChangePw = this.getLastChangePw();
        String other$lastChangePw = other.getLastChangePw();
        return !(this$lastChangePw == null ? other$lastChangePw != null : !this$lastChangePw.equals(other$lastChangePw));
    }

    protected boolean canEqual(Object other) {
        return other instanceof PasswordInfoVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        long $sid = this.getSid();
        result = result * 59 + (int)($sid >>> 32 ^ $sid);
        Date $lastChangeDate = this.getLastChangeDate();
        result = result * 59 + ($lastChangeDate == null ? 43 : ((Object)$lastChangeDate).hashCode());
        Date $incorrectTime = this.getIncorrectTime();
        result = result * 59 + ($incorrectTime == null ? 43 : ((Object)$incorrectTime).hashCode());
        long $isDefaultPwd = this.getIsDefaultPwd();
        result = result * 59 + (int)($isDefaultPwd >>> 32 ^ $isDefaultPwd);
        long $incorrectNum = this.getIncorrectNum();
        result = result * 59 + (int)($incorrectNum >>> 32 ^ $incorrectNum);
        String $lastChangePw = this.getLastChangePw();
        result = result * 59 + ($lastChangePw == null ? 43 : $lastChangePw.hashCode());
        return result;
    }

    public String toString() {
        return "PasswordInfoVO(sid=" + this.getSid() + ", lastChangeDate=" + this.getLastChangeDate() + ", incorrectTime=" + this.getIncorrectTime() + ", isDefaultPwd=" + this.getIsDefaultPwd() + ", incorrectNum=" + this.getIncorrectNum() + ", lastChangePw=" + this.getLastChangePw() + ")";
    }
}
