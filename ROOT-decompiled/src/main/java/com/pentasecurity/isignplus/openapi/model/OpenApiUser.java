/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.validation.constraints.NotNull
 */
package com.pentasecurity.isignplus.openapi.model;

import java.io.Serializable;
import javax.validation.constraints.NotNull;

public class OpenApiUser
implements Serializable {
    private static final long serialVersionUID = 8616339533969771041L;
    private Long sid;
    @NotNull
    private String apiKey;
    @NotNull
    private String apiSecretkey;
    @NotNull
    private String apiEmail;

    public Long getSid() {
        return this.sid;
    }

    public String getApiKey() {
        return this.apiKey;
    }

    public String getApiSecretkey() {
        return this.apiSecretkey;
    }

    public String getApiEmail() {
        return this.apiEmail;
    }

    public void setSid(Long sid) {
        this.sid = sid;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public void setApiSecretkey(String apiSecretkey) {
        this.apiSecretkey = apiSecretkey;
    }

    public void setApiEmail(String apiEmail) {
        this.apiEmail = apiEmail;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OpenApiUser)) {
            return false;
        }
        OpenApiUser other = (OpenApiUser)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$sid = this.getSid();
        Long other$sid = other.getSid();
        if (this$sid == null ? other$sid != null : !((Object)this$sid).equals(other$sid)) {
            return false;
        }
        String this$apiKey = this.getApiKey();
        String other$apiKey = other.getApiKey();
        if (this$apiKey == null ? other$apiKey != null : !this$apiKey.equals(other$apiKey)) {
            return false;
        }
        String this$apiSecretkey = this.getApiSecretkey();
        String other$apiSecretkey = other.getApiSecretkey();
        if (this$apiSecretkey == null ? other$apiSecretkey != null : !this$apiSecretkey.equals(other$apiSecretkey)) {
            return false;
        }
        String this$apiEmail = this.getApiEmail();
        String other$apiEmail = other.getApiEmail();
        return !(this$apiEmail == null ? other$apiEmail != null : !this$apiEmail.equals(other$apiEmail));
    }

    protected boolean canEqual(Object other) {
        return other instanceof OpenApiUser;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $sid = this.getSid();
        result = result * 59 + ($sid == null ? 43 : ((Object)$sid).hashCode());
        String $apiKey = this.getApiKey();
        result = result * 59 + ($apiKey == null ? 43 : $apiKey.hashCode());
        String $apiSecretkey = this.getApiSecretkey();
        result = result * 59 + ($apiSecretkey == null ? 43 : $apiSecretkey.hashCode());
        String $apiEmail = this.getApiEmail();
        result = result * 59 + ($apiEmail == null ? 43 : $apiEmail.hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiUser(sid=" + this.getSid() + ", apiKey=" + this.getApiKey() + ", apiSecretkey=" + this.getApiSecretkey() + ", apiEmail=" + this.getApiEmail() + ")";
    }
}
