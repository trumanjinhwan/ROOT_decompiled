/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.user.model.UserAccessIpVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.apache.commons.lang3.StringUtils
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.cache.annotation.EnableCaching
 *  org.springframework.scheduling.annotation.EnableAsync
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.user;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.user.model.UserAccessIpVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.externaldb.ExternaldbService;
import com.pentasecurity.isignplus.externaldb.external.ExternaldbMapper;
import com.pentasecurity.isignplus.ldap.LdapService;
import com.pentasecurity.isignplus.user.internal.UserMapper;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@EnableAsync(proxyTargetClass=true)
@EnableCaching(proxyTargetClass=true)
public class UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ExternaldbMapper externaldbMapper;
    @Autowired
    private ConfigService configService;
    @Autowired
    private UserService userService;
    @Autowired
    private ExternaldbService externaldbUserService;
    @Autowired
    private LdapService ldapUserService;

    @Transactional(readOnly=true)
    public UserVO findUserBySid(long sid) {
        return this.userMapper.findUserBySid(sid);
    }

    public UserVO findUserById(String userId) {
        return this.userMapper.findUserById(userId);
    }

    public UserVO findUserBySamlNamId(String samlNamId) {
        return this.userMapper.findUserBySamlNamId(samlNamId);
    }

    @Transactional(readOnly=true)
    public List<UserAccessIpVO> findUserAccessIpListById(String userId) {
        return this.userMapper.findUserAccessIpListById(userId);
    }

    @Transactional(readOnly=true)
    public UserVO findUserByPkiDn(String pkiDn) {
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N.toString());
        UserVO userVo = null;
        if (databaseMode == 0 || databaseMode == 4) {
            userVo = this.userMapper.findUserByPkiDn(pkiDn);
        } else if (databaseMode == 1 || databaseMode == 3) {
            userVo = this.externaldbMapper.findUserByPkiDn(pkiDn);
            if (userVo != null) {
                UserVO tempVo = this.userMapper.findUserById(userVo.getId());
                if (tempVo == null) {
                    userVo.setSid(-1L);
                } else {
                    userVo.setSid(tempVo.getSid());
                    userVo.setUseIpControl(tempVo.getUseIpControl());
                }
            }
        } else if (databaseMode == 2) {
            // empty if block
        }
        return userVo;
    }

    @Transactional(readOnly=true)
    public List<UserVO> findUserListByPkiDn(String pkiDn, String userId) {
        return this.userMapper.findUserListByPkiDn(pkiDn, userId);
    }

    @Transactional
    public void updatePassword(long sid, String hashedPassword) {
        UserVO userVO = new UserVO();
        userVO.setSid(sid);
        userVO.setPwd(hashedPassword);
        this.userMapper.updatePassword(userVO);
    }

    @Transactional
    public void updateLastLoginDate(String userId, Date date) {
        UserVO userVO = new UserVO();
        userVO.setId(userId);
        userVO.setLastPreviousLoginDate(date);
        this.userMapper.updateLastLoginDate(userVO);
    }

    public long insertUserForExternalDb(UserVO userVo) {
        if (userVo == null) {
            return -1L;
        }
        if (StringUtils.isEmpty((CharSequence)userVo.getNameKor())) {
            userVo.setNameKor(userVo.getId());
        }
        if (StringUtils.isEmpty((CharSequence)userVo.getEmpid())) {
            userVo.setEmpid("00000000");
        }
        if (StringUtils.isEmpty((CharSequence)userVo.getEmail())) {
            userVo.setEmail(userVo.getId() + "@temp.com");
        }
        this.userMapper.insertUserForExternalDb(userVo);
        long sid = userVo.getSid();
        return sid;
    }

    @Transactional
    public void insertOtpInfoForExternalDb(long sid) {
        this.userMapper.insertOtpInfoForExternalDb(sid);
    }

    public void insertOAuthUser(UserVO userVO) {
        this.userMapper.insertOAuthUser(userVO);
    }

    public UserVO findUserForPkiById(String userId) {
        UserVO userVo = this.userMapper.findUserById(userId);
        return userVo;
    }

    public UserVO findUserForOtpById(String userId) {
        UserVO userVo = this.userMapper.findUserById(userId);
        return userVo;
    }

    public HashMap<String, Object> getUserInfo(String userId) {
        return this.userMapper.getUserInfo(userId);
    }

    public UserVO findUserInfoForIdPw(String userId) {
        Integer databaseMode = this.configService.getInt(ISignPlusConfigKey.DATABASE_MODE_N);
        UserVO tempVO = this.userService.findUserById(userId);
        UserVO userVO = null;
        if (databaseMode == 0 || databaseMode == 3) {
            userVO = tempVO;
        } else {
            if (databaseMode == 1 || databaseMode == 4) {
                userVO = this.externaldbUserService.findUser(userId);
            } else if (databaseMode == 2) {
                userVO = this.ldapUserService.findUser(userId);
            }
            if (userVO != null) {
                if (tempVO == null) {
                    userVO.setSid(-1L);
                } else {
                    userVO.setSid(tempVO.getSid());
                    userVO.setUseIpControl(tempVO.getUseIpControl());
                }
            }
        }
        return userVO;
    }

    public boolean checkOAuthUser(String userId) {
        return this.userMapper.checkOAuthUser(userId);
    }
}
