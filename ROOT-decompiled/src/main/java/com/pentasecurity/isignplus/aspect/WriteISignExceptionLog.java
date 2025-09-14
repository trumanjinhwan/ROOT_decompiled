/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  javax.servlet.http.HttpServletRequest
 *  org.aspectj.lang.JoinPoint
 *  org.aspectj.lang.annotation.AfterThrowing
 *  org.aspectj.lang.annotation.Aspect
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Component
 */
package com.pentasecurity.isignplus.aspect;

import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.session.SessionService;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class WriteISignExceptionLog {
    private static final Logger log = LoggerFactory.getLogger(WriteISignExceptionLog.class);
    private LoggerService loggerService;
    private SessionService sessionService;

    @Autowired
    WriteISignExceptionLog(LoggerService loggerService, SessionService sessionService) {
        this.loggerService = loggerService;
        this.sessionService = sessionService;
    }

    @AfterThrowing(value="execution(* com.pentasecurity.isignplus.sap.controller.*.*(..))", throwing="e")
    public void writeISignPlusExceptionLog(JoinPoint joinPoint, ISignPlusException e) {
        SessionVO sessionVO;
        String userId;
        HttpServletRequest request = null;
        for (Object obj : joinPoint.getArgs()) {
            if (!(obj instanceof HttpServletRequest)) continue;
            request = (HttpServletRequest)obj;
        }
        Integer logCode = e.getLogType();
        String logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
        String string = userId = e.getUserId() != "" ? e.getUserId() : "";
        if ((userId == null || userId.isEmpty()) && (sessionVO = this.sessionService.findSessionBySessionId(request.getSession().getId())) != null) {
            userId = sessionVO.getUserId();
        }
        String userName = e.getUserName() != "" ? e.getUserName() : "";
        String userIp = request != null ? Utility.getClientIP((HttpServletRequest)request) : "";
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setUserIp(userIp);
        userLogDataVO.setLogCode(logCode);
        userLogDataVO.setDetail(logDetail);
        this.loggerService.insertUserLog(userLogDataVO);
    }
}
