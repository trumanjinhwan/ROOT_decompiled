/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.uaf.model;

import java.io.Serializable;
import java.util.Date;

public class UafPushCodeVO
implements Serializable {
    private static final long serialVersionUID = -8217346555822059450L;
    private String requestId;
    private String userId;
    private String code;
    private Date createDttm;

    public String getRequestId() {
        return this.requestId;
    }

    public String getUserId() {
        return this.userId;
    }

    public String getCode() {
        return this.code;
    }

    public Date getCreateDttm() {
        return this.createDttm;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setCreateDttm(Date createDttm) {
        this.createDttm = createDttm;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof UafPushCodeVO)) {
            return false;
        }
        UafPushCodeVO other = (UafPushCodeVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$requestId = this.getRequestId();
        String other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        String this$code = this.getCode();
        String other$code = other.getCode();
        if (this$code == null ? other$code != null : !this$code.equals(other$code)) {
            return false;
        }
        Date this$createDttm = this.getCreateDttm();
        Date other$createDttm = other.getCreateDttm();
        return !(this$createDttm == null ? other$createDttm != null : !((Object)this$createDttm).equals(other$createDttm));
    }

    protected boolean canEqual(Object other) {
        return other instanceof UafPushCodeVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $requestId = this.getRequestId();
        result = result * 59 + ($requestId == null ? 43 : $requestId.hashCode());
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $code = this.getCode();
        result = result * 59 + ($code == null ? 43 : $code.hashCode());
        Date $createDttm = this.getCreateDttm();
        result = result * 59 + ($createDttm == null ? 43 : ((Object)$createDttm).hashCode());
        return result;
    }

    public String toString() {
        return "UafPushCodeVO(requestId=" + this.getRequestId() + ", userId=" + this.getUserId() + ", code=" + this.getCode() + ", createDttm=" + this.getCreateDttm() + ")";
    }
}
