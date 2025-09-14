/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.core.model.Response
 */
package com.pentasecurity.isignplus.oauth.model;

import com.github.scribejava.core.model.Response;
import java.beans.ConstructorProperties;

public class OAuthUser {

    public static class Info {
        private String id;

        public String getId() {
            return this.id;
        }

        public void setId(String id) {
            this.id = id;
        }
    }

    public static class Save {
        private Response response;
        private String site;
        private String type;

        public Response getResponse() {
            return this.response;
        }

        public String getSite() {
            return this.site;
        }

        public String getType() {
            return this.type;
        }

        public void setResponse(Response response) {
            this.response = response;
        }

        public void setSite(String site) {
            this.site = site;
        }

        public void setType(String type) {
            this.type = type;
        }

        @ConstructorProperties(value={"response", "site", "type"})
        public Save(Response response, String site, String type) {
            this.response = response;
            this.site = site;
            this.type = type;
        }

        public Save() {
        }
    }
}
