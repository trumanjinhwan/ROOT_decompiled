/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.sap.model;

public class SapExecuteInfoDTO {
    private long sid;
    private String sapId = "";
    private String sapPassword = "";
    private String systemId = "";
    private String clientInfo = "";
    private String language = "";
    private String title = "";
    private String systemIp = "";
    private String systemNumber = "";
    private String systemName = "";
    private String groupName = "";
    private String command = "";
    private String sncName = "";
    private String messageServerName = "";
    private String messageServerPort = "";
    private String base64EncodedCert = "";
    private String base64EncodedPrivateKey = "";

    public long getSid() {
        return this.sid;
    }

    public String getSapId() {
        return this.sapId;
    }

    public String getSapPassword() {
        return this.sapPassword;
    }

    public String getSystemId() {
        return this.systemId;
    }

    public String getClientInfo() {
        return this.clientInfo;
    }

    public String getLanguage() {
        return this.language;
    }

    public String getTitle() {
        return this.title;
    }

    public String getSystemIp() {
        return this.systemIp;
    }

    public String getSystemNumber() {
        return this.systemNumber;
    }

    public String getSystemName() {
        return this.systemName;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public String getCommand() {
        return this.command;
    }

    public String getSncName() {
        return this.sncName;
    }

    public String getMessageServerName() {
        return this.messageServerName;
    }

    public String getMessageServerPort() {
        return this.messageServerPort;
    }

    public String getBase64EncodedCert() {
        return this.base64EncodedCert;
    }

    public String getBase64EncodedPrivateKey() {
        return this.base64EncodedPrivateKey;
    }

    public void setSid(long sid) {
        this.sid = sid;
    }

    public void setSapId(String sapId) {
        this.sapId = sapId;
    }

    public void setSapPassword(String sapPassword) {
        this.sapPassword = sapPassword;
    }

    public void setSystemId(String systemId) {
        this.systemId = systemId;
    }

    public void setClientInfo(String clientInfo) {
        this.clientInfo = clientInfo;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setSystemIp(String systemIp) {
        this.systemIp = systemIp;
    }

    public void setSystemNumber(String systemNumber) {
        this.systemNumber = systemNumber;
    }

    public void setSystemName(String systemName) {
        this.systemName = systemName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public void setSncName(String sncName) {
        this.sncName = sncName;
    }

    public void setMessageServerName(String messageServerName) {
        this.messageServerName = messageServerName;
    }

    public void setMessageServerPort(String messageServerPort) {
        this.messageServerPort = messageServerPort;
    }

    public void setBase64EncodedCert(String base64EncodedCert) {
        this.base64EncodedCert = base64EncodedCert;
    }

    public void setBase64EncodedPrivateKey(String base64EncodedPrivateKey) {
        this.base64EncodedPrivateKey = base64EncodedPrivateKey;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SapExecuteInfoDTO)) {
            return false;
        }
        SapExecuteInfoDTO other = (SapExecuteInfoDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getSid() != other.getSid()) {
            return false;
        }
        String this$sapId = this.getSapId();
        String other$sapId = other.getSapId();
        if (this$sapId == null ? other$sapId != null : !this$sapId.equals(other$sapId)) {
            return false;
        }
        String this$sapPassword = this.getSapPassword();
        String other$sapPassword = other.getSapPassword();
        if (this$sapPassword == null ? other$sapPassword != null : !this$sapPassword.equals(other$sapPassword)) {
            return false;
        }
        String this$systemId = this.getSystemId();
        String other$systemId = other.getSystemId();
        if (this$systemId == null ? other$systemId != null : !this$systemId.equals(other$systemId)) {
            return false;
        }
        String this$clientInfo = this.getClientInfo();
        String other$clientInfo = other.getClientInfo();
        if (this$clientInfo == null ? other$clientInfo != null : !this$clientInfo.equals(other$clientInfo)) {
            return false;
        }
        String this$language = this.getLanguage();
        String other$language = other.getLanguage();
        if (this$language == null ? other$language != null : !this$language.equals(other$language)) {
            return false;
        }
        String this$title = this.getTitle();
        String other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) {
            return false;
        }
        String this$systemIp = this.getSystemIp();
        String other$systemIp = other.getSystemIp();
        if (this$systemIp == null ? other$systemIp != null : !this$systemIp.equals(other$systemIp)) {
            return false;
        }
        String this$systemNumber = this.getSystemNumber();
        String other$systemNumber = other.getSystemNumber();
        if (this$systemNumber == null ? other$systemNumber != null : !this$systemNumber.equals(other$systemNumber)) {
            return false;
        }
        String this$systemName = this.getSystemName();
        String other$systemName = other.getSystemName();
        if (this$systemName == null ? other$systemName != null : !this$systemName.equals(other$systemName)) {
            return false;
        }
        String this$groupName = this.getGroupName();
        String other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) {
            return false;
        }
        String this$command = this.getCommand();
        String other$command = other.getCommand();
        if (this$command == null ? other$command != null : !this$command.equals(other$command)) {
            return false;
        }
        String this$sncName = this.getSncName();
        String other$sncName = other.getSncName();
        if (this$sncName == null ? other$sncName != null : !this$sncName.equals(other$sncName)) {
            return false;
        }
        String this$messageServerName = this.getMessageServerName();
        String other$messageServerName = other.getMessageServerName();
        if (this$messageServerName == null ? other$messageServerName != null : !this$messageServerName.equals(other$messageServerName)) {
            return false;
        }
        String this$messageServerPort = this.getMessageServerPort();
        String other$messageServerPort = other.getMessageServerPort();
        if (this$messageServerPort == null ? other$messageServerPort != null : !this$messageServerPort.equals(other$messageServerPort)) {
            return false;
        }
        String this$base64EncodedCert = this.getBase64EncodedCert();
        String other$base64EncodedCert = other.getBase64EncodedCert();
        if (this$base64EncodedCert == null ? other$base64EncodedCert != null : !this$base64EncodedCert.equals(other$base64EncodedCert)) {
            return false;
        }
        String this$base64EncodedPrivateKey = this.getBase64EncodedPrivateKey();
        String other$base64EncodedPrivateKey = other.getBase64EncodedPrivateKey();
        return !(this$base64EncodedPrivateKey == null ? other$base64EncodedPrivateKey != null : !this$base64EncodedPrivateKey.equals(other$base64EncodedPrivateKey));
    }

    protected boolean canEqual(Object other) {
        return other instanceof SapExecuteInfoDTO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        long $sid = this.getSid();
        result = result * 59 + (int)($sid >>> 32 ^ $sid);
        String $sapId = this.getSapId();
        result = result * 59 + ($sapId == null ? 43 : $sapId.hashCode());
        String $sapPassword = this.getSapPassword();
        result = result * 59 + ($sapPassword == null ? 43 : $sapPassword.hashCode());
        String $systemId = this.getSystemId();
        result = result * 59 + ($systemId == null ? 43 : $systemId.hashCode());
        String $clientInfo = this.getClientInfo();
        result = result * 59 + ($clientInfo == null ? 43 : $clientInfo.hashCode());
        String $language = this.getLanguage();
        result = result * 59 + ($language == null ? 43 : $language.hashCode());
        String $title = this.getTitle();
        result = result * 59 + ($title == null ? 43 : $title.hashCode());
        String $systemIp = this.getSystemIp();
        result = result * 59 + ($systemIp == null ? 43 : $systemIp.hashCode());
        String $systemNumber = this.getSystemNumber();
        result = result * 59 + ($systemNumber == null ? 43 : $systemNumber.hashCode());
        String $systemName = this.getSystemName();
        result = result * 59 + ($systemName == null ? 43 : $systemName.hashCode());
        String $groupName = this.getGroupName();
        result = result * 59 + ($groupName == null ? 43 : $groupName.hashCode());
        String $command = this.getCommand();
        result = result * 59 + ($command == null ? 43 : $command.hashCode());
        String $sncName = this.getSncName();
        result = result * 59 + ($sncName == null ? 43 : $sncName.hashCode());
        String $messageServerName = this.getMessageServerName();
        result = result * 59 + ($messageServerName == null ? 43 : $messageServerName.hashCode());
        String $messageServerPort = this.getMessageServerPort();
        result = result * 59 + ($messageServerPort == null ? 43 : $messageServerPort.hashCode());
        String $base64EncodedCert = this.getBase64EncodedCert();
        result = result * 59 + ($base64EncodedCert == null ? 43 : $base64EncodedCert.hashCode());
        String $base64EncodedPrivateKey = this.getBase64EncodedPrivateKey();
        result = result * 59 + ($base64EncodedPrivateKey == null ? 43 : $base64EncodedPrivateKey.hashCode());
        return result;
    }

    public String toString() {
        return "SapExecuteInfoDTO(sid=" + this.getSid() + ", sapId=" + this.getSapId() + ", sapPassword=" + this.getSapPassword() + ", systemId=" + this.getSystemId() + ", clientInfo=" + this.getClientInfo() + ", language=" + this.getLanguage() + ", title=" + this.getTitle() + ", systemIp=" + this.getSystemIp() + ", systemNumber=" + this.getSystemNumber() + ", systemName=" + this.getSystemName() + ", groupName=" + this.getGroupName() + ", command=" + this.getCommand() + ", sncName=" + this.getSncName() + ", messageServerName=" + this.getMessageServerName() + ", messageServerPort=" + this.getMessageServerPort() + ", base64EncodedCert=" + this.getBase64EncodedCert() + ", base64EncodedPrivateKey=" + this.getBase64EncodedPrivateKey() + ")";
    }
}
