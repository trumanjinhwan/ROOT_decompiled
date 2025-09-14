/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.ibatis.annotations.Mapper
 */
package com.pentasecurity.isignplus.otp.internal;

import com.pentasecurity.isignplus.otp.model.DurationOtpVO;
import com.pentasecurity.isignplus.otp.model.OtpInfoVO;
import com.pentasecurity.isignplus.otp.model.OtpTemporaryNumberVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OtpMapper {
    public OtpInfoVO findOtpInfoBySid(long var1);

    public OtpInfoVO findOtpInfoById(String var1);

    public void updateOtpKey(OtpInfoVO var1);

    public void updateIncorrectNum(OtpInfoVO var1);

    public void insertOtpTemporaryNumber(OtpTemporaryNumberVO var1);

    public void updateOtpTemporaryNumberUsed(OtpTemporaryNumberVO var1);

    public void deleteOtpTemporaryNumber(long var1);

    public int countValidOtpTemporaryNumberListBySid(long var1);

    public List<OtpTemporaryNumberVO> findValidOtpTemporaryNumberListBySid(long var1);

    public List<OtpTemporaryNumberVO> findValidOtpTemporaryNumberListById(String var1);

    public OtpTemporaryNumberVO findValidOtpTemporaryNumberBySid(long var1);

    public OtpTemporaryNumberVO findValidOtpTemporaryNumberById(String var1);

    public void insertDurationOtp(DurationOtpVO var1);

    public DurationOtpVO findDurationOtpBySid(long var1);

    public void updateDurationOtpLastVerifyTime(DurationOtpVO var1);

    public void deleteDurationOtp(long var1);
}
