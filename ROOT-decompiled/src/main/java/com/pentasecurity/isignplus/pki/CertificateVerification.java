/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.github.scribejava.core.java8.Base64
 *  com.penta.sdk.bs.IssacCERTIFICATE
 *  com.penta.sdk.bs.IssacCERTIFICATES
 *  com.penta.sdk.bs.IssacCRL
 *  com.penta.sdk.bs.IssacPOLICYCONTEXT
 *  com.penta.sdk.bs.IssacPRIVATEKEY
 *  com.penta.sdk.bs.IssacSDKException
 *  com.penta.sdk.dl.IssacDLCONTEXT
 *  com.penta.sdk.easig.IssacEASIGCONTEXT
 *  com.penta.sdk.va.IssacCERTSTATUS
 *  com.penta.sdk.va.IssacOCSPREQUEST
 *  com.penta.sdk.va.IssacOCSPRESPONSE
 *  com.penta.sdk.va.IssacVACONTEXT
 *  com.pentasecurity.isignplus.cipher.CipherUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  org.bouncycastle.asn1.ASN1InputStream
 *  org.bouncycastle.asn1.ASN1OctetString
 *  org.bouncycastle.asn1.ASN1Primitive
 *  org.bouncycastle.asn1.DEROctetString
 *  org.bouncycastle.asn1.x509.AuthorityKeyIdentifier
 *  org.bouncycastle.asn1.x509.Extension
 *  org.bouncycastle.asn1.x509.SubjectKeyIdentifier
 *  org.bouncycastle.jce.provider.BouncyCastleProvider
 *  org.bouncycastle.pqc.math.linearalgebra.ByteUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.pki;

import com.github.scribejava.core.java8.Base64;
import com.penta.sdk.bs.IssacCERTIFICATE;
import com.penta.sdk.bs.IssacCERTIFICATES;
import com.penta.sdk.bs.IssacCRL;
import com.penta.sdk.bs.IssacPOLICYCONTEXT;
import com.penta.sdk.bs.IssacPRIVATEKEY;
import com.penta.sdk.bs.IssacSDKException;
import com.penta.sdk.dl.IssacDLCONTEXT;
import com.penta.sdk.easig.IssacEASIGCONTEXT;
import com.penta.sdk.va.IssacCERTSTATUS;
import com.penta.sdk.va.IssacOCSPREQUEST;
import com.penta.sdk.va.IssacOCSPRESPONSE;
import com.penta.sdk.va.IssacVACONTEXT;
import com.pentasecurity.isignplus.cipher.CipherUtil;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.pki.internal.PkiMapper;
import com.pentasecurity.isignplus.pki.model.PkiCertificateVO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Date;
import org.bouncycastle.asn1.ASN1InputStream;
import org.bouncycastle.asn1.ASN1OctetString;
import org.bouncycastle.asn1.ASN1Primitive;
import org.bouncycastle.asn1.DEROctetString;
import org.bouncycastle.asn1.x509.AuthorityKeyIdentifier;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.SubjectKeyIdentifier;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.pqc.math.linearalgebra.ByteUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

public class CertificateVerification {
    private static final Logger log = LoggerFactory.getLogger(CertificateVerification.class);
    private PkiMapper pkiMapper;
    private CertificateFactory certFactory;
    public byte[] pbChallenge;
    public byte[] pbResponse;
    public static final int ISSAC_SUCCESS = 0;
    public static final int ISSAC_FAIL = -100;
    public static final int ISSAC_INVALID_INPUT = 70000;
    public static final int ISSAC_FAIL_CTL = 70080;
    public static final int ISSAC_CERT_REVOCATED = 70102;
    public static final int ISSAC_CERT_EXPIRED = 70103;
    private static final String CACERT_ATTNAME = "cACertificate";
    private static final String CACERT_ATTNAME_BIN = "cACertificate;binary";
    private static final String CRL_ATTR = "certificaterevocationlist";
    private static final String CRL_ATTR_BIN = "certificaterevocationlist;binary";

    public CertificateVerification(String pbChallenge, String pbResponse, PkiMapper pkiMapper) {
        this.pbChallenge = Base64.getDecoder().decode(pbChallenge);
        this.pbResponse = Base64.getDecoder().decode(pbResponse);
        this.pkiMapper = pkiMapper;
        Security.addProvider((Provider)new BouncyCastleProvider());
        try {
            this.certFactory = CertificateFactory.getInstance("X.509", "BC");
        }
        catch (CertificateException e) {
            log.error("[CertificateVerification] CertificateVerification - CertificateException : {}", (Object)e.getMessage());
        }
        catch (NoSuchProviderException e) {
            log.error("[CertificateVerification] CertificateVerification - NoSuchProviderException : {}", (Object)e.getMessage());
        }
    }

    public void ocspAuthenticate(String b64OcspSigCert, String b64OcspSigPrivKeyEnc, String hmacKey) throws Exception {
        int ER_NOT_DEFINED_EXTENSION = 70013;
        int ER_OCSP_REQUEST_SEND_TO_SERVER = 76154;
        boolean OCSP_RESPONSE_GOOD = true;
        int OCSP_RESPONSE_REVOCATED = 2;
        int OCSP_RESPONSE_UNKNOWN = 3;
        boolean serviceLocaleFromAIA = true;
        IssacEASIGCONTEXT eaContext = new IssacEASIGCONTEXT();
        IssacCERTIFICATE clientCert = new IssacCERTIFICATE();
        IssacCERTIFICATE issuerCert = new IssacCERTIFICATE();
        IssacCERTIFICATE ownCert = new IssacCERTIFICATE();
        IssacPRIVATEKEY privKey = new IssacPRIVATEKEY();
        IssacVACONTEXT vaContext = new IssacVACONTEXT();
        IssacOCSPREQUEST ocspRequest = new IssacOCSPREQUEST();
        IssacOCSPRESPONSE ocspResponse = new IssacOCSPRESPONSE();
        IssacCERTSTATUS certStatus = new IssacCERTSTATUS();
        PkiCertificateVO issuerCertificateVO = null;
        try {
            int issac_err = eaContext.AuthenticatePeerMessage(this.pbChallenge, this.pbResponse);
            if (issac_err != 0) {
                log.error("[CertificateVerification] ocspAuthentcate - PKI_CHALLENGE_RESPONSE_ERROR");
                log.error("challenge : " + this.pbChallenge);
                log.error("response : " + this.pbResponse);
                throw new ISignPlusException(ISignPlusErrorCode.PKI_CHALLENGE_RESPONSE_ERROR, LogCode.USER_LOG_LOGIN_PKI_CHALLENGE_RESPONSE_ERROR, new String[0]);
            }
            eaContext.GetPeerCertificate(clientCert);
            try {
                issuerCertificateVO = this.getIssuerCertFromDB(clientCert);
            }
            catch (CertificateException certEx) {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_OCSP_USER_CERT_FORMAT_ERROR, LogCode.USER_LOG_LOGIN_PKI_OCSP_USER_CERT_FORMAT_ERROR, new String[0]);
            }
            if (issuerCertificateVO == null) {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_OCSP_CA_CERT_NOT_EXISTS, LogCode.USER_LOG_LOGIN_PKI_OCSP_CA_CERT_NOT_EXISTS, new String[0]);
            }
            issuerCert.Read_Memory(Base64.getDecoder().decode(issuerCertificateVO.getCertificate()));
            issac_err = clientCert.VerifyCert(issuerCert);
            if (issac_err != 0) {
                log.error("[CertificateVerification] ocspAuthentcate - PKI_OCSP_USER_CERT_SIGNATURE_VERIFY_FAIL issac_err : " + issac_err);
                throw new ISignPlusException(ISignPlusErrorCode.PKI_OCSP_USER_CERT_SIGNATURE_VERIFY_FAIL, LogCode.USER_LOG_LOGIN_PKI_OCSP_USER_CERT_SIGNATURE_VERIFY_FAIL, new String[]{" error code : " + issac_err});
            }
            if (issuerCertificateVO.isServiceLocaleUseMode()) {
                if (issuerCertificateVO.getServiceLocalePath() == null || issuerCertificateVO.getServiceLocalePath().equals("")) {
                    vaContext.Set(issuerCertificateVO.getServiceLocaleProtocol().trim(), issuerCertificateVO.getServiceLocaleIp().trim(), issuerCertificateVO.getServiceLocalePort(), null, null);
                } else {
                    vaContext.Set(issuerCertificateVO.getServiceLocaleProtocol().trim(), issuerCertificateVO.getServiceLocaleIp().trim(), issuerCertificateVO.getServiceLocalePort(), issuerCertificateVO.getServiceLocalePath().trim(), null);
                }
                serviceLocaleFromAIA = false;
            } else {
                clientCert.GetAIAS();
                vaContext.Set("http", "0.0.0.0", 0, clientCert);
                serviceLocaleFromAIA = true;
            }
            IssacCERTIFICATES targetCertList = new IssacCERTIFICATES();
            targetCertList.AddCertificate(clientCert);
            IssacCERTIFICATES targetCertIssuerList = new IssacCERTIFICATES();
            targetCertIssuerList.AddCertificate(issuerCert);
            ocspRequest.Make(targetCertList, targetCertIssuerList, 385);
            if (issuerCertificateVO.isOcspSignatureUseMode()) {
                if (!(b64OcspSigCert == null || b64OcspSigCert.equals("")) && !(b64OcspSigPrivKeyEnc == null || b64OcspSigPrivKeyEnc.equals(""))) {
                    byte[] plainPrivKey = CipherUtil.decryptSeed((byte[])Base64.getDecoder().decode(b64OcspSigPrivKeyEnc), (String)hmacKey);
                    ownCert.Read_Memory(Base64.getDecoder().decode(b64OcspSigCert));
                    privKey.Read_Memory(plainPrivKey, "");
                    ocspRequest.MakeSign(ownCert, privKey, 385);
                } else {
                    throw new ISignPlusException(ISignPlusErrorCode.PKI_OCSP_SERVER_SIGNATURE_KEYPAIR_NOT_SETS, LogCode.USER_LOG_LOGIN_PKI_OCSP_SERVER_SIGNATURE_KEYPAIR_NOT_SETS, new String[0]);
                }
            }
            ocspRequest.SendToServer_timeout(vaContext, 4);
            issac_err = ocspResponse.ReceiveFromServer(vaContext);
            if (issac_err != 0) {
                log.error("[CertificateVerification] ocspAuthentcate - PKI_OCSP_RESPONSE_READ_ERROR issac_err : " + issac_err);
                throw new ISignPlusException(ISignPlusErrorCode.PKI_OCSP_RESPONSE_READ_ERROR, LogCode.USER_LOG_LOGIN_PKI_OCSP_RESPONSE_READ_ERROR, new String[]{" error code : " + issac_err});
            }
            issac_err = ocspResponse.CheckValid(ocspRequest);
            if (issac_err != 0) {
                log.error("[CertificateVerification] ocspAuthentcate - PKI_OCSP_RESPONSE_VALIDITY_ERROR issac_err : " + issac_err);
                throw new ISignPlusException(ISignPlusErrorCode.PKI_OCSP_RESPONSE_VALIDITY_ERROR, LogCode.USER_LOG_LOGIN_PKI_OCSP_RESPONSE_VALIDITY_ERROR, new String[]{" error code : " + issac_err});
            }
            certStatus.GetCertStatus(ocspResponse);
            int status = certStatus.GetSingleStatus(0);
            if (status != 1) {
                if (status == 2) {
                    throw new ISignPlusException(ISignPlusErrorCode.PKI_OCSP_CERT_REVOCATED, LogCode.USER_LOG_LOGIN_PKI_OCSP_CERT_REVOCATED, new String[0]);
                }
                if (status == 3) {
                    throw new ISignPlusException(ISignPlusErrorCode.PKI_OCSP_CERT_UNKNOWN, LogCode.USER_LOG_LOGIN_PKI_OCSP_CERT_UNKNOWN, new String[0]);
                }
            }
        }
        catch (IssacSDKException issacEx) {
            if (70013 == issacEx.returnedValue()) {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_OCSP_USER_CERT_AIA_NOT_EXISTS, LogCode.USER_LOG_LOGIN_PKI_OCSP_USER_CERT_AIA_NOT_EXISTS, new String[0]);
            }
            if (76154 == issacEx.returnedValue()) {
                log.error("[CertificateVerification] ocspAuthentcate - OCSP SERVER CONEECTION TIME OUT!! CHECK OCSP SERVER STATUS!");
                if (serviceLocaleFromAIA) {
                    log.error("AIA from user certifacate : " + clientCert.GetAIAS());
                } else {
                    log.error("AIA from Service Locale Config : " + issuerCertificateVO.getServiceLocaleProtocol() + "://" + issuerCertificateVO.getServiceLocaleIp() + ":" + issuerCertificateVO.getServiceLocalePort() + issuerCertificateVO.getServiceLocalePath());
                }
                throw new ISignPlusException(ISignPlusErrorCode.PKI_OCSP_SERVER_CONNECTION_TIMEOUT_ERROR, LogCode.USER_LOG_LOGIN_PKI_OCSP_SERVER_CONNECTION_TIMEOUT_ERROR, new String[0]);
            }
            throw issacEx;
        }
        catch (ISignPlusException isignEx) {
            throw isignEx;
        }
        catch (Exception ex) {
            throw ex;
        }
        finally {
            vaContext.Delete();
            ocspRequest.Delete();
            ocspResponse.Delete();
            certStatus.Delete();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void crlAuthentcate(boolean useVerifyCertCrl) {
        int issac_err;
        IssacEASIGCONTEXT eaContext = new IssacEASIGCONTEXT();
        IssacCERTIFICATE clientCert = new IssacCERTIFICATE();
        IssacCERTIFICATES caCerts = new IssacCERTIFICATES();
        IssacPOLICYCONTEXT policies = new IssacPOLICYCONTEXT();
        IssacCERTIFICATES trustedCerts = new IssacCERTIFICATES();
        IssacCRL crl = new IssacCRL();
        try {
            issac_err = eaContext.AuthenticatePeerMessage(this.pbChallenge, this.pbResponse);
            if (issac_err == 0) {
                eaContext.GetPeerCertificate(clientCert);
            }
            if ((issac_err = useVerifyCertCrl ? this.buildCertChain(clientCert, caCerts, trustedCerts, crl, false) : this.buildCertChain(clientCert, caCerts, trustedCerts, null, true)) == 0) {
                Date now = new Date();
                issac_err = useVerifyCertCrl ? eaContext.AuthenticatePeer(this.pbChallenge, this.pbResponse, caCerts, trustedCerts, policies, crl, now, 4) : eaContext.AuthenticatePeer(this.pbChallenge, this.pbResponse, caCerts, trustedCerts, policies, null, now, 4);
            }
        }
        catch (IssacSDKException e) {
            log.error("[CertificateVerification] crlAuthentcate - IssacSDKException : {}", (Object)e.toString());
            log.error("[CertificateVerification] crlAuthentcate - IssacSDKException : {}", (Object)e.returnedValue());
            issac_err = e.returnedValue();
        }
        catch (CertificateException e) {
            log.error("[CertificateVerification] crlAuthentcate - CertificateException : {}", (Object)e.getMessage());
            issac_err = -100;
        }
        finally {
            eaContext.Delete();
            clientCert.Delete();
            caCerts.Delete();
            policies.Delete();
            trustedCerts.Delete();
            crl.Delete();
        }
        log.debug("verify User Certificate result : " + issac_err);
        switch (issac_err) {
            case 70000: {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_REGISTER_FAIL_CERTIFICATE_INVALID_INPUT_FAIL.getValue(), LogCode.USER_LOG_LOGIN_USER_PKI_CERT_INVALID_INPUT_FAIL.getLogCode(), new String[0]);
            }
            case 70102: {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_REGISTER_FAIL_CERTIFICATE_CRL_VERIFY_FAIL.getValue(), LogCode.USER_LOG_LOGIN_USER_PKI_CERT_CRL_VERIFY_FAIL.getLogCode(), new String[0]);
            }
            case 70103: {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_REGISTER_FAIL_CERTIFICATE_EXPIRED_VERIFY_FAIL.getValue(), LogCode.USER_LOG_LOGIN_USER_PKI_CERT_EXPIRED_VERIFY_FAIL.getLogCode(), new String[0]);
            }
            case 70080: {
                throw new ISignPlusException(ISignPlusErrorCode.PKI_REGISTER_FAIL_CERTIFICATE_CTL_VERIFY_FAIL.getValue(), LogCode.USER_LOG_LOGIN_USER_PKI_CERT_CTL_VERIFY_FAIL.getLogCode(), new String[0]);
            }
        }
        if (issac_err != 0) {
            throw new ISignPlusException(ISignPlusErrorCode.PKI_REGISTER_FAIL_CERTIFICATE_VERIFY_FAIL.getValue(), LogCode.USER_LOG_LOGIN_USER_PKI_CERT_VERIFY_FAIL.getLogCode(), new String[]{" error code : " + issac_err});
        }
    }

    @Transactional(readOnly=true)
    public void insertCertificateInfo(PkiCertificateVO certificateVO) {
        try {
            CertificateFactory certFactory = CertificateFactory.getInstance("X.509", "BC");
            ByteArrayInputStream certInputStream = new ByteArrayInputStream(Base64.getDecoder().decode(certificateVO.getCertificate()));
            X509Certificate CACert = (X509Certificate)certFactory.generateCertificate(certInputStream);
            String DN = "";
            String issuerDN = "";
            String serialNumber = "";
            String issuerSerialNumber = "";
            String ID = "";
            String PID = "";
            String notAfter = "";
            String notBefore = "";
            String akID = "";
            String skID = "";
            ASN1OctetString akiOc = ASN1OctetString.getInstance((Object)CACert.getExtensionValue(Extension.authorityKeyIdentifier.getId()));
            if (akiOc != null) {
                AuthorityKeyIdentifier authorityKeyID = AuthorityKeyIdentifier.getInstance((Object)akiOc.getOctets());
                BigInteger issuerSN = authorityKeyID.getAuthorityCertSerialNumber();
                akID = ByteUtils.toHexString((byte[])authorityKeyID.getKeyIdentifier(), (String)"", (String)"");
                if (issuerSN != null) {
                    issuerSerialNumber = issuerSN.toString();
                }
            }
            SubjectKeyIdentifier subjectKeyID = null;
            try {
                subjectKeyID = SubjectKeyIdentifier.getInstance((Object)this.getValueFromNode(CACert.getExtensionValue(Extension.subjectKeyIdentifier.getId())));
                skID = ByteUtils.toHexString((byte[])subjectKeyID.getKeyIdentifier(), (String)"", (String)"");
            }
            catch (IOException e) {
                e.printStackTrace();
            }
            DN = CACert.getSubjectDN().toString();
            serialNumber = CACert.getSerialNumber().toString();
            issuerDN = CACert.getIssuerDN().toString();
            notAfter = CACert.getNotAfter().toString();
            notBefore = CACert.getNotBefore().toString();
            ID = issuerDN + "_" + serialNumber;
            certificateVO.setID(ID);
            certificateVO.setDN(DN);
            certificateVO.setSerialNumber(serialNumber);
            certificateVO.setIssuerDN(issuerDN);
            certificateVO.setIssuerSerialNumber(issuerSerialNumber);
            certificateVO.setAkID(akID);
            certificateVO.setSkID(skID);
            certificateVO.setNotAfter(notAfter);
            certificateVO.setNotBefore(notBefore);
            if (DN.equals(issuerDN)) {
                PID = "";
            } else {
                PkiCertificateVO issuerCertificateVO = this.pkiMapper.findCertificateByCertInfo(certificateVO);
                if (issuerCertificateVO == null) {
                    return;
                }
                PID = issuerCertificateVO.getID();
            }
            certificateVO.setPID(PID);
            this.pkiMapper.insertCertificateInfo(certificateVO);
        }
        catch (CertificateException e) {
            e.printStackTrace();
        }
        catch (NoSuchProviderException e) {
            e.printStackTrace();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private int buildCertChain(IssacCERTIFICATE cert, IssacCERTIFICATES caCerts, IssacCERTIFICATES trustedCerts, IssacCRL crl, boolean isClosedNetwork) throws CertificateException {
        int ret;
        if (this.isRootCACert(cert)) {
            boolean verifiedCtl = true;
            if (verifiedCtl) {
                trustedCerts.AddCertificate(cert);
                return 0;
            }
            log.error("[CertificateVerification] buildCertChain - CTL FAIL");
            return 70080;
        }
        IssacCERTIFICATE issuerCert = new IssacCERTIFICATE();
        try {
            PkiCertificateVO issuerCertificateVO = this.getIssuerCertFromDB(cert);
            if (issuerCertificateVO != null) {
                issuerCert.Read_Memory(Base64.getDecoder().decode(issuerCertificateVO.getCertificate()));
            } else if (!isClosedNetwork) {
                issuerCert.Read_Memory(this.getIssuerCertFromLdap(cert));
                if (this.isRootCACert(issuerCert)) {
                    log.error("[CertificateVerification] buildCertChain - CTL FAIL");
                    throw new ISignPlusException(ISignPlusErrorCode.PKI_REGISTER_FAIL_CERTIFICATE_CTL_VERIFY_FAIL.getValue(), LogCode.USER_LOG_LOGIN_USER_PKI_CERT_CTL_VERIFY_FAIL.getLogCode(), new String[]{" - RootCA : " + issuerCert.GetSubjectName()});
                }
            }
            if (crl != null) {
                int n = this.getCRL(crl, cert, issuerCert);
            }
            caCerts.AddCertificate(issuerCert);
            ret = this.buildCertChain(issuerCert, caCerts, trustedCerts, null, isClosedNetwork);
            if (ret != 0) {
                int n = ret;
                return n;
            }
            if (issuerCertificateVO == null) {
                issuerCertificateVO = new PkiCertificateVO();
                issuerCertificateVO.setCertificate(Base64.getEncoder().encodeToString(issuerCert.Write_Memory()));
                this.insertCertificateInfo(issuerCertificateVO);
            }
        }
        catch (IssacSDKException e) {
            log.error("[CertificateVerification] buildCertChain - IssacSDKException : {}", (Object)e.toString());
            log.error("[CertificateVerification] buildCertChain - IssacSDKException : {}", (Object)e.returnedValue());
            ret = e.returnedValue();
        }
        finally {
            issuerCert.Delete();
        }
        return ret;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private int getCRL(IssacCRL crl, IssacCERTIFICATE cert, IssacCERTIFICATE issuerCert) {
        IssacDLCONTEXT dl = new IssacDLCONTEXT();
        try {
            IssacDLCONTEXT.ReadCDPCERTIFICATEREVLIST((IssacCRL)crl, (IssacCERTIFICATE)cert, (String)CRL_ATTR);
            int n = crl.Verify(issuerCert);
            return n;
        }
        catch (IssacSDKException e) {
            IssacDLCONTEXT.ReadCDPCERTIFICATEREVLIST((IssacCRL)crl, (IssacCERTIFICATE)cert, (String)CRL_ATTR_BIN);
            int n = crl.Verify(issuerCert);
            return n;
        }
        finally {
            dl.Delete();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private byte[] getCaCertFromLdap(IssacCERTIFICATE cert, String hostName, int hostPort, String DN) {
        IssacCERTIFICATE[] certArray = null;
        IssacDLCONTEXT dl = new IssacDLCONTEXT();
        try {
            dl.Set(hostName, hostPort, "");
            certArray = dl.ReadCERTIFICATE(DN, CACERT_ATTNAME);
            byte[] byArray = certArray[0].Write_Memory();
            return byArray;
        }
        catch (IssacSDKException e) {
            certArray = dl.ReadCERTIFICATE(DN, CACERT_ATTNAME_BIN);
            byte[] byArray = certArray[0].Write_Memory();
            return byArray;
        }
        catch (Exception e) {
            log.error("[CertificateVerification] getCaCertFromLdap - Exception : {}", (Object)e.getMessage());
            byte[] byArray = null;
            return byArray;
        }
        finally {
            log.debug("[CertificateVerification] getCaCertFromLdap - finally");
            IssacDLCONTEXT.DeleteCERTIFICATEarray((IssacCERTIFICATE[])certArray);
            dl.Delete();
        }
    }

    private byte[] getIssuerCertFromLdap(IssacCERTIFICATE cert) {
        String crldp = cert.GetCDP();
        int hostStart = crldp.indexOf("://");
        int hostEnd = crldp.indexOf("/", hostStart += 3);
        String host = crldp.substring(hostStart, hostEnd);
        int hostNameEnd = host.indexOf(":");
        String hostName = host.substring(0, hostNameEnd);
        int hostPort = Integer.parseInt(host.substring(hostNameEnd + 1));
        return this.getCaCertFromLdap(cert, hostName, hostPort, cert.GetIssuerName());
    }

    private PkiCertificateVO getIssuerCertFromDB(IssacCERTIFICATE cert) throws CertificateException {
        PkiCertificateVO certificateVO = new PkiCertificateVO();
        String issuerDN = "";
        String issuerSerialNumber = "";
        String akID = "";
        ByteArrayInputStream certInputStream = new ByteArrayInputStream(cert.Write_Memory());
        X509Certificate x509Cert = (X509Certificate)this.certFactory.generateCertificate(certInputStream);
        ASN1OctetString akiOc = ASN1OctetString.getInstance((Object)x509Cert.getExtensionValue(Extension.authorityKeyIdentifier.getId()));
        if (akiOc != null) {
            AuthorityKeyIdentifier authorityKeyID = AuthorityKeyIdentifier.getInstance((Object)akiOc.getOctets());
            BigInteger issuerSN = authorityKeyID.getAuthorityCertSerialNumber();
            akID = ByteUtils.toHexString((byte[])authorityKeyID.getKeyIdentifier(), (String)"", (String)"");
            if (issuerSN != null) {
                issuerSerialNumber = issuerSN.toString();
            }
        }
        issuerDN = x509Cert.getIssuerDN().toString();
        certificateVO.setIssuerDN(issuerDN);
        certificateVO.setIssuerSerialNumber(issuerSerialNumber);
        certificateVO.setAkID(akID);
        PkiCertificateVO issuerCertificateVO = this.pkiMapper.findCertificateByCertInfo(certificateVO);
        return issuerCertificateVO;
    }

    private boolean isRootCACert(IssacCERTIFICATE cert) {
        String isserDN;
        String DN = cert.GetSubjectName();
        return DN.equals(isserDN = cert.GetIssuerName());
    }

    private ASN1Primitive getValueFromNode(byte[] extension) throws IOException {
        ASN1InputStream aisExtension = new ASN1InputStream((InputStream)new ByteArrayInputStream(extension));
        DEROctetString oct = (DEROctetString)aisExtension.readObject();
        aisExtension.close();
        ASN1InputStream ais2 = new ASN1InputStream(oct.getOctets());
        ASN1Primitive value = ais2.readObject();
        ais2.close();
        return value;
    }
}
