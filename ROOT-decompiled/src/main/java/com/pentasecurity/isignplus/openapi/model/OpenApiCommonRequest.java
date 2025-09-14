/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model;

import java.io.Serializable;
import java.util.HashMap;

public class OpenApiCommonRequest
implements Serializable {
    private static final long serialVersionUID = -3891827757820350939L;
    private String command;
    private Long serviceId;
    private String secureSessionId;
    private String clientIp;
    private String secureToken;
    private HashMap<String, String> requestData;

    public String getCommand() {
        return this.command;
    }

    public Long getServiceId() {
        return this.serviceId;
    }

    public String getSecureSessionId() {
        return this.secureSessionId;
    }

    public String getClientIp() {
        return this.clientIp;
    }

    public String getSecureToken() {
        return this.secureToken;
    }

    public HashMap<String, String> getRequestData() {
        return this.requestData;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    public void setSecureSessionId(String secureSessionId) {
        this.secureSessionId = secureSessionId;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public void setSecureToken(String secureToken) {
        this.secureToken = secureToken;
    }

    public void setRequestData(HashMap<String, String> requestData) {
        this.requestData = requestData;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiCommonRequest)) {
            return false;
        }
        OpenApiCommonRequest other = (OpenApiCommonRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$command = this.getCommand();
        String other$command = other.getCommand();
        if (this$command == null ? other$command != null : !this$command.equals(other$command)) {
            return false;
        }
        Long this$serviceId = this.getServiceId();
        Long other$serviceId = other.getServiceId();
        if (this$serviceId == null ? other$serviceId != null : !((Object)this$serviceId).equals(other$serviceId)) {
            return false;
        }
        String this$secureSessionId = this.getSecureSessionId();
        String other$secureSessionId = other.getSecureSessionId();
        if (this$secureSessionId == null ? other$secureSessionId != null : !this$secureSessionId.equals(other$secureSessionId)) {
            return false;
        }
        String this$clientIp = this.getClientIp();
        String other$clientIp = other.getClientIp();
        if (this$clientIp == null ? other$clientIp != null : !this$clientIp.equals(other$clientIp)) {
            return false;
        }
        String this$secureToken = this.getSecureToken();
        String other$secureToken = other.getSecureToken();
        if (this$secureToken == null ? other$secureToken != null : !this$secureToken.equals(other$secureToken)) {
            return false;
        }
        HashMap<String, String> this$requestData = this.getRequestData();
        HashMap<String, String> other$requestData = other.getRequestData();
        return !(this$requestData == null ? other$requestData != null : !((Object)this$requestData).equals(other$requestData));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiCommonRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $command = this.getCommand();
        result = result * 59 + ($command == null ? 43 : $command.hashCode());
        Long $serviceId = this.getServiceId();
        result = result * 59 + ($serviceId == null ? 43 : ((Object)$serviceId).hashCode());
        String $secureSessionId = this.getSecureSessionId();
        result = result * 59 + ($secureSessionId == null ? 43 : $secureSessionId.hashCode());
        String $clientIp = this.getClientIp();
        result = result * 59 + ($clientIp == null ? 43 : $clientIp.hashCode());
        String $secureToken = this.getSecureToken();
        result = result * 59 + ($secureToken == null ? 43 : $secureToken.hashCode());
        HashMap<String, String> $requestData = this.getRequestData();
        result = result * 59 + ($requestData == null ? 43 : ((Object)$requestData).hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiCommonRequest(command=" + this.getCommand() + ", serviceId=" + this.getServiceId() + ", secureSessionId=" + this.getSecureSessionId() + ", clientIp=" + this.getClientIp() + ", secureToken=" + this.getSecureToken() + ", requestData=" + this.getRequestData() + ")";
    }
}
