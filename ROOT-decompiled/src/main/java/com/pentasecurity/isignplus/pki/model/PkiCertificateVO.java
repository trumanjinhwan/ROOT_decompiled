/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.web.multipart.MultipartFile
 */
package com.pentasecurity.isignplus.pki.model;

import java.io.Serializable;
import org.springframework.web.multipart.MultipartFile;

public class PkiCertificateVO
implements Serializable {
    private static final long serialVersionUID = 7306325893293772537L;
    private String ID;
    private String DN;
    private String serialNumber;
    private String issuerDN;
    private String issuerSerialNumber;
    private String skID;
    private String akID;
    private String notAfter;
    private String notBefore;
    private String certificate;
    private String PID;
    private MultipartFile certificateFile;
    private boolean serviceLocaleUseMode;
    private String serviceLocaleProtocol;
    private String serviceLocaleIp;
    private String serviceLocalePort;
    private String serviceLocalePath;
    private boolean ocspSignatureUseMode;

    public int getServiceLocalePort() {
        return Integer.parseInt(this.serviceLocalePort);
    }

    public String getID() {
        return this.ID;
    }

    public String getDN() {
        return this.DN;
    }

    public String getSerialNumber() {
        return this.serialNumber;
    }

    public String getIssuerDN() {
        return this.issuerDN;
    }

    public String getIssuerSerialNumber() {
        return this.issuerSerialNumber;
    }

    public String getSkID() {
        return this.skID;
    }

    public String getAkID() {
        return this.akID;
    }

    public String getNotAfter() {
        return this.notAfter;
    }

    public String getNotBefore() {
        return this.notBefore;
    }

    public String getCertificate() {
        return this.certificate;
    }

    public String getPID() {
        return this.PID;
    }

    public MultipartFile getCertificateFile() {
        return this.certificateFile;
    }

    public boolean isServiceLocaleUseMode() {
        return this.serviceLocaleUseMode;
    }

    public String getServiceLocaleProtocol() {
        return this.serviceLocaleProtocol;
    }

    public String getServiceLocaleIp() {
        return this.serviceLocaleIp;
    }

    public String getServiceLocalePath() {
        return this.serviceLocalePath;
    }

    public boolean isOcspSignatureUseMode() {
        return this.ocspSignatureUseMode;
    }

    public void setID(String ID) {
        this.ID = ID;
    }

    public void setDN(String DN) {
        this.DN = DN;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public void setIssuerDN(String issuerDN) {
        this.issuerDN = issuerDN;
    }

    public void setIssuerSerialNumber(String issuerSerialNumber) {
        this.issuerSerialNumber = issuerSerialNumber;
    }

    public void setSkID(String skID) {
        this.skID = skID;
    }

    public void setAkID(String akID) {
        this.akID = akID;
    }

    public void setNotAfter(String notAfter) {
        this.notAfter = notAfter;
    }

    public void setNotBefore(String notBefore) {
        this.notBefore = notBefore;
    }

    public void setCertificate(String certificate) {
        this.certificate = certificate;
    }

    public void setPID(String PID) {
        this.PID = PID;
    }

    public void setCertificateFile(MultipartFile certificateFile) {
        this.certificateFile = certificateFile;
    }

    public void setServiceLocaleUseMode(boolean serviceLocaleUseMode) {
        this.serviceLocaleUseMode = serviceLocaleUseMode;
    }

    public void setServiceLocaleProtocol(String serviceLocaleProtocol) {
        this.serviceLocaleProtocol = serviceLocaleProtocol;
    }

    public void setServiceLocaleIp(String serviceLocaleIp) {
        this.serviceLocaleIp = serviceLocaleIp;
    }

    public void setServiceLocalePort(String serviceLocalePort) {
        this.serviceLocalePort = serviceLocalePort;
    }

    public void setServiceLocalePath(String serviceLocalePath) {
        this.serviceLocalePath = serviceLocalePath;
    }

    public void setOcspSignatureUseMode(boolean ocspSignatureUseMode) {
        this.ocspSignatureUseMode = ocspSignatureUseMode;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof PkiCertificateVO)) {
            return false;
        }
        PkiCertificateVO other = (PkiCertificateVO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$ID = this.getID();
        String other$ID = other.getID();
        if (this$ID == null ? other$ID != null : !this$ID.equals(other$ID)) {
            return false;
        }
        String this$DN = this.getDN();
        String other$DN = other.getDN();
        if (this$DN == null ? other$DN != null : !this$DN.equals(other$DN)) {
            return false;
        }
        String this$serialNumber = this.getSerialNumber();
        String other$serialNumber = other.getSerialNumber();
        if (this$serialNumber == null ? other$serialNumber != null : !this$serialNumber.equals(other$serialNumber)) {
            return false;
        }
        String this$issuerDN = this.getIssuerDN();
        String other$issuerDN = other.getIssuerDN();
        if (this$issuerDN == null ? other$issuerDN != null : !this$issuerDN.equals(other$issuerDN)) {
            return false;
        }
        String this$issuerSerialNumber = this.getIssuerSerialNumber();
        String other$issuerSerialNumber = other.getIssuerSerialNumber();
        if (this$issuerSerialNumber == null ? other$issuerSerialNumber != null : !this$issuerSerialNumber.equals(other$issuerSerialNumber)) {
            return false;
        }
        String this$skID = this.getSkID();
        String other$skID = other.getSkID();
        if (this$skID == null ? other$skID != null : !this$skID.equals(other$skID)) {
            return false;
        }
        String this$akID = this.getAkID();
        String other$akID = other.getAkID();
        if (this$akID == null ? other$akID != null : !this$akID.equals(other$akID)) {
            return false;
        }
        String this$notAfter = this.getNotAfter();
        String other$notAfter = other.getNotAfter();
        if (this$notAfter == null ? other$notAfter != null : !this$notAfter.equals(other$notAfter)) {
            return false;
        }
        String this$notBefore = this.getNotBefore();
        String other$notBefore = other.getNotBefore();
        if (this$notBefore == null ? other$notBefore != null : !this$notBefore.equals(other$notBefore)) {
            return false;
        }
        String this$certificate = this.getCertificate();
        String other$certificate = other.getCertificate();
        if (this$certificate == null ? other$certificate != null : !this$certificate.equals(other$certificate)) {
            return false;
        }
        String this$PID = this.getPID();
        String other$PID = other.getPID();
        if (this$PID == null ? other$PID != null : !this$PID.equals(other$PID)) {
            return false;
        }
        MultipartFile this$certificateFile = this.getCertificateFile();
        MultipartFile other$certificateFile = other.getCertificateFile();
        if (this$certificateFile == null ? other$certificateFile != null : !this$certificateFile.equals(other$certificateFile)) {
            return false;
        }
        if (this.isServiceLocaleUseMode() != other.isServiceLocaleUseMode()) {
            return false;
        }
        String this$serviceLocaleProtocol = this.getServiceLocaleProtocol();
        String other$serviceLocaleProtocol = other.getServiceLocaleProtocol();
        if (this$serviceLocaleProtocol == null ? other$serviceLocaleProtocol != null : !this$serviceLocaleProtocol.equals(other$serviceLocaleProtocol)) {
            return false;
        }
        String this$serviceLocaleIp = this.getServiceLocaleIp();
        String other$serviceLocaleIp = other.getServiceLocaleIp();
        if (this$serviceLocaleIp == null ? other$serviceLocaleIp != null : !this$serviceLocaleIp.equals(other$serviceLocaleIp)) {
            return false;
        }
        if (this.getServiceLocalePort() != other.getServiceLocalePort()) {
            return false;
        }
        String this$serviceLocalePath = this.getServiceLocalePath();
        String other$serviceLocalePath = other.getServiceLocalePath();
        if (this$serviceLocalePath == null ? other$serviceLocalePath != null : !this$serviceLocalePath.equals(other$serviceLocalePath)) {
            return false;
        }
        return this.isOcspSignatureUseMode() == other.isOcspSignatureUseMode();
    }

    protected boolean canEqual(Object other) {
        return other instanceof PkiCertificateVO;
    }

    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $ID = this.getID();
        result = result * 59 + ($ID == null ? 43 : $ID.hashCode());
        String $DN = this.getDN();
        result = result * 59 + ($DN == null ? 43 : $DN.hashCode());
        String $serialNumber = this.getSerialNumber();
        result = result * 59 + ($serialNumber == null ? 43 : $serialNumber.hashCode());
        String $issuerDN = this.getIssuerDN();
        result = result * 59 + ($issuerDN == null ? 43 : $issuerDN.hashCode());
        String $issuerSerialNumber = this.getIssuerSerialNumber();
        result = result * 59 + ($issuerSerialNumber == null ? 43 : $issuerSerialNumber.hashCode());
        String $skID = this.getSkID();
        result = result * 59 + ($skID == null ? 43 : $skID.hashCode());
        String $akID = this.getAkID();
        result = result * 59 + ($akID == null ? 43 : $akID.hashCode());
        String $notAfter = this.getNotAfter();
        result = result * 59 + ($notAfter == null ? 43 : $notAfter.hashCode());
        String $notBefore = this.getNotBefore();
        result = result * 59 + ($notBefore == null ? 43 : $notBefore.hashCode());
        String $certificate = this.getCertificate();
        result = result * 59 + ($certificate == null ? 43 : $certificate.hashCode());
        String $PID = this.getPID();
        result = result * 59 + ($PID == null ? 43 : $PID.hashCode());
        MultipartFile $certificateFile = this.getCertificateFile();
        result = result * 59 + ($certificateFile == null ? 43 : $certificateFile.hashCode());
        result = result * 59 + (this.isServiceLocaleUseMode() ? 79 : 97);
        String $serviceLocaleProtocol = this.getServiceLocaleProtocol();
        result = result * 59 + ($serviceLocaleProtocol == null ? 43 : $serviceLocaleProtocol.hashCode());
        String $serviceLocaleIp = this.getServiceLocaleIp();
        result = result * 59 + ($serviceLocaleIp == null ? 43 : $serviceLocaleIp.hashCode());
        result = result * 59 + this.getServiceLocalePort();
        String $serviceLocalePath = this.getServiceLocalePath();
        result = result * 59 + ($serviceLocalePath == null ? 43 : $serviceLocalePath.hashCode());
        result = result * 59 + (this.isOcspSignatureUseMode() ? 79 : 97);
        return result;
    }

    public String toString() {
        return "PkiCertificateVO(ID=" + this.getID() + ", DN=" + this.getDN() + ", serialNumber=" + this.getSerialNumber() + ", issuerDN=" + this.getIssuerDN() + ", issuerSerialNumber=" + this.getIssuerSerialNumber() + ", skID=" + this.getSkID() + ", akID=" + this.getAkID() + ", notAfter=" + this.getNotAfter() + ", notBefore=" + this.getNotBefore() + ", certificate=" + this.getCertificate() + ", PID=" + this.getPID() + ", certificateFile=" + this.getCertificateFile() + ", serviceLocaleUseMode=" + this.isServiceLocaleUseMode() + ", serviceLocaleProtocol=" + this.getServiceLocaleProtocol() + ", serviceLocaleIp=" + this.getServiceLocaleIp() + ", serviceLocalePort=" + this.getServiceLocalePort() + ", serviceLocalePath=" + this.getServiceLocalePath() + ", ocspSignatureUseMode=" + this.isOcspSignatureUseMode() + ")";
    }
}
