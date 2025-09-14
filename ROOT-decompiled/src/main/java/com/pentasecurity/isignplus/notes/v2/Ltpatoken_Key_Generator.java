/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.pentasecurity.isignplus.notes.v2;

import com.pentasecurity.isignplus.notes.v2.ltpa.Ltpa1Generator;
import com.pentasecurity.isignplus.notes.v2.ltpa.Ltpa2Generator;
import com.pentasecurity.isignplus.notes.v2.ltpa.LtpaUtils;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Ltpatoken_Key_Generator {
    private static final Logger log = LoggerFactory.getLogger(Ltpatoken_Key_Generator.class);
    private String message = "\uc0dd\uc131 \uc131\uacf5";
    private String file = "";
    private String LtpaCreationDate = "";
    private String LtpaVersion = "";
    private String Ltpa3DESKey = "";
    private String LtpaCreationHost = "";
    private String LtpaPrivateKey = "";
    private String LtpaRealm = "";
    private String LtpaPublicKey = "";
    private String ltpatoken_v1 = "";
    private String ltpatoken_v2 = "";

    public static void main(String[] args) throws Exception {
        String key = "qwerty12";
        String domain_Name = ".pentasecurity.com";
        String file_Path = "/opt/penta/isign/keys/";
        String file_Name = "ltpatoken.key";
        String realm = "defaultWIMFileBasedRealm";
        log.debug("key:" + key);
        log.debug("domain_Name:" + domain_Name);
        log.debug("file_Path:" + file_Path);
        log.debug("file_Name:" + file_Name);
        log.debug("realm:" + realm);
        Ltpatoken_Key_Generator kg = new Ltpatoken_Key_Generator();
        if (kg.Ltpatoken_Key_File_Generator(key, domain_Name, realm, file_Path, file_Name)) {
            if (kg.Ltpatoken_Key_File_Verification(key, file_Path + file_Name)) {
                long exp = System.currentTimeMillis() + 1800000L;
                String uid = "CN=penta01,OU=penta01,O=Penta_Sec";
                Ltpa1Generator gen1 = new Ltpa1Generator();
                gen1.set(key);
                gen1.setWSTypeKeyInfo(kg.getLtpa3DESKey(), kg.getLtpaPublicKey(), kg.getLtpaPrivateKey());
                gen1.setTokenInfo(uid, realm, exp);
                log.debug("=========================================================v1");
                log.debug("version: " + gen1.getVersion());
                log.debug("UserDate: " + gen1.getUserData());
                log.debug("exDate: " + gen1.getExpireTime());
                log.debug("sign: " + gen1.getSign());
                log.debug("token plain: " + gen1.getTokenBeforeEncypt());
                log.debug("token: " + gen1.getToken());
                log.debug("=========================================================v1");
                Ltpa2Generator gen2 = new Ltpa2Generator();
                gen2.set(key);
                gen2.setWSTypeKeyInfo(kg.getFile());
                gen2.setTokenInfo(uid, realm, exp);
                log.debug("=========================================================v2");
                log.debug("version: " + gen2.getVersion());
                log.debug("UserDate: " + gen2.getUserData());
                log.debug("exDate: " + gen2.getExpireTime());
                log.debug("sign: " + gen2.getSign());
                log.debug("token plain: " + gen2.getTokenBeforeEncypt());
                log.debug("token: " + gen2.getToken());
                log.debug("=========================================================v2");
                String ltpaTokenV1 = gen1.getToken();
                String ltpaTokenV2 = gen2.getToken();
                try {
                    LtpaUtils util = new LtpaUtils(key);
                    String v1 = util.tokenViewer(ltpaTokenV1, kg.getLtpa3DESKey(), util.Ltpatoken_v1);
                    String v2 = util.tokenViewer(ltpaTokenV2, kg.getLtpa3DESKey(), util.Ltpatoken_v2);
                    log.debug("ltpaTokenV1: " + v1);
                    log.debug("ltpaTokenV2: " + v2);
                }
                catch (Exception e) {
                    log.debug("Exception: " + e.toString());
                }
            } else {
                log.debug("error:" + kg.getMessage());
            }
        } else {
            log.debug("error:" + kg.getMessage());
        }
    }

    public boolean Ltpatoken_Key_File_Generator(String key, String domainName, String realm, String filePath, String fileName) {
        if (null == key || key.isEmpty() || null == domainName || domainName.isEmpty() || null == filePath || filePath.isEmpty() || null == fileName || fileName.isEmpty()) {
            this.message = "\ud30c\ub9ac\ubbf8\ud130\uc5d0 NULL\uac12\uc774 \uc788\uc2b5\ub2c8\ub2e4.";
            log.debug("message:" + this.message);
            return false;
        }
        log.debug("key:" + key);
        log.debug("domainName:" + domainName);
        log.debug("filePath:" + filePath);
        log.debug("fileName:" + fileName);
        if (!fileName.startsWith("/")) {
            filePath = "/" + filePath;
        }
        if (!filePath.endsWith("/")) {
            filePath = filePath + "/";
        }
        if (fileName.startsWith("/")) {
            fileName = fileName.substring(1, fileName.length());
        }
        this.file = filePath + fileName;
        try {
            LtpaUtils util = new LtpaUtils(key);
            String s = util.WSTypeKeyMaker(domainName, realm);
            util.save(s, this.file);
            return true;
        }
        catch (Exception exception) {
            this.message = exception.toString();
            log.debug("message:" + this.message);
            return false;
        }
    }

    public boolean Ltpatoken_Key_File_Verification(String key, String file) {
        if (null == key || key.isEmpty()) {
            this.message = "\ud30c\ub9ac\ubbf8\ud130\uc5d0 NULL\uac12\uc774 \uc788\uc2b5\ub2c8\ub2e4.";
            log.debug("message:" + this.message);
            return false;
        }
        if (!this.set_Key_File_Info(file)) {
            return false;
        }
        try {
            this.showInfo();
            return true;
        }
        catch (Exception exception) {
            this.message = exception.toString();
            log.debug("message:" + this.message);
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean set_Key_File_Info(String file) {
        FileInputStream fis = null;
        try {
            Properties props = new Properties();
            fis = new FileInputStream(file);
            props.load(fis);
            String LtpaCreationDate = props.getProperty("com.ibm.websphere.CreationDate") == null ? "" : props.getProperty("com.ibm.websphere.CreationDate").trim();
            String LtpaVersion = props.getProperty("com.ibm.websphere.ltpa.version") == null ? "" : props.getProperty("com.ibm.websphere.ltpa.version").trim();
            String Ltpa3DESKey = props.getProperty("com.ibm.websphere.ltpa.3DESKey") == null ? "" : props.getProperty("com.ibm.websphere.ltpa.3DESKey").trim();
            String LtpaCreationHost = props.getProperty("com.ibm.websphere.CreationHost") == null ? "" : props.getProperty("com.ibm.websphere.CreationHost").trim();
            String LtpaPrivateKey = props.getProperty("com.ibm.websphere.ltpa.PrivateKey") == null ? "" : props.getProperty("com.ibm.websphere.ltpa.PrivateKey").trim();
            String LtpaRealm = props.getProperty("com.ibm.websphere.ltpa.Realm") == null ? "" : props.getProperty("com.ibm.websphere.ltpa.Realm").trim();
            String LtpaPublicKey = props.getProperty("com.ibm.websphere.ltpa.PublicKey") == null ? "" : props.getProperty("com.ibm.websphere.ltpa.PublicKey").trim();
            this.setWSTypeKeyInfo(LtpaCreationDate, LtpaVersion, Ltpa3DESKey, LtpaCreationHost, LtpaPrivateKey, LtpaRealm, LtpaPublicKey);
            props.clear();
            boolean bl = true;
            return bl;
        }
        catch (FileNotFoundException exception) {
            this.message = exception.toString();
            log.debug("message:" + this.message);
        }
        catch (IOException exception) {
            this.message = exception.toString();
            log.debug("message:" + this.message);
        }
        catch (Exception exception) {
            this.message = exception.toString();
            log.debug("message:" + this.message);
        }
        finally {
            if (null != fis) {
                try {
                    fis.close();
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    private void setWSTypeKeyInfo(String LtpaCreationDate, String LtpaVersion, String Ltpa3DESKey, String LtpaCreationHost, String LtpaPrivateKey, String LtpaRealm, String LtpaPublicKey) {
        this.LtpaCreationDate = LtpaCreationDate;
        this.LtpaVersion = LtpaVersion;
        this.Ltpa3DESKey = Ltpa3DESKey;
        this.LtpaCreationHost = LtpaCreationHost;
        this.LtpaPrivateKey = LtpaPrivateKey;
        this.LtpaRealm = LtpaRealm;
        this.LtpaPublicKey = LtpaPublicKey;
    }

    private void showInfo() {
        log.debug("LtpaCreationDate:" + this.LtpaCreationDate);
        log.debug("LtpaVersion:" + this.LtpaVersion);
        log.debug("Ltpa3DESKey:" + this.Ltpa3DESKey);
        log.debug("LtpaCreationHost:" + this.LtpaCreationHost);
        log.debug("LtpaPrivateKey:" + this.LtpaPrivateKey);
        log.debug("LtpaRealm:" + this.LtpaRealm);
        log.debug("LtpaPublicKey:" + this.LtpaPublicKey);
    }

    public String getMessage() {
        return this.message;
    }

    public String getFile() {
        return this.file;
    }

    public String getLtpaCreationDate() {
        return this.LtpaCreationDate;
    }

    public String getLtpaVersion() {
        return this.LtpaVersion;
    }

    public String getLtpa3DESKey() {
        return this.Ltpa3DESKey;
    }

    public String getLtpaCreationHost() {
        return this.LtpaCreationHost;
    }

    public String getLtpaPrivateKey() {
        return this.LtpaPrivateKey;
    }

    public String getLtpaRealm() {
        return this.LtpaRealm;
    }

    public String getLtpaPublicKey() {
        return this.LtpaPublicKey;
    }

    public String getltpatoken_v1() {
        return this.ltpatoken_v1;
    }

    public String getltpatoken_v2() {
        return this.ltpatoken_v2;
    }
}
