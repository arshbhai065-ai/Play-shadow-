package com.bkuzn.launcher.cache;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.core.view.PointerIconCompat;
import com.bkuzn.launcher.activity.LoaderActivity;
import com.shadow.play.R;

/* JADX INFO: loaded from: classes.dex */
public class CacheDownloadService extends Service {
    public static final String ACTION_START = "com.bkuzn.cache.START";
    public static final String ACTION_STOP = "com.bkuzn.cache.STOP";
    public static final String CHANNEL_ID = "brp_cache_download";
    public static final int NOTIF_ID = 1001;
    private static final String TAG = "BRP-CacheService";
    private final IBinder binder = new LocalBinder();
    private String mTitle = "Checking game files...";
    private String mDetail = "";
    private int mProgress = 0;
    private PowerManager.WakeLock wakeLock;
    private static CacheDownloadService sInstance;
    private static String sLastTitle = "Downloading game files...";
    private static String sLastDetail = "";
    private static int sLastProgress = 0;
    private static int sLastNotifiedProgress = -1;
    private static long sLastNotifyMs = 0;

    public static CacheDownloadService getInstance() {
        return sInstance;
    }

    /* Called by LoaderActivity on every progress change. Keeps the
       foreground notification (and therefore the download process)
       alive while the app is minimized. */
    public static void updateNotification(String title, String detail, int progress) {
        if (title != null && !title.isEmpty()) {
            sLastTitle = title;
        }
        if (detail != null) {
            sLastDetail = detail;
        }
        if (progress >= 0) {
            sLastProgress = progress;
        }
        CacheDownloadService svc = sInstance;
        if (svc == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (sLastProgress != sLastNotifiedProgress || now - sLastNotifyMs > 1000L) {
            sLastNotifiedProgress = sLastProgress;
            sLastNotifyMs = now;
            svc.updateProgress(sLastTitle, sLastDetail, sLastProgress);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        sInstance = this;
        createNotificationChannel();
    }

    private void acquireWakeLock() {
        try {
            if (this.wakeLock != null && this.wakeLock.isHeld()) {
                return;
            }
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            if (pm != null) {
                this.wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "brevo:game-download");
                this.wakeLock.setReferenceCounted(false);
                this.wakeLock.acquire();
            }
        } catch (Exception e) {
            Log.e(TAG, "WakeLock failed: " + e.getMessage());
        }
    }

    private void releaseWakeLock() {
        try {
            if (this.wakeLock != null && this.wakeLock.isHeld()) {
                this.wakeLock.release();
            }
        } catch (Exception ignored) {
        }
        this.wakeLock = null;
    }

    public class LocalBinder extends Binder {
        public LocalBinder() {
        }

        public CacheDownloadService getService() {
            return CacheDownloadService.this;
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return this.binder;
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopForeground(true);
            stopSelf();
            return 2;
        }
        createNotificationChannel();
        this.mTitle = sLastTitle;
        this.mDetail = sLastDetail;
        this.mProgress = sLastProgress;
        startForeground(1001, buildNotification(this.mTitle, this.mDetail, this.mProgress));
        acquireWakeLock();
        return 1;
    }

    @Override // android.app.Service
    public void onDestroy() {
        releaseWakeLock();
        if (sInstance == this) {
            sInstance = null;
        }
        super.onDestroy();
        Log.d(TAG, "Service destroyed");
    }

    public void updateProgress(String str, String str2, int i) {
        this.mTitle = str;
        this.mDetail = str2;
        this.mProgress = i;
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (notificationManager != null) {
            notificationManager.notify(1001, buildNotification(str, str2, i));
        }
    }

    public void showCompletionNotification(String str) {
        stopForeground(false);
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (notificationManager != null) {
            notificationManager.notify(PointerIconCompat.TYPE_HAND, buildSimpleNotification("Brevo Mobile RP", str));
        }
        stopSelf();
    }

    private Notification buildNotification(String str, String str2, int i) {
        Intent intent = new Intent(this, (Class<?>) LoaderActivity.class);
        intent.setFlags(536870912);
        PendingIntent activity = PendingIntent.getActivity(this, 0, intent, 201326592);
        NotificationCompat.Builder contentTitle = new NotificationCompat.Builder(this, CHANNEL_ID).setContentTitle(str);
        if (str2.isEmpty()) {
            str2 = "Brevo Mobile RP";
        }
        return contentTitle.setContentText(str2).setSmallIcon(R.drawable.brevo_notification_mark).setOngoing(true).setProgress(100, i, i == 0).setContentIntent(activity).setSilent(true).build();
    }

    private Notification buildSimpleNotification(String str, String str2) {
        return new NotificationCompat.Builder(this, CHANNEL_ID).setContentTitle(str).setContentText(str2).setSmallIcon(R.drawable.brevo_notification_mark).setAutoCancel(true).build();
    }

    private void createNotificationChannel() {
        NotificationChannel notificationChannel = new NotificationChannel(CHANNEL_ID, "Game Download", 2);
        notificationChannel.setDescription("Shows game file download progress");
        notificationChannel.setShowBadge(false);
        NotificationManager notificationManager = (NotificationManager) getSystemService(NotificationManager.class);
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(notificationChannel);
        }
    }
}
