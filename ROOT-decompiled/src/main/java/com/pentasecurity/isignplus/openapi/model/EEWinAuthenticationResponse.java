/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model;

import java.io.Serializable;

public class EEWinAuthenticationResponse
implements Serializable {
    private static final long serialVersionUID = -8395362681048967563L;
    private String authenticationId;
    private String authenticationType;

    public String getAuthenticationId() {
        return this.authenticationId;
    }

    public String getAuthenticationType() {
        return this.authenticationType;
    }

    public void setAuthenticationId(String authenticationId) {
        this.authenticationId = authenticationId;
    }

    public void setAuthenticationType(String authenticationType) {
        this.authenticationType = authenticationType;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinAuthenticationResponse)) {
            return false;
        }
        EEWinAuthenticationResponse other = (EEWinAuthenticationResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$authenticationId = this.getAuthenticationId();
        String other$authenticationId = other.getAuthenticationId();
        if (this$authenticationId == null ? other$authenticationId != null : !this$authenticationId.equals(other$authenticationId)) {
            return false;
        }
        String this$authenticationType = this.getAuthenticationType();
        String other$authenticationType = other.getAuthenticationType();
        return !(this$authenticationType == null ? other$authenticationType != null : !this$authenticationType.equals(other$authenticationType));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinAuthenticationResponse;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $authenticationId = this.getAuthenticationId();
        result = result * 59 + ($authenticationId == null ? 43 : $authenticationId.hashCode());
        String $authenticationType = this.getAuthenticationType();
        result = result * 59 + ($authenticationType == null ? 43 : $authenticationType.hashCode());
        return result;
    }

    public String toString() {
        return "EEWinAuthenticationResponse(authenticationId=" + this.getAuthenticationId() + ", authenticationType=" + this.getAuthenticationType() + ")";
    }
}
