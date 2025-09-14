/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model.authentication;

import java.io.Serializable;

public class EEWinGetUafRegResultRequest
implements Serializable {
    private static final long serialVersionUID = -8732894096040473111L;
    private String userId = "";
    private String requestId = "";

    public String getUserId() {
        return this.userId;
    }

    public String getRequestId() {
        return this.requestId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinGetUafRegResultRequest)) {
            return false;
        }
        EEWinGetUafRegResultRequest other = (EEWinGetUafRegResultRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        String this$requestId = this.getRequestId();
        String other$requestId = other.getRequestId();
        return !(this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinGetUafRegResultRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $requestId = this.getRequestId();
        result = result * 59 + ($requestId == null ? 43 : $requestId.hashCode());
        return result;
    }

    public String toString() {
        return "EEWinGetUafRegResultRequest(userId=" + this.getUserId() + ", requestId=" + this.getRequestId() + ")";
    }
}
