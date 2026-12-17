package com.bkuzn.launcher;

import android.app.Application;
import android.os.Process;
import android.util.Log;
import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Date;

/* JADX INFO: loaded from: classes.dex */
public class bkuznXyuki extends Application {
    private FirebaseAnalytics mFirebaseAnalytics;

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() { // from class: com.bkuzn.launcher.bkuznXyuki.1
            @Override // java.lang.Thread.UncaughtExceptionHandler
            public void uncaughtException(Thread thread, Throwable th) {
                Log.e("CRASH", "Uncaught exception in thread " + thread.getName(), th);
                th.printStackTrace();
                try {
                    StringWriter stringWriter = new StringWriter();
                    th.printStackTrace(new PrintWriter(stringWriter));
                    String str = "Timestamp: " + new Date() + "\nThread: " + thread.getName() + "\n" + stringWriter.toString();
                    File externalFilesDir = bkuznXyuki.this.getExternalFilesDir(null);
                    if (externalFilesDir != null) {
                        if (!externalFilesDir.exists()) {
                            externalFilesDir.mkdirs();
                        }
                        FileWriter fileWriter = new FileWriter(new File(externalFilesDir, "crash_log.txt"), false);
                        fileWriter.write(str);
                        fileWriter.close();
                    }
                    String[] strArr = {"/storage/emulated/0/Android/data/com.shadow.play/files/crash_log.txt", "/storage/emulated/0/Android/Data/com.shadow.play/files/crash_log.txt"};
                    for (int i = 0; i < 2; i++) {
                        try {
                            File file = new File(strArr[i]);
                            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                                file.getParentFile().mkdirs();
                            }
                            FileWriter fileWriter2 = new FileWriter(file, false);
                            fileWriter2.write(str);
                            fileWriter2.close();
                        } catch (Throwable unused) {
                        }
                    }
                } catch (Throwable unused2) {
                }
                Process.killProcess(Process.myPid());
                System.exit(1);
            }
        });
        // Brevo Firebase guard: Firebase must never be able to
        // take the app or the game down. Initialize only when valid options
        // exist, and swallow every failure - including Errors.
        try {
            if (com.google.firebase.FirebaseOptions.fromResource(this) != null) {
                FirebaseApp app = FirebaseApp.initializeApp(this);
                if (app != null) {
                    this.mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
                }
            }
            if (this.mFirebaseAnalytics == null) {
                Log.w("GoldParaha", "Firebase unavailable - continuing without it");
            } else {
                Log.d("GoldParaha", "Firebase initialized successfully");
                setUserProperties();
            }
        } catch (Throwable e) {
            Log.e("GoldParaha", "Error initializing Firebase: " + e.getMessage(), e);
        }
    }

    private void setUserProperties() {
        try {
            this.mFirebaseAnalytics.setUserProperty("app_version", "0.8.2.1");
            this.mFirebaseAnalytics.setUserProperty("device_architecture", "ARMx64");
            this.mFirebaseAnalytics.setUserProperty("build_type", "release");
            Log.d("GoldParaha", "User properties set successfully");
        } catch (Exception e) {
            Log.e("GoldParaha", "Error setting user properties: " + e.getMessage(), e);
        }
    }

    public FirebaseAnalytics getFirebaseAnalytics() {
        return this.mFirebaseAnalytics;
    }
}
