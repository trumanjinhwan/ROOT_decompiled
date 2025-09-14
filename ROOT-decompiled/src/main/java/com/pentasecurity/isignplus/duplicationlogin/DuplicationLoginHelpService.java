/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  com.pentasecurity.isignplus.core.session.model.ValidSessionType
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.duplicationlogin;

import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.core.session.model.ValidSessionType;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.user.UserService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DuplicationLoginHelpService {
    private static final Logger log = LoggerFactory.getLogger(DuplicationLoginHelpService.class);
    @Autowired
    private UserService userService;
    @Autowired
    private LoggerService loggerService;
    @Autowired
    private SessionService sessionService;

    public void duplicationLoginProcess(SessionVO sessionVO, AuthenticationType authType, String clientIp) {
        List<SessionVO> sessionList = this.sessionService.findValidSessionListByUserId(sessionVO.getUserId());
        for (SessionVO session : sessionList) {
            if (session.getSessionId().equals(sessionVO.getSessionId()) || !ValidSessionType.VALID.getType().equals(session.getValidSession())) continue;
            session.setValidSession(ValidSessionType.INVALID.getType());
            this.sessionService.saveSession(session);
            this.loggerService.insertUserLog(LogCode.USER_LOG_LOGOUT_SUCCESS, MessageUtil.get((Integer)LogCode.USER_LOG_LOGOUT_DUPLICATION_LOGIN.getLogCode()), session.getUserId(), "", session.getAgentServiceId(), clientIp);
        }
        sessionVO.setValidSession(ValidSessionType.VALID.getType());
        this.sessionService.saveSession(sessionVO);
        UserVO userVO = this.userService.findUserById(sessionVO.getUserId());
        this.userService.updateLastLoginDate(userVO.getId(), userVO.getLastLoginDate());
        String logDetail = MessageUtil.get((Integer)authType.getAuthenticationSuccessLogCode());
        logDetail = logDetail + "(" + MessageUtil.get((Integer)LogCode.USER_LOG_LOGIN_ASK_DUPLICATION_LOGIN_YES.getLogCode()) + ")";
        this.loggerService.insertUserLog(LogCode.USER_LOG_AUTH_FIRST_SUCCESS, logDetail, sessionVO.getUserId(), userVO.getNameKor(), sessionVO.getAgentServiceId(), clientIp);
    }

    public void duplicationLoginCancelProcess(SessionVO sessionVO, String clientIp) {
        this.sessionService.deleteSessionBySessionId(sessionVO.getSessionId());
        this.loggerService.insertUserLog(LogCode.USER_LOG_AUTH_FAIL, MessageUtil.get((Integer)LogCode.USER_LOG_LOGIN_ASK_DUPLICATION_LOGIN_NO.getLogCode()), sessionVO.getUserId(), "", sessionVO.getAgentServiceId(), clientIp);
    }
}
