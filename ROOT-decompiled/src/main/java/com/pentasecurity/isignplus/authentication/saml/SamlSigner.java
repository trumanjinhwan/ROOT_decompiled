/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.jdom.Document
 *  org.jdom.Element
 *  org.jdom.output.XMLOutputter
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.pentasecurity.isignplus.authentication.saml;

import com.pentasecurity.isignplus.authentication.saml.SamlUtil;
import java.security.PrivateKey;
import java.security.Provider;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.security.interfaces.DSAPublicKey;
import java.security.interfaces.RSAPublicKey;
import java.util.ArrayList;
import java.util.Collections;
import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import javax.xml.crypto.dsig.keyinfo.KeyInfoFactory;
import javax.xml.crypto.dsig.keyinfo.KeyValue;
import javax.xml.crypto.dsig.keyinfo.X509Data;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.output.XMLOutputter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class SamlSigner {
    private static final Logger log = LoggerFactory.getLogger(SamlSigner.class);
    public static final String JSR_105_PROVIDER = "org.jcp.xml.dsig.internal.dom.XMLDSigRI";
    public static final String SAML_PROTOCOL_NS_URI_V20 = "urn:oasis:names:tc:SAML:2.0:protocol";

    private static Node getXmlSignatureInsertLocation(org.w3c.dom.Element elem) {
        Node insertLocation = null;
        NodeList nodeList = elem.getElementsByTagNameNS(SAML_PROTOCOL_NS_URI_V20, "Extensions");
        if (nodeList.getLength() != 0) {
            insertLocation = nodeList.item(nodeList.getLength() - 1);
        } else {
            nodeList = elem.getElementsByTagNameNS(SAML_PROTOCOL_NS_URI_V20, "Status");
            insertLocation = nodeList.item(nodeList.getLength() - 1);
        }
        return insertLocation;
    }

    private static Element signSamlElement(Element element, PrivateKey privKey, PublicKey pubKey) {
        try {
            SignatureMethod signatureMethod;
            String providerName = System.getProperty("jsr105Provider", JSR_105_PROVIDER).trim();
            XMLSignatureFactory sigFactory = XMLSignatureFactory.getInstance("DOM", (Provider)Class.forName(providerName).newInstance());
            ArrayList<Transform> envelopedTransform = new ArrayList<Transform>();
            envelopedTransform.add(sigFactory.newTransform("http://www.w3.org/2000/09/xmldsig#enveloped-signature", (TransformParameterSpec)null));
            envelopedTransform.add(sigFactory.newTransform("http://www.w3.org/2001/10/xml-exc-c14n#", (TransformParameterSpec)null));
            Reference ref = sigFactory.newReference("", sigFactory.newDigestMethod("http://www.w3.org/2000/09/xmldsig#sha1", null), envelopedTransform, null, null);
            if (pubKey instanceof DSAPublicKey) {
                signatureMethod = sigFactory.newSignatureMethod("http://www.w3.org/2000/09/xmldsig#dsa-sha1", null);
            } else if (pubKey instanceof RSAPublicKey) {
                signatureMethod = sigFactory.newSignatureMethod("http://www.w3.org/2000/09/xmldsig#rsa-sha1", null);
            } else {
                log.error("[SamlSigner] signSamlElement - Not found public key class type.");
                return null;
            }
            CanonicalizationMethod canonicalizationMethod = sigFactory.newCanonicalizationMethod("http://www.w3.org/2001/10/xml-exc-c14n#", (C14NMethodParameterSpec)null);
            SignedInfo signedInfo = sigFactory.newSignedInfo(canonicalizationMethod, signatureMethod, Collections.singletonList(ref));
            KeyInfoFactory keyInfoFactory = sigFactory.getKeyInfoFactory();
            KeyValue keyValuePair = keyInfoFactory.newKeyValue(pubKey);
            KeyInfo keyInfo = keyInfoFactory.newKeyInfo(Collections.singletonList(keyValuePair));
            org.w3c.dom.Element w3cElement = SamlUtil.toDom(element);
            DOMSignContext dsc = new DOMSignContext(privKey, (Node)w3cElement);
            Node xmlSigInsertionPoint = SamlSigner.getXmlSignatureInsertLocation(w3cElement);
            dsc.setNextSibling(xmlSigInsertionPoint);
            XMLSignature signature = sigFactory.newXMLSignature(signedInfo, keyInfo);
            signature.sign(dsc);
            return SamlUtil.toJdom(w3cElement);
        }
        catch (Exception e) {
            log.error("[SamlSigner] signSamlElement - Exception : " + e.getMessage());
            return null;
        }
    }

    private static Element signSamlElement(Element element, X509Certificate cert, PrivateKey privKey) {
        try {
            String providerName = System.getProperty("jsr105Provider", JSR_105_PROVIDER).trim();
            XMLSignatureFactory sigFactory = XMLSignatureFactory.getInstance("DOM", (Provider)Class.forName(providerName).newInstance());
            ArrayList<Transform> envelopedTransform = new ArrayList<Transform>();
            envelopedTransform.add(sigFactory.newTransform("http://www.w3.org/2000/09/xmldsig#enveloped-signature", (TransformParameterSpec)null));
            envelopedTransform.add(sigFactory.newTransform("http://www.w3.org/2001/10/xml-exc-c14n#", (TransformParameterSpec)null));
            Reference ref = sigFactory.newReference("", sigFactory.newDigestMethod("http://www.w3.org/2000/09/xmldsig#sha1", null), envelopedTransform, null, null);
            SignatureMethod signatureMethod = null;
            PublicKey pubKey = cert.getPublicKey();
            if (pubKey instanceof DSAPublicKey) {
                signatureMethod = sigFactory.newSignatureMethod("http://www.w3.org/2000/09/xmldsig#dsa-sha1", null);
            } else if (pubKey instanceof RSAPublicKey) {
                signatureMethod = sigFactory.newSignatureMethod("http://www.w3.org/2000/09/xmldsig#rsa-sha1", null);
            } else {
                log.error("[SamlSigner] signSamlElement - Not supported public key class type.");
            }
            CanonicalizationMethod canonicalizationMethod = sigFactory.newCanonicalizationMethod("http://www.w3.org/2001/10/xml-exc-c14n#", (C14NMethodParameterSpec)null);
            SignedInfo signedInfo = sigFactory.newSignedInfo(canonicalizationMethod, signatureMethod, Collections.singletonList(ref));
            KeyInfoFactory keyInfoFactory = sigFactory.getKeyInfoFactory();
            ArrayList<X509Certificate> x509Content = new ArrayList<X509Certificate>();
            x509Content.add(cert);
            X509Data xd = keyInfoFactory.newX509Data(x509Content);
            KeyInfo keyInfo = keyInfoFactory.newKeyInfo(Collections.singletonList(xd));
            org.w3c.dom.Element w3cElement = SamlUtil.toDom(element);
            DOMSignContext dsc = new DOMSignContext(privKey, (Node)w3cElement);
            Node xmlSigInsertionPoint = SamlSigner.getXmlSignatureInsertLocation(w3cElement);
            dsc.setNextSibling(xmlSigInsertionPoint);
            XMLSignature signature = sigFactory.newXMLSignature(signedInfo, keyInfo);
            signature.sign(dsc);
            return SamlUtil.toJdom(w3cElement);
        }
        catch (Exception e) {
            log.error("[SamlSigner] signSamlElement - Exception : " + e.getMessage());
            return null;
        }
    }

    public static String signXML(String samlResponse, PublicKey publicKey, PrivateKey privateKey) {
        Document doc = SamlUtil.createJdomDoc(samlResponse);
        if (doc != null) {
            Element signedElement = SamlSigner.signSamlElement(doc.getRootElement(), privateKey, publicKey);
            doc.setRootElement((Element)signedElement.detach());
            XMLOutputter xmlOutputter = new XMLOutputter();
            return xmlOutputter.outputString(doc);
        }
        log.error("[SamlSigner] signXML - Null document.");
        return null;
    }

    public static String signXML(String samlResponse, X509Certificate cert, PrivateKey privateKey) {
        Document doc = SamlUtil.createJdomDoc(samlResponse);
        if (doc != null) {
            Element signedElement = SamlSigner.signSamlElement(doc.getRootElement(), cert, privateKey);
            doc.setRootElement((Element)signedElement.detach());
            XMLOutputter xmlOutputter = new XMLOutputter();
            return xmlOutputter.outputString(doc);
        }
        log.error("[SamlSigner] signXML - Null document.");
        return null;
    }
}
