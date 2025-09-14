/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.sap.model;

import com.pentasecurity.isignplus.sap.model.SapAccountInfoDTO;

public static class SapAccountInfoDTO.SapAccountInfoDTOBuilder {
    private String userId;
    private String encData;

    SapAccountInfoDTO.SapAccountInfoDTOBuilder() {
    }

    public SapAccountInfoDTO.SapAccountInfoDTOBuilder userId(String userId) {
        this.userId = userId;
        return this;
    }

    public SapAccountInfoDTO.SapAccountInfoDTOBuilder encData(String encData) {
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
