/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.cipher.AesUtil
 *  com.pentasecurity.isignplus.cipher.DesUtil
 *  com.pentasecurity.isignplus.cipher.Encoder
 *  com.pentasecurity.isignplus.cipher.HashUtil
 *  com.pentasecurity.isignplus.cipher.StringConverter
 *  com.pentasecurity.isignplus.common.util.FileStorage
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.pentasecurity.isignplus.notes.v2.ltpa;

import com.pentasecurity.isignplus.cipher.AesUtil;
import com.pentasecurity.isignplus.cipher.DesUtil;
import com.pentasecurity.isignplus.cipher.Encoder;
import com.pentasecurity.isignplus.cipher.HashUtil;
import com.pentasecurity.isignplus.cipher.StringConverter;
import com.pentasecurity.isignplus.common.util.FileStorage;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LtpaUtils {
    private static final Logger log = LoggerFactory.getLogger(LtpaUtils.class);
    byte[] admKey;
    public int Ltpatoken_v1 = 1;
    public int Ltpatoken_v2 = 2;

    public LtpaUtils(String admPass) {
        byte[] input = admPass.getBytes();
        byte[] in1 = HashUtil.getSha1Hash((byte[])input);
        byte[] in2 = new byte[]{0, 0, 0, 0};
        ByteBuffer buf = ByteBuffer.allocate(24);
        buf.put(in1);
        buf.put(in2);
        this.admKey = buf.array();
        buf.clear();
    }

    public String tokenViewer(String ltpaToken, String Ltpa3Deskey, int version) {
        ltpaToken = ltpaToken.replaceAll(" ", "+");
        Ltpa3Deskey = Ltpa3Deskey.replaceAll("\\=", "=");
        byte[] lToken = Encoder.decoder((String)ltpaToken);
        byte[] l3Deskey = Encoder.decoder((String)Ltpa3Deskey);
        byte[] skd = DesUtil.decryptTDes((byte[])l3Deskey, (byte[])this.admKey);
        if (version == 1) {
            byte[] res = DesUtil.decryptTDes((byte[])lToken, (byte[])skd);
            return new String(res);
        }
        if (version == 2) {
            byte[] key = new byte[16];
            for (int i = 0; i < 16; ++i) {
                key[i] = skd[i];
            }
            byte[] res = AesUtil.decryptAES((byte[])lToken, (byte[])key, (byte[])key);
            return new String(res);
        }
        return "UNKNOWN VERSION";
    }

    public String WSTypeKeyMaker(String serviceDomain, String realm) throws Exception {
        StringBuffer bf = new StringBuffer();
        bf.append("com.ibm.websphere.CreationDate=");
        bf.append(this.getCreateTime());
        bf.append("\n");
        bf.append("com.ibm.websphere.ltpa.version=");
        bf.append("1.0");
        bf.append("\n");
        bf.append("com.ibm.websphere.ltpa.3DESKey=");
        bf.append(this.get3DesKey());
        bf.append("\n");
        bf.append("com.ibm.websphere.CreationHost=");
        bf.append(serviceDomain);
        bf.append("\n");
        String[] rsaKey = this.generateRSAKey();
        bf.append("com.ibm.websphere.ltpa.PrivateKey=");
        bf.append(rsaKey[1]);
        bf.append("\n");
        bf.append("com.ibm.websphere.ltpa.Realm=");
        bf.append(realm);
        bf.append("\n");
        bf.append("com.ibm.websphere.ltpa.PublicKey=");
        bf.append(rsaKey[0]);
        bf.append("\n");
        return bf.toString();
    }

    public void save(String content, String filLocaltion) throws Exception {
        FileStorage str = new FileStorage(filLocaltion);
        str.save(content.getBytes());
    }

    String getCreateTime() {
        SimpleDateFormat format = new SimpleDateFormat("EEE MMM dd kk\\:mm\\:ss zzz yyyy", Locale.US);
        return format.format(new Date());
    }

    String get3DesKey() {
        byte[] bytes = new byte[24];
        try {
            SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
            random.nextBytes(bytes);
        }
        catch (NoSuchAlgorithmException exception) {
            log.debug("NoSuchAlgorithmException:" + exception.toString());
        }
        catch (Exception exception) {
            log.debug("Exception:" + exception.toString());
        }
        byte[] res = DesUtil.encryptTDes((byte[])bytes, (byte[])this.admKey);
        String s = Encoder.encoder((byte[])res);
        return this.addString(s);
    }

    String[] generateRSAKey() throws Exception {
        String[] res = new String[2];
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(1024);
        KeyPair pair = keyGen.generateKeyPair();
        RSAPublicKey rsaPubKey = (RSAPublicKey)pair.getPublic();
        RSAPrivateCrtKey rsaPrivKey = (RSAPrivateCrtKey)pair.getPrivate();
        BigInteger n = rsaPubKey.getModulus();
        BigInteger e = rsaPubKey.getPublicExponent();
        byte[] n_n = n.toByteArray();
        byte[] e_e = e.toByteArray();
        ByteBuffer bf = ByteBuffer.allocate(n_n.length + e_e.length);
        bf.put(n_n);
        bf.put(e_e);
        byte[] pB = bf.array();
        bf.clear();
        res[0] = this.addString(Encoder.encoder((byte[])pB));
        BigInteger pe = rsaPrivKey.getPrivateExponent();
        BigInteger p = rsaPrivKey.getPrimeP();
        BigInteger q = rsaPrivKey.getPrimeQ();
        byte[] pe_pe = pe.toByteArray();
        byte[] p_p = p.toByteArray();
        byte[] q_q = q.toByteArray();
        ByteBuffer bf2 = ByteBuffer.allocate(4 + pe_pe.length + p_p.length + q_q.length + e_e.length);
        bf2.putInt(pe_pe.length);
        bf2.put(pe_pe);
        bf2.put(e_e);
        bf2.put(p_p);
        bf2.put(q_q);
        byte[] pB2 = bf2.array();
        bf2.clear();
        res[1] = this.addString(Encoder.encoder((byte[])DesUtil.encryptTDes((byte[])pB2, (byte[])this.admKey)));
        return res;
    }

    String addString(String s) {
        String sss = StringConverter.byteToHex((byte[])s.getBytes());
        sss = sss.replaceAll("3d", "5c3d");
        String ssx = new String(StringConverter.hexToByte((String)sss));
        return ssx;
    }
}
