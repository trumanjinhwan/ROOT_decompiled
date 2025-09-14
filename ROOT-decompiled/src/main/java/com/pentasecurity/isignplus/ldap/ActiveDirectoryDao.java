/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.ldap;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;

public class ActiveDirectoryDao {
    private DirContext ldapContext;
    private String host = "192.168.21.102";
    private String port = "389";
    private String username = "";
    private String password = "";
    private String baseDn = "DC=penta-PKI,DC=com";
    private static final long FILETIME_EPOCH_DIFF = 11644473600000L;
    private static final long FILETIME_ONE_MILLISECOND = 10000L;

    public ActiveDirectoryDao(String username, String password) {
        try {
            Hashtable<String, String> ldapEnv = new Hashtable<String, String>(5);
            ldapEnv.put("java.naming.factory.initial", "com.sun.jndi.ldap.LdapCtxFactory");
            ldapEnv.put("java.naming.provider.url", "ldap://" + this.host + ":" + this.port);
            ldapEnv.put("java.naming.security.principal", username + "@penta-PKI.com");
            ldapEnv.put("java.naming.security.credentials", password);
            this.ldapContext = new InitialDirContext(ldapEnv);
        }
        catch (NamingException e) {
            throw new RuntimeException(e);
        }
    }

    public void close() {
        if (this.ldapContext != null) {
            try {
                this.ldapContext.close();
            }
            catch (NamingException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public boolean hasUser(String name) {
        try {
            NamingEnumeration<SearchResult> all = this.ldapContext.search(this.baseDn, "sAMAccountNAme=" + name, this.getSearchControl());
            return all.hasMoreElements();
        }
        catch (NamingException e) {
            throw new RuntimeException(e);
        }
    }

    public Map getUser(String name) {
        try {
            NamingEnumeration<SearchResult> all = this.ldapContext.search(this.baseDn, "sAMAccountNAme=" + name, this.getSearchControl());
            if (all.hasMoreElements()) {
                SearchResult each = (SearchResult)all.nextElement();
                HashMap<String, Object> result = new HashMap<String, Object>();
                NamingEnumeration<? extends Attribute> attributes = each.getAttributes().getAll();
                while (attributes.hasMoreElements()) {
                    Attribute attribute = (Attribute)attributes.nextElement();
                    result.put(attribute.getID(), attribute.get());
                }
                return result;
            }
            return Collections.EMPTY_MAP;
        }
        catch (NamingException e) {
            throw new RuntimeException(e);
        }
    }

    protected SearchControls getSearchControl() {
        SearchControls result = new SearchControls();
        result.setCountLimit(1L);
        result.setSearchScope(2);
        return result;
    }

    public static long filetimeToMillis(long filetime) {
        return filetime / 10000L - 11644473600000L;
    }

    public static long millisToFiletime(long millis) {
        return (millis + 11644473600000L) * 10000L;
    }

    public static void main(String[] args) throws Exception {
        String userId = "administrator";
        String userPw = "jkljkl..2";
        ActiveDirectoryDao dao = new ActiveDirectoryDao(userId, userPw);
        System.out.println(dao.hasUser(userId));
        System.out.println(dao.getUser(userId).get("pwdLastSet"));
        SimpleDateFormat sdfCurrent = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        long pwdLast = Long.parseLong((String)dao.getUser("administrator").get("pwdLastSet"));
        long time = System.currentTimeMillis();
        long adtime = ActiveDirectoryDao.filetimeToMillis(pwdLast);
        System.out.println(sdfCurrent.format(adtime));
        long ninetytime = time - 11016000000L;
        if (ninetytime > adtime) {
            System.out.println("time to change");
        } else {
            ActiveDirectoryDao check = new ActiveDirectoryDao("administrator", "jkljkl..2");
            System.out.println("check : " + check);
        }
        dao.close();
    }
}
