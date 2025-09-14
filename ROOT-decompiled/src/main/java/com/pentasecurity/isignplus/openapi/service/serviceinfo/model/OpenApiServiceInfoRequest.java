/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.service.serviceinfo.model;

public class OpenApiServiceInfoRequest {
    private String command;
    long serviceId;

    public String getCommand() {
        return this.command;
    }

    public long getServiceId() {
        return this.serviceId;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public void setServiceId(long serviceId) {
        this.serviceId = serviceId;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiServiceInfoRequest)) {
            return false;
        }
        OpenApiServiceInfoRequest other = (OpenApiServiceInfoRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$command = this.getCommand();
        String other$command = other.getCommand();
        if (this$command == null ? other$command != null : !this$command.equals(other$command)) {
            return false;
        }
        return this.getServiceId() == other.getServiceId();
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiServiceInfoRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $command = this.getCommand();
        result = result * 59 + ($command == null ? 43 : $command.hashCode());
        long $serviceId = this.getServiceId();
        result = result * 59 + (int)($serviceId >>> 32 ^ $serviceId);
        return result;
    }

    public String toString() {
        return "OpenApiServiceInfoRequest(command=" + this.getCommand() + ", serviceId=" + this.getServiceId() + ")";
    }
}
