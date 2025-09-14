/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.pki.model;

public class OpenApiPkiAuthenticateRequest {
    public String challenge;
    public String response;

    public String getChallenge() {
        return this.challenge;
    }

    public String getResponse() {
        return this.response;
    }

    public void setChallenge(String challenge) {
        this.challenge = challenge;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiPkiAuthenticateRequest)) {
            return false;
        }
        OpenApiPkiAuthenticateRequest other = (OpenApiPkiAuthenticateRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$challenge = this.getChallenge();
        String other$challenge = other.getChallenge();
        if (this$challenge == null ? other$challenge != null : !this$challenge.equals(other$challenge)) {
            return false;
        }
        String this$response = this.getResponse();
        String other$response = other.getResponse();
        return !(this$response == null ? other$response != null : !this$response.equals(other$response));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiPkiAuthenticateRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $challenge = this.getChallenge();
        result = result * 59 + ($challenge == null ? 43 : $challenge.hashCode());
        String $response = this.getResponse();
        result = result * 59 + ($response == null ? 43 : $response.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiPkiAuthenticateRequest(challenge=" + this.getChallenge() + ", response=" + this.getResponse() + ")";
    }
}
