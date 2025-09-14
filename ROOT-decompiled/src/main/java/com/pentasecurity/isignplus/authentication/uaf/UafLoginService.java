/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.authentication.LoginTemplate
 *  com.pentasecurity.isignplus.core.authentication.model.LoginVO
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO$OpType
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.authentication.uaf;

import com.pentasecurity.isignplus.core.authentication.LoginTemplate;
import com.pentasecurity.isignplus.core.authentication.model.LoginVO;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.uaf.model.UafResultResponseVO;
import com.pentasecurity.isignplus.uaf.UafServerService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UafLoginService
extends LoginTemplate {
    private static final Logger log = LoggerFactory.getLogger(UafLoginService.class);
    @Autowired
    private UafServerService uafServerService;

    public void verifyUserAccount(LoginVO loginVO) {
        String userId = loginVO.getUserId();
        String requestId = loginVO.getRequestId();
        log.debug("userId : " + userId);
        log.debug("requestId : " + requestId);
        if (StringUtils.isEmpty((CharSequence)userId)) {
            throw new ISignPlusException(ISignPlusErrorCode.NO_INPUT_ID.getValue(), LogCode.USER_LOG_LOGIN_USER_ID_EMPTY.getLogCode(), new String[0]);
        }
        if (StringUtils.isEmpty((CharSequence)requestId)) {
            throw new ISignPlusException(ISignPlusErrorCode.UAF_SERVER_NO_REQUEST_ID.getValue(), LogCode.USER_LOG_UAF_WRONG_PARAM.getLogCode(), new String[0]);
        }
        this.uafServerService.getUafResult(UafResultResponseVO.OpType.UAF_AUTH, userId, requestId);
    }
}
