/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.authentication.saml.model;

import java.io.Serializable;
import java.util.ArrayList;

public class SamlResponseVO
implements Serializable {
    private static final long serialVersionUID = -6389882823015537283L;
    private ArrayList<String> idpList;
    private String idpLoginUrl;
    private String acsUrl;
    private String samlRequest;
    private String samlResponse;
    private String relayState;
    private String resultCode;
    private String resultMessage;
    private String secureToken;
    private String secureSessionId;
    private String returnUrl;

    public ArrayList<String> getIdpList() {
        return this.idpList;
    }

    public String getIdpLoginUrl() {
        return this.idpLoginUrl;
    }

    public String getAcsUrl() {
        return this.acsUrl;
    }

    public String getSamlRequest() {
        return this.samlRequest;
    }

    public String getSamlResponse() {
        return this.samlResponse;
    }

    public String getRelayState() {
        return this.relayState;
    }

    public String getResultCode() {
        return this.resultCode;
    }

    public String getResultMessage() {
        return this.resultMessage;
    }

    public String getSecureToken() {
        return this.secureToken;
    }

    public String getSecureSessionId() {
        return this.secureSessionId;
    }

    public String getReturnUrl() {
        return this.returnUrl;
    }

    public void setIdpList(ArrayList<String> idpList) {
        this.idpList = idpList;
    }

    public void setIdpLoginUrl(String idpLoginUrl) {
        this.idpLoginUrl = idpLoginUrl;
    }

    public void setAcsUrl(String acsUrl) {
        this.acsUrl = acsUrl;
    }

    public void setSamlRequest(String samlRequest) {
        this.samlRequest = samlRequest;
    }

    public void setSamlResponse(String samlResponse) {
        this.samlResponse = samlResponse;
    }

    public void setRelayState(String relayState) {
        this.relayState = relayState;
    }

    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public void setSecureToken(String secureToken) {
        this.secureToken = secureToken;
    }

    public void setSecureSessionId(String secureSessionId) {
        this.secureSessionId = secureSessionId;
    }

    public void setReturnUrl(String returnUrl) {
        this.returnUrl = returnUrl;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof SamlResponseVO)) {
            return false;
        }
        SamlResponseVO other = (SamlResponseVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        ArrayList<String> this$idpList = this.getIdpList();
        ArrayList<String> other$idpList = other.getIdpList();
        if (this$idpList == null ? other$idpList != null : !((Object)this$idpList).equals(other$idpList)) {
            return false;
        }
        String this$idpLoginUrl = this.getIdpLoginUrl();
        String other$idpLoginUrl = other.getIdpLoginUrl();
        if (this$idpLoginUrl == null ? other$idpLoginUrl != null : !this$idpLoginUrl.equals(other$idpLoginUrl)) {
            return false;
        }
        String this$acsUrl = this.getAcsUrl();
        String other$acsUrl = other.getAcsUrl();
        if (this$acsUrl == null ? other$acsUrl != null : !this$acsUrl.equals(other$acsUrl)) {
            return false;
        }
        String this$samlRequest = this.getSamlRequest();
        String other$samlRequest = other.getSamlRequest();
        if (this$samlRequest == null ? other$samlRequest != null : !this$samlRequest.equals(other$samlRequest)) {
            return false;
        }
        String this$samlResponse = this.getSamlResponse();
        String other$samlResponse = other.getSamlResponse();
        if (this$samlResponse == null ? other$samlResponse != null : !this$samlResponse.equals(other$samlResponse)) {
            return false;
        }
        String this$relayState = this.getRelayState();
        String other$relayState = other.getRelayState();
        if (this$relayState == null ? other$relayState != null : !this$relayState.equals(other$relayState)) {
            return false;
        }
        String this$resultCode = this.getResultCode();
        String other$resultCode = other.getResultCode();
        if (this$resultCode == null ? other$resultCode != null : !this$resultCode.equals(other$resultCode)) {
            return false;
        }
        String this$resultMessage = this.getResultMessage();
        String other$resultMessage = other.getResultMessage();
        if (this$resultMessage == null ? other$resultMessage != null : !this$resultMessage.equals(other$resultMessage)) {
            return false;
        }
        String this$secureToken = this.getSecureToken();
        String other$secureToken = other.getSecureToken();
        if (this$secureToken == null ? other$secureToken != null : !this$secureToken.equals(other$secureToken)) {
            return false;
        }
        String this$secureSessionId = this.getSecureSessionId();
        String other$secureSessionId = other.getSecureSessionId();
        if (this$secureSessionId == null ? other$secureSessionId != null : !this$secureSessionId.equals(other$secureSessionId)) {
            return false;
        }
        String this$returnUrl = this.getReturnUrl();
        String other$returnUrl = other.getReturnUrl();
        return !(this$returnUrl == null ? other$returnUrl != null : !this$returnUrl.equals(other$returnUrl));
    }

    protected boolean canEqual(Object other) {
        return other instanceof SamlResponseVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        ArrayList<String> $idpList = this.getIdpList();
        result = result * 59 + ($idpList == null ? 43 : ((Object)$idpList).hashCode());
        String $idpLoginUrl = this.getIdpLoginUrl();
        result = result * 59 + ($idpLoginUrl == null ? 43 : $idpLoginUrl.hashCode());
        String $acsUrl = this.getAcsUrl();
        result = result * 59 + ($acsUrl == null ? 43 : $acsUrl.hashCode());
        String $samlRequest = this.getSamlRequest();
        result = result * 59 + ($samlRequest == null ? 43 : $samlRequest.hashCode());
        String $samlResponse = this.getSamlResponse();
        result = result * 59 + ($samlResponse == null ? 43 : $samlResponse.hashCode());
        String $relayState = this.getRelayState();
        result = result * 59 + ($relayState == null ? 43 : $relayState.hashCode());
        String $resultCode = this.getResultCode();
        result = result * 59 + ($resultCode == null ? 43 : $resultCode.hashCode());
        String $resultMessage = this.getResultMessage();
        result = result * 59 + ($resultMessage == null ? 43 : $resultMessage.hashCode());
        String $secureToken = this.getSecureToken();
        result = result * 59 + ($secureToken == null ? 43 : $secureToken.hashCode());
        String $secureSessionId = this.getSecureSessionId();
        result = result * 59 + ($secureSessionId == null ? 43 : $secureSessionId.hashCode());
        String $returnUrl = this.getReturnUrl();
        result = result * 59 + ($returnUrl == null ? 43 : $returnUrl.hashCode());
        return result;
    }

    public String toString() {
        return "SamlResponseVO(idpList=" + this.getIdpList() + ", idpLoginUrl=" + this.getIdpLoginUrl() + ", acsUrl=" + this.getAcsUrl() + ", samlRequest=" + this.getSamlRequest() + ", samlResponse=" + this.getSamlResponse() + ", relayState=" + this.getRelayState() + ", resultCode=" + this.getResultCode() + ", resultMessage=" + this.getResultMessage() + ", secureToken=" + this.getSecureToken() + ", secureSessionId=" + this.getSecureSessionId() + ", returnUrl=" + this.getReturnUrl() + ")";
    }
}
