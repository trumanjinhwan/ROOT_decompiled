/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  org.apache.commons.lang3.StringUtils
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.pentasecurity.isignplus.config;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.logger.LoggerService;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class ConfigTcpThread
implements Runnable {
    private static final Logger log = LoggerFactory.getLogger(ConfigTcpThread.class);
    ConfigService configService;
    LoggerService loggerService;

    public ConfigTcpThread(ConfigService configService, LoggerService loggerService) {
        this.configService = configService;
        this.loggerService = loggerService;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void run() {
        ServerSocket ssock = null;
        Socket sock = null;
        InputStream is = null;
        InputStreamReader isr = null;
        BufferedReader br = null;
        String configRefreshPort = "";
        String remoteIpAddress = "";
        String adminId = "";
        String adminName = "";
        try {
            try {
                String newConfigRefreshPort = configRefreshPort = this.configService.findValue(ISignPlusConfigKey.ATH_REFRESH_PORT_N);
                log.debug("configRefreshPort : " + configRefreshPort);
                ssock = new ServerSocket(Integer.valueOf(configRefreshPort));
                while (true) {
                    SocketAddress remoteSocketAddress;
                    if (!configRefreshPort.equals(newConfigRefreshPort)) {
                        log.debug("new configRefreshPort : " + newConfigRefreshPort);
                        configRefreshPort = newConfigRefreshPort;
                        ssock.close();
                        ssock = new ServerSocket(Integer.valueOf(configRefreshPort));
                    }
                    remoteIpAddress = "";
                    adminId = "";
                    adminName = "";
                    sock = ssock.accept();
                    log.debug("ssock.accept");
                    is = sock.getInputStream();
                    isr = new InputStreamReader(is);
                    br = new BufferedReader(isr);
                    String data = br.readLine();
                    log.debug("data : " + data);
                    if (StringUtils.isNotEmpty((CharSequence)data)) {
                        String[] adminInfo = data.split(",");
                        if (adminInfo.length == 2) {
                            adminId = adminInfo[0];
                            adminName = adminInfo[1];
                        } else if (adminInfo.length == 1) {
                            adminId = adminInfo[0];
                        }
                        log.debug("adminId : " + adminId);
                        log.debug("adminName : " + adminName);
                    }
                    if ((remoteSocketAddress = sock.getRemoteSocketAddress()) != null) {
                        remoteIpAddress = ((InetSocketAddress)remoteSocketAddress).getAddress().toString().replace("/", "");
                        log.debug("RemoteAddress : " + remoteIpAddress);
                    }
                    try {
                        this.configService.refreshAllConfig();
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                    }
                    log.debug("config refresh");
                    sock.close();
                    newConfigRefreshPort = this.configService.findValue(ISignPlusConfigKey.ATH_REFRESH_PORT_N);
                }
            }
            catch (Exception e) {
                e.printStackTrace();
                String logDetail = MessageUtil.get((String)"\ud658\uacbd\uc124\uc815_refresh_port") + " : " + configRefreshPort + ", " + e.getMessage();
                this.loggerService.insertManagerLog(LogCode.MANAGER_LOG_CONFIG_REFRESH_THREAD_STOP, logDetail, remoteIpAddress, adminId, adminName);
                if (br != null) {
                    try {
                        br.close();
                    }
                    catch (IOException e2) {
                        e2.printStackTrace();
                    }
                }
                if (isr != null) {
                    try {
                        isr.close();
                    }
                    catch (IOException e3) {
                        e3.printStackTrace();
                    }
                }
                if (is != null) {
                    try {
                        is.close();
                    }
                    catch (IOException e4) {
                        e4.printStackTrace();
                    }
                }
                if (sock != null && !sock.isClosed()) {
                    try {
                        sock.close();
                    }
                    catch (IOException e5) {
                        e5.printStackTrace();
                    }
                }
                if (ssock != null) {
                    try {
                        ssock.close();
                    }
                    catch (IOException e6) {
                        e6.printStackTrace();
                    }
                }
            }
        }
        catch (Throwable throwable) {
            if (br != null) {
                try {
                    br.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (isr != null) {
                try {
                    isr.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (is != null) {
                try {
                    is.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (sock != null && !sock.isClosed()) {
                try {
                    sock.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (ssock != null) {
                try {
                    ssock.close();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
            throw throwable;
        }
    }
}
