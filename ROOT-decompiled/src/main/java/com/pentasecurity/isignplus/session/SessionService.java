/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.session.model.SessionVO
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.session;

import com.pentasecurity.isignplus.core.session.model.SessionVO;
import com.pentasecurity.isignplus.session.internal.SessionMapper;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessionService {
    @Autowired
    private SessionMapper sessionMapper;

    public SessionService() {
        System.out.println("load sessionService");
    }

    @Transactional(readOnly=true)
    public SessionVO findSession(String sessionId, String userId) {
        SessionVO sessionVO = new SessionVO();
        sessionVO.setSessionId(sessionId);
        sessionVO.setUserId(userId);
        return this.sessionMapper.findSession(sessionVO);
    }

    @Transactional(readOnly=true)
    public SessionVO findSessionBySessionId(String sessionId) {
        return this.sessionMapper.findSessionBySessionId(sessionId);
    }

    @Transactional(readOnly=true)
    public String findUserIdBySessionId(String sessionId) {
        return this.sessionMapper.findUserIdBySessionId(sessionId);
    }

    @Transactional(readOnly=true)
    public List<SessionVO> findValidSessionListByUserId(String userId) {
        return this.sessionMapper.findValidSessionListByUserId(userId);
    }

    @Transactional(readOnly=true)
    public List<SessionVO> findTimeoutSessionList(int sessionTimeout) {
        return this.sessionMapper.findTimeoutSessionList(sessionTimeout);
    }

    @Transactional
    public void insertSession(SessionVO sessionVO) {
        this.sessionMapper.insertSession(sessionVO);
    }

    @Transactional
    public void saveSession(SessionVO sessionVO) {
        this.sessionMapper.saveSession(sessionVO);
    }

    @Transactional
    public void updateUpdateDttm(String sessionId) {
        this.sessionMapper.updateUpdateDttm(sessionId);
    }

    @Transactional
    public void deleteSession(String sessionId, String userId) {
        SessionVO sessionVO = new SessionVO();
        sessionVO.setSessionId(sessionId);
        sessionVO.setUserId(userId);
        this.sessionMapper.deleteSession(sessionVO);
    }

    @Transactional
    public int deleteSessionBySessionId(String sessionId) {
        return this.sessionMapper.deleteSessionBySessionId(sessionId);
    }

    @Transactional
    public void deleteSessionByUserId(String userId) {
        this.sessionMapper.deleteSessionByUserId(userId);
    }
}
