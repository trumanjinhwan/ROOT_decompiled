/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.notes.v2.ltpa;

public class LtpaKeyInfo {
    protected static byte[] publicKey;
    protected static byte[][] publicKeyRaw;
    protected static byte[] privateKey;
    protected static byte[][] privateKeyRaw;
    protected static byte[] ltpaKey;
    protected static byte[] adminKey;

    public static byte[] getPrivateKey() {
        return privateKey;
    }

    public static void setPrivateKey(byte[] privateKey) {
        LtpaKeyInfo.privateKey = privateKey;
    }

    public static byte[][] getPrivateKeyRaw() {
        return privateKeyRaw;
    }

    public static void setPrivateKeyRaw(byte[][] privateRaw) {
        privateKeyRaw = privateRaw;
    }

    public static byte[] getLtpaKey() {
        return ltpaKey;
    }

    public static void setLtpaKey(byte[] ltpaKey) {
        LtpaKeyInfo.ltpaKey = ltpaKey;
    }

    public static byte[] getAdminKey() {
        return adminKey;
    }

    public static void setAdminKey(byte[] adminKey) {
        LtpaKeyInfo.adminKey = adminKey;
    }

    public static byte[] getPublicKey() {
        return publicKey;
    }

    public static void setPublicKey(byte[] publicKey) {
        LtpaKeyInfo.publicKey = publicKey;
    }

    public static byte[][] getPublicKeyRaw() {
        return publicKeyRaw;
    }

    public static void setPublicKeyRaw(byte[][] publicKeyRaw) {
        LtpaKeyInfo.publicKeyRaw = publicKeyRaw;
    }
}
