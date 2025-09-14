/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.pentasecurity.isignplus.notes.v2.ltpa;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.RSAPrivateCrtKeySpec;
import java.security.spec.RSAPublicKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class LtpaFactoryImpl {
    private static final Logger log = LoggerFactory.getLogger(LtpaFactoryImpl.class);

    LtpaFactoryImpl() {
    }

    protected byte[][] getPublicRaw(byte[] input) {
        byte[][] tmpPub = new byte[][]{new byte[129], new byte[3]};
        System.arraycopy(input, 0, tmpPub[0], 0, tmpPub[0].length);
        System.arraycopy(input, 129, tmpPub[1], 0, tmpPub[1].length);
        return tmpPub;
    }

    protected byte[] getPublic(byte[][] input) {
        BigInteger n = new BigInteger(input[0]);
        BigInteger e = new BigInteger(input[1]);
        KeyFactory kFact = null;
        try {
            kFact = KeyFactory.getInstance("RSA");
        }
        catch (NoSuchAlgorithmException exception) {
            log.debug("NoSuchAlgorithmException:" + exception.toString());
        }
        catch (Exception exception) {
            log.debug("Exception:" + exception.toString());
        }
        RSAPublicKeySpec pubKeySpec = new RSAPublicKeySpec(n, e);
        PublicKey pubKey = null;
        try {
            pubKey = kFact.generatePublic(pubKeySpec);
        }
        catch (InvalidKeySpecException exception) {
            log.debug("InvalidKeySpecException:" + exception.toString());
        }
        catch (Exception exception) {
            log.debug("Exception:" + exception.toString());
        }
        return pubKey.getEncoded();
    }

    protected byte[][] getPrivateRaw(byte[] input) {
        int eLength = 3;
        int pLength = 65;
        int qLength = 65;
        int privExponentLength = 0;
        byte[][] tmp = new byte[8][];
        if (input.length > eLength + pLength + qLength) {
            byte[] lengthBytes = new byte[4];
            for (int i = 0; i < 4; ++i) {
                lengthBytes[i] = input[i];
            }
            privExponentLength = this.toInt(lengthBytes);
            tmp[1] = new byte[privExponentLength];
            tmp[2] = new byte[eLength];
            tmp[3] = new byte[pLength];
            tmp[4] = new byte[qLength];
            System.arraycopy(input, 4, tmp[1], 0, privExponentLength);
            System.arraycopy(input, 4 + privExponentLength, tmp[2], 0, eLength);
            System.arraycopy(input, 4 + privExponentLength + eLength, tmp[3], 0, pLength);
            System.arraycopy(input, 4 + privExponentLength + eLength + pLength, tmp[4], 0, qLength);
        } else {
            log.debug("go else");
            tmp[2] = new byte[eLength];
            tmp[3] = new byte[pLength];
            tmp[4] = new byte[qLength];
            System.arraycopy(input, 0, tmp[2], 0, eLength);
            System.arraycopy(input, eLength, tmp[3], 0, pLength);
            System.arraycopy(input, eLength + pLength, tmp[4], 0, qLength);
        }
        this.setRSAKey(tmp);
        return tmp;
    }

    protected byte[] getPrivate(byte[][] input) {
        BigInteger n = new BigInteger(input[0]);
        BigInteger e = new BigInteger(input[2]);
        BigInteger p = new BigInteger(input[3]);
        BigInteger q = new BigInteger(input[4]);
        BigInteger d = e.modInverse(p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE)));
        KeyFactory kFact = null;
        try {
            kFact = KeyFactory.getInstance("RSA");
        }
        catch (NoSuchAlgorithmException exception) {
            log.debug("NoSuchAlgorithmException:" + exception.toString());
        }
        catch (Exception exception) {
            log.debug("Exception:" + exception.toString());
        }
        BigInteger pep = new BigInteger(input[5]);
        BigInteger peq = new BigInteger(input[6]);
        BigInteger crtC = new BigInteger(input[7]);
        RSAPrivateCrtKeySpec privCrtKeySpec = new RSAPrivateCrtKeySpec(n, e, d, p, q, pep, peq, crtC);
        PrivateKey privKey = null;
        try {
            privKey = kFact.generatePrivate(privCrtKeySpec);
        }
        catch (InvalidKeySpecException exception) {
            log.debug("InvalidKeySpecException:" + exception.toString());
        }
        catch (Exception exception) {
            log.debug("Exception:" + exception.toString());
        }
        return privKey.getEncoded();
    }

    void setRSAKey(byte[][] key) {
        int i;
        BigInteger[] k = new BigInteger[8];
        for (i = 0; i < 8; ++i) {
            if (key[i] == null) continue;
            k[i] = new BigInteger(1, key[i]);
        }
        if (k[3].compareTo(k[4]) < 0) {
            BigInteger tmp = k[3];
            k[3] = k[4];
            k[4] = tmp;
            tmp = k[5];
            k[5] = k[6];
            k[6] = tmp;
            k[7] = null;
        }
        if (k[7] == null) {
            k[7] = k[4].modInverse(k[3]);
        }
        if (k[0] == null) {
            k[0] = k[3].multiply(k[4]);
        }
        if (k[1] == null) {
            k[1] = k[2].modInverse(k[3].subtract(BigInteger.valueOf(1L)).multiply(k[4].subtract(BigInteger.valueOf(1L))));
        }
        if (k[5] == null) {
            k[5] = k[1].remainder(k[3].subtract(BigInteger.valueOf(1L)));
        }
        if (k[6] == null) {
            k[6] = k[1].remainder(k[4].subtract(BigInteger.valueOf(1L)));
        }
        for (i = 0; i < 8; ++i) {
            key[i] = k[i].toByteArray();
        }
    }

    int toInt(byte[] byteVal) {
        int i = byteVal[3] & 0xFF;
        i |= byteVal[2] << 8 & 0xFF00;
        i |= byteVal[1] << 16 & 0xFF0000;
        return i |= byteVal[0] << 24 & 0xFF000000;
    }
}
