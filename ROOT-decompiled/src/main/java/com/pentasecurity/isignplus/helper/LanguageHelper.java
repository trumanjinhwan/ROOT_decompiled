/*
 * Decompiled with CFR 0.152.
 */
package com.pentasecurity.isignplus.helper;

public class LanguageHelper {
    public static String getShortLanguageString(String language) {
        String languageStr = "ko";
        switch (language) {
            case "ko_KR": {
                languageStr = "ko";
                break;
            }
            case "en_US": {
                languageStr = "en";
            }
        }
        return languageStr;
    }
}
