/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.pentasecurity.isignplus.cipher.CipherUtil
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey
 *  com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode
 *  com.pentasecurity.isignplus.core.common.exception.ISignPlusException
 *  com.pentasecurity.isignplus.core.logger.model.LogCode
 *  com.pentasecurity.isignplus.core.user.model.UserVO
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.pentasecurity.isignplus.ldap;

import com.pentasecurity.isignplus.cipher.CipherUtil;
import com.pentasecurity.isignplus.config.ConfigService;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusConfigKey;
import com.pentasecurity.isignplus.core.common.constant.ISignPlusErrorCode;
import com.pentasecurity.isignplus.core.common.exception.ISignPlusException;
import com.pentasecurity.isignplus.core.logger.model.LogCode;
import com.pentasecurity.isignplus.core.user.model.UserVO;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Set;
import java.util.StringTokenizer;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LdapService {
    private static final Logger log = LoggerFactory.getLogger(LdapService.class);
    @Autowired
    private ConfigService configService;

    private UserVO findUser(String ldapUrl, String ldapAdminId, String ldapAdminPw, String findUserId) {
        String LDAP_DOMAIN = this.configService.get(ISignPlusConfigKey.LDAP_DOMAIN);
        String LDAP_REQUIRED = this.configService.get(ISignPlusConfigKey.LDAP_REQUIRED);
        UserVO userVo = null;
        Hashtable<String, String> hashTable = new Hashtable<String, String>();
        hashTable.put("java.naming.factory.initial", "com.sun.jndi.ldap.LdapCtxFactory");
        hashTable.put("java.naming.provider.url", ldapUrl);
        hashTable.put("java.naming.security.principal", ldapAdminId + LDAP_DOMAIN);
        hashTable.put("java.naming.security.credentials", ldapAdminPw);
        try {
            InitialDirContext dirContext = new InitialDirContext(hashTable);
            HashMap<String, Object> map = this.getUser(dirContext, findUserId);
            if (map.size() == 0) {
                return null;
            }
            HashMap userLdapData = new HashMap();
            if (LDAP_REQUIRED != null && !"".equals(LDAP_REQUIRED)) {
                StringTokenizer tokenizer = new StringTokenizer(LDAP_REQUIRED, ",");
                while (tokenizer.hasMoreTokens()) {
                    String key = tokenizer.nextToken();
                    userLdapData.put(key, map.get(key));
                }
            }
            userVo = new UserVO();
            userVo.setId(findUserId);
            userVo.setLdapData(userLdapData);
            userVo.setEmploymentStatus(1);
            dirContext.close();
            return userVo;
        }
        catch (NamingException e) {
            e.printStackTrace();
            return userVo;
        }
    }

    public HashMap<String, Object> getUserInfo(String userId) {
        String LDAP_PORT = this.configService.get(ISignPlusConfigKey.LDAP_PORT);
        String LDAP_URL = "ldap://" + this.configService.get(ISignPlusConfigKey.LDAP_URL) + ":" + LDAP_PORT;
        String LDAP_ADMIN_ID = this.configService.get(ISignPlusConfigKey.LDAP_ADMIN_ID);
        String LDAP_DOMAIN = this.configService.get(ISignPlusConfigKey.LDAP_DOMAIN);
        String LDAP_ADMIN_PW = "";
        try {
            LDAP_ADMIN_PW = CipherUtil.decryptSeedForBase64Encoded((String)this.configService.get(ISignPlusConfigKey.LDAP_ADMIN_PW), (String)this.configService.get(ISignPlusConfigKey.HMAC_KEY_T));
        }
        catch (Exception e) {
            throw new ISignPlusException(ISignPlusErrorCode.LDAP_ADMIN_PASSWORD_DECRYPTION_FAIL.getValue(), LogCode.LDAP_ADMIN_PASSWORD_DECRYPT_FAIL.getLogCode(), new String[0]);
        }
        Hashtable<String, String> hashTable = new Hashtable<String, String>();
        hashTable.put("java.naming.factory.initial", "com.sun.jndi.ldap.LdapCtxFactory");
        hashTable.put("java.naming.provider.url", LDAP_URL);
        hashTable.put("java.naming.security.principal", LDAP_ADMIN_ID + LDAP_DOMAIN);
        hashTable.put("java.naming.security.credentials", LDAP_ADMIN_PW);
        try {
            InitialDirContext dirContext = new InitialDirContext(hashTable);
            HashMap<String, Object> map = this.getUser(dirContext, userId);
            HashMap<String, Object> resultMap = new HashMap<String, Object>();
            Set<String> keys = map.keySet();
            for (String key : keys) {
                Object value = map.get(key);
                resultMap.put(key, value);
            }
            return resultMap;
        }
        catch (NamingException e) {
            e.printStackTrace();
            return new HashMap<String, Object>();
        }
    }

    private HashMap<String, Object> getUser(DirContext ldapContext, String name) {
        String LDAP_BASEDN = this.configService.get(ISignPlusConfigKey.LDAP_BASEDN);
        try {
            NamingEnumeration<SearchResult> all = ldapContext.search(LDAP_BASEDN, "sAMAccountNAme=" + name, this.getSearchControl());
            if (all.hasMoreElements()) {
                HashMap<String, Object> result = new HashMap<String, Object>();
                SearchResult each = (SearchResult)all.nextElement();
                NamingEnumeration<? extends Attribute> attributes = each.getAttributes().getAll();
                while (attributes.hasMoreElements()) {
                    Attribute attribute = (Attribute)attributes.nextElement();
                    result.put(attribute.getID(), attribute.get());
                }
                return result;
            }
            return new HashMap<String, Object>();
        }
        catch (NamingException e) {
            throw new RuntimeException(e);
        }
    }

    private SearchControls getSearchControl() {
        SearchControls result = new SearchControls();
        result.setCountLimit(1L);
        result.setSearchScope(2);
        return result;
    }

    public UserVO findUser(String id) {
        String LDAP_PORT = this.configService.get(ISignPlusConfigKey.LDAP_PORT);
        String LDAP_URL = "ldap://" + this.configService.get(ISignPlusConfigKey.LDAP_URL) + ":" + LDAP_PORT;
        String LDAP_ADMIN_ID = this.configService.get(ISignPlusConfigKey.LDAP_ADMIN_ID);
        String LDAP_ADMIN_PW = "";
        try {
            LDAP_ADMIN_PW = CipherUtil.decryptSeedForBase64Encoded((String)this.configService.get(ISignPlusConfigKey.LDAP_ADMIN_PW), (String)this.configService.get(ISignPlusConfigKey.HMAC_KEY_T));
        }
        catch (Exception e) {
            throw new ISignPlusException(ISignPlusErrorCode.LDAP_ADMIN_PASSWORD_DECRYPTION_FAIL.getValue(), LogCode.LDAP_ADMIN_PASSWORD_DECRYPT_FAIL.getLogCode(), new String[0]);
        }
        return this.findUser(LDAP_URL, LDAP_ADMIN_ID, LDAP_ADMIN_PW, id);
    }

    public UserVO verifyUser(String id, String pw) {
        String LDAP_PORT = this.configService.get(ISignPlusConfigKey.LDAP_PORT);
        String LDAP_URL = "ldap://" + this.configService.get(ISignPlusConfigKey.LDAP_URL) + ":" + LDAP_PORT;
        String ldapAdminId = id;
        String ldapAdminPw = pw;
        return this.findUser(LDAP_URL, ldapAdminId, ldapAdminPw, id);
    }

    public boolean hasUser(DirContext ldapContext, String name) {
        String LDAP_BASEDN = this.configService.get(ISignPlusConfigKey.LDAP_BASEDN);
        try {
            NamingEnumeration<SearchResult> all = ldapContext.search(LDAP_BASEDN, "sAMAccountNAme=" + name, this.getSearchControl());
            return all.hasMoreElements();
        }
        catch (NamingException e) {
            throw new RuntimeException(e);
        }
    }

    public UserVO findUserByPkiDn(String pkiDn) {
        return null;
    }
}
