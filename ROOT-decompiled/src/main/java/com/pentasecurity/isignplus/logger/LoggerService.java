/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.cipher.HmacSha256
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core._infra.config.PropertyConfig
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.EEWinLogDataVO
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.ManagerLogDataVO
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.pentasecurity.isignplus.logger;

import com.pentasecurity.isignplus.cipher.HmacSha256;
import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core._infra.config.PropertyConfig;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.EEWinLogDataVO;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.ManagerLogDataVO;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.logger.internal.LoggerMapper;
import com.pentasecurity.isignplus.user.UserService;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoggerService {
    private static final Logger log = LoggerFactory.getLogger(LoggerService.class);
    @Autowired
    LoggerMapper loggerTempMapper;
    @Autowired
    private PropertyConfig propertyConfig;
    @Autowired
    private ConfigService configService;
    @Autowired
    UserService userService;

    public String findLastLoginDate(String userId) {
        String lastLoginDate = "";
        List<String> LastLoginDateList = this.loggerTempMapper.findLastLoginDateList(userId);
        if (LastLoginDateList != null && LastLoginDateList.size() == 2) {
            lastLoginDate = LastLoginDateList.get(1);
        }
        return lastLoginDate;
    }

    @Transactional
    public void insertUserLog(UserLogDataVO userLogDataVO) {
        log.debug("{}", (Object)userLogDataVO);
        String userName = "";
        if (userLogDataVO.getLogCode() == null) {
            return;
        }
        if (userLogDataVO.getUserName() == null || "".equals(userLogDataVO.getUserName())) {
            UserVO userVO = this.userService.findUserById(userLogDataVO.getUserId());
            userName = userVO.getNameKor();
            userLogDataVO.setUserName(userName);
        }
        if (userLogDataVO.getDetail() == null) {
            userLogDataVO.setDetail("");
        } else if (userLogDataVO.getDetail().length() > 2048) {
            userLogDataVO.setDetail(userLogDataVO.getDetail().substring(0, 2048));
        }
        if (userLogDataVO.getUserId() == null) {
            userLogDataVO.setUserId("");
        }
        if (userLogDataVO.getAgentServiceId() == null) {
            userLogDataVO.setAgentServiceId(Long.valueOf(0L));
        }
        if (userLogDataVO.getUserIp() == null) {
            userLogDataVO.setUserIp("");
        }
        Locale locale = this.propertyConfig.getLocale();
        userLogDataVO.setLogType(MessageUtil.get((Integer)userLogDataVO.getLogCode(), (Locale)locale));
        try {
            String hmacKey = this.configService.get(ISignPlusConfigKey.HMAC_KEY_T);
            String hmac = HmacSha256.getHMAC((String)hmacKey, (String)"", (String)userLogDataVO.getLogData());
            userLogDataVO.setHmac(hmac);
            this.loggerTempMapper.insertUserLog(userLogDataVO);
        }
        catch (Exception e) {
            throw new ISignPlusException(e.getMessage(), new String[0]);
        }
    }

    public void insertUserLog(LogCode logCode, String logDetail, String userId, String userName, Long agentId, String clientIp) {
        UserLogDataVO userLogDataVO = new UserLogDataVO();
        userLogDataVO.setUserId(userId);
        userLogDataVO.setUserName(userName);
        userLogDataVO.setDttm(Utility.now());
        userLogDataVO.setAgentServiceId(agentId);
        userLogDataVO.setUserIp(clientIp);
        userLogDataVO.setLogCode(logCode.getLogCode());
        userLogDataVO.setDetail(logDetail);
        this.insertUserLog(userLogDataVO);
    }

    @Transactional
    public void insertManagerLog(ManagerLogDataVO managerLogDataVO) {
        if (managerLogDataVO.getLogCode() == null) {
            return;
        }
        log.debug("{}", (Object)managerLogDataVO);
        Locale locale = this.propertyConfig.getLocale();
        managerLogDataVO.setLogType(MessageUtil.get((Integer)managerLogDataVO.getLogCode(), (Locale)locale));
        try {
            String hmacKey = this.configService.get(ISignPlusConfigKey.HMAC_KEY_T);
            String hmac = HmacSha256.getHMAC((String)hmacKey, (String)"", (String)managerLogDataVO.getLogData());
            managerLogDataVO.setHmac(hmac);
            this.loggerTempMapper.insertManagerLog(managerLogDataVO);
        }
        catch (Exception e) {
            throw new ISignPlusException(e.getMessage(), new String[0]);
        }
    }

    public void insertManagerLog(LogCode logCode, String detail, String clientIp, String adminId, String adminName) {
        ManagerLogDataVO managerLogDataVO = new ManagerLogDataVO();
        managerLogDataVO.setLogCode(logCode.getLogCode());
        managerLogDataVO.setDetail(detail);
        managerLogDataVO.setUserIp(clientIp);
        managerLogDataVO.setAdminId(adminId);
        managerLogDataVO.setAdminName(adminName);
        managerLogDataVO.setDttm(Utility.now());
        this.insertManagerLog(managerLogDataVO);
    }

    @Transactional
    public void insertEEWinLog(EEWinLogDataVO eeWinLogDataVO) {
        log.debug("{}", (Object)eeWinLogDataVO);
        if (eeWinLogDataVO.getLogCode() == null) {
            return;
        }
        Locale locale = this.propertyConfig.getLocale();
        eeWinLogDataVO.setLogType(MessageUtil.get((Integer)eeWinLogDataVO.getLogCode(), (Locale)locale));
        try {
            String hmacKey = this.configService.get(ISignPlusConfigKey.HMAC_KEY_T);
            String hmac = HmacSha256.getHMAC((String)hmacKey, (String)"", (String)eeWinLogDataVO.getLogData());
            eeWinLogDataVO.setHmac(hmac);
            this.loggerTempMapper.insertEEWinLog(eeWinLogDataVO);
        }
        catch (Exception e) {
            throw new ISignPlusException(e.getMessage(), new String[0]);
        }
    }

    public void insertEEWinLog(LogCode logCode, String logDetail, String eeWinId, String clientIp) {
        EEWinLogDataVO eeWinLogDataVO = new EEWinLogDataVO();
        eeWinLogDataVO.setDttm(Utility.now());
        eeWinLogDataVO.setEeWinId(eeWinId);
        eeWinLogDataVO.setClientIp(clientIp);
        eeWinLogDataVO.setLogCode(logCode.getLogCode());
        eeWinLogDataVO.setDetail(logDetail);
        this.insertEEWinLog(eeWinLogDataVO);
    }
}
