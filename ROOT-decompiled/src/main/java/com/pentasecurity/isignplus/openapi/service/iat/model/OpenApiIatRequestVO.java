/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.service.iat.model;

public class OpenApiIatRequestVO {
    private String userId;
    private String authenticationType;
    private String requestId;
    private String otpNumber;
    private String authCode;
    private Long serviceId;
    private String clientIp;
    private String secureSessionId;
    private Long authenticationId;

    public String getUserId() {
        return this.userId;
    }

    public String getAuthenticationType() {
        return this.authenticationType;
    }

    public String getRequestId() {
        return this.requestId;
    }

    public String getOtpNumber() {
        return this.otpNumber;
    }

    public String getAuthCode() {
        return this.authCode;
    }

    public Long getServiceId() {
        return this.serviceId;
    }

    public String getClientIp() {
        return this.clientIp;
    }

    public String getSecureSessionId() {
        return this.secureSessionId;
    }

    public Long getAuthenticationId() {
        return this.authenticationId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setAuthenticationType(String authenticationType) {
        this.authenticationType = authenticationType;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public void setOtpNumber(String otpNumber) {
        this.otpNumber = otpNumber;
    }

    public void setAuthCode(String authCode) {
        this.authCode = authCode;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public void setSecureSessionId(String secureSessionId) {
        this.secureSessionId = secureSessionId;
    }

    public void setAuthenticationId(Long authenticationId) {
        this.authenticationId = authenticationId;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiIatRequestVO)) {
            return false;
        }
        OpenApiIatRequestVO other = (OpenApiIatRequestVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        String this$authenticationType = this.getAuthenticationType();
        String other$authenticationType = other.getAuthenticationType();
        if (this$authenticationType == null ? other$authenticationType != null : !this$authenticationType.equals(other$authenticationType)) {
            return false;
        }
        String this$requestId = this.getRequestId();
        String other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) {
            return false;
        }
        String this$otpNumber = this.getOtpNumber();
        String other$otpNumber = other.getOtpNumber();
        if (this$otpNumber == null ? other$otpNumber != null : !this$otpNumber.equals(other$otpNumber)) {
            return false;
        }
        String this$authCode = this.getAuthCode();
        String other$authCode = other.getAuthCode();
        if (this$authCode == null ? other$authCode != null : !this$authCode.equals(other$authCode)) {
            return false;
        }
        Long this$serviceId = this.getServiceId();
        Long other$serviceId = other.getServiceId();
        if (this$serviceId == null ? other$serviceId != null : !((Object)this$serviceId).equals(other$serviceId)) {
            return false;
        }
        String this$clientIp = this.getClientIp();
        String other$clientIp = other.getClientIp();
        if (this$clientIp == null ? other$clientIp != null : !this$clientIp.equals(other$clientIp)) {
            return false;
        }
        String this$secureSessionId = this.getSecureSessionId();
        String other$secureSessionId = other.getSecureSessionId();
        if (this$secureSessionId == null ? other$secureSessionId != null : !this$secureSessionId.equals(other$secureSessionId)) {
            return false;
        }
        Long this$authenticationId = this.getAuthenticationId();
        Long other$authenticationId = other.getAuthenticationId();
        return !(this$authenticationId == null ? other$authenticationId != null : !((Object)this$authenticationId).equals(other$authenticationId));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiIatRequestVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $authenticationType = this.getAuthenticationType();
        result = result * 59 + ($authenticationType == null ? 43 : $authenticationType.hashCode());
        String $requestId = this.getRequestId();
        result = result * 59 + ($requestId == null ? 43 : $requestId.hashCode());
        String $otpNumber = this.getOtpNumber();
        result = result * 59 + ($otpNumber == null ? 43 : $otpNumber.hashCode());
        String $authCode = this.getAuthCode();
        result = result * 59 + ($authCode == null ? 43 : $authCode.hashCode());
        Long $serviceId = this.getServiceId();
        result = result * 59 + ($serviceId == null ? 43 : ((Object)$serviceId).hashCode());
        String $clientIp = this.getClientIp();
        result = result * 59 + ($clientIp == null ? 43 : $clientIp.hashCode());
        String $secureSessionId = this.getSecureSessionId();
        result = result * 59 + ($secureSessionId == null ? 43 : $secureSessionId.hashCode());
        Long $authenticationId = this.getAuthenticationId();
        result = result * 59 + ($authenticationId == null ? 43 : ((Object)$authenticationId).hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiIatRequestVO(userId=" + this.getUserId() + ", authenticationType=" + this.getAuthenticationType() + ", requestId=" + this.getRequestId() + ", otpNumber=" + this.getOtpNumber() + ", authCode=" + this.getAuthCode() + ", serviceId=" + this.getServiceId() + ", clientIp=" + this.getClientIp() + ", secureSessionId=" + this.getSecureSessionId() + ", authenticationId=" + this.getAuthenticationId() + ")";
    }
}
