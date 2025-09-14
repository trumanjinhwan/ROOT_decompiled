/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.iat.model;

import java.util.List;

public class IatCommonRequestVO {
    private String serviceId;
    private String serviceUserId;
    private String requestId;
    private Boolean sendPushMessage;
    private List<String> authenticationType;
    private String otpNumber;

    public String getServiceId() {
        return this.serviceId;
    }

    public String getServiceUserId() {
        return this.serviceUserId;
    }

    public String getRequestId() {
        return this.requestId;
    }

    public Boolean getSendPushMessage() {
        return this.sendPushMessage;
    }

    public List<String> getAuthenticationType() {
        return this.authenticationType;
    }

    public String getOtpNumber() {
        return this.otpNumber;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
    }

    public void setServiceUserId(String serviceUserId) {
        this.serviceUserId = serviceUserId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public void setSendPushMessage(Boolean sendPushMessage) {
        this.sendPushMessage = sendPushMessage;
    }

    public void setAuthenticationType(List<String> authenticationType) {
        this.authenticationType = authenticationType;
    }

    public void setOtpNumber(String otpNumber) {
        this.otpNumber = otpNumber;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof IatCommonRequestVO)) {
            return false;
        }
        IatCommonRequestVO other = (IatCommonRequestVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$serviceId = this.getServiceId();
        String other$serviceId = other.getServiceId();
        if (this$serviceId == null ? other$serviceId != null : !this$serviceId.equals(other$serviceId)) {
            return false;
        }
        String this$serviceUserId = this.getServiceUserId();
        String other$serviceUserId = other.getServiceUserId();
        if (this$serviceUserId == null ? other$serviceUserId != null : !this$serviceUserId.equals(other$serviceUserId)) {
            return false;
        }
        String this$requestId = this.getRequestId();
        String other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) {
            return false;
        }
        Boolean this$sendPushMessage = this.getSendPushMessage();
        Boolean other$sendPushMessage = other.getSendPushMessage();
        if (this$sendPushMessage == null ? other$sendPushMessage != null : !((Object)this$sendPushMessage).equals(other$sendPushMessage)) {
            return false;
        }
        List<String> this$authenticationType = this.getAuthenticationType();
        List<String> other$authenticationType = other.getAuthenticationType();
        if (this$authenticationType == null ? other$authenticationType != null : !((Object)this$authenticationType).equals(other$authenticationType)) {
            return false;
        }
        String this$otpNumber = this.getOtpNumber();
        String other$otpNumber = other.getOtpNumber();
        return !(this$otpNumber == null ? other$otpNumber != null : !this$otpNumber.equals(other$otpNumber));
    }

    protected boolean canEqual(Object other) {
        return other instanceof IatCommonRequestVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $serviceId = this.getServiceId();
        result = result * 59 + ($serviceId == null ? 43 : $serviceId.hashCode());
        String $serviceUserId = this.getServiceUserId();
        result = result * 59 + ($serviceUserId == null ? 43 : $serviceUserId.hashCode());
        String $requestId = this.getRequestId();
        result = result * 59 + ($requestId == null ? 43 : $requestId.hashCode());
        Boolean $sendPushMessage = this.getSendPushMessage();
        result = result * 59 + ($sendPushMessage == null ? 43 : ((Object)$sendPushMessage).hashCode());
        List<String> $authenticationType = this.getAuthenticationType();
        result = result * 59 + ($authenticationType == null ? 43 : ((Object)$authenticationType).hashCode());
        String $otpNumber = this.getOtpNumber();
        result = result * 59 + ($otpNumber == null ? 43 : $otpNumber.hashCode());
        return result;
    }

    public String toString() {
        return "IatCommonRequestVO(serviceId=" + this.getServiceId() + ", serviceUserId=" + this.getServiceUserId() + ", requestId=" + this.getRequestId() + ", sendPushMessage=" + this.getSendPushMessage() + ", authenticationType=" + this.getAuthenticationType() + ", otpNumber=" + this.getOtpNumber() + ")";
    }
}
