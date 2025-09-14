/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.iat.model;

import java.io.Serializable;

public class AuthenticationResultAthConfig
implements Serializable {
    private static final long serialVersionUID = 6499153277839765585L;
    private int authenticationResultCycle;
    private int authenticationResultCnt;

    public int getAuthenticationResultCycle() {
        return this.authenticationResultCycle;
    }

    public int getAuthenticationResultCnt() {
        return this.authenticationResultCnt;
    }

    public void setAuthenticationResultCycle(int authenticationResultCycle) {
        this.authenticationResultCycle = authenticationResultCycle;
    }

    public void setAuthenticationResultCnt(int authenticationResultCnt) {
        this.authenticationResultCnt = authenticationResultCnt;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AuthenticationResultAthConfig)) {
            return false;
        }
        AuthenticationResultAthConfig other = (AuthenticationResultAthConfig)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getAuthenticationResultCycle() != other.getAuthenticationResultCycle()) {
            return false;
        }
        return this.getAuthenticationResultCnt() == other.getAuthenticationResultCnt();
    }

    protected boolean canEqual(Object other) {
        return other instanceof AuthenticationResultAthConfig;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + this.getAuthenticationResultCycle();
        result = result * 59 + this.getAuthenticationResultCnt();
        return result;
    }

    public String toString() {
        return "AuthenticationResultAthConfig(authenticationResultCycle=" + this.getAuthenticationResultCycle() + ", authenticationResultCnt=" + this.getAuthenticationResultCnt() + ")";
    }
}
