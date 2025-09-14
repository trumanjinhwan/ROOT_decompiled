/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.iat.model;

import com.pentasecurity.isignplus.iat.model.DeviceUserDataSettings;
import com.pentasecurity.isignplus.iat.model.UserData;
import java.util.List;

public class AuthTypeResponse {
    private String code;
    private String msg;
    private boolean deviceRegistered;
    private boolean possibleSendMailForEmailAuth;
    private List<String> authenticationTypeList;
    private DeviceUserDataSettings deviceUserDataSettings;
    private UserData deviceUserData;

    public String getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    public boolean isDeviceRegistered() {
        return this.deviceRegistered;
    }

    public boolean isPossibleSendMailForEmailAuth() {
        return this.possibleSendMailForEmailAuth;
    }

    public List<String> getAuthenticationTypeList() {
        return this.authenticationTypeList;
    }

    public DeviceUserDataSettings getDeviceUserDataSettings() {
        return this.deviceUserDataSettings;
    }

    public UserData getDeviceUserData() {
        return this.deviceUserData;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setDeviceRegistered(boolean deviceRegistered) {
        this.deviceRegistered = deviceRegistered;
    }

    public void setPossibleSendMailForEmailAuth(boolean possibleSendMailForEmailAuth) {
        this.possibleSendMailForEmailAuth = possibleSendMailForEmailAuth;
    }

    public void setAuthenticationTypeList(List<String> authenticationTypeList) {
        this.authenticationTypeList = authenticationTypeList;
    }

    public void setDeviceUserDataSettings(DeviceUserDataSettings deviceUserDataSettings) {
        this.deviceUserDataSettings = deviceUserDataSettings;
    }

    public void setDeviceUserData(UserData deviceUserData) {
        this.deviceUserData = deviceUserData;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AuthTypeResponse)) {
            return false;
        }
        AuthTypeResponse other = (AuthTypeResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$code = this.getCode();
        String other$code = other.getCode();
        if (this$code == null ? other$code != null : !this$code.equals(other$code)) {
            return false;
        }
        String this$msg = this.getMsg();
        String other$msg = other.getMsg();
        if (this$msg == null ? other$msg != null : !this$msg.equals(other$msg)) {
            return false;
        }
        if (this.isDeviceRegistered() != other.isDeviceRegistered()) {
            return false;
        }
        if (this.isPossibleSendMailForEmailAuth() != other.isPossibleSendMailForEmailAuth()) {
            return false;
        }
        List<String> this$authenticationTypeList = this.getAuthenticationTypeList();
        List<String> other$authenticationTypeList = other.getAuthenticationTypeList();
        if (this$authenticationTypeList == null ? other$authenticationTypeList != null : !((Object)this$authenticationTypeList).equals(other$authenticationTypeList)) {
            return false;
        }
        DeviceUserDataSettings this$deviceUserDataSettings = this.getDeviceUserDataSettings();
        DeviceUserDataSettings other$deviceUserDataSettings = other.getDeviceUserDataSettings();
        if (this$deviceUserDataSettings == null ? other$deviceUserDataSettings != null : !((Object)this$deviceUserDataSettings).equals(other$deviceUserDataSettings)) {
            return false;
        }
        UserData this$deviceUserData = this.getDeviceUserData();
        UserData other$deviceUserData = other.getDeviceUserData();
        return !(this$deviceUserData == null ? other$deviceUserData != null : !((Object)this$deviceUserData).equals(other$deviceUserData));
    }

    protected boolean canEqual(Object other) {
        return other instanceof AuthTypeResponse;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $code = this.getCode();
        result = result * 59 + ($code == null ? 43 : $code.hashCode());
        String $msg = this.getMsg();
        result = result * 59 + ($msg == null ? 43 : $msg.hashCode());
        result = result * 59 + (this.isDeviceRegistered() ? 79 : 97);
        result = result * 59 + (this.isPossibleSendMailForEmailAuth() ? 79 : 97);
        List<String> $authenticationTypeList = this.getAuthenticationTypeList();
        result = result * 59 + ($authenticationTypeList == null ? 43 : ((Object)$authenticationTypeList).hashCode());
        DeviceUserDataSettings $deviceUserDataSettings = this.getDeviceUserDataSettings();
        result = result * 59 + ($deviceUserDataSettings == null ? 43 : ((Object)$deviceUserDataSettings).hashCode());
        UserData $deviceUserData = this.getDeviceUserData();
        result = result * 59 + ($deviceUserData == null ? 43 : ((Object)$deviceUserData).hashCode());
        return result;
    }

    public String toString() {
        return "AuthTypeResponse(code=" + this.getCode() + ", msg=" + this.getMsg() + ", deviceRegistered=" + this.isDeviceRegistered() + ", possibleSendMailForEmailAuth=" + this.isPossibleSendMailForEmailAuth() + ", authenticationTypeList=" + this.getAuthenticationTypeList() + ", deviceUserDataSettings=" + this.getDeviceUserDataSettings() + ", deviceUserData=" + this.getDeviceUserData() + ")";
    }
}
