/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.oauth.model;

public static class OAuthLogin.Request {
    private String id;
    private Long agentId;
    private String ip;
    private String userAgent;

    public String getId() {
        return this.id;
    }

    public Long getAgentId() {
        return this.agentId;
    }

    public String getIp() {
        return this.ip;
    }

    public String getUserAgent() {
        return this.userAgent;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setAgentId(Long agentId) {
        this.agentId = agentId;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
}
