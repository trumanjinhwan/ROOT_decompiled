/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.authentication.model.AuthenticationType
 *  org.apache.commons.lang3.StringUtils
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.eewin;

import com.pentasecurity.isignplus.core.authentication.model.AuthenticationType;
import com.pentasecurity.isignplus.eewin.internal.EEWinMapper;
import com.pentasecurity.isignplus.eewin.model.EEWinAuthenticationInfo;
import com.pentasecurity.isignplus.eewin.model.EEWinInfo;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EEWinService {
    @Autowired
    private EEWinMapper eeWinMapper;

    public List<EEWinAuthenticationInfo> findEnableEEWinAuthenticationList() {
        return this.eeWinMapper.findEnableEEWinAuthenticationList();
    }

    public EEWinAuthenticationInfo findEnableEEWinAuthentication(Long authenticationId) {
        String authType;
        EEWinAuthenticationInfo info = this.eeWinMapper.findEnableEEWinAuthentication(authenticationId);
        if (info != null && StringUtils.isNotEmpty((CharSequence)(authType = info.getAuthenticationType()))) {
            String[] authTypes = authType.split(",");
            info.setFactor(authTypes.length);
            info.setAuthenticationType1(authTypes[0]);
            if (authTypes.length > 1) {
                info.setAuthenticationType2(authTypes[1]);
            }
            if (AuthenticationType.EMERGENCY_LOGIN.getType().equals(info.getAuthenticationType1())) {
                info.setAuthenticationType1(AuthenticationType.ISSACWEB.getType());
                info.setEmergencyLogin(true);
            }
        }
        return info;
    }

    public EEWinInfo findEEWinInfo(String eeWinId) {
        return this.eeWinMapper.findEEWinInfo(eeWinId);
    }

    public int findEEWinInfoAllCount() {
        return this.eeWinMapper.findEEWinInfoAllCount();
    }

    public void insertEEWinInfo(EEWinInfo eeWinInfo) {
        this.eeWinMapper.insertEEWinInfo(eeWinInfo);
    }

    public void updateEEWinVersionInfo(EEWinInfo eeWinInfo) {
        this.eeWinMapper.updateEEWinVersionInfo(eeWinInfo);
    }

    public void updateEEWinLoginInfo(EEWinInfo eeWinInfo) {
        this.eeWinMapper.updateEEWinLoginInfo(eeWinInfo);
    }

    public void deleteEEWinInfo(String eeWinId) {
        this.eeWinMapper.deleteEEWinInfo(eeWinId);
    }
}
