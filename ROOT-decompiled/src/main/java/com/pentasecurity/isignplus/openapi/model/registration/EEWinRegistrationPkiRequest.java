/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.model.registration;

import java.io.Serializable;

public class EEWinRegistrationPkiRequest
implements Serializable {
    private static final long serialVersionUID = -524212831114542494L;
    private String challenge = "";
    private String response = "";
    private String userId = "";
    private String userPw = "";

    public String getChallenge() {
        return this.challenge;
    }

    public String getResponse() {
        return this.response;
    }

    public String getUserId() {
        return this.userId;
    }

    public String getUserPw() {
        return this.userPw;
    }

    public void setChallenge(String challenge) {
        this.challenge = challenge;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUserPw(String userPw) {
        this.userPw = userPw;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EEWinRegistrationPkiRequest)) {
            return false;
        }
        EEWinRegistrationPkiRequest other = (EEWinRegistrationPkiRequest)o;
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
        if (this$response == null ? other$response != null : !this$response.equals(other$response)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        String this$userPw = this.getUserPw();
        String other$userPw = other.getUserPw();
        return !(this$userPw == null ? other$userPw != null : !this$userPw.equals(other$userPw));
    }

    protected boolean canEqual(Object other) {
        return other instanceof EEWinRegistrationPkiRequest;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $challenge = this.getChallenge();
        result = result * 59 + ($challenge == null ? 43 : $challenge.hashCode());
        String $response = this.getResponse();
        result = result * 59 + ($response == null ? 43 : $response.hashCode());
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $userPw = this.getUserPw();
        result = result * 59 + ($userPw == null ? 43 : $userPw.hashCode());
        return result;
    }

    public String toString() {
        return "EEWinRegistrationPkiRequest(challenge=" + this.getChallenge() + ", response=" + this.getResponse() + ", userId=" + this.getUserId() + ", userPw=" + this.getUserPw() + ")";
    }
}
