package com.bkuzn.launcher.util;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Debug;
import androidx.core.os.EnvironmentCompat;
import com.google.firebase.analytics.FirebaseAnalytics;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/* JADX INFO: loaded from: classes.dex */
public class AntiCheat {
    private static final String[] CHEAT_PACKAGES = {"org.cheatengine.cegui", "catch_.me_.if_.you_.can_", "com.github.nicehash", "org.sbtools.gamehack", "com.zune.gamekiller", "com.killerapp.gamekiller", "cn.maocai.gamekiller", "com.gmd.speedtime", "com.noshufou.android.su", "com.thirdparty.superuser", "eu.chainfire.supersu", "com.koushikdutta.superuser", "com.topjohnwu.magisk", "me.phh.superuser", "com.kingouser.com", "com.android.vending.billing.InAppBillingService.LUCK", "com.chelpus.lackypatch", "com.ramdroid.appquarantine", "com.devadvance.rootcloak", "com.devadvance.rootcloakplus", "de.robv.android.xposed.installer", "com.saurik.substrate", "com.zachspong.temprootremovejb", "com.amphoras.hidemyroot", "com.formyhm.hideroot", "com.cih.game_cih", "com.sbgamehacker", "com.andnroid.vending", "com.gameguardian", "org.gameguardian", "com.gameguardian.launcher"};
    private static final String[] ROOT_PATHS = {"/system/app/Superuser.apk", "/system/xbin/su", "/system/bin/su", "/sbin/su", "/data/local/xbin/su", "/data/local/bin/su", "/data/local/su", "/system/bin/.ext/.su", "/system/usr/we-need-root/su-backup", "/system/xbin/mu", "/system/app/SuperSU", "/system/app/SuperSU.apk", "/system/app/Magisk.apk", "/data/adb/magisk"};
    private static final String TAG = "AC";

    public static String performCheck(Context context) {
        return null;
    }

    private static void logViolation(FirebaseAnalytics firebaseAnalytics, String str) {
        Bundle bundle = new Bundle();
        bundle.putString("violation_type", str);
        bundle.putString("device", Build.MODEL);
        bundle.putString("android_version", Build.VERSION.RELEASE);
        bundle.putLong("timestamp", System.currentTimeMillis());
        firebaseAnalytics.logEvent("ac_violation", bundle);
    }

    public static void logAction(Context context, String str, String str2) {
        try {
            FirebaseAnalytics firebaseAnalytics = FirebaseAnalytics.getInstance(context);
            Bundle bundle = new Bundle();
            bundle.putString("action", str);
            if (str2 != null) {
                bundle.putString("details", str2);
            }
            bundle.putLong("timestamp", System.currentTimeMillis());
            firebaseAnalytics.logEvent("player_action", bundle);
        } catch (Exception unused) {
        }
    }

    public static boolean isRepackaged(Context context) {
        try {
            ZipFile zipFile = new ZipFile(context.getPackageCodePath());
            if (zipFile.getEntry("apktool.yml") != null) {
                zipFile.close();
                return true;
            }
            if (zipFile.getEntry("assets/mt_sign") != null) {
                zipFile.close();
                return true;
            }
            Enumeration<? extends ZipEntry> enumerationEntries = zipFile.entries();
            while (enumerationEntries.hasMoreElements()) {
                String lowerCase = enumerationEntries.nextElement().getName().toLowerCase();
                if (lowerCase.startsWith("meta-inf/") && (lowerCase.contains("apkeditor") || lowerCase.contains("apktool") || lowerCase.contains("mt_") || lowerCase.contains("lucky"))) {
                    zipFile.close();
                    return true;
                }
            }
            Enumeration<? extends ZipEntry> enumerationEntries2 = zipFile.entries();
            int i = 0;
            while (enumerationEntries2.hasMoreElements()) {
                if (enumerationEntries2.nextElement().getName().matches("classes\\d*\\.dex")) {
                    i++;
                }
            }
            zipFile.close();
            return i > 4;
        } catch (Exception unused) {
            return true;
        }
    }

    public static boolean isInstalledFromSuspiciousSource(Context context) {
        try {
            String installerPackageName = context.getPackageManager().getInstallerPackageName(context.getPackageName());
            if (installerPackageName == null) {
                return false;
            }
            HashSet hashSet = new HashSet();
            hashSet.add("bin.mt.plus");
            hashSet.add("com.gmail.heagoo.apkeditor");
            hashSet.add("com.gmail.heagoo.apkeditor.pro");
            hashSet.add("per.pqy.apktool");
            hashSet.add("com.apkeditor.pro");
            return hashSet.contains(installerPackageName);
        } catch (Exception unused) {
            return false;
        }
    }

    public static boolean isDebuggerAttached() {
        return Debug.isDebuggerConnected() || Debug.waitingForDebugger();
    }

    public static boolean isRooted() {
        for (String str : ROOT_PATHS) {
            if (new File(str).exists()) {
                return true;
            }
        }
        String str2 = Build.TAGS;
        if (str2 != null && str2.contains("test-keys")) {
            return true;
        }
        try {
            String line = new BufferedReader(new InputStreamReader(Runtime.getRuntime().exec(new String[]{"which", "su"}).getInputStream())).readLine();
            return (line == null || line.isEmpty()) ? false : true;
        } catch (Exception unused) {
            return false;
        }
    }

    public static String detectCheatApps(Context context) {
        for (ApplicationInfo applicationInfo : context.getPackageManager().getInstalledApplications(128)) {
            String lowerCase = applicationInfo.packageName.toLowerCase();
            for (String str : CHEAT_PACKAGES) {
                if (lowerCase.contains(str.toLowerCase()) || lowerCase.contains("gameguardian") || lowerCase.contains("gamehacker") || lowerCase.contains("gamekiller") || lowerCase.contains("cheatengine") || lowerCase.contains("xposed")) {
                    return applicationInfo.packageName;
                }
            }
        }
        return null;
    }

    public static boolean hasOverlayApps(Context context) {
        for (ApplicationInfo applicationInfo : context.getPackageManager().getInstalledApplications(0)) {
            if ((applicationInfo.flags & 1) == 0) {
                String lowerCase = applicationInfo.packageName.toLowerCase();
                if (lowerCase.contains("gameguardian") || lowerCase.contains("game_guardian") || lowerCase.contains("gg.") || lowerCase.contains("gamehack")) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic") || Build.FINGERPRINT.startsWith(EnvironmentCompat.MEDIA_UNKNOWN) || Build.MODEL.contains("google_sdk") || Build.MODEL.contains("Emulator") || Build.MODEL.contains("Android SDK built for x86") || Build.MANUFACTURER.contains("Genymotion") || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")) || "google_sdk".equals(Build.PRODUCT) || Build.HARDWARE.contains("goldfish") || Build.HARDWARE.contains("ranchu");
    }

    public static boolean verifyNativeLibrary(Context context) {
        try {
            File file = new File(context.getApplicationInfo().nativeLibraryDir, "libmultiplayer.so");
            return file.exists() && file.length() > 100000;
        } catch (Exception unused) {
            return false;
        }
    }
}
