package com.bkuzn.launcher.activity;

import android.Manifest;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.ViewPropertyAnimator;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import com.bkuzn.Settings;
import com.bkuzn.launcher.cache.CacheDownloadService;
import com.bkuzn.game.SAMP;
import com.bkuzn.launcher.cache.CacheVerificationLevel;
import com.bkuzn.launcher.cache.CacheVerificationResult;
import com.bkuzn.launcher.cache.CriticalFiles;
import com.bkuzn.launcher.config.LauncherConfig;
import com.bkuzn.launcher.utils.GetStoragePermission;
import com.bkuzn.launcher.utils.Utils;
import com.bumptech.glide.load.Key;
import com.shadow.play.R;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.ini4j.Wini;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class LoaderActivity extends AppCompatActivity {
    private static final int GAME_NOTIFICATION_ID = 2;
    private static final String TAG = "BRP-Cache";
    private TextView downloadInfoText;
    private SmartDownloadTask downloadTask;
    private TextView loadingInfo;
    private TextView percentsCommonInfo;
    private ProgressBar progressLoading;
    private ProgressBar progressLoadingInter;
    private SmartVerificationTask verificationTask;
    private MapDownloadTask mapInstallTask;
    /* Map / game data download: the full game pack is downloaded from Drive
       on first launch and unpacked
       into the game folder. This replaced the old per-file CDN manifest
       download as the map source; the old verification/download code only
       remains as a fallback if this download fails. */
    private static volatile boolean sMapInstallAttempted = false;
    private static final String MAP_DOWNLOAD_URL = "https://drive.usercontent.google.com/download?id=1FammqzrNVXkms2oLErClEYML9ud6EUsY&export=download&confirm=t";
    private static final long MAP_ZIP_SIZE = 1992023193L;
    private static final String MAP_TEMP_ZIP = ".brevo_map_download.zip";
    private static final String MAP_MARKER = ".brevo_map_v1.ok";
    private static final String MAP_SKIP_PREFIX = "server_patch/";
    private final HashMap<String, String> controlHashesList = new HashMap<>();
    private final HashMap<String, Long> fileSizesList = new HashMap<>();
    /* Background-download state shared by all LoaderActivity instances.
       The verification/download tasks keep running (protected by the
       CacheDownloadService foreground service) when the user minimizes
       the app; if the activity is recreated it re-attaches to these. */
    private static volatile boolean sWorkInProgress = false;
    private static volatile String sStatusTitle = "";
    private static volatile String sStatusDetail = "";
    private static volatile int sStatusPercent = -1;

    private final Runnable backgroundPoller = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            if (!sStatusTitle.isEmpty()) {
                m206lambda$setStatus$0$combkuznlauncheractivityLoaderActivity(sStatusTitle, sStatusPercent, sStatusDetail);
            }
            if (sWorkInProgress) {
                new Handler().postDelayed(this, 700L);
            } else {
                // Work finished while we were in the background:
                // re-run the normal flow (launches the game if ready).
                startVerification();
            }
        }
    };

    private int tipsIndex = 0;
    private final String[] tips = {"Welcome to Brevo Mobile RP!", "Use /gps to navigate around the city", "Follow the server rules at all times", "Refuel your vehicle at any Gas Station", "Press ALT for interaction buttons", "Open /mm for the main menu", "Visit San Fierro for business and jobs", "Explore Las Venturas casinos and nightlife", "Roleplay to make the game fun for everyone", "Fasten your seatbelt before driving!", "Check the launcher for community updates"};

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        // Leaving the download screen: keep downloading in the background
        // under the foreground service instead of cancelling the work.
        try {
            android.widget.Toast.makeText(this, "Downloading in background - check the notification", android.widget.Toast.LENGTH_LONG).show();
        } catch (Exception ignored) {
        }
        moveTaskToBack(true);
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_load);
        initViews();
        getWindow().addFlags(128);
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            try {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1002);
            } catch (Exception ignored) {
            }
        }
        if (!GetStoragePermission.ISPermission(this)) {
            GetStoragePermission.requestPermission(this, 1000);
        } else {
            startVerification();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == 1000) {
            startVerification();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 1000) {
            startVerification();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        // Do NOT cancel when the activity is only being recreated or the
        // user has minimized the app: the download keeps running in the
        // background under the foreground service.
        if (!isFinishing()) {
            return;
        }
        SmartVerificationTask smartVerificationTask = this.verificationTask;
        if (smartVerificationTask != null) {
            smartVerificationTask.cancel(true);
        }
        MapDownloadTask mapDownloadTask = this.mapInstallTask;
        if (mapDownloadTask != null) {
            mapDownloadTask.cancel(true);
        }
        SmartDownloadTask smartDownloadTask = this.downloadTask;
        if (smartDownloadTask != null) {
            smartDownloadTask.cancel(true);
        }
        sWorkInProgress = false;
        stopDownloadService();
    }

    /* ---------- background download service helpers ---------- */
    private void startDownloadService() {
        try {
            Intent intent = new Intent(this, CacheDownloadService.class);
            intent.setAction(CacheDownloadService.ACTION_START);
            if (Build.VERSION.SDK_INT >= 26) {
                ContextCompat.startForegroundService(this, intent);
            } else {
                startService(intent);
            }
        } catch (Exception e) {
            Log.e(TAG, "Could not start download service: " + e.getMessage());
        }
    }

    private void stopDownloadService() {
        try {
            if (CacheDownloadService.getInstance() == null) {
                return;
            }
            Intent intent = new Intent(this, CacheDownloadService.class);
            intent.setAction(CacheDownloadService.ACTION_STOP);
            startService(intent);
        } catch (Exception ignored) {
        }
    }

    private void completeDownloadService(String message) {
        try {
            CacheDownloadService svc = CacheDownloadService.getInstance();
            if (svc != null) {
                svc.showCompletionNotification(message);
            }
        } catch (Exception ignored) {
        }
    }

    private void attachToRunningWork() {
        setStatus(sStatusTitle.isEmpty() ? "Downloading in background..." : sStatusTitle, sStatusPercent, sStatusDetail);
        new Handler().postDelayed(this.backgroundPoller, 700L);
    }

    private void initViews() {
        this.loadingInfo = (TextView) findViewById(R.id.brp_launcher_load_progress_titile);
        this.progressLoading = (ProgressBar) findViewById(R.id.brp_launcher_load_progress_bar);
        this.percentsCommonInfo = (TextView) findViewById(R.id.brp_launcher_load_progress_text);
        this.progressLoadingInter = (ProgressBar) findViewById(R.id.brp_launcher_load_progress_bar_inter);
        this.downloadInfoText = (TextView) findViewById(R.id.brp_launcher_load_progress_text_2);
        this.progressLoading.setVisibility(0);
        this.progressLoadingInter.setVisibility(0);
        startTipsRotation();
    }

    private void startTipsRotation() {
        TextView textView = (TextView) findViewById(R.id.brp_loader_tips);
        if (textView == null) {
            return;
        }
        Handler handler = new Handler();
        handler.postDelayed(new RunnableC0050AnonymousClass1(textView, handler), 4000L);
    }

    /* JADX INFO: renamed from: com.bkuzn.launcher.activity.LoaderActivity$AnonymousClass1, reason: case insensitive filesystem */
    class RunnableC0050AnonymousClass1 implements Runnable {
        final Handler val$h;
        final TextView val$tipsView;

        RunnableC0050AnonymousClass1(TextView textView, Handler handler) {
            this.val$tipsView = textView;
            this.val$h = handler;
        }

        @Override // java.lang.Runnable
        public void run() {
            LoaderActivity loaderActivity = LoaderActivity.this;
            loaderActivity.tipsIndex = (loaderActivity.tipsIndex + 1) % LoaderActivity.this.tips.length;
            ViewPropertyAnimator duration = this.val$tipsView.animate().alpha(0.0f).setDuration(300L);
            final TextView textView = this.val$tipsView;
            duration.withEndAction(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.AnonymousClass1.1
                @Override // java.lang.Runnable
                public void run() {
                    textView.setText(LoaderActivity.this.tips[LoaderActivity.this.tipsIndex]);
                    textView.animate().alpha(1.0f).setDuration(300L);
                }
            });
            this.val$h.postDelayed(this, 4000L);
        }
    }

    /* JADX WARN: Code duplicated, block: B:31:0x00d5  */
    private void startVerification() {
        boolean z;
        if (sWorkInProgress) {
            // Verification/download is already running in the background
            // (protected by the foreground service) - just watch it.
            attachToRunningWork();
            return;
        }
        Settings.getGamePath();
        File externalFilesDir = getExternalFilesDir(null);
        if (externalFilesDir != null && !externalFilesDir.exists()) {
            externalFilesDir.mkdirs();
        }
        File file = new File(Settings.GAME_PATH);
        if (!file.exists()) {
            file.mkdirs();
        }
        boolean forceVerifyEarly = getIntent() != null && getIntent().getBooleanExtra("force_verify", false);
        if (!forceVerifyEarly && mapInstalledByDownload() && coreGameFilesPresent()) {
            // Map was installed from the Drive pack and core files are
            // intact: launch immediately, no server checks at all.
            launchGame();
            return;
        }
        if (!sMapInstallAttempted && !coreGameFilesPresent()) {
            // Game is not installed yet: download the full map pack and unpack
            // it, then re-run the normal flow.
            sWorkInProgress = true;
            startDownloadService();
            setStatus("Downloading map...", 0, "Downloading the full game");
            MapDownloadTask mapDownloadTask = new MapDownloadTask();
            this.mapInstallTask = mapDownloadTask;
            mapDownloadTask.execute(new Void[0]);
            return;
        }
        if (!LauncherConfig.get().cacheEnabled) {
            if (coreGameFilesPresent()) {
                launchGame();
            } else {
                sWorkInProgress = false;
                stopDownloadService();
                setStatus("Game files are incomplete", 0, "Retry the Brevo game cache download.");
                showToast("Game cache download incomplete. Please retry.");
            }
            return;
        }
        boolean booleanExtra = getIntent() != null ? getIntent().getBooleanExtra("force_verify", false) : false;
        if (booleanExtra) {
            z = false;
        } else {
            String gamePath = Settings.getGamePath();
            File file2 = new File(gamePath + "/texdb/gta3.img");
            File file3 = new File(gamePath + "/Text/american.gxt");
            if (!file3.exists()) {
                file3 = new File(gamePath + "/text/american.gxt");
            }
            File file4 = new File(gamePath + "/anim/anim.img");
            if (!file2.exists() || file2.length() <= 1000000 || !file3.exists() || file3.length() <= 100 || !file4.exists() || file4.length() <= 1000) {
                z = false;
            } else {
                z = true;
            }
        }
        File[] fileArrListFiles = file.listFiles();
        if (!booleanExtra && z && fileArrListFiles != null && fileArrListFiles.length > 50) {
            launchGame();
            return;
        }
        setStatus("Connecting to server...", -1, "");
        sWorkInProgress = true;
        startDownloadService();
        SmartVerificationTask smartVerificationTask = new SmartVerificationTask(this, this, null);
        this.verificationTask = smartVerificationTask;
        smartVerificationTask.execute(new Void[0]);
    }


    private static String formatBytes(long bytes) {
        if (bytes <= 0) {
            return "0 MB";
        }
        double mb = bytes / 1048576.0;
        if (mb >= 1024.0) {
            return String.format(Locale.US, "%.2f GB", Double.valueOf(mb / 1024.0));
        }
        if (mb >= 100.0) {
            return String.format(Locale.US, "%.0f MB", Double.valueOf(mb));
        }
        return String.format(Locale.US, "%.1f MB", Double.valueOf(mb));
    }

    public void setStatus(final String str, final int i, final String str2) {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.1
            @Override // java.lang.Runnable
            public final void run() {
                LoaderActivity.this.m206lambda$setStatus$0$combkuznlauncheractivityLoaderActivity(str, i, str2);
            }
        });
    }

    void m206lambda$setStatus$0$combkuznlauncheractivityLoaderActivity(String str, int i, String str2) {
        if (str != null) {
            sStatusTitle = str;
        }
        if (i >= 0) {
            sStatusPercent = i;
        }
        if (str2 != null) {
            sStatusDetail = str2;
        }
        CacheDownloadService.updateNotification(str, str2, i);
        TextView textView = this.loadingInfo;
        if (textView != null) {
            textView.setText(str);
        }
        if (i >= 0) {
            this.progressLoading.setProgress(i);
            TextView textView2 = this.percentsCommonInfo;
            if (textView2 != null) {
                textView2.setText(i + "%");
            }
        }
        if (this.downloadInfoText == null || str2 == null || str2.isEmpty()) {
            return;
        }
        this.downloadInfoText.setText(str2);
    }

    public void launchGame() {
        sWorkInProgress = false;
        stopDownloadService();
        try {
            extractCustomDataFiles();
        } catch (Throwable th) {
            Log.e(TAG, "extractCustomDataFiles error: " + th.getMessage(), th);
        }
        try {
            writeServerToSettings();
        } catch (Throwable th2) {
            Log.e(TAG, "writeServerToSettings error: " + th2.getMessage(), th2);
        }
        try {
            NotificationManagerCompat.from(getApplicationContext()).cancel(2);
        } catch (Throwable unused) {
        }
        try {
            boolean fromSpawn = getIntent() != null && getIntent().getBooleanExtra("sp_from_spawn", false);
            Class cls = (fromSpawn || Settings.m_bCalledFromSplash == null || !Settings.m_bCalledFromSplash.booleanValue()) ? SAMP.class : MainActivity.class;
            Settings.m_bCalledFromSplash = false;
            Intent intent = new Intent(getApplicationContext(), (Class<?>) cls);
            intent.addFlags(268435456);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        } catch (Throwable th3) {
            Log.e(TAG, "launchGame failed: " + th3.getMessage(), th3);
            showToast("Failed to launch game: " + th3.getMessage());
        }
    }

    private void extractCustomDataFiles() {
        try {
            ArrayList<String> arrayList = new ArrayList();
            String gamePath = Settings.getGamePath();
            if (gamePath != null && !gamePath.isEmpty()) {
                arrayList.add(gamePath);
            }
            if (Settings.GAME_PATH != null && !Settings.GAME_PATH.isEmpty() && !arrayList.contains(Settings.GAME_PATH)) {
                arrayList.add(Settings.GAME_PATH);
            }
            arrayList.add("/storage/emulated/0/Android/data/com.shadow.play/files");
            arrayList.add("/storage/emulated/0/Android/Data/com.shadow.play/files");
            try {
                File externalFilesDir = getExternalFilesDir(null);
                if (externalFilesDir != null && !arrayList.contains(externalFilesDir.getAbsolutePath())) {
                    arrayList.add(externalFilesDir.getAbsolutePath());
                }
            } catch (Throwable unused) {
            }
            for (String str : arrayList) {
                if (str != null && !str.isEmpty()) {
                    try {
                        File file = new File(str);
                        if (!file.exists()) {
                            file.mkdirs();
                        }
                        extractAssetToFile("data/timecyc.dat", new File(file, "data/timecyc.dat"));
                        extractAssetToFile("data/colorcycle.dat", new File(file, "data/colorcycle.dat"));
                        extractAssetToFile("data/peds.ide", new File(file, "data/peds.ide"));
                        extractAssetToFile("models/vincent.dff", new File(file, "models/vincent.dff"));
                        extractAssetToFile("models/vincent.txd", new File(file, "models/vincent.txd"));
                        extractAssetToFile("models/yosemite.dff", new File(file, "models/yosemite.dff"));
                        extractAssetToFile("models/yosemite.txd", new File(file, "models/yosemite.txd"));
                        extractAssetToFile("models/mesa.dff", new File(file, "models/mesa.dff"));
                        extractAssetToFile("models/mesa.txd", new File(file, "models/mesa.txd"));
                        extractAssetToFile("models/windsor.dff", new File(file, "models/windsor.dff"));
                        extractAssetToFile("models/windsor.txd", new File(file, "models/windsor.txd"));
                        File file2 = new File(file, "gta_sa.set");
                        if (file2.exists()) {
                            file2.delete();
                            Log.i(TAG, "Removed corrupted gta_sa.set to prevent crash: " + file2.getAbsolutePath());
                        }
                        extractAssetToFile("launcher_config.json", new File(file, "launcher_config.json"));
                    } catch (Throwable th) {
                        Log.e(TAG, "Error extracting custom data files for base " + str + ": " + th.getMessage());
                    }
                }
            }
        } catch (Throwable th2) {
            Log.e(TAG, "extractCustomDataFiles top error: " + th2.getMessage());
        }
    }

    /* JADX WARN: Code duplicated, block: B:41:0x006d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    private void extractAssetToFile(String str, File file) {
        if (file == null) {
            return;
        }
        try {
            File parentFile = file.getParentFile();
            if (parentFile != null && !parentFile.exists()) {
                parentFile.mkdirs();
            }
            InputStream inputStreamOpen = getAssets().open(str);
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                try {
                    byte[] bArr = new byte[8192];
                    while (true) {
                        int i = inputStreamOpen.read(bArr);
                        if (i <= 0) {
                            break;
                        }
                        fileOutputStream.write(bArr, 0, i);
                    }
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    if (inputStreamOpen != null) {
                        inputStreamOpen.close();
                    }
                    Log.i(TAG, "Extracted asset: " + str + " -> " + file.getAbsolutePath());
                } catch (Throwable th2) {
                    try {
                        fileOutputStream.close();
                    } catch (Throwable th3) {
                        th2.addSuppressed(th3);
                    }
                    throw th2;
                }
            } catch (Throwable th4) {
                if (inputStreamOpen != null) {
                    inputStreamOpen.close();
                }
                throw th4;
            }
        } catch (Throwable th5) {
            Log.e(TAG, "Failed to extract asset " + str + ": " + th5.getMessage());
        }
    }

    private void writeServerToSettings() {
        try {
            String gamePath = Settings.getGamePath();
            ArrayList<String> arrayList = new ArrayList();
            if (gamePath != null && !gamePath.isEmpty()) {
                arrayList.add(gamePath + "/SAMP/settings.ini");
            }
            if (Settings.GAME_PATH != null && !Settings.GAME_PATH.isEmpty()) {
                arrayList.add(Settings.GAME_PATH + "/SAMP/settings.ini");
            }
            arrayList.add("/storage/emulated/0/Android/data/com.shadow.play/files/SAMP/settings.ini");
            arrayList.add("/storage/emulated/0/Android/Data/com.shadow.play/files/SAMP/settings.ini");
            try {
                File externalFilesDir = getExternalFilesDir(null);
                if (externalFilesDir != null) {
                    arrayList.add(new File(externalFilesDir, "SAMP/settings.ini").getAbsolutePath());
                }
            } catch (Throwable unused) {
            }
            String playerName = Utils.getPlayerName();
            String strTrim = (playerName == null || playerName.trim().isEmpty()) ? "Player" : playerName.trim();
            String activeIp = LauncherConfig.getActiveIp(this);
            int activePort = LauncherConfig.getActivePort(this);
            for (String str : arrayList) {
                try {
                    File file = new File(str);
                    if (file.getParentFile() != null && !file.getParentFile().exists()) {
                        file.getParentFile().mkdirs();
                    }
                    String str2 = "";
                    if (file.exists()) {
                        try {
                            String str3 = new Wini(file).get("client", "password");
                            if (str3 != null) {
                                str2 = str3;
                            }
                        } catch (Exception unused2) {
                        }
                    }
                    try {
                        ActivityManager activityManager = (ActivityManager) getSystemService("activity");
                        if (activityManager != null && !activityManager.isLowRamDevice()) {
                            ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
                            activityManager.getMemoryInfo(memoryInfo);
                            if (memoryInfo.totalMem > 0) {
                                long j = memoryInfo.totalMem;
                            }
                        }
                    } catch (Throwable unused3) {
                    }
                    StringBuilder sb = new StringBuilder();
                    sb.append("[client]\n");
                    sb.append("name=").append(strTrim).append("\n");
                    sb.append("host=").append(activeIp).append("\n");
                    sb.append("port=").append(activePort).append("\n");
                    if (!str2.isEmpty()) {
                        sb.append("password=").append(str2).append("\n");
                    }
                    sb.append("\n[gui]\n");
                    sb.append("androidkeyboard=true\n");
                    sb.append("androidKeyboard=true\n");
                    sb.append("keyboard=1\n");
                    sb.append("fpsinfo=false\n");
                    sb.append("fps=true\n");
                    sb.append("FPSLimit=60\n");
                    sb.append("cutout=false\n");
                    sb.append("firstperson=true\n");
                    sb.append("hparmourtext=true\n");
                    sb.append("Font=arial.ttf\n");
                    sb.append("PassengerTextureSize=20\n");
                    sb.append("snow=false\n");
                    sb.append("\n[debug]\n");
                    sb.append("debug=false\n");
                    sb.append("online=true\n");
                    FileOutputStream fileOutputStream = new FileOutputStream(file, false);
                    fileOutputStream.write(sb.toString().getBytes(Key.STRING_CHARSET_NAME));
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    Log.d(TAG, "Wrote server to settings.ini at " + str + ": " + activeIp + ":" + activePort);
                } catch (Exception e) {
                    Log.e(TAG, "writeServerToSettings error for " + str + ": " + e.getMessage());
                }
            }
        } catch (Throwable th) {
            Log.e(TAG, "writeServerToSettings top error: " + th.getMessage());
        }
    }

    public void showToast(final String str) {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.2
            @Override // java.lang.Runnable
            public final void run() {
                LoaderActivity.this.m210lambda$showToast$1$combkuznlauncheractivityLoaderActivity(str);
            }
        });
    }

    void m210lambda$showToast$1$combkuznlauncheractivityLoaderActivity(String str) {
        Toast.makeText(getApplicationContext(), str, 1).show();
    }

    public boolean isNetworkAvailable() {
        NetworkInfo activeNetworkInfo = ((ConnectivityManager) getSystemService("connectivity")).getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    static class VerificationProgress {
        int checked;
        String currentFile;
        int total;

        VerificationProgress(int i, int i2, String str) {
            this.checked = i;
            this.total = i2;
            this.currentFile = str;
        }
    }

    static class DownloadProgress {
        String currentFileName;
        long downloadedBytes;
        int fileCount;
        int fileIndex;
        float speedMBps;
        long totalBytes;

        DownloadProgress(long j, long j2, float f, int i, int i2, String str) {
            this.downloadedBytes = j;
            this.totalBytes = j2;
            this.speedMBps = f;
            this.fileIndex = i;
            this.fileCount = i2;
            this.currentFileName = str;
        }
    }

    private boolean coreGameFilesPresent() {
        try {
            String gamePath = Settings.GAME_PATH;
            if (gamePath == null || gamePath.isEmpty()) {
                gamePath = Settings.getGamePath();
            }
            if (gamePath == null || gamePath.isEmpty()) {
                return false;
            }
            File img = new File(gamePath + "/texdb/gta3.img");
            File gxt = new File(gamePath + "/Text/american.gxt");
            if (!gxt.exists()) {
                gxt = new File(gamePath + "/text/american.gxt");
            }
            File anim = new File(gamePath + "/anim/anim.img");
            return img.exists() && img.length() > 1000000 && gxt.exists() && gxt.length() > 100 && anim.exists() && anim.length() > 1000;
        } catch (Throwable th) {
            return false;
        }
    }

    private boolean mapInstalledByDownload() {
        try {
            String gamePath = Settings.GAME_PATH;
            if (gamePath == null || gamePath.isEmpty()) {
                gamePath = Settings.getGamePath();
            }
            return gamePath != null && new File(gamePath, MAP_MARKER).exists();
        } catch (Throwable th) {
            return false;
        }
    }

    /* Downloads the full map / game data pack from Drive and unpacks it into
       the game folder. A partial temp zip
       is resumed with a Range request; a complete temp zip goes straight to
       unpacking. Server-only files under server_patch/ are skipped. On
       success a marker file is written so later launches go straight into
       the game with no server checks. */
    class MapDownloadTask extends AsyncTask<Void, long[], Boolean> {
        private String errorMessage = "";
        private long extractTotalBytes = -1;
        private int extractTotalFiles = -1;
        private long speedLastBytes = 0;
        private long speedLastTime = 0;
        private int speedLastPhase = -1;

        @Override // android.os.AsyncTask
        public Boolean doInBackground(Void... voidArr) {
            try {
                String gamePath = Settings.GAME_PATH;
                if (gamePath == null || gamePath.isEmpty()) {
                    gamePath = Settings.getGamePath();
                }
                File base = new File(gamePath);
                if (!base.exists()) {
                    base.mkdirs();
                }
                long free = base.getFreeSpace();
                if (free > 0 && free < 9000000000L) {
                    errorMessage = "Not enough free space - need about 9 GB free";
                    return Boolean.FALSE;
                }
                File tempZip = new File(base, MAP_TEMP_ZIP);
                if (!tempZip.exists() || tempZip.length() != MAP_ZIP_SIZE) {
                    if (!downloadMapZip(tempZip)) {
                        return Boolean.FALSE;
                    }
                }
                if (isCancelled()) {
                    return Boolean.FALSE;
                }
                if (!extractMapZip(tempZip, base)) {
                    tempZip.delete();
                    return Boolean.FALSE;
                }
                tempZip.delete();
                FileOutputStream markerOut = new FileOutputStream(new File(base, MAP_MARKER));
                try {
                    markerOut.write("v1 brevo-drive-pack".getBytes(StandardCharsets.UTF_8));
                    markerOut.flush();
                } finally {
                    markerOut.close();
                }
                return Boolean.TRUE;
            } catch (Throwable th) {
                Log.e(TAG, "Map download/install failed: " + th.getMessage(), th);
                if (errorMessage.isEmpty()) {
                    errorMessage = String.valueOf(th.getMessage());
                }
                return Boolean.FALSE;
            }
        }

        private boolean downloadMapZip(File tempZip) {
            long existing = tempZip.exists() ? tempZip.length() : 0;
            if (existing < 0 || existing > MAP_ZIP_SIZE) {
                tempZip.delete();
                existing = 0;
            }
            HttpURLConnection conn = null;
            InputStream in = null;
            OutputStream out = null;
            try {
                String url = MAP_DOWNLOAD_URL;
                for (int redirect = 0; redirect < 6; redirect++) {
                    conn = (HttpURLConnection) new URL(url).openConnection();
                    conn.setConnectTimeout(20000);
                    conn.setReadTimeout(30000);
                    conn.setInstanceFollowRedirects(false);
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Mobile Safari/537.36");
                    if (existing > 0) {
                        conn.setRequestProperty("Range", "bytes=" + existing + "-");
                    }
                    conn.connect();
                    int code = conn.getResponseCode();
                    if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                        String loc = conn.getHeaderField("Location");
                        conn.disconnect();
                        conn = null;
                        if (loc == null || loc.isEmpty()) {
                            errorMessage = "Server redirect error";
                            return false;
                        }
                        url = loc;
                        continue;
                    }
                    if (code == HttpURLConnection.HTTP_OK) {
                        if (existing > 0) {
                            existing = 0; // server ignored the Range header: restart
                        }
                    } else if (code != 206) {
                        errorMessage = "Download failed: HTTP " + code;
                        return false;
                    }
                    long contentLength = conn.getContentLengthLong();
                    long total = contentLength > 0 ? existing + contentLength : MAP_ZIP_SIZE;
                    in = new BufferedInputStream(conn.getInputStream(), 65536);
                    out = new BufferedOutputStream(new FileOutputStream(tempZip, existing > 0), 65536);
                    byte[] buf = new byte[65536];
                    long downloaded = existing;
                    long lastPublish = 0;
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        if (isCancelled()) {
                            return false;
                        }
                        out.write(buf, 0, n);
                        downloaded += n;
                        long now = System.currentTimeMillis();
                        if (now - lastPublish > 250) {
                            lastPublish = now;
                            publishProgress(new long[]{downloaded, total, 0});
                        }
                    }
                    out.flush();
                    publishProgress(new long[]{downloaded, total, 0});
                    if (total > 0 && downloaded < total) {
                        errorMessage = "Connection closed early - reopen the app to resume";
                        return false;
                    }
                    return true;
                }
                errorMessage = "Too many redirects";
                return false;
            } catch (Throwable th) {
                Log.e(TAG, "Map zip download failed: " + th.getMessage(), th);
                if (errorMessage.isEmpty()) {
                    errorMessage = String.valueOf(th.getMessage());
                }
                return false;
            } finally {
                if (out != null) {
                    try {
                        out.close();
                    } catch (Throwable ignored) {
                    }
                }
                if (in != null) {
                    try {
                        in.close();
                    } catch (Throwable ignored) {
                    }
                }
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }

        private boolean extractMapZip(File tempZip, File base) {
            ZipFile zip = null;
            try {
                zip = new ZipFile(tempZip);
                String basePath = base.getCanonicalPath();
                String archiveRoot = findCommonRootPrefix(zip);
                extractTotalBytes = 0;
                extractTotalFiles = 0;
                Enumeration<? extends ZipEntry> totals = zip.entries();
                while (totals.hasMoreElements()) {
                    ZipEntry e = totals.nextElement();
                    String name = stripArchiveRoot(e.getName(), archiveRoot);
                    if (e.isDirectory() || name.startsWith(MAP_SKIP_PREFIX)) {
                        continue;
                    }
                    extractTotalBytes += Math.max(0, e.getSize());
                    extractTotalFiles++;
                }
                long written = 0;
                int files = 0;
                byte[] buf = new byte[65536];
                Enumeration<? extends ZipEntry> entries = zip.entries();
                long lastPublish = 0;
                while (entries.hasMoreElements()) {
                    if (isCancelled()) {
                        return false;
                    }
                    ZipEntry e = entries.nextElement();
                    String name = stripArchiveRoot(e.getName(), archiveRoot);
                    while (name.startsWith("/")) {
                        name = name.substring(1);
                    }
                    if (name.isEmpty() || name.equals(MAP_MARKER) || name.startsWith(MAP_SKIP_PREFIX)) {
                        continue;
                    }
                    // Zip-slip guard: never write outside the game folder.
                    if (name.equals("..") || name.contains("../")) {
                        continue;
                    }
                    File outFile = new File(base, name);
                    String outPath = outFile.getCanonicalPath();
                    if (!outPath.equals(basePath) && !outPath.startsWith(basePath + File.separator)) {
                        continue;
                    }
                    if (e.isDirectory() || name.endsWith("/")) {
                        outFile.mkdirs();
                        continue;
                    }
                    File parent = outFile.getParentFile();
                    if (parent != null && !parent.exists()) {
                        parent.mkdirs();
                    }
                    InputStream zin = zip.getInputStream(e);
                    BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(outFile), 65536);
                    try {
                        int n;
                        while ((n = zin.read(buf)) > 0) {
                            bos.write(buf, 0, n);
                            written += n;
                            if (isCancelled()) {
                                return false;
                            }
                        }
                        bos.flush();
                    } finally {
                        bos.close();
                        try {
                            zin.close();
                        } catch (Throwable ignored) {
                        }
                    }
                    files++;
                    long now = System.currentTimeMillis();
                    if (now - lastPublish > 250) {
                        lastPublish = now;
                        publishProgress(new long[]{written, files, 1});
                    }
                }
                publishProgress(new long[]{written, files, 1});
                Log.i(TAG, "Map pack installed: " + files + " files, " + written + " bytes");
                return true;
            } catch (Throwable th) {
                Log.e(TAG, "Map zip extract failed: " + th.getMessage(), th);
                if (errorMessage.isEmpty()) {
                    errorMessage = String.valueOf(th.getMessage());
                }
                return false;
            } finally {
                if (zip != null) {
                    try {
                        zip.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        private String findCommonRootPrefix(ZipFile zip) {
            String prefix = null;
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory()) {
                    continue;
                }
                String name = entry.getName().replace('\\', '/');
                int separator = name.indexOf('/');
                if (separator <= 0) {
                    return "";
                }
                String candidate = name.substring(0, separator + 1);
                if (prefix == null) {
                    prefix = candidate;
                } else if (!prefix.equals(candidate)) {
                    return "";
                }
            }
            return prefix == null ? "" : prefix;
        }

        private String stripArchiveRoot(String name, String prefix) {
            name = name.replace('\\', '/');
            return !prefix.isEmpty() && name.startsWith(prefix) ? name.substring(prefix.length()) : name;
        }

        @Override // android.os.AsyncTask
        public void onProgressUpdate(long[]... values) {
            if (values.length == 0 || values[0].length < 3) {
                return;
            }
            long done = values[0][0];
            long total = values[0][1];
            long phase = values[0][2];
            long now = System.currentTimeMillis();
            if (speedLastPhase != (int) phase) {
                speedLastTime = now;
                speedLastBytes = done;
            }
            long dt = now - speedLastTime;
            long speed = dt > 0 && done >= speedLastBytes ? (done - speedLastBytes) * 1000L / dt : 0;
            speedLastTime = now;
            speedLastBytes = done;
            speedLastPhase = (int) phase;
            String speedTxt = speed > 0 ? " \u2022 " + formatBytes(speed) + "/s" : "";
            if (phase == 0) {
                int percent = total > 0 ? (int) Math.min(100, (done * 100) / total) : -1;
                LoaderActivity.this.setStatus("Downloading map...", percent, "Downloaded: " + formatBytes(done) + (total > 0 ? " / " + formatBytes(total) : "") + speedTxt);
            } else {
                int percent = extractTotalBytes > 0 ? (int) Math.min(100, (done * 100) / extractTotalBytes) : -1;
                LoaderActivity.this.setStatus("Installing map...", percent, "Installed: " + formatBytes(done) + (extractTotalBytes > 0 ? " / " + formatBytes(extractTotalBytes) : "") + " - " + total + (extractTotalFiles > 0 ? " / " + extractTotalFiles : "") + " files" + speedTxt);
            }
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Boolean ok) {
            LoaderActivity.this.mapInstallTask = null;
            sMapInstallAttempted = Boolean.TRUE.equals(ok);
            sWorkInProgress = false;
            if (LoaderActivity.this.isFinishing() || LoaderActivity.this.isDestroyed()) {
                // A recreated activity's poller re-runs the flow.
                return;
            }
            if (!Boolean.TRUE.equals(ok)) {
                LoaderActivity.this.showToast(errorMessage.isEmpty() ? "Map download failed" : errorMessage);
                new AlertDialog.Builder(LoaderActivity.this)
                        .setTitle("Game cache download failed")
                        .setMessage(errorMessage.isEmpty() ? "Please check your connection and try again." : errorMessage)
                        .setPositiveButton("Retry", (dialog, which) -> LoaderActivity.this.startVerification())
                        .setNegativeButton("Cancel", (dialog, which) -> LoaderActivity.this.finish())
                        .show();
                return;
            }
            LoaderActivity.this.startVerification();
        }

        @Override // android.os.AsyncTask
        protected void onCancelled(Boolean result) {
            LoaderActivity.this.mapInstallTask = null;
            sMapInstallAttempted = true;
            sWorkInProgress = false;
        }
    }

    class SmartVerificationTask extends AsyncTask<Void, VerificationProgress, CacheVerificationResult> {
        private SmartVerificationTask() {
        }

        SmartVerificationTask(LoaderActivity loaderActivity, LoaderActivity loaderActivity2, RunnableC0050AnonymousClass1 runnableC0050AnonymousClass1) {
            this();
        }

        @Override // android.os.AsyncTask
        public CacheVerificationResult doInBackground(Void... voidArr) {
            Throwable th;
            File[] fileArrListFiles;
            String str = LoaderActivity.TAG;
            final CacheVerificationResult cacheVerificationResult = new CacheVerificationResult();
            File file = new File(Settings.GAME_PATH + "/texdb/gta3.img");
            if (!LoaderActivity.this.isNetworkAvailable()) {
                if (!file.exists() || file.length() < 1000000) {
                    cacheVerificationResult.level = CacheVerificationLevel.REINSTALL;
                } else {
                    cacheVerificationResult.level = CacheVerificationLevel.OK;
                }
                return cacheVerificationResult;
            }
            File externalFilesDir = LoaderActivity.this.getExternalFilesDir(null);
            if (externalFilesDir != null && !externalFilesDir.exists()) {
                externalFilesDir.mkdirs();
            }
            File file2 = new File(Settings.GAME_PATH);
            if (!file2.exists()) {
                file2.mkdirs();
            }
            LauncherConfig launcherConfig = LauncherConfig.get();
            try {
                HttpURLConnection httpURLConnection = (HttpURLConnection) new URL((launcherConfig == null || !launcherConfig.isLoaded || launcherConfig.cacheApiUrl.isEmpty() || launcherConfig.cacheApiUrl.contains("xvest5.ru")) ? Settings.GAME_URL_2 : launcherConfig.cacheApiUrl).openConnection();
                httpURLConnection.setConnectTimeout(15000);
                httpURLConnection.setReadTimeout(20000);
                httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Mobile Safari/537.36");
                httpURLConnection.connect();
                int responseCode = httpURLConnection.getResponseCode();
                if (responseCode != 200) {
                    Log.e(LoaderActivity.TAG, "api.json download failed: " + responseCode + " - skipping verification");
                    if (!file.exists() || file.length() < 1000000) {
                        cacheVerificationResult.level = CacheVerificationLevel.REINSTALL;
                    } else {
                        cacheVerificationResult.level = CacheVerificationLevel.OK;
                    }
                    return cacheVerificationResult;
                }
                StringBuilder sb = new StringBuilder();
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream(), StandardCharsets.UTF_8));
                while (true) {
                    try {
                        try {
                            String line = bufferedReader.readLine();
                            if (line == null) {
                                break;
                            }
                            try {
                                sb.append(line);
                            } catch (Throwable th2) {
                                th = th2;
                                try {
                                    bufferedReader.close();
                                    throw th;
                                } catch (Throwable th3) {
                                    th.addSuppressed(th3);
                                    throw th;
                                }
                            }
                        } catch (Exception e) {
                            e = e;
                            Log.e(str, "Verification error: " + e.getMessage(), e);
                            if (!file.exists() || file.length() < 1000000) {
                                cacheVerificationResult.level = CacheVerificationLevel.REINSTALL;
                            } else {
                                cacheVerificationResult.level = CacheVerificationLevel.OK;
                            }
                            return cacheVerificationResult;
                        }
                    } catch (Throwable th4) {
                        th = th4;
                    }
                }
                bufferedReader.close();
                httpURLConnection.disconnect();
                JSONObject jSONObject = new JSONObject(sb.toString());
                LoaderActivity.this.controlHashesList.clear();
                LoaderActivity.this.fileSizesList.clear();
                Iterator<String> itKeys = jSONObject.keys();
                while (itKeys.hasNext()) {
                    String next = itKeys.next();
                    JSONArray jSONArray = jSONObject.getJSONArray(next);
                    LoaderActivity.this.controlHashesList.put(next, jSONArray.getString(0));
                    LoaderActivity.this.fileSizesList.put(next, Long.valueOf(jSONArray.getLong(1)));
                }
                cacheVerificationResult.totalFiles = LoaderActivity.this.controlHashesList.size();
                ExecutorService executorServiceNewFixedThreadPool = Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors()));
                AtomicInteger atomicInteger = new AtomicInteger(0);
                AtomicBoolean atomicBoolean = new AtomicBoolean(false);
                ConcurrentLinkedQueue concurrentLinkedQueue = new ConcurrentLinkedQueue();
                AtomicInteger atomicInteger2 = new AtomicInteger(0);
                AtomicInteger atomicInteger3 = new AtomicInteger(0);
                AtomicLong atomicLong = new AtomicLong(0L);
                ArrayList arrayList = new ArrayList();
                for (Map.Entry entry : LoaderActivity.this.controlHashesList.entrySet()) {
                    if (isCancelled()) {
                        executorServiceNewFixedThreadPool.shutdownNow();
                        return null;
                    }
                    final String str2 = (String) entry.getKey();
                    final AtomicLong atomicLong2 = atomicLong;
                    final AtomicInteger atomicInteger4 = atomicInteger3;
                    final AtomicInteger atomicInteger5 = atomicInteger2;
                    final AtomicInteger atomicInteger6 = atomicInteger;
                    final ConcurrentLinkedQueue concurrentLinkedQueue2 = concurrentLinkedQueue;
                    final AtomicBoolean atomicBoolean2 = atomicBoolean;
                    AtomicInteger atomicInteger7 = atomicInteger;
                    ExecutorService executorService = executorServiceNewFixedThreadPool;
                    String str3 = str;
                    ArrayList arrayList2 = arrayList;
                    arrayList2.add(executorService.submit(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.SmartVerificationTask.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SmartVerificationTask.this.m215x19ce47ee(str2, atomicInteger6, atomicInteger4, atomicLong2, concurrentLinkedQueue2, atomicBoolean2, atomicInteger5, cacheVerificationResult);
                        }
                    }));
                    concurrentLinkedQueue = concurrentLinkedQueue2;
                    arrayList = arrayList2;
                    executorServiceNewFixedThreadPool = executorService;
                    str = str3;
                    atomicLong = atomicLong2;
                    atomicInteger3 = atomicInteger4;
                    atomicInteger2 = atomicInteger5;
                    atomicBoolean = atomicBoolean2;
                    atomicInteger = atomicInteger7;
                }
                ExecutorService executorService2 = executorServiceNewFixedThreadPool;
                executorService2.shutdown();
                executorService2.awaitTermination(5L, TimeUnit.MINUTES);
                cacheVerificationResult.damagedFiles = atomicInteger2.get();
                cacheVerificationResult.missingFiles = atomicInteger3.get();
                cacheVerificationResult.criticalFileDamaged = atomicBoolean.get();
                cacheVerificationResult.downloadSizeBytes = atomicLong.get();
                cacheVerificationResult.filesToDownload.addAll(concurrentLinkedQueue);
                cacheVerificationResult.checkedFiles = atomicInteger.get();
                if (file2.exists() && file2.isDirectory() && (fileArrListFiles = file2.listFiles()) != null) {
                    for (File file3 : fileArrListFiles) {
                        if (file3.isDirectory() && CriticalFiles.FORBIDDEN_FOLDERS.contains(file3.getName().toLowerCase())) {
                            cacheVerificationResult.foreignFolders.add(file3.getName());
                        }
                    }
                }
                int i = cacheVerificationResult.damagedFiles + cacheVerificationResult.missingFiles;
                int damagedPercent = cacheVerificationResult.getDamagedPercent();
                if (!file.exists() || file.length() < 1000000 || cacheVerificationResult.missingFiles > 50) {
                    cacheVerificationResult.level = CacheVerificationLevel.REINSTALL;
                } else if (i == 0) {
                    cacheVerificationResult.level = CacheVerificationLevel.OK;
                } else if (cacheVerificationResult.criticalFileDamaged || damagedPercent > 30) {
                    cacheVerificationResult.level = CacheVerificationLevel.REINSTALL;
                } else if (i <= 10) {
                    cacheVerificationResult.level = CacheVerificationLevel.PATCH;
                } else if (i <= 100) {
                    cacheVerificationResult.level = CacheVerificationLevel.RESTORE;
                } else {
                    cacheVerificationResult.level = CacheVerificationLevel.REINSTALL;
                }
                return cacheVerificationResult;
            } catch (Exception e2) {
                Log.e(LoaderActivity.TAG, "Verification error: " + e2.getMessage(), e2);
                if (!file.exists() || file.length() < 1000000) {
                    cacheVerificationResult.level = CacheVerificationLevel.REINSTALL;
                } else {
                    cacheVerificationResult.level = CacheVerificationLevel.OK;
                }
                return cacheVerificationResult;
            }
        }

        void m215x19ce47ee(String str, AtomicInteger atomicInteger, AtomicInteger atomicInteger2, AtomicLong atomicLong, ConcurrentLinkedQueue concurrentLinkedQueue, AtomicBoolean atomicBoolean, AtomicInteger atomicInteger3, CacheVerificationResult cacheVerificationResult) {
            try {
                File file = new File(Settings.GAME_PATH + "/" + str);
                if (CriticalFiles.SKIP_UPDATE.contains(str) && file.exists()) {
                    atomicInteger.incrementAndGet();
                    return;
                }
                if (file.exists()) {
                    long jLongValue = ((Long) LoaderActivity.this.fileSizesList.getOrDefault(str, -1L)).longValue();
                    if (jLongValue >= 0 && file.length() != jLongValue) {
                        atomicInteger3.incrementAndGet();
                        atomicLong.addAndGet(((Long) LoaderActivity.this.fileSizesList.getOrDefault(str, 0L)).longValue());
                        concurrentLinkedQueue.add(str);
                        if (CriticalFiles.LIST.contains(str)) {
                            atomicBoolean.set(true);
                        }
                    }
                } else {
                    atomicInteger2.incrementAndGet();
                    atomicLong.addAndGet(((Long) LoaderActivity.this.fileSizesList.getOrDefault(str, 0L)).longValue());
                    concurrentLinkedQueue.add(str);
                    if (CriticalFiles.LIST.contains(str)) {
                        atomicBoolean.set(true);
                    }
                }
                publishProgress(new VerificationProgress(atomicInteger.incrementAndGet(), cacheVerificationResult.totalFiles, ""));
            } catch (Exception unused) {
            }
        }

        @Override // android.os.AsyncTask
        public void onProgressUpdate(VerificationProgress... verificationProgressArr) {
            VerificationProgress verificationProgress = verificationProgressArr[0];
            LoaderActivity.this.setStatus("Verifying game files...", verificationProgress.total > 0 ? (verificationProgress.checked * 100) / verificationProgress.total : 0, "Checked: " + verificationProgress.checked + " / " + verificationProgress.total);
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(CacheVerificationResult cacheVerificationResult) {
            LoaderActivity.this.verificationTask = null;
            if (cacheVerificationResult == null) {
                LoaderActivity.this.launchGame();
            } else {
                LoaderActivity.this.handleVerificationResult(cacheVerificationResult);
            }
        }
    }

    public void handleVerificationResult(CacheVerificationResult cacheVerificationResult) {
        sWorkInProgress = false;
        if (!cacheVerificationResult.foreignFolders.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            Iterator<String> it = cacheVerificationResult.foreignFolders.iterator();
            while (it.hasNext()) {
                sb.append(it.next()).append("/, ");
            }
            showForeignFoldersDialog(sb.toString().replaceAll(", $", ""), cacheVerificationResult.foreignFolders, cacheVerificationResult);
            return;
        }
        proceedWithLevel(cacheVerificationResult);
    }

    private void showForeignFoldersDialog(final String str, final List<String> list, final CacheVerificationResult cacheVerificationResult) {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.3
            @Override // java.lang.Runnable
            public final void run() {
                LoaderActivity.this.m209xf2ea7cd(str, list, cacheVerificationResult);
            }
        });
    }

    void m209xf2ea7cd(String str, final List list, final CacheVerificationResult cacheVerificationResult) {
        new AlertDialog.Builder(this).setTitle("⚠ Foreign Files").setMessage("Unknown folders found: " + str + "\n\nThese may be mods or third-party files. Delete them?").setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.bkuzn.launcher.activity.LoaderActivity.5
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                LoaderActivity.this.m207x8955d50f(list, cacheVerificationResult, dialogInterface, i);
            }
        }).setNegativeButton("Keep", new DialogInterface.OnClickListener() { // from class: com.bkuzn.launcher.activity.LoaderActivity.4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                LoaderActivity.this.m208x4c423e6e(cacheVerificationResult, dialogInterface, i);
            }
        }).setCancelable(false).show();
    }

    void m207x8955d50f(List list, CacheVerificationResult cacheVerificationResult, DialogInterface dialogInterface, int i) {
        deleteForeignFolders(list);
        proceedWithLevel(cacheVerificationResult);
    }

    void m208x4c423e6e(CacheVerificationResult cacheVerificationResult, DialogInterface dialogInterface, int i) {
        proceedWithLevel(cacheVerificationResult);
    }

    private void deleteForeignFolders(List<String> list) {
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            deleteRecursive(new File(Settings.GAME_PATH + "/" + it.next()));
        }
    }

    private void deleteRecursive(File file) {
        File[] fileArrListFiles;
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory() && (fileArrListFiles = file.listFiles()) != null) {
            for (File file2 : fileArrListFiles) {
                deleteRecursive(file2);
            }
        }
        file.delete();
    }

    /* JADX INFO: renamed from: com.bkuzn.launcher.activity.LoaderActivity$AnonymousClass2, reason: case insensitive filesystem */
    static class C0051AnonymousClass2 {
        static final int[] $SwitchMap$com$bkuzn$launcher$cache$CacheVerificationLevel;

        C0051AnonymousClass2() {
        }

        static {
            int[] iArr = new int[CacheVerificationLevel.values().length];
            $SwitchMap$com$bkuzn$launcher$cache$CacheVerificationLevel = iArr;
            try {
                iArr[CacheVerificationLevel.OK.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$bkuzn$launcher$cache$CacheVerificationLevel[CacheVerificationLevel.PATCH.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$bkuzn$launcher$cache$CacheVerificationLevel[CacheVerificationLevel.RESTORE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$bkuzn$launcher$cache$CacheVerificationLevel[CacheVerificationLevel.REINSTALL.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    private void proceedWithLevel(final CacheVerificationResult cacheVerificationResult) {
        if (cacheVerificationResult == null || cacheVerificationResult.level == null) {
            launchGame();
            return;
        }
        int i = C0051AnonymousClass2.$SwitchMap$com$bkuzn$launcher$cache$CacheVerificationLevel[cacheVerificationResult.level.ordinal()];
        if (i == 1) {
            String gamePath = Settings.getGamePath();
            File file = new File(gamePath + "/texdb/gta3.img");
            if (!file.exists()) {
                file = new File(gamePath + "/texdb/GTA3.IMG");
            }
            if (!file.exists()) {
                file = new File(Settings.GAME_PATH + "/texdb/gta3.img");
            }
            if (!file.exists()) {
                file = new File(Settings.GAME_PATH + "/texdb/GTA3.IMG");
            }
            if (!file.exists() || file.length() < 1000000) {
                cacheVerificationResult.level = CacheVerificationLevel.REINSTALL;
                proceedWithLevel(cacheVerificationResult);
                return;
            } else {
                runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.6
                    @Override // java.lang.Runnable
                    public final void run() {
                        LoaderActivity.this.m201x245906b2();
                    }
                });
                return;
            }
        }
        if (i == 2) {
            final long j = cacheVerificationResult.downloadSizeBytes / Utils.MB;
            final int size = cacheVerificationResult.filesToDownload.size();
            runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.7
                @Override // java.lang.Runnable
                public final void run() {
                    LoaderActivity.this.m202xe7457011(size, j, cacheVerificationResult);
                }
            });
        } else if (i == 3) {
            final long j2 = cacheVerificationResult.downloadSizeBytes / Utils.MB;
            final int size2 = cacheVerificationResult.filesToDownload.size();
            runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.8
                @Override // java.lang.Runnable
                public final void run() {
                    LoaderActivity.this.m203xaa31d970(size2, j2, cacheVerificationResult);
                }
            });
        } else {
            if (i != 4) {
                return;
            }
            final long j3 = cacheVerificationResult.downloadSizeBytes / Utils.MB;
            final int size3 = cacheVerificationResult.filesToDownload.size();
            if (size3 == 0) {
                runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.9
                    @Override // java.lang.Runnable
                    public final void run() {
                        LoaderActivity.this.setStatus("Connection error: Could not fetch file list.", 0, "Check internet connection and tap retry");
                        LoaderActivity.this.showToast("Cannot connect to update server.");
                    }
                });
            } else {
                runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.10
                    @Override // java.lang.Runnable
                    public final void run() {
                        LoaderActivity.this.setStatus("Downloading game files...", 0, "To download: " + j3 + " MB (" + size3 + " files)");
                        LoaderActivity.this.startDownload(cacheVerificationResult);
                    }
                });
            }
        }
    }

    void m201x245906b2() {
        setStatus("✓ Client files verified", 100, "");
        TextView textView = this.loadingInfo;
        if (textView != null) {
            textView.setTextColor(-11751600);
        }
        new Handler().postDelayed(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.11
            @Override // java.lang.Runnable
            public final void run() {
                LoaderActivity.this.launchGame();
            }
        }, 800L);
    }

    void m202xe7457011(int i, long j, CacheVerificationResult cacheVerificationResult) {
        setStatus("Updating: " + i + " file(s) (" + j + " MB)", 0, "To download: " + j + " MB");
        startDownload(cacheVerificationResult);
    }

    void m203xaa31d970(int i, long j, CacheVerificationResult cacheVerificationResult) {
        setStatus("Repairing client: " + i + " file(s) (" + j + " MB)", 0, "To download: " + j + " MB");
        startDownload(cacheVerificationResult);
    }

    void m200xdc0fc3fa(int i, final long j, final CacheVerificationResult cacheVerificationResult) {
        new AlertDialog.Builder(this).setTitle("✖ Corrupted Files").setMessage("Detected " + i + " corrupted files (" + j + " MB).\n\nReinstall client?").setPositiveButton("Reinstall", new DialogInterface.OnClickListener() { // from class: com.bkuzn.launcher.activity.LoaderActivity.13
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                LoaderActivity.this.m204x6d1e42cf(j, cacheVerificationResult, dialogInterface, i2);
            }
        }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() { // from class: com.bkuzn.launcher.activity.LoaderActivity.12
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                LoaderActivity.this.m205x300aac2e(dialogInterface, i2);
            }
        }).setCancelable(false).show();
    }

    void m204x6d1e42cf(long j, CacheVerificationResult cacheVerificationResult, DialogInterface dialogInterface, int i) {
        setStatus("Reinstalling client...", 0, "To download: " + j + " MB");
        startDownload(cacheVerificationResult);
    }

    void m205x300aac2e(DialogInterface dialogInterface, int i) {
        setStatus("✖ Client corrupted", 0, "");
        TextView textView = this.loadingInfo;
        if (textView != null) {
            textView.setTextColor(-769226);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startDownload(CacheVerificationResult cacheVerificationResult) {
        sWorkInProgress = true;
        startDownloadService();
        SmartDownloadTask smartDownloadTask = new SmartDownloadTask(this, this, null);
        this.downloadTask = smartDownloadTask;
        smartDownloadTask.execute(cacheVerificationResult);
    }

    class SmartDownloadTask extends AsyncTask<CacheVerificationResult, DownloadProgress, Boolean> {
        private static final int BUFFER_SIZE = 65536;

        SmartDownloadTask() {
        }

        SmartDownloadTask(LoaderActivity loaderActivity, LoaderActivity loaderActivity2, Object obj) {
            this();
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // android.os.AsyncTask
        public Boolean doInBackground(CacheVerificationResult... cacheVerificationResultArr) {
            Boolean bool = false;
            CacheVerificationResult cacheVerificationResult = cacheVerificationResultArr[0];
            List<String> list = cacheVerificationResult.filesToDownload;
            File file = new File(Settings.GAME_PATH + "/texdb/gta3.img");
            boolean z = true;
            if (list == null || list.isEmpty()) {
                return Boolean.valueOf(file.exists() && file.length() > 1000000);
            }
            LauncherConfig launcherConfig = LauncherConfig.get();
            final String str = (launcherConfig == null || !launcherConfig.isLoaded || launcherConfig.cacheFilesBaseUrl.isEmpty() || launcherConfig.cacheFilesBaseUrl.contains("xvest5.ru")) ? Settings.GAME_URL : launcherConfig.cacheFilesBaseUrl;
            final long jMax = Math.max(1L, cacheVerificationResult.downloadSizeBytes);
            final int size = list.size();
            Collections.sort(list, new Comparator<String>() { // from class: com.bkuzn.launcher.activity.LoaderActivity.SmartDownloadTask.1
                @Override // java.util.Comparator
                public int compare(String str2, String str3) {
                    return ((Long) LoaderActivity.this.fileSizesList.getOrDefault(str3, 0L)).compareTo((Long) LoaderActivity.this.fileSizesList.getOrDefault(str2, 0L));
                }
            });
            Iterator<String> it = list.iterator();
            long length = 0;
            while (it.hasNext()) {
                File file2 = new File(Settings.GAME_PATH + "/" + it.next());
                if (file2.exists()) {
                    length += file2.length();
                }
            }
            AtomicLong atomicLong = new AtomicLong(length);
            AtomicInteger atomicInteger = new AtomicInteger(0);
            AtomicBoolean atomicBoolean = new AtomicBoolean(false);
            AtomicLong atomicLong2 = new AtomicLong(0L);
            AtomicLong atomicLong3 = new AtomicLong(System.currentTimeMillis());
            AtomicLong atomicLong4 = new AtomicLong(length);
            int iMin = Math.min(4, Math.max(2, Runtime.getRuntime().availableProcessors()));
            ExecutorService executorServiceNewFixedThreadPool = Executors.newFixedThreadPool(iMin);
            final ConcurrentLinkedQueue concurrentLinkedQueue = new ConcurrentLinkedQueue(list);
            ArrayList arrayList = new ArrayList();
            int i = 0;
            while (i < iMin) {
                ArrayList arrayList2 = arrayList;
                final AtomicBoolean atomicBoolean2 = atomicBoolean;
                Boolean bool2 = bool;
                ExecutorService executorService = executorServiceNewFixedThreadPool;
                int i2 = iMin;
                final AtomicLong atomicLong5 = atomicLong;
                final AtomicLong atomicLong6 = atomicLong3;
                final AtomicLong atomicLong7 = atomicLong4;
                final AtomicLong atomicLong8 = atomicLong2;
                final AtomicInteger atomicInteger2 = atomicInteger;
                arrayList2.add(executorService.submit(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.SmartDownloadTask.2
                    @Override // java.lang.Runnable
                    public void run() {
                        String str2;
                        while (!atomicBoolean2.get() && !SmartDownloadTask.this.isCancelled() && (str2 = (String) concurrentLinkedQueue.poll()) != null) {
                            String str3 = str + "/" + str2;
                            String str4 = Settings.GAME_PATH + "/" + str2;
                            boolean zDownloadSingleFile = false;
                            int i3 = 0;
                            while (i3 < 3 && !SmartDownloadTask.this.isCancelled()) {
                                int i4 = i3;
                                zDownloadSingleFile = SmartDownloadTask.this.downloadSingleFile(str3, str4, str2, atomicLong5, jMax, atomicInteger2, size, atomicLong8, atomicLong6, atomicLong7);
                                if (zDownloadSingleFile) {
                                    break;
                                }
                                try {
                                    Thread.sleep(500L);
                                } catch (Exception unused) {
                                }
                                i3 = i4 + 1;
                            }
                            if (!zDownloadSingleFile) {
                                atomicBoolean2.set(true);
                                return;
                            }
                            atomicInteger2.incrementAndGet();
                        }
                    }
                }));
                i++;
                z = z;
                arrayList = arrayList2;
                executorServiceNewFixedThreadPool = executorService;
                bool = bool2;
                iMin = i2;
                atomicLong3 = atomicLong6;
                atomicLong4 = atomicLong7;
                atomicLong2 = atomicLong8;
                atomicBoolean = atomicBoolean;
                atomicInteger = atomicInteger;
                atomicLong = atomicLong;
            }
            AtomicBoolean atomicBoolean3 = atomicBoolean;
            boolean z3 = z;
            Boolean bool3 = bool;
            ExecutorService executorService2 = executorServiceNewFixedThreadPool;
            executorService2.shutdown();
            try {
                executorService2.awaitTermination(60L, TimeUnit.MINUTES);
                if (isCancelled() || atomicBoolean3.get()) {
                    return bool3;
                }
                DownloadProgress[] downloadProgressArr = new DownloadProgress[1];
                downloadProgressArr[0] = new DownloadProgress(jMax, jMax, 0.0f, size, size, "Verifying...");
                publishProgress(downloadProgressArr);
                return Boolean.valueOf(z3);
            } catch (InterruptedException unused) {
                return bool3;
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean downloadSingleFile(String str, String str2, String str3, AtomicLong atomicLong, long j, AtomicInteger atomicInteger, int i, AtomicLong atomicLong2, AtomicLong atomicLong3, AtomicLong atomicLong4) {
            Throwable th;
            File file = new File(str2);
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            long length = file.exists() ? file.length() : 0L;
            try {
                URL url = new URL(str);
                HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                httpURLConnection.setConnectTimeout(15000);
                httpURLConnection.setReadTimeout(30000);
                httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Mobile Safari/537.36");
                if (length > 0) {
                    httpURLConnection.setRequestProperty("Range", "bytes=" + length + "-");
                }
                httpURLConnection.connect();
                int responseCode = httpURLConnection.getResponseCode();
                if (responseCode != 200 && responseCode != 206) {
                    if (length > 0) {
                        atomicLong.addAndGet(-length);
                        file.delete();
                        httpURLConnection.disconnect();
                        HttpURLConnection httpURLConnection2 = (HttpURLConnection) url.openConnection();
                        httpURLConnection2.setConnectTimeout(15000);
                        httpURLConnection2.setReadTimeout(30000);
                        httpURLConnection2.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Mobile Safari/537.36");
                        httpURLConnection2.connect();
                        httpURLConnection = httpURLConnection2;
                        length = 0;
                        responseCode = httpURLConnection2.getResponseCode();
                    }
                    if (responseCode != 200 && responseCode != 206) {
                        Log.e(LoaderActivity.TAG, "HTTP error " + responseCode + " for " + str);
                        httpURLConnection.disconnect();
                        return false;
                    }
                }
                if (length > 0 && responseCode == 200) {
                    atomicLong.addAndGet(-length);
                    length = 0;
                }
                try {
                    String name = new File(str3).getName();
                    BufferedInputStream bufferedInputStream = new BufferedInputStream(httpURLConnection.getInputStream(), 65536);
                    try {
                        try {
                            FileOutputStream fileOutputStream = new FileOutputStream(file, length > 0);
                            try {
                                try {
                                    BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(fileOutputStream, 65536);
                                    try {
                                        byte[] bArr = new byte[65536];
                                        while (true) {
                                            int i2 = bufferedInputStream.read(bArr);
                                            if (i2 != -1) {
                                                if (isCancelled()) {
                                                    httpURLConnection.disconnect();
                                                    bufferedOutputStream.close();
                                                    fileOutputStream.close();
                                                    bufferedInputStream.close();
                                                    return false;
                                                }
                                                bufferedOutputStream.write(bArr, 0, i2);
                                                long jAddAndGet = atomicLong.addAndGet(i2);
                                                long jCurrentTimeMillis = System.currentTimeMillis();
                                                if (jCurrentTimeMillis - atomicLong2.get() > 250) {
                                                    atomicLong2.set(jCurrentTimeMillis);
                                                    long andSet = jCurrentTimeMillis - atomicLong3.getAndSet(jCurrentTimeMillis);
                                                    try {
                                                        publishProgress(new DownloadProgress(Math.min(jAddAndGet, j), j, andSet > 0 ? (((jAddAndGet - atomicLong4.getAndSet(jAddAndGet)) / andSet) * 1000.0f) / 1048576.0f : 0.0f, atomicInteger.get() + 1, i, name));
                                                    } catch (Throwable th2) {
                                                        Throwable th3 = th2;
                                                        try {
                                                            bufferedOutputStream.close();
                                                            throw th3;
                                                        } catch (Throwable th4) {
                                                            th3.addSuppressed(th4);
                                                            throw th3;
                                                        }
                                                    }
                                                }
                                                bArr = bArr;
                                            } else {
                                                bufferedOutputStream.flush();
                                                bufferedOutputStream.close();
                                                fileOutputStream.close();
                                                bufferedInputStream.close();
                                                httpURLConnection.disconnect();
                                                return true;
                                            }
                                        }
                                    } catch (Throwable th5) {
                                        th = th5;
                                    }
                                } catch (Throwable th6) {
                                    th = th6;
                                    th = th;
                                    try {
                                        fileOutputStream.close();
                                        throw th;
                                    } catch (Throwable th7) {
                                        th.addSuppressed(th7);
                                        throw th;
                                    }
                                }
                            } catch (Throwable th8) {
                                th = th8;
                                th = th;
                                fileOutputStream.close();
                                throw th;
                            }
                        } catch (Throwable th9) {
                            th = th9;
                            Throwable th10 = th;
                            try {
                                bufferedInputStream.close();
                                throw th10;
                            } catch (Throwable th11) {
                                th10.addSuppressed(th11);
                                throw th10;
                            }
                        }
                    } catch (Throwable th12) {
                        Log.e(LoaderActivity.TAG, "Exception downloading " + str + ": " + th12.getMessage());
                        return false;
                    }
                } catch (Exception e) {
                    Log.e(LoaderActivity.TAG, "Exception downloading " + str + ": " + e.getMessage());
                    return false;
                }
            } catch (Exception e2) {
                Log.e(LoaderActivity.TAG, "Exception downloading " + str + ": " + e2.getMessage());
                return false;
            }
            return false;
        }

        @Override // android.os.AsyncTask
        public void onProgressUpdate(DownloadProgress... downloadProgressArr) {
            String str;
            DownloadProgress downloadProgress = downloadProgressArr[0];
            int iMin = Math.min(100, Math.max(0, downloadProgress.totalBytes > 0 ? (int) ((downloadProgress.downloadedBytes * 100) / downloadProgress.totalBytes) : 0));
            if (downloadProgress.speedMBps < 0.1f && downloadProgress.speedMBps > 0.001f) {
                str = String.format(Locale.US, "%.0f KB/s", Float.valueOf(downloadProgress.speedMBps * 1024.0f));
            } else {
                str = String.format(Locale.US, "%.1f MB/s", Float.valueOf(downloadProgress.speedMBps));
            }
            LoaderActivity.this.setStatus("Downloading... (" + downloadProgress.fileIndex + "/" + downloadProgress.fileCount + ")", iMin, LoaderActivity.formatBytes(downloadProgress.downloadedBytes) + " / " + LoaderActivity.formatBytes(downloadProgress.totalBytes) + " \u2022 " + downloadProgress.currentFileName + " \u2022 " + str);
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Boolean bool) {
            LoaderActivity.this.downloadTask = null;
            LoaderActivity.sWorkInProgress = false;
            NotificationManagerCompat.from(LoaderActivity.this.getApplicationContext()).cancel(2);
            if (bool != null && bool.booleanValue()) {
                LoaderActivity.this.completeDownloadService("Game download complete. Open Brevo Mobile RP to play!");
                LoaderActivity.this.setStatus("✓ Installation complete", 100, "");
                if (LoaderActivity.this.loadingInfo != null) {
                    LoaderActivity.this.loadingInfo.setTextColor(-14575885);
                }
                new Handler().postDelayed(new Runnable() { // from class: com.bkuzn.launcher.activity.LoaderActivity.SmartDownloadTask.3
                    @Override // java.lang.Runnable
                    public void run() {
                        LoaderActivity.this.startActivity(new Intent(LoaderActivity.this.getApplicationContext(), (Class<?>) MainActivity.class));
                        LoaderActivity.this.overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                        LoaderActivity.this.finish();
                    }
                }, 1000L);
                return;
            }
            LoaderActivity.this.stopDownloadService();
            LoaderActivity.this.setStatus("Download error. Please check your connection.", 0, "");
            LoaderActivity.this.showToast("File download failed");
        }
    }
}
