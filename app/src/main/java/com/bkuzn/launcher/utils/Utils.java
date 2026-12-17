package com.bkuzn.launcher.utils;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import com.bkuzn.Settings;
import java.io.File;
import java.text.DecimalFormat;
import java.util.LinkedList;
import org.ini4j.Wini;

/* JADX INFO: loaded from: classes.dex */
public class Utils {
    public static int DOWNLOAD_APK = 1;
    public static int DOWNLOAD_GAME = 0;
    public static int DOWNLOAD_UPDATE = 2;
    static int DownloadType = -1;
    public static final long GB = 1073741824;
    public static final long KB = 1024;
    public static final long MB = 1048576;
    static String PlayerNameTemp;

    public static int getDownloadType() {
        return DownloadType;
    }

    public static int setDownloadType(int i) {
        DownloadType = i;
        return i;
    }

    public static Boolean getReverserFinal() {
        return true;
    }

    public static boolean isGameInstalled() {
        String[] strArr = {Settings.getGamePath(), Environment.getExternalStorageDirectory() + "/Android/Data/com.shadow.play/files", Environment.getExternalStorageDirectory() + "/Android/data/com.shadow.play/files", "/storage/emulated/0/Android/Data/com.shadow.play/files", "/storage/emulated/0/Android/data/com.shadow.play/files"};
        for (int i = 0; i < 5; i++) {
            String str = strArr[i];
            File file = new File(str);
            File file2 = new File(str + "/texdb/gta3.img");
            File[] fileArrListFiles = file.listFiles();
            if (file.exists() && file.isDirectory() && file2.exists() && file2.length() > 1000000 && fileArrListFiles != null && fileArrListFiles.length >= 5) {
                return true;
            }
        }
        return false;
    }

    public static void setPlayerNameTemp(String name) {
        PlayerNameTemp = name;
    }

    public static String getPlayerName() {
        String str;
        String[] strArr = {Settings.path_settings, Settings.getGamePath() + "/SAMP/settings.ini", Environment.getExternalStorageDirectory() + "/Android/Data/com.shadow.play/files/SAMP/settings.ini", Environment.getExternalStorageDirectory() + "/Android/data/com.shadow.play/files/SAMP/settings.ini", "/storage/emulated/0/Android/Data/com.shadow.play/files/SAMP/settings.ini", "/storage/emulated/0/Android/data/com.shadow.play/files/SAMP/settings.ini"};
        for (int i = 0; i < 6; i++) {
            try {
                File file = new File(strArr[i]);
                if (file.exists() && (str = new Wini(file).get("client", "name")) != null && !str.trim().isEmpty()) {
                    String strTrim = str.trim();
                    PlayerNameTemp = strTrim;
                    return strTrim;
                }
            } catch (Exception unused) {
            }
        }
        return PlayerNameTemp;
    }

    public static void delete(File file) {
        if (file.exists()) {
            if (file.isDirectory()) {
                for (File file2 : file.listFiles()) {
                    delete(file2);
                }
            }
            file.delete();
        }
    }

    public static void ShowView(View view, boolean z) {
        if (view == null) {
            return;
        }
        view.setVisibility(0);
        if (z) {
            fadeIn(view);
        } else {
            view.setAlpha(1.0f);
        }
    }

    public static void HideView(View view, boolean z) {
        if (view == null) {
            return;
        }
        if (!z) {
            view.setAlpha(0.0f);
            view.setVisibility(8);
        } else {
            fadeOut(view);
        }
    }

    private static void fadeIn(View view) {
        if (view == null) {
            return;
        }
        view.animate().setDuration(1000L).setListener(null).alpha(1.0f);
    }

    private static void fadeOut(final View view) {
        if (view == null) {
            return;
        }
        view.animate().setDuration(1000L).setListener(new AnimatorListenerAdapter() { // from class: com.bkuzn.launcher.utils.Utils.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                view.setVisibility(8);
                super.onAnimationEnd(animator);
            }
        }).alpha(0.0f);
    }

    public static long getFileSize(File file) {
        File[] fileArrListFiles;
        long length = 0;
        if (file != null && file.exists()) {
            if (!file.isDirectory()) {
                return file.length();
            }
            LinkedList linkedList = new LinkedList();
            linkedList.add(file);
            while (!linkedList.isEmpty()) {
                File file2 = (File) linkedList.remove(0);
                if (file2.exists() && (fileArrListFiles = file2.listFiles()) != null && fileArrListFiles.length != 0) {
                    for (File file3 : fileArrListFiles) {
                        length += file3.length();
                        if (file3.isDirectory()) {
                            linkedList.add(file3);
                        }
                    }
                }
            }
        }
        return length;
    }

    public static String bytesIntoHumanReadable(long j) {
        long[] jArr = {GB, MB, 1024, 1};
        String[] strArr = {"GB", "MB", "KB", "B"};
        if (j < 1) {
            Log.i("BR-RP", "Invalid file size: " + j);
            j = 0;
        }
        for (int i = 0; i < 4; i++) {
            long j2 = jArr[i];
            if (j >= j2) {
                return format(j, j2, strArr[i]);
            }
        }
        return null;
    }

    private static String format(long j, long j2, String str) {
        double d = j;
        if (j2 > 1) {
            d /= j2;
        }
        return new DecimalFormat("#,##0.#").format(d) + " " + str;
    }
}
