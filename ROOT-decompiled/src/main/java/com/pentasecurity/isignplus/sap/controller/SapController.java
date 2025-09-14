/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.common.util.Utility
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.common.utility.MessageUtil
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.logger.model.UserLogDataVO
 *  javax.servlet.http.HttpServletRequest
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.i18n.LocaleContextHolder
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestMethod
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.ResponseBody
 */
package com.pentasecurity.isignplus.sap.controller;

import com.pentasecurity.isignplus.common.util.Utility;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.common.utility.MessageUtil;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.logger.model.UserLogDataVO;
import com.pentasecurity.isignplus.logger.LoggerService;
import com.pentasecurity.isignplus.sap.model.SapAccountInfoDTO;
import com.pentasecurity.isignplus.sap.service.SapService;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value={"/sap"})
public class SapController {
    private static final Logger log = LoggerFactory.getLogger(SapController.class);
    private final SapService sapService;
    private final ConfigService configService;
    private final LoggerService loggerService;

    @Autowired
    public SapController(SapService sapService, ConfigService configService, LoggerService loggerService) {
        this.sapService = sapService;
        this.configService = configService;
        this.loggerService = loggerService;
    }

    @RequestMapping(value={"/sapExecute.html"}, method={RequestMethod.GET, RequestMethod.POST})
    public String sapExecute(@RequestParam(value="system_Id", required=false) String systemId, @RequestParam(value="sap_mode", required=false) String sapMode, @RequestParam(value="command", required=false) String command, HttpServletRequest request, Model model) {
        String secureSessionId = request.getParameter("secureSessionId");
        String secureToken = request.getParameter("secureToken");
        String whiteList = this.configService.get(ISignPlusConfigKey.DAMO_WA_WHITE_LIST_T);
        boolean ssoLogged = (Boolean)request.getAttribute("ssoLogged");
        model.addAttribute("systemId", (Object)systemId);
        model.addAttribute("ssoLogged", (Object)ssoLogged);
        model.addAttribute("command", (Object)command);
        model.addAttribute("whiteList", (Object)whiteList);
        model.addAttribute("sapMode", (Object)sapMode);
        model.addAttribute("secureSessionId", (Object)secureSessionId);
        model.addAttribute("secureToken", (Object)secureToken);
        boolean csMode = this.configService.getBoolean(ISignPlusConfigKey.CS_CONFIG_B);
        if (csMode && !ssoLogged) {
            return "sap/sapLoadCsToken";
        }
        return "sap/sapExecute";
    }

    @ResponseBody
    @GetMapping(value={"/Info"})
    public List<SapAccountInfoDTO> searchSapInfo(@RequestParam(value="systemId", required=false) String systemId, @RequestParam(value="userId", required=false) String userId, @RequestParam(value="publicKey", required=false) String publicKey, @RequestParam(value="command", required=false) String command, @RequestParam(value="secureSessionId", required=false) String secureSessionId, @RequestParam(value="secureToken", required=false) String secureToken, HttpServletRequest request) {
        String logDetail = "";
        Integer logCode = 0;
        List<SapAccountInfoDTO> sapAccountInfoDTO = new ArrayList<SapAccountInfoDTO>();
        try {
            sapAccountInfoDTO = this.sapService.searchSapInfo(request, systemId, userId, command, publicKey, secureSessionId, secureToken);
        }
        catch (ISignPlusException e) {
            logCode = e.getLogType();
            logDetail = MessageUtil.get((Integer)e.getLogCode(), (Locale)LocaleContextHolder.getLocale());
            String[] arg = e.getArgs();
            if (arg != null) {
                userId = arg[0];
            }
        }
        catch (Exception e) {
            logCode = LogCode.USER_LOG_SAP_EXECUTE_ERROR.getLogCode();
        }
        if (logCode > 0) {
            UserLogDataVO userLogDataVO = new UserLogDataVO();
            userLogDataVO.setUserId(userId);
            userLogDataVO.setUserName("");
            userLogDataVO.setDttm(Utility.now());
            userLogDataVO.setUserIp(request.getRemoteAddr());
            userLogDataVO.setLogCode(logCode);
            userLogDataVO.setDetail(logDetail);
            this.loggerService.insertUserLog(userLogDataVO);
        }
        return sapAccountInfoDTO;
    }
}
