/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.cipher.DesUtil
 *  com.pentasecurity.isignplus.cipher.Encoder
 *  com.pentasecurity.isignplus.cipher.HashUtil
 *  com.pentasecurity.isignplus.cipher.Signer
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.pentasecurity.isignplus.notes.v2.ltpa;

import com.pentasecurity.isignplus.cipher.DesUtil;
import com.pentasecurity.isignplus.cipher.Encoder;
import com.pentasecurity.isignplus.cipher.HashUtil;
import com.pentasecurity.isignplus.cipher.Signer;
import com.pentasecurity.isignplus.notes.v2.ltpa.LtpaFactory;
import com.pentasecurity.isignplus.notes.v2.ltpa.LtpaKeyInfo;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Ltpa1Generator
extends LtpaFactory {
    private static final Logger log = LoggerFactory.getLogger(Ltpa1Generator.class);
    String uid;
    String realm;
    String exDate;

    @Override
    public int getVersion() {
        return 1;
    }

    @Override
    public void setTokenInfo(String uid, String realm, long exp) {
        this.uid = uid;
        this.realm = realm;
        this.exDate = Long.toString(exp);
    }

    @Override
    public String getUserData() {
        return "u:user\\:" + this.realm + "/" + this.uid;
    }

    @Override
    public String getExpireTime() {
        return new Date(Long.parseLong(this.exDate)).toString();
    }

    @Override
    public String getSign() {
        byte[] res = null;
        try {
            byte[] u = this.getUserData().getBytes("UTF-8");
            byte[] u_1 = HashUtil.getSha1Hash((byte[])u);
            res = Signer.signISO9796((byte[][])LtpaKeyInfo.privateKeyRaw, (byte[])u_1, (int)0, (int)u_1.length);
        }
        catch (UnsupportedEncodingException exception) {
            log.debug("UnsupportedEncodingException:" + exception.toString());
        }
        catch (Exception exception) {
            log.debug("Exception:" + exception.toString());
        }
        return Encoder.encoder((byte[])res);
    }

    @Override
    public String getTokenBeforeEncypt() {
        return this.getUserData() + "%" + this.exDate + "%" + this.getSign();
    }

    @Override
    public String getToken() {
        byte[] b = this.getTokenBeforeEncypt().getBytes();
        try {
            b = this.getTokenBeforeEncypt().getBytes("utf-8");
        }
        catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        byte[] res = DesUtil.encryptTDes((byte[])b, (byte[])LtpaKeyInfo.ltpaKey);
        return Encoder.encoder((byte[])res);
    }
}
