package com.bkuzn;

import android.os.Environment;
import android.util.Base64;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public class Settings {
    public static final String CONFIG_URL = "";
    public static String GAME_PATH;
    public static final String GAME_URL;
    public static final String GAME_URL_2;
    public static String URL_DONATE;
    public static String URL_DS;
    public static String URL_VK;
    public static String URL_WEB;
    public static String path_cache;
    public static String path_settings;
    public static Boolean m_bCalledFromSplash = false;
    public static String privacyLink = "";
    public static String PR_NAME = "Brevo Mobile RP";

    private static long _v1() {
        return 555886374L;
    }

    private static long _v2() {
        return 560013858L;
    }

    static {
        String str;
        File file = new File(Environment.getExternalStorageDirectory(), "Android/Data/com.shadow.play/files");
        File file2 = new File(Environment.getExternalStorageDirectory(), "Android/data/com.shadow.play/files");
        if (new File(file, "texdb").exists() || new File(file, "data").exists()) {
            str = Environment.getExternalStorageDirectory() + "/Android/Data/com.shadow.play/files/";
        } else if (!new File(file2, "texdb").exists() && !new File(file2, "data").exists() && file.exists()) {
            str = Environment.getExternalStorageDirectory() + "/Android/Data/com.shadow.play/files/";
        } else {
            str = Environment.getExternalStorageDirectory() + "/Android/data/com.shadow.play/files/";
        }
        path_cache = str;
        path_settings = str + "SAMP/settings.ini";
        URL_WEB = "";
        URL_DONATE = "";
        URL_VK = "";
        URL_DS = "";
        GAME_PATH = str.substring(0, str.length() - 1);
        GAME_URL = "";
        GAME_URL_2 = "";
        getGamePath();
    }

    public static String getGamePath() {
        try {
            String[] strArr = {Environment.getExternalStorageDirectory() + "/Android/Data/com.shadow.play/files", Environment.getExternalStorageDirectory() + "/Android/data/com.shadow.play/files", "/storage/emulated/0/Android/Data/com.shadow.play/files", "/storage/emulated/0/Android/data/com.shadow.play/files"};
            for (int i = 0; i < 4; i++) {
                String str = strArr[i];
                if (str != null) {
                    if (!new File(str, "texdb/gta3.img").exists() && !new File(str, "texdb/GTA3.IMG").exists() && !new File(str, "texdb").exists() && !new File(str, "data").exists()) {
                    }
                    GAME_PATH = str;
                    path_cache = str + "/";
                    path_settings = str + "/SAMP/settings.ini";
                    return str;
                }
            }
            for (int i2 = 0; i2 < 4; i2++) {
                String str2 = strArr[i2];
                if (str2 != null && new File(str2).exists()) {
                    GAME_PATH = str2;
                    path_cache = str2 + "/";
                    path_settings = str2 + "/SAMP/settings.ini";
                    return str2;
                }
            }
        } catch (Throwable unused) {
        }
        String str3 = GAME_PATH;
        if (str3 == null || str3.isEmpty()) {
            GAME_PATH = "/storage/emulated/0/Android/data/com.shadow.play/files";
        }
        path_cache = GAME_PATH + "/";
        path_settings = GAME_PATH + "/SAMP/settings.ini";
        return GAME_PATH;
    }

    private static long _v3() {
        return ((_v1() * 31) + _v2()) % 4294967295L;
    }

    public static long _sec() {
        return _v3();
    }

    private static String _b(String str) {
        return new String(Base64.decode(str, 0));
    }
}
