/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.cipher.CipherUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.notes.model.NotesUserVO
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  javax.servlet.http.Cookie
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.notes;

import com.pentasecurity.isignplus.cipher.CipherUtil;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.notes.model.NotesUserVO;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import com.pentasecurity.isignplus.notes.internal.NotesMapper;
import com.pentasecurity.isignplus.notes.v1.LtpaToken;
import com.pentasecurity.isignplus.notes.v2.Ltpatoken_Key_Generator;
import com.pentasecurity.isignplus.notes.v2.ltpa.Ltpa1Generator;
import com.pentasecurity.isignplus.notes.v2.ltpa.Ltpa2Generator;
import com.pentasecurity.isignplus.session.SessionService;
import com.pentasecurity.isignplus.user.UserService;
import java.util.Base64;
import java.util.Calendar;
import java.util.TimeZone;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotesService {
    private static final Logger log = LoggerFactory.getLogger(NotesService.class);
    @Autowired
    private NotesMapper notesMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private ConfigService configService;
    @Autowired
    private SessionService sessionService;

    public NotesUserVO findUserBySid(long sid) {
        NotesUserVO notesUserVO = null;
        try {
            notesUserVO = this.notesMapper.findUserBySid(sid);
        }
        catch (Exception e) {
            log.debug("find Notes user fail : " + e);
            throw new ISignPlusException(ISignPlusErrorCode.NOTES_USER_EMPTY.getValue(), new String[0]);
        }
        return notesUserVO;
    }

    public void updateToken(HttpServletRequest request, HttpServletResponse response, String secureSessionId) throws Exception {
        int notesMode = this.configService.getInt(ISignPlusConfigKey.NOTES_MODE_N);
        String userId = this.sessionService.findUserIdBySessionId(secureSessionId);
        UserVO userVO = this.userService.findUserById(userId);
        long userSid = userVO.getSid();
        String domain = request.getServerName();
        Cookie[] cookies = request.getCookies();
        Cookie cookie = null;
        if (cookies != null) {
            for (int i = 0; i < cookies.length; ++i) {
                if (!cookies[i].getName().equals("LtpaToken")) continue;
                log.debug("LtpaToken:" + cookies[i].getValue());
                if (cookies[i].getValue().isEmpty()) break;
                log.debug("LtpaToken token\uc774 \uc774\ubbf8 \uc874\uc7ac\ud569\ub2c8\ub2e4.");
                return;
            }
        }
        if (notesMode == 1) {
            NotesUserVO notesUserVO = this.findUserBySid(userSid);
            if (notesUserVO == null) {
                log.debug("Can not find notes ID for isign+ userId = " + userId);
                return;
            }
            cookie = this.getCookieNotesModeV1(notesUserVO, domain);
        } else {
            if (userVO.getNotesId() == null || userVO.getNotesId() == "") {
                log.debug("Can not find notes ID for isign+ userId = " + userId);
                return;
            }
            cookie = this.getCookieNotesModeV2(userVO, domain);
        }
        if (cookie == null) {
            return;
        }
        response.addCookie(cookie);
    }

    public Cookie getCookieNotesModeV1(NotesUserVO notesUserVO, String domain) {
        String dominoServer = notesUserVO.getDominoServer();
        String username = notesUserVO.getUserId();
        String password = notesUserVO.getUserPw();
        log.debug("dominoServer : " + dominoServer + ",username:" + username + ",password:" + password);
        LtpaToken generatedToken = new LtpaToken(dominoServer, username, password);
        String token = generatedToken.getTokenString();
        Cookie cookie = null;
        if (null != token) {
            long timeOut = Long.parseLong(this.configService.get(ISignPlusConfigKey.SESSION_MANAGE_SESSION_TIME_OUT_N));
            domain = domain.substring(domain.indexOf(".") + 1);
            Calendar expireDay = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
            long millis = expireDay.getTimeInMillis() + timeOut * 60L * 1000L;
            expireDay.setTimeInMillis(millis);
            String cookie_value = token;
            boolean licenseNotesAgentMode = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_NOTES_AGENT_B);
            cookie = licenseNotesAgentMode ? new Cookie("LtpaToken", cookie_value) : new Cookie("LtpaToken", "no license");
            cookie.setMaxAge((int)timeOut * 60);
            cookie.setPath("/");
            cookie.setDomain(domain);
        } else {
            log.debug("Notes errCode : " + generatedToken.dominoErrorText);
        }
        return cookie;
    }

    public Cookie getCookieNotesModeV2(UserVO userVO, String domain) throws Exception {
        String token;
        long timeOut;
        int notesVersion = this.configService.getInt(ISignPlusConfigKey.NOTES_VERSION_N);
        String username = userVO.getNotesId();
        String notesKey = this.configService.get(ISignPlusConfigKey.NOTES_KEY_VALUE_T.toString());
        if (notesKey == null || notesKey.isEmpty()) {
            throw new ISignPlusException(ISignPlusErrorCode.NOTES_KEY_EMPTY.getValue(), new String[0]);
        }
        String cookieName = this.configService.get(ISignPlusConfigKey.NOTES_COOKIE_NAME_T);
        if (cookieName == null || cookieName.isEmpty()) {
            cookieName = notesVersion == 1 ? "LtpaToken" : "LtpaToken2";
        }
        byte[] decodeEnc = Base64.getDecoder().decode(notesKey);
        String hmacKey = this.configService.get(ISignPlusConfigKey.HMAC_KEY_T.name());
        byte[] decPwd = CipherUtil.decryptSeed((byte[])decodeEnc, (String)hmacKey);
        String key = new String(decPwd);
        String filePath = "/opt/penta/isign/keys/";
        String fileName = "ltpatoken.key";
        String realm = "defaultWIMFileBasedRealm";
        Ltpatoken_Key_Generator kg = new Ltpatoken_Key_Generator();
        Cookie cookie = null;
        if (kg.Ltpatoken_Key_File_Verification(key, filePath + fileName)) {
            timeOut = Long.parseLong(this.configService.get(ISignPlusConfigKey.SESSION_MANAGE_SESSION_TIME_OUT_N));
            Calendar expireDay = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
            long expire = System.currentTimeMillis() + timeOut * 60L * 1000L;
            expireDay.setTimeInMillis(expire);
            String uid = username;
            token = "";
            if (notesVersion == 1) {
                Ltpa1Generator gen1 = new Ltpa1Generator();
                gen1.set(key);
                gen1.setWSTypeKeyInfo(kg.getLtpa3DESKey(), kg.getLtpaPublicKey(), kg.getLtpaPrivateKey());
                gen1.setTokenInfo(uid, realm, expire);
                log.debug("version: " + gen1.getVersion());
                log.debug("UserDate: " + gen1.getUserData());
                log.debug("exDate: " + gen1.getExpireTime());
                log.debug("sign: " + gen1.getSign());
                log.debug("token plain: " + gen1.getTokenBeforeEncypt());
                log.debug("token: " + gen1.getToken());
                token = gen1.getToken();
            } else {
                Ltpa2Generator gen2 = new Ltpa2Generator();
                gen2.set(key);
                gen2.setWSTypeKeyInfo(kg.getLtpa3DESKey(), kg.getLtpaPublicKey(), kg.getLtpaPrivateKey());
                gen2.setTokenInfo(uid, realm, expire);
                log.debug("version: " + gen2.getVersion());
                log.debug("UserDate: " + gen2.getUserData());
                log.debug("exDate: " + gen2.getExpireTime());
                log.debug("sign: " + gen2.getSign());
                log.debug("token plain: " + gen2.getTokenBeforeEncypt());
                log.debug("token: " + gen2.getToken());
                token = gen2.getToken();
            }
        } else {
            log.debug("Notes errCode : " + kg.getMessage());
            return null;
        }
        domain = domain.substring(domain.indexOf(".") + 1);
        String cookie_value = token;
        boolean licenseNotesAgentMode = this.configService.getBoolean(ISignPlusConfigKey.LICENSE_NOTES_AGENT_B);
        cookie = licenseNotesAgentMode ? new Cookie(cookieName, cookie_value) : new Cookie(cookieName, "no license");
        cookie.setMaxAge((int)timeOut * 60);
        cookie.setPath("/");
        cookie.setDomain(domain);
        cookie.setSecure(true);
        cookie.setHttpOnly(true);
        return cookie;
    }
}
