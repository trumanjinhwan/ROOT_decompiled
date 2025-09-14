/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.iat.model;

import java.util.List;

public class AuthType {
    private List<String> authenticationType;

    public List<String> getAuthenticationType() {
        return this.authenticationType;
    }

    public void setAuthenticationType(List<String> authenticationType) {
        this.authenticationType = authenticationType;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AuthType)) {
            return false;
        }
        AuthType other = (AuthType)o;
        if (!other.canEqual(this)) {
            return false;
        }
        List<String> this$authenticationType = this.getAuthenticationType();
        List<String> other$authenticationType = other.getAuthenticationType();
        return !(this$authenticationType == null ? other$authenticationType != null : !((Object)this$authenticationType).equals(other$authenticationType));
    }

    protected boolean canEqual(Object other) {
        return other instanceof AuthType;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        List<String> $authenticationType = this.getAuthenticationType();
        result = result * 59 + ($authenticationType == null ? 43 : ((Object)$authenticationType).hashCode());
        return result;
    }

    public String toString() {
        return "AuthType(authenticationType=" + this.getAuthenticationType() + ")";
    }
}
