/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.sap.model;

import java.io.Serializable;

public class SapAccountInfoDTO
implements Serializable {
    private String userId = "";
    private String encData = "";

    SapAccountInfoDTO(String userId, String encData) {
        this.userId = userId;
        this.encData = encData;
    }

    public static SapAccountInfoDTOBuilder builder() {
        return new SapAccountInfoDTOBuilder();
    }

    public String getUserId() {
        return this.userId;
    }

    public String getEncData() {
        return this.encData;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setEncData(String encData) {
        this.encData = encData;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SapAccountInfoDTO)) {
            return false;
        }
        SapAccountInfoDTO other = (SapAccountInfoDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        String this$encData = this.getEncData();
        String other$encData = other.getEncData();
        return !(this$encData == null ? other$encData != null : !this$encData.equals(other$encData));
    }

    protected boolean canEqual(Object other) {
        return other instanceof SapAccountInfoDTO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $encData = this.getEncData();
        result = result * 59 + ($encData == null ? 43 : $encData.hashCode());
        return result;
    }

    public String toString() {
        return "SapAccountInfoDTO(userId=" + this.getUserId() + ", encData=" + this.getEncData() + ")";
    }

    public static class SapAccountInfoDTOBuilder {
        private String userId;
        private String encData;

        SapAccountInfoDTOBuilder() {
        }

        public SapAccountInfoDTOBuilder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public SapAccountInfoDTOBuilder encData(String encData) {
            this.encData = encData;
            return this;
        }

        public SapAccountInfoDTO build() {
            return new SapAccountInfoDTO(this.userId, this.encData);
        }

        public String toString() {
            return "SapAccountInfoDTO.SapAccountInfoDTOBuilder(userId=" + this.userId + ", encData=" + this.encData + ")";
        }
    }
}
