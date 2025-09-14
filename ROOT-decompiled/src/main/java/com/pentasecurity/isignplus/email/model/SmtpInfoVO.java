/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.email.model;

import java.io.Serializable;

public class SmtpInfoVO
implements Serializable {
    private static final long serialVersionUID = 8745879664227658466L;
    private Integer isEnable;
    private Integer smtpConfig;
    private String smtpAddr;
    private Integer smtpPort;
    private Integer smtpMethod;
    private String emailID;
    private String emailPWD;
    private static final Integer SMTP_ENABLE = 1;

    public Boolean isSMTPEnable() {
        if (SMTP_ENABLE == this.isEnable) {
            return true;
        }
        return false;
    }

    public Integer getIsEnable() {
        return this.isEnable;
    }

    public Integer getSmtpConfig() {
        return this.smtpConfig;
    }

    public String getSmtpAddr() {
        return this.smtpAddr;
    }

    public Integer getSmtpPort() {
        return this.smtpPort;
    }

    public Integer getSmtpMethod() {
        return this.smtpMethod;
    }

    public String getEmailID() {
        return this.emailID;
    }

    public String getEmailPWD() {
        return this.emailPWD;
    }

    public void setIsEnable(Integer isEnable) {
        this.isEnable = isEnable;
    }

    public void setSmtpConfig(Integer smtpConfig) {
        this.smtpConfig = smtpConfig;
    }

    public void setSmtpAddr(String smtpAddr) {
        this.smtpAddr = smtpAddr;
    }

    public void setSmtpPort(Integer smtpPort) {
        this.smtpPort = smtpPort;
    }

    public void setSmtpMethod(Integer smtpMethod) {
        this.smtpMethod = smtpMethod;
    }

    public void setEmailID(String emailID) {
        this.emailID = emailID;
    }

    public void setEmailPWD(String emailPWD) {
        this.emailPWD = emailPWD;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SmtpInfoVO)) {
            return false;
        }
        SmtpInfoVO other = (SmtpInfoVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Integer this$isEnable = this.getIsEnable();
        Integer other$isEnable = other.getIsEnable();
        if (this$isEnable == null ? other$isEnable != null : !((Object)this$isEnable).equals(other$isEnable)) {
            return false;
        }
        Integer this$smtpConfig = this.getSmtpConfig();
        Integer other$smtpConfig = other.getSmtpConfig();
        if (this$smtpConfig == null ? other$smtpConfig != null : !((Object)this$smtpConfig).equals(other$smtpConfig)) {
            return false;
        }
        String this$smtpAddr = this.getSmtpAddr();
        String other$smtpAddr = other.getSmtpAddr();
        if (this$smtpAddr == null ? other$smtpAddr != null : !this$smtpAddr.equals(other$smtpAddr)) {
            return false;
        }
        Integer this$smtpPort = this.getSmtpPort();
        Integer other$smtpPort = other.getSmtpPort();
        if (this$smtpPort == null ? other$smtpPort != null : !((Object)this$smtpPort).equals(other$smtpPort)) {
            return false;
        }
        Integer this$smtpMethod = this.getSmtpMethod();
        Integer other$smtpMethod = other.getSmtpMethod();
        if (this$smtpMethod == null ? other$smtpMethod != null : !((Object)this$smtpMethod).equals(other$smtpMethod)) {
            return false;
        }
        String this$emailID = this.getEmailID();
        String other$emailID = other.getEmailID();
        if (this$emailID == null ? other$emailID != null : !this$emailID.equals(other$emailID)) {
            return false;
        }
        String this$emailPWD = this.getEmailPWD();
        String other$emailPWD = other.getEmailPWD();
        return !(this$emailPWD == null ? other$emailPWD != null : !this$emailPWD.equals(other$emailPWD));
    }

    protected boolean canEqual(Object other) {
        return other instanceof SmtpInfoVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Integer $isEnable = this.getIsEnable();
        result = result * 59 + ($isEnable == null ? 43 : ((Object)$isEnable).hashCode());
        Integer $smtpConfig = this.getSmtpConfig();
        result = result * 59 + ($smtpConfig == null ? 43 : ((Object)$smtpConfig).hashCode());
        String $smtpAddr = this.getSmtpAddr();
        result = result * 59 + ($smtpAddr == null ? 43 : $smtpAddr.hashCode());
        Integer $smtpPort = this.getSmtpPort();
        result = result * 59 + ($smtpPort == null ? 43 : ((Object)$smtpPort).hashCode());
        Integer $smtpMethod = this.getSmtpMethod();
        result = result * 59 + ($smtpMethod == null ? 43 : ((Object)$smtpMethod).hashCode());
        String $emailID = this.getEmailID();
        result = result * 59 + ($emailID == null ? 43 : $emailID.hashCode());
        String $emailPWD = this.getEmailPWD();
        result = result * 59 + ($emailPWD == null ? 43 : $emailPWD.hashCode());
        return result;
    }

    public String toString() {
        return "SmtpInfoVO(isEnable=" + this.getIsEnable() + ", smtpConfig=" + this.getSmtpConfig() + ", smtpAddr=" + this.getSmtpAddr() + ", smtpPort=" + this.getSmtpPort() + ", smtpMethod=" + this.getSmtpMethod() + ", emailID=" + this.getEmailID() + ", emailPWD=" + this.getEmailPWD() + ")";
    }
}
