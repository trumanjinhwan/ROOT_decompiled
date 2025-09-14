/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.pki.model;

import java.io.Serializable;

public class PkiInfoVO
implements Serializable {
    private static final long serialVersionUID = 4985211222153035239L;
    private long sid;
    private String dn;
    private String sn;

    public long getSid() {
        return this.sid;
    }

    public String getDn() {
        return this.dn;
    }

    public String getSn() {
        return this.sn;
    }

    public void setSid(long sid) {
        this.sid = sid;
    }

    public void setDn(String dn) {
        this.dn = dn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof PkiInfoVO)) {
            return false;
        }
        PkiInfoVO other = (PkiInfoVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getSid() != other.getSid()) {
            return false;
        }
        String this$dn = this.getDn();
        String other$dn = other.getDn();
        if (this$dn == null ? other$dn != null : !this$dn.equals(other$dn)) {
            return false;
        }
        String this$sn = this.getSn();
        String other$sn = other.getSn();
        return !(this$sn == null ? other$sn != null : !this$sn.equals(other$sn));
    }

    protected boolean canEqual(Object other) {
        return other instanceof PkiInfoVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        long $sid = this.getSid();
        result = result * 59 + (int)($sid >>> 32 ^ $sid);
        String $dn = this.getDn();
        result = result * 59 + ($dn == null ? 43 : $dn.hashCode());
        String $sn = this.getSn();
        result = result * 59 + ($sn == null ? 43 : $sn.hashCode());
        return result;
    }

    public String toString() {
        return "PkiInfoVO(sid=" + this.getSid() + ", dn=" + this.getDn() + ", sn=" + this.getSn() + ")";
    }
}
