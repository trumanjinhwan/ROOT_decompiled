/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.v2.pki.model;

import com.pentasecurity.isignplus.openapi.model.OpenApiCommonV2Response;

public class OpenApiPkiChallengeResponse
extends OpenApiCommonV2Response {
    private String challenge;

    public String getChallenge() {
        return this.challenge;
    }

    public void setChallenge(String challenge) {
        this.challenge = challenge;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiPkiChallengeResponse)) {
            return false;
        }
        OpenApiPkiChallengeResponse other = (OpenApiPkiChallengeResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$challenge = this.getChallenge();
        String other$challenge = other.getChallenge();
        return !(this$challenge == null ? other$challenge != null : !this$challenge.equals(other$challenge));
    }

    @Override
    protected boolean canEqual(Object other) {
        return other instanceof OpenApiPkiChallengeResponse;
    }

    @Override
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $challenge = this.getChallenge();
        result = result * 59 + ($challenge == null ? 43 : $challenge.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OpenApiPkiChallengeResponse(challenge=" + this.getChallenge() + ")";
    }
}
