/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.notes.model.NotesUserVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.Cookie
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 */
package com.pentasecurity.isignplus.notes;

import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.notes.model.NotesUserVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.notes.NotesService;
import com.pentasecurity.isignplus.user.UserService;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping(value={"/notes"})
public class NotesController {
    private static final Logger log = LoggerFactory.getLogger(NotesController.class);
    @Autowired
    private UserService userService;
    @Autowired
    private NotesService notesService;
    @Autowired
    private ConfigService configService;

    @RequestMapping(value={"/notes.html"})
    public String LoginNotes(HttpServletRequest request, HttpServletResponse response, @RequestParam(value="agentId", required=false) Long agentId, Model model) throws Exception {
        Boolean notesConfig = this.configService.getBoolean(ISignPlusConfigKey.NOTES_CONFIG_B);
        int notesMode = this.configService.getInt(ISignPlusConfigKey.NOTES_MODE_N);
        if (!notesConfig.booleanValue()) {
            log.debug("notes\ub97c \uc2e4\ud589 \ud560 \uc218 \uc5c6\uc2b5\ub2c8\ub2e4. notesConfig : false");
            return "common/error";
        }
        String userId = "penta";
        UserVO userVO = this.userService.findUserById(userId);
        long userSid = userVO.getSid();
        String domain = request.getServerName();
        Cookie cookie = null;
        if (notesMode == 1) {
            NotesUserVO notesUserVO = this.notesService.findUserBySid(userSid);
            if (notesUserVO == null) {
                log.debug("Can not find notes ID for isign+ userId = " + userId);
                return "common/error";
            }
            cookie = this.notesService.getCookieNotesModeV1(notesUserVO, domain);
        } else {
            if (userVO.getNotesId() == null) {
                log.debug("Can not find notes ID for isign+ userId = " + userId);
                return "common/error";
            }
            cookie = this.notesService.getCookieNotesModeV2(userVO, domain);
        }
        if (cookie == null) {
            return "common/error";
        }
        response.addCookie(cookie);
        return "token/saveToken";
    }
}
