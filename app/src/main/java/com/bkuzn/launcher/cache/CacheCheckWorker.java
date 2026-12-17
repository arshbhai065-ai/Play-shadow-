package com.bkuzn.launcher.cache;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.work.ListenableWorker;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.bkuzn.Settings;
import com.bkuzn.launcher.activity.LoaderActivity;
import com.bkuzn.launcher.network.FileCheckSumSHA;
import com.shadow.play.R;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.ArrayList;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

/* JADX INFO: loaded from: classes.dex */
public class CacheCheckWorker extends Worker {
    private static final String CHANNEL_ID = "brp_cache_check";
    private static final int NOTIFY_THRESHOLD = 3;
    private static final int NOTIF_CRITICAL = 2002;
    private static final int NOTIF_UPDATE = 2001;
    private static final String TAG = "BRP-CacheWorker";

    public CacheCheckWorker(Context context, WorkerParameters workerParameters) {
        super(context, workerParameters);
    }

    @Override // androidx.work.Worker
    public ListenableWorker.Result doWork() {
        boolean z;
        Exception e;
        File file;
        Context applicationContext = getApplicationContext();
        Log.d(TAG, "Background cache check started");
        if (Settings.GAME_URL_2 == null || Settings.GAME_URL_2.isEmpty()) {
            return ListenableWorker.Result.success();
        }
        if (!isNetworkAvailable(applicationContext)) {
            Log.d(TAG, "No network, skipping check");
            return ListenableWorker.Result.success();
        }
        File file2 = new File(Settings.GAME_PATH);
        if (!file2.exists() || !file2.isDirectory()) {
            Log.d(TAG, "Cache not installed yet, skipping");
            return ListenableWorker.Result.success();
        }
        String str = Settings.GAME_PATH + "/_check_api.json";
        if (!downloadApiJson(str)) {
            Log.w(TAG, "Could not download api.json for background check");
            return ListenableWorker.Result.retry();
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        try {
            try {
                JSONObject jSONObject = (JSONObject) new JSONParser().parse(new FileReader(str));
                MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
                z = false;
                for (Object obj : jSONObject.keySet()) {
                    try {
                        String str2 = (String) obj;
                        if (!CriticalFiles.SKIP_UPDATE.contains(str2)) {
                            String str3 = (String) ((JSONArray) jSONObject.get(obj)).get(0);
                            String str4 = Settings.GAME_PATH + "/" + str2;
                            if (new File(str4).exists()) {
                                messageDigest.reset();
                                String checkSum = FileCheckSumSHA.getCheckSum(str4, messageDigest);
                                if (checkSum == null || !checkSum.equals(str3)) {
                                    arrayList.add(str2);
                                    if (CriticalFiles.LIST.contains(str2)) {
                                        z = true;
                                    }
                                }
                            } else {
                                arrayList2.add(str2);
                                if (CriticalFiles.LIST.contains(str2)) {
                                    z = true;
                                }
                            }
                        }
                    } catch (Exception e2) {
                        e = e2;
                        Log.e(TAG, "Background check error: " + e.getMessage());
                        file = new File(str);
                    }
                }
                file = new File(str);
            } catch (Throwable th) {
                new File(str).delete();
                throw th;
            }
        } catch (Exception e3) {
            z = false;
            e = e3;
        }
        new File(str).delete();
        int size = arrayList.size() + arrayList2.size();
        Log.d(TAG, "Background check done. Damaged: " + arrayList.size() + ", Missing: " + arrayList2.size());
        if (size == 0) {
            Log.d(TAG, "Cache is clean, no notification needed");
            return ListenableWorker.Result.success();
        }
        if (z) {
            sendNotification(applicationContext, NOTIF_CRITICAL, "Client Corrupted", "Critical game files are damaged. Tap to repair.", true);
            return ListenableWorker.Result.success();
        }
        if (size >= 3) {
            sendNotification(applicationContext, NOTIF_UPDATE, "Game Update", "Found " + size + " updated files. Tap to download.", false);
        }
        return ListenableWorker.Result.success();
    }

    /* JADX WARN: Code duplicated, block: B:39:0x0062 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    private boolean downloadApiJson(String str) {
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(Settings.GAME_URL_2).openConnection();
            httpURLConnection.setConnectTimeout(15000);
            httpURLConnection.setReadTimeout(30000);
            httpURLConnection.connect();
            if (httpURLConnection.getResponseCode() != 200) {
                return false;
            }
            File file = new File(str);
            file.getParentFile().mkdirs();
            InputStream inputStream = httpURLConnection.getInputStream();
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                try {
                    byte[] bArr = new byte[8192];
                    while (true) {
                        int i = inputStream.read(bArr);
                        if (i == -1) {
                            break;
                        }
                        fileOutputStream.write(bArr, 0, i);
                    }
                    fileOutputStream.close();
                    if (inputStream != null) {
                        inputStream.close();
                    }
                    httpURLConnection.disconnect();
                    return true;
                } catch (Throwable th2) {
                    try {
                        fileOutputStream.close();
                    } catch (Throwable th3) {
                        th2.addSuppressed(th3);
                    }
                    throw th2;
                }
            } catch (Throwable th4) {
                if (inputStream != null) {
                    inputStream.close();
                }
                throw th4;
            }
        } catch (Exception e) {
            Log.e(TAG, "Download api.json failed: " + e.getMessage());
            return false;
        }
    }

    private void sendNotification(Context context, int i, String str, String str2, boolean z) {
        createChannel(context);
        Intent intent = new Intent(context, (Class<?>) LoaderActivity.class);
        intent.setFlags(335544320);
        NotificationCompat.Builder style = new NotificationCompat.Builder(context, CHANNEL_ID).setContentTitle(str).setContentText(str2).setSmallIcon(R.drawable.brevo_notification_mark).setContentIntent(PendingIntent.getActivity(context, i, intent, 201326592)).setAutoCancel(true).setStyle(new NotificationCompat.BigTextStyle().bigText(str2));
        if (z) {
            style.setPriority(1);
        } else {
            style.setPriority(0);
        }
        NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
        if (notificationManager != null) {
            notificationManager.notify(i, style.build());
        }
    }

    private void createChannel(Context context) {
        NotificationChannel notificationChannel = new NotificationChannel(CHANNEL_ID, "Cache Check", 3);
        notificationChannel.setDescription("Notifications about game cache status");
        NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(notificationChannel);
        }
    }

    private boolean isNetworkAvailable(Context context) {
        NetworkInfo activeNetworkInfo;
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        return (connectivityManager == null || (activeNetworkInfo = connectivityManager.getActiveNetworkInfo()) == null || !activeNetworkInfo.isConnected()) ? false : true;
    }
}
