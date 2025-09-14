/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.idpw.model;

public class OpenApiIdpwAuthenticateRequest {
    private String issacwebdata;

    public String getIssacwebdata() {
        return this.issacwebdata;
    }

    public void setIssacwebdata(String issacwebdata) {
        this.issacwebdata = issacwebdata;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiIdpwAuthenticateRequest)) {
            return false;
        }
        OpenApiIdpwAuthenticateRequest other = (OpenApiIdpwAuthenticateRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$issacwebdata = this.getIssacwebdata();
        String other$issacwebdata = other.getIssacwebdata();
        return !(this$issacwebdata == null ? other$issacwebdata != null : !this$issacwebdata.equals(other$issacwebdata));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiIdpwAuthenticateRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $issacwebdata = this.getIssacwebdata();
        result = result * 59 + ($issacwebdata == null ? 43 : $issacwebdata.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiIdpwAuthenticateRequest(issacwebdata=" + this.getIssacwebdata() + ")";
    }
}
