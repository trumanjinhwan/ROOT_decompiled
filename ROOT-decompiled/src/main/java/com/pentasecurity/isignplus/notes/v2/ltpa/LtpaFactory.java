/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.cipher.DesUtil
 *  com.pentasecurity.isignplus.cipher.Encoder
 *  com.pentasecurity.isignplus.cipher.HashUtil
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.pentasecurity.isignplus.notes.v2.ltpa;

import com.pentasecurity.isignplus.cipher.DesUtil;
import com.pentasecurity.isignplus.cipher.Encoder;
import com.pentasecurity.isignplus.cipher.HashUtil;
import com.pentasecurity.isignplus.notes.v2.ltpa.LtpaFactoryImpl;
import com.pentasecurity.isignplus.notes.v2.ltpa.LtpaKeyInfo;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class LtpaFactory {
    private static final Logger log = LoggerFactory.getLogger(LtpaFactory.class);

    public void set(String adminKey) {
        byte[] input = adminKey.getBytes();
        byte[] in1 = HashUtil.getSha1Hash((byte[])input);
        byte[] in2 = new byte[]{0, 0, 0, 0};
        ByteBuffer buf = ByteBuffer.allocate(24);
        buf.put(in1);
        buf.put(in2);
        LtpaKeyInfo.setAdminKey(buf.array());
        buf.clear();
    }

    public void setWSTypeKeyInfo(String ltpaKeyFile) {
        Properties props = new Properties();
        try {
            props.load(new FileInputStream(ltpaKeyFile));
        }
        catch (FileNotFoundException exception) {
            log.debug("FileNotFoundException:" + exception.toString());
        }
        catch (IOException exception) {
            log.debug("IOException:" + exception.toString());
        }
        catch (Exception exception) {
            log.debug("IOException:" + exception.toString());
        }
        String Ltpa3DESkey = props.getProperty("com.ibm.websphere.ltpa.3DESKey") == null ? "" : props.getProperty("com.ibm.websphere.ltpa.3DESKey").trim();
        String LtpaPrivateKey = props.getProperty("com.ibm.websphere.ltpa.PrivateKey") == null ? "" : props.getProperty("com.ibm.websphere.ltpa.PrivateKey").trim();
        String LtpaPublickey = props.getProperty("com.ibm.websphere.ltpa.PublicKey") == null ? "" : props.getProperty("com.ibm.websphere.ltpa.PublicKey").trim();
        this.setWSTypeKeyInfo(Ltpa3DESkey, LtpaPublickey, LtpaPrivateKey);
        props.clear();
    }

    public void setWSTypeKeyInfo(String Ltpa3DESkey, String LtpaPublickey, String LtpaPrivateKey) {
        LtpaFactoryImpl engine = new LtpaFactoryImpl();
        Ltpa3DESkey = Ltpa3DESkey.replaceAll("\\=", "=");
        LtpaPrivateKey = LtpaPrivateKey.replaceAll("\\=", "=");
        byte[] in1 = Encoder.decoder((String)Ltpa3DESkey);
        byte[] in2 = Encoder.decoder((String)LtpaPrivateKey);
        byte[] res1 = DesUtil.decryptTDes((byte[])in1, (byte[])LtpaKeyInfo.getAdminKey());
        byte[] res2 = DesUtil.decryptTDes((byte[])in2, (byte[])LtpaKeyInfo.getAdminKey());
        byte[] res3 = Encoder.decoder((String)LtpaPublickey);
        LtpaKeyInfo.setLtpaKey(res1);
        byte[][] pRaw = engine.getPrivateRaw(res2);
        LtpaKeyInfo.setPrivateKeyRaw(pRaw);
        byte[] pK = engine.getPrivate(pRaw);
        LtpaKeyInfo.setPrivateKey(pK);
        byte[][] rRaw = engine.getPublicRaw(res3);
        LtpaKeyInfo.setPublicKeyRaw(rRaw);
        byte[] rK = engine.getPublic(rRaw);
        LtpaKeyInfo.setPublicKey(rK);
    }

    public abstract int getVersion();

    public abstract void setTokenInfo(String var1, String var2, long var3);

    public abstract String getUserData();

    public abstract String getExpireTime();

    public abstract String getSign();

    public abstract String getTokenBeforeEncypt();

    public abstract String getToken();
}
