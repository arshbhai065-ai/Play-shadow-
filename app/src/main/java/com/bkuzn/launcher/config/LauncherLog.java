package com.bkuzn.launcher.config;

import android.util.Log;
import com.bkuzn.Settings;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class LauncherLog {
    private static final String LOG_FILE = Settings.GAME_PATH + "/SAMP/launcher_log.txt";
    private static final int MAX_SIZE = 524288;
    private static final String TAG = "BrevoMobileRP-Log";

    public static void i(String str) {
        write("INFO", str);
    }

    public static void w(String str) {
        write("WARN", str);
    }

    public static void e(String str) {
        write("ERROR", str);
    }

    public static void e(String str, Throwable th) {
        write("ERROR", str + " | " + th.getClass().getSimpleName() + ": " + th.getMessage());
    }

    private static synchronized void write(String str, String str2) {
        try {
            Log.d(TAG, "[" + str + "] " + str2);
            File file = new File(LOG_FILE);
            file.getParentFile().mkdirs();
            if (file.exists() && file.length() > 524288) {
                file.delete();
            }
            String str3 = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date());
            PrintWriter printWriter = new PrintWriter(new FileWriter(file, true));
            printWriter.println("[" + str3 + "] [" + str + "] " + str2);
            printWriter.flush();
            printWriter.close();
        } catch (Exception e) {
            Log.e(TAG, "Log write failed: " + e.getMessage());
        }
    }

    public static void clear() {
        try {
            File file = new File(LOG_FILE);
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception unused) {
        }
    }
}
