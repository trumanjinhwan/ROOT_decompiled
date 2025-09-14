/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.oauth.model;

public class OAuthToken {

    public static class Request {
        private Long agentId;
        private String code;

        public Long getAgentId() {
            return this.agentId;
        }

        public String getCode() {
            return this.code;
        }

        public void setAgentId(Long agentId) {
            this.agentId = agentId;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }
}
