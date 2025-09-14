/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.tomcat.util.codec.binary.Base64
 *  org.jdom.Document
 *  org.jdom.Element
 *  org.jdom.input.DOMBuilder
 *  org.jdom.input.SAXBuilder
 *  org.jdom.output.XMLOutputter
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.pentasecurity.isignplus.authentication.saml;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import java.util.TimeZone;
import javax.xml.parsers.DocumentBuilderFactory;
import org.apache.tomcat.util.codec.binary.Base64;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.input.DOMBuilder;
import org.jdom.input.SAXBuilder;
import org.jdom.output.XMLOutputter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SamlUtil {
    private static final Logger log = LoggerFactory.getLogger(SamlUtil.class);
    private static Random random = new Random();
    private static final char[] charMapping = new char[]{'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p'};

    public static String readFileContents(String path) {
        StringBuffer contents = new StringBuffer();
        BufferedReader input = null;
        try {
            input = new BufferedReader(new FileReader(new File(path)));
            String line = null;
            while ((line = input.readLine()) != null) {
                contents.append(line);
            }
            input.close();
            return contents.toString();
        }
        catch (Exception e) {
            log.error("[SamlUtil] readFileContents - Exception : " + e.getMessage());
            return null;
        }
    }

    public static org.w3c.dom.Document toDom(Document doc) {
        try {
            XMLOutputter xmlOutputter = new XMLOutputter();
            StringWriter elemStrWriter = new StringWriter();
            xmlOutputter.output(doc, (Writer)elemStrWriter);
            byte[] xmlBytes = elemStrWriter.toString().getBytes();
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            return dbf.newDocumentBuilder().parse(new ByteArrayInputStream(xmlBytes));
        }
        catch (Exception e) {
            log.error("[SamlUtil] toDom - Exception : " + e.getMessage());
            return null;
        }
    }

    public static org.w3c.dom.Element toDom(Element element) {
        return SamlUtil.toDom(element.getDocument()).getDocumentElement();
    }

    public static Element toJdom(org.w3c.dom.Element e) {
        DOMBuilder builder = new DOMBuilder();
        Element jdomElem = builder.build(e);
        return jdomElem;
    }

    public static Document createJdomDoc(String xmlString) {
        try {
            SAXBuilder builder = new SAXBuilder();
            Document doc = builder.build((InputStream)new ByteArrayInputStream(xmlString.getBytes()));
            return doc;
        }
        catch (Exception e) {
            log.error("[SamlUtil] createJdomDoc - Exception : " + e.getMessage());
            return null;
        }
    }

    public static PublicKey getPublicKey(String publicKeyValue) {
        try {
            publicKeyValue = publicKeyValue.replace(" ", "");
            String publicKeyS = "-----BEGIN CERTIFICATE-----\n" + publicKeyValue + "\n-----END CERTIFICATE-----";
            ByteArrayInputStream decoded = new ByteArrayInputStream(publicKeyS.getBytes());
            CertificateFactory cf = CertificateFactory.getInstance("X509");
            X509Certificate c = (X509Certificate)cf.generateCertificate(decoded);
            ((InputStream)decoded).close();
            return c.getPublicKey();
        }
        catch (Exception e) {
            log.error("[SamlUtil] getPublicKey - Exception : " + e.getMessage());
            return null;
        }
    }

    public static PrivateKey getPrivateKey(String PrivateKey_Value) {
        PrivateKey_Value = PrivateKey_Value.replace(" ", "");
        Base64 b64 = new Base64();
        byte[] decoded = b64.decode(PrivateKey_Value.getBytes());
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decoded);
        try {
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePrivate(spec);
        }
        catch (Exception e) {
            log.error("[SamlUtil] getPrivateKey - Exception : " + e.getMessage());
            return null;
        }
    }

    public static String createID() {
        byte[] bytes = new byte[20];
        random.nextBytes(bytes);
        char[] chars = new char[40];
        for (int i = 0; i < bytes.length; ++i) {
            int left = bytes[i] >> 4 & 0xF;
            int right = bytes[i] & 0xF;
            chars[i * 2] = charMapping[left];
            chars[i * 2 + 1] = charMapping[right];
        }
        return String.valueOf(chars);
    }

    public static String getDateAndTime() {
        SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        TimeZone tz = TimeZone.getTimeZone("GMT");
        dayFormat.setTimeZone(tz);
        timeFormat.setTimeZone(tz);
        Date date = new Date();
        return dayFormat.format(date) + 'T' + timeFormat.format(date) + 'Z';
    }
}
