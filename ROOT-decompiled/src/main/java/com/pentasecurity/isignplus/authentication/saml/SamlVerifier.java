/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.pentasecurity.isignplus.authentication.saml;

import java.io.ByteArrayInputStream;
import java.security.Provider;
import java.security.PublicKey;
import java.util.Base64;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.parsers.DocumentBuilderFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class SamlVerifier {
    private static final Logger log = LoggerFactory.getLogger(SamlVerifier.class);
    public static final String JSR_105_PROVIDER = "org.jcp.xml.dsig.internal.dom.XMLDSigRI";

    public static boolean verifyXML(String signedXml, PublicKey pubKey) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            String decodedSignedXml = new String(Base64.getDecoder().decode(signedXml));
            Document encDoc = dbf.newDocumentBuilder().parse(new ByteArrayInputStream(decodedSignedXml.getBytes()));
            NodeList nl = encDoc.getElementsByTagNameNS("http://www.w3.org/2000/09/xmldsig#", "Signature");
            if (nl.getLength() == 0) {
                log.error("[SamlVerifier] verifyXML - Not found signature element.");
                return false;
            }
            String providerName = System.getProperty("jsr105Provider", JSR_105_PROVIDER);
            XMLSignatureFactory fac = XMLSignatureFactory.getInstance("DOM", (Provider)Class.forName(providerName).newInstance());
            Node sigNode = nl.item(0);
            DOMValidateContext valContext = new DOMValidateContext(pubKey, sigNode);
            valContext.setIdAttributeNS((Element)sigNode.getParentNode(), null, "ID");
            XMLSignature signature = fac.unmarshalXMLSignature(valContext);
            return signature.validate(valContext);
        }
        catch (Exception e) {
            e.printStackTrace();
            log.error("[SamlVerifier] verifyXML - Exception : " + e.getMessage());
            return false;
        }
    }
}
