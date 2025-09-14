/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.StringUtil
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.uaf;

import com.pentasecurity.isignplus.common.util.StringUtil;
import com.pentasecurity.isignplus.uaf.internal.UafMapper;
import com.pentasecurity.isignplus.uaf.model.UafPushCodeVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UafService {
    private static final Logger log = LoggerFactory.getLogger(UafService.class);
    @Autowired
    private UafMapper uafMapper;

    public int countUafPushCodeListByCode(String code) {
        return this.uafMapper.countUafPushCodeListByCode(code);
    }

    public void insertUafPushCode(UafPushCodeVO uafPushCodeVO) {
        this.uafMapper.insertUafPushCode(uafPushCodeVO);
    }

    @Transactional
    void deleteDummyUafPushCode() {
        this.uafMapper.deleteDummyUafPushCode();
    }

    @Transactional
    public String createPushCode(String userId, String requestId) {
        String code = "";
        int codeCnt = 0;
        do {
            code = StringUtil.generatorAlphabetNumber((int)6);
            log.debug("Push Code : " + code);
            codeCnt = this.countUafPushCodeListByCode(code);
            log.debug("Push Code count : " + codeCnt);
        } while (codeCnt > 0);
        UafPushCodeVO uafPushCodeVO = new UafPushCodeVO();
        uafPushCodeVO.setUserId(userId);
        uafPushCodeVO.setRequestId(requestId);
        uafPushCodeVO.setCode(code);
        this.insertUafPushCode(uafPushCodeVO);
        return code;
    }

    public String generatorRequestId() {
        return StringUtil.generatorAlphabetNumber((int)16);
    }
}
