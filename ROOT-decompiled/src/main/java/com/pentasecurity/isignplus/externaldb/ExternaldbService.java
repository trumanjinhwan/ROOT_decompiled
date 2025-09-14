/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.externaldb;

import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.externaldb.external.ExternaldbMapper;
import java.util.HashMap;
import javax.naming.directory.DirContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ExternaldbService {
    private static final Logger log = LoggerFactory.getLogger(ExternaldbService.class);
    @Autowired
    private ExternaldbMapper externaldbMapper;

    public UserVO findUser(String id) {
        return this.externaldbMapper.findUser(id);
    }

    public UserVO verifyUser(String id, String pw) {
        log.error("Unimplemented method : verifyUser");
        return null;
    }

    public boolean hasUser(DirContext ldapContext, String name) {
        log.error("Unimplemented method : hasUser");
        return false;
    }

    public HashMap<String, Object> getUserInfo(String userId) {
        return this.externaldbMapper.getUserInfo(userId);
    }

    public UserVO findUserByPkiDn(String pkiDn) {
        return this.externaldbMapper.findUserByPkiDn(pkiDn);
    }
}
