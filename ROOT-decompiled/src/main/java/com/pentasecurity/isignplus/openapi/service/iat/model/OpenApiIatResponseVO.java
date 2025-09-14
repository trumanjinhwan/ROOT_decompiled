/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.openapi.service.iat.model;

import com.pentasecurity.isignplus.iat.model.AuthType;
import com.pentasecurity.isignplus.iat.model.DeviceUserDataSettings;
import com.pentasecurity.isignplus.iat.model.UserData;
import java.util.List;

public class OpenApiIatResponseVO {
    String code;
    String msg;
    String registerQr;
    String registerId;
    String emailCheck;
    String deviceCheck;
    private List<AuthType> authenticationTypeList;
    private DeviceUserDataSettings deviceUserDataSettings;
    private UserData deviceUserData;

    public String getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    public String getRegisterQr() {
        return this.registerQr;
    }

    public String getRegisterId() {
        return this.registerId;
    }

    public String getEmailCheck() {
        return this.emailCheck;
    }

    public String getDeviceCheck() {
        return this.deviceCheck;
    }

    public List<AuthType> getAuthenticationTypeList() {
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

    public void setRegisterQr(String registerQr) {
        this.registerQr = registerQr;
    }

    public void setRegisterId(String registerId) {
        this.registerId = registerId;
    }

    public void setEmailCheck(String emailCheck) {
        this.emailCheck = emailCheck;
    }

    public void setDeviceCheck(String deviceCheck) {
        this.deviceCheck = deviceCheck;
    }

    public void setAuthenticationTypeList(List<AuthType> authenticationTypeList) {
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
        if (!(o instanceof OpenApiIatResponseVO)) {
            return false;
        }
        OpenApiIatResponseVO other = (OpenApiIatResponseVO)o;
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
        String this$registerQr = this.getRegisterQr();
        String other$registerQr = other.getRegisterQr();
        if (this$registerQr == null ? other$registerQr != null : !this$registerQr.equals(other$registerQr)) {
            return false;
        }
        String this$registerId = this.getRegisterId();
        String other$registerId = other.getRegisterId();
        if (this$registerId == null ? other$registerId != null : !this$registerId.equals(other$registerId)) {
            return false;
        }
        String this$emailCheck = this.getEmailCheck();
        String other$emailCheck = other.getEmailCheck();
        if (this$emailCheck == null ? other$emailCheck != null : !this$emailCheck.equals(other$emailCheck)) {
            return false;
        }
        String this$deviceCheck = this.getDeviceCheck();
        String other$deviceCheck = other.getDeviceCheck();
        if (this$deviceCheck == null ? other$deviceCheck != null : !this$deviceCheck.equals(other$deviceCheck)) {
            return false;
        }
        List<AuthType> this$authenticationTypeList = this.getAuthenticationTypeList();
        List<AuthType> other$authenticationTypeList = other.getAuthenticationTypeList();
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
        return other instanceof OpenApiIatResponseVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $code = this.getCode();
        result = result * 59 + ($code == null ? 43 : $code.hashCode());
        String $msg = this.getMsg();
        result = result * 59 + ($msg == null ? 43 : $msg.hashCode());
        String $registerQr = this.getRegisterQr();
        result = result * 59 + ($registerQr == null ? 43 : $registerQr.hashCode());
        String $registerId = this.getRegisterId();
        result = result * 59 + ($registerId == null ? 43 : $registerId.hashCode());
        String $emailCheck = this.getEmailCheck();
        result = result * 59 + ($emailCheck == null ? 43 : $emailCheck.hashCode());
        String $deviceCheck = this.getDeviceCheck();
        result = result * 59 + ($deviceCheck == null ? 43 : $deviceCheck.hashCode());
        List<AuthType> $authenticationTypeList = this.getAuthenticationTypeList();
        result = result * 59 + ($authenticationTypeList == null ? 43 : ((Object)$authenticationTypeList).hashCode());
        DeviceUserDataSettings $deviceUserDataSettings = this.getDeviceUserDataSettings();
        result = result * 59 + ($deviceUserDataSettings == null ? 43 : ((Object)$deviceUserDataSettings).hashCode());
        UserData $deviceUserData = this.getDeviceUserData();
        result = result * 59 + ($deviceUserData == null ? 43 : ((Object)$deviceUserData).hashCode());
        return result;
    }

    public String toString() {
        return "OpenApiIatResponseVO(code=" + this.getCode() + ", msg=" + this.getMsg() + ", registerQr=" + this.getRegisterQr() + ", registerId=" + this.getRegisterId() + ", emailCheck=" + this.getEmailCheck() + ", deviceCheck=" + this.getDeviceCheck() + ", authenticationTypeList=" + this.getAuthenticationTypeList() + ", deviceUserDataSettings=" + this.getDeviceUserDataSettings() + ", deviceUserData=" + this.getDeviceUserData() + ")";
    }
}
