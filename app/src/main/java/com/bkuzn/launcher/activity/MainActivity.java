package com.bkuzn.launcher.activity;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bkuzn.Settings;
import com.bkuzn.game.ui.Damp;
import com.bkuzn.launcher.adapter.NewsAdapter;
import com.bkuzn.launcher.adapter.ServersAdapter;
import com.bkuzn.launcher.config.LauncherConfig;
import com.bkuzn.launcher.model.News;
import com.bkuzn.launcher.model.Servers;
import com.bkuzn.launcher.network.Lists;
import com.bkuzn.launcher.util.Util;
import com.bkuzn.launcher.utils.GetStoragePermission;
import com.bkuzn.launcher.utils.Utils;
import com.google.firebase.messaging.FirebaseMessaging;
import com.shadow.play.R;
import io.github.ytam.customtoast.CustomToast;
import java.io.File;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends AppCompatActivity {
    private static final int PERMISSION_STORAGE = 101;
    Activity activity;
    public TextView donate;
    NewsAdapter newsAdapter;
    ArrayList<News> nlist;
    public Button play;
    RecyclerView recyclerNews;
    RecyclerView recyclerServers;
    ServersAdapter serversAdapter;
    public Button settings;
    ArrayList<Servers> slist;

    /* JADX WARN: Type inference failed for: r7v18, types: [com.bkuzn.launcher.activity.MainActivity$1] */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        hideSystemUI();
        setContentView(R.layout.activity_main);
        // Correct order: sign in -> FIRST connect to a server -> THEN Home (Play).
        if (!getSharedPreferences("shadowplay_ui", 0).getBoolean("auth_done", false)) {
            startActivity(new Intent(getApplicationContext(), (Class<?>) AuthActivity.class));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
            return;
        }
        this.activity = this;
        AnimationUtils.loadAnimation(this, R.anim.btn_click);
        this.play = (Button) findViewById(R.id.brp_launcher_play);
        this.settings = (Button) findViewById(R.id.brp_launcher_settings_btn);
        this.settings.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.launcher.activity.MainActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.onClickSettings();
            }
        });
        this.play.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.launcher.activity.MainActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                // HOME -> SERVER SELECTION -> CHARACTER -> PASSWORD -> SPAWN -> GAME
                startActivity(new Intent(getApplicationContext(), (Class<?>) ServerSelectActivity.class));
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            }
        });
        // Brevo home wiring: player name + community support.
        // NOTE: Spawn Location, City Map, Player Menu, Bank etc. are
        // IN-GAME systems (server gamemode) - not launcher screens.
        refreshHomeInfo();
        refreshServerStatus();
        loadNewsTicker();
        refreshVersionText();
        Button shopBtn = (Button) findViewById(R.id.brp_home_shop_btn);
        if (shopBtn != null) {
            shopBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    startActivity(new Intent(getApplicationContext(), (Class<?>) ShopActivity.class));
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                }
            });
        }
        // Coming back from Spawn screen: enter the game directly
        if (getIntent() != null && getIntent().getBooleanExtra("sp_autostart", false)) {
            getIntent().removeExtra("sp_autostart");
            startTimer();
        }
        // Brevo Firebase guard: FCM must never crash the launcher.
        try { FirebaseMessaging.getInstance().subscribeToTopic("all"); } catch (Throwable ignored) { }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && intent.getBooleanExtra("sp_autostart", false)) {
            intent.removeExtra("sp_autostart");
            startTimer();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        // If Play/Spawn was waiting on a permission, continue into the
        // game as soon as the user grants it instead of stranding Home.
        if (i == 1000 && checkSelfPermission("android.permission.RECORD_AUDIO") == 0) {
            startTimer();
            return;
        }
        if (i == 101 && GetStoragePermission.ISPermission(this)) {
            startTimer();
            return;
        }
        if (i != 1000) {
            if (checkSelfPermission("android.permission.RECORD_AUDIO") == -1) {
                requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, 1000);
            }
            if (GetStoragePermission.ISPermission(this)) {
                return;
            }
            GetStoragePermission.requestPermission(this, 101);
        }
    }

    private void refreshHomeInfo() {
        try {
            TextView playerNameView = (TextView) findViewById(R.id.home_player_name);
            if (playerNameView != null) {
                String pn = Utils.getPlayerName();
                playerNameView.setText(pn != null && !pn.isEmpty() ? pn : "Guest Player");
            }
            // Real account values cached from the gamemode (SPUI bridge).
            // Never hardcoded: before the first game session they show "-".
            android.content.SharedPreferences hp = getSharedPreferences("shadowplay_ui", MODE_PRIVATE);
            TextView scView = (TextView) findViewById(R.id.home_sc_text);
            if (scView != null) {
                scView.setText(hp.contains("cache_sc") ? ("SC " + hp.getInt("cache_sc", 0)) : "SC -");
            }
            TextView moneyView = (TextView) findViewById(R.id.home_money_text);
            if (moneyView != null) {
                moneyView.setText(hp.contains("cache_money") ? ("$ " + hp.getInt("cache_money", 0)) : "$ -");
            }
            View supportBtn = findViewById(R.id.home_support_btn);
            if (supportBtn != null) {
                if (Settings.URL_DS == null || Settings.URL_DS.isEmpty()) {
                    supportBtn.setVisibility(View.GONE);
                    return;
                }
                supportBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try {
                            startActivity(new Intent("android.intent.action.VIEW", android.net.Uri.parse(Settings.URL_DS)));
                        } catch (Exception e) {
                            android.widget.Toast.makeText(MainActivity.this, "Support: use /report in game", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshHomeInfo();
    }

    public void onClickPlay() {
        // Do NOT bounce back to Home for permissions on the Play/Spawn
        // path: the loader handles storage, and the game requests the
        // microphone itself. Asking here made the first Spawn tap land
        // on Home and only the second tap enter the game.
        String activeIp = LauncherConfig.getActiveIp(this);
        int activePort = LauncherConfig.getActivePort(this);
        Damp.setIP(activeIp);
        Damp.setPort(activePort);
        String gamePath = Settings.getGamePath();
        if (Utils.isGameInstalled()) {
            File file = new File(gamePath + "/texdb/gta3.img");
            if (!file.exists()) {
                file = new File(Settings.GAME_PATH + "/texdb/gta3.img");
            }
            if (!file.exists()) {
                runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.MainActivity.5
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.m216lambda$onClickPlay$0$combkuznlauncheractivityMainActivity();
                    }
                });
                startActivity(new Intent(getApplicationContext(), (Class<?>) PreLoadActivity.class));
                Settings.m_bCalledFromSplash = false;
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                finish();
                return;
            }
            if (Utils.getPlayerName() == null || Utils.getPlayerName().isEmpty()) {
                runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.MainActivity.6
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.m217lambda$onClickPlay$1$combkuznlauncheractivityMainActivity();
                    }
                });
                onClickSettings();
                return;
            } else if (Utils.getPlayerName() != null && !Utils.getPlayerName().contains("_")) {
                runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.MainActivity.7
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.m218lambda$onClickPlay$2$combkuznlauncheractivityMainActivity();
                    }
                });
                onClickSettings();
                return;
            } else {
                if (Utils.getPlayerName() != null && Utils.getPlayerName().length() < 5) {
                    runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.MainActivity.8
                        @Override // java.lang.Runnable
                        public final void run() {
                            MainActivity.this.m219lambda$onClickPlay$3$combkuznlauncheractivityMainActivity();
                        }
                    });
                    onClickSettings();
                    return;
                }
                // PLAY/Spawn path must ALWAYS enter the game after loading.
                // (m_bCalledFromSplash=true would make Loader return to Home.)
                Settings.m_bCalledFromSplash = false;
                startActivity(new Intent(getApplicationContext(), (Class<?>) LoaderActivity.class));
                int selectedSlot = getSharedPreferences("shadowplay_ui", MODE_PRIVATE).getInt("selected_char", 1);
                getSharedPreferences("shadowplay_ui", MODE_PRIVATE).edit().putBoolean("char_played_" + selectedSlot, true).apply();
            }
        } else {
            startActivity(new Intent(getApplicationContext(), (Class<?>) PreLoadActivity.class));
            Settings.m_bCalledFromSplash = false;
        }
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }

    void m216lambda$onClickPlay$0$combkuznlauncheractivityMainActivity() {
        CustomToast.error(getApplicationContext(), "Game cache is not installed! Tap \"Download Game\"", 1);
    }

    void m217lambda$onClickPlay$1$combkuznlauncheractivityMainActivity() {
        CustomToast.error(getApplicationContext(), "Please enter a nickname", 0);
    }

    void m218lambda$onClickPlay$2$combkuznlauncheractivityMainActivity() {
        CustomToast.error(getApplicationContext(), "Nickname must contain \"_\" (e.g. John_Doe)", 0);
    }

    void m219lambda$onClickPlay$3$combkuznlauncheractivityMainActivity() {
        CustomToast.error(getApplicationContext(), "Nickname length must be at least 5 characters", 0);
    }

    public void onClickSettings() {
        startActivity(new Intent(getApplicationContext(), (Class<?>) SettingsActivity.class));
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }

    public void onClickDonate() {
        startActivity(new Intent("android.intent.action.VIEW", Uri.parse(Settings.URL_DONATE)));
    }

    public void startTimer() {
        // Must run on the UI thread: permission requests and activity
        // starts from a Timer thread can silently fail and strand the
        // user on Home after Spawn.
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                MainActivity.this.onClickPlay();
            }
        }, 150L);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
    }

    @Override // android.app.Activity
    public void onRestart() {
        super.onRestart();
    }


    // ------------------------------------------------ v2.0.17 home upgrades
    private void refreshServerStatus() {
        final android.widget.TextView statusView = (android.widget.TextView) findViewById(R.id.home_server_status);
        if (statusView == null) {
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                String ip = "188.127.241.74";
                int port = 2924;
                try {
                    com.bkuzn.launcher.config.LauncherConfig.ServerEntry se = com.bkuzn.launcher.config.LauncherConfig.get().servers.get(0);
                    if (se != null && se.ip != null && !se.ip.isEmpty()) {
                        ip = se.ip;
                        if (se.port > 0) {
                            port = se.port;
                        }
                    }
                } catch (Throwable ignored) {
                }
                final int[] res = querySampPlayers(ip, port);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (res != null) {
                                statusView.setText("\u25CF " + res[0] + "/" + res[1]);
                                statusView.setTextColor(0xFF2EE66B);
                            } else {
                                statusView.setText("\u25CF OFFLINE");
                                statusView.setTextColor(0xFFFF5A5F);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        }).start();
    }

    // SA-MP query ('i' info packet) - returns {online, max} or null when unreachable.
    private static int[] querySampPlayers(String ip, int port) {
        java.net.DatagramSocket sock = null;
        try {
            sock = new java.net.DatagramSocket();
            sock.setSoTimeout(2500);
            java.net.InetAddress addr = java.net.InetAddress.getByName(ip);
            byte[] hello = new byte[11];
            hello[0] = 'S';
            hello[1] = 'A';
            hello[2] = 'M';
            hello[3] = 'P';
            byte[] ipb = addr.getAddress();
            System.arraycopy(ipb, 0, hello, 4, 4);
            hello[8] = (byte) (port & 0xff);
            hello[9] = (byte) ((port >> 8) & 0xff);
            hello[10] = 'i';
            sock.send(new java.net.DatagramPacket(hello, hello.length, addr, port));
            byte[] buf = new byte[128];
            java.net.DatagramPacket resp = new java.net.DatagramPacket(buf, buf.length);
            sock.receive(resp);
            int len = resp.getLength();
            if (len < 24 || buf[0] != 'S' || buf[1] != 'A' || buf[2] != 'M' || buf[3] != 'P' || buf[10] != 'i') {
                return null;
            }
            int hlen = (buf[11] & 0xff) | ((buf[12] & 0xff) << 8) | ((buf[13] & 0xff) << 16) | ((buf[14] & 0xff) << 24);
            if (hlen < 0 || hlen > 100) {
                return null;
            }
            int off = 15 + hlen;
            if (off + 8 > len) {
                return null;
            }
            int online = (buf[off] & 0xff) | ((buf[off + 1] & 0xff) << 8) | ((buf[off + 2] & 0xff) << 16) | ((buf[off + 3] & 0xff) << 24);
            int max = (buf[off + 4] & 0xff) | ((buf[off + 5] & 0xff) << 8) | ((buf[off + 6] & 0xff) << 16) | ((buf[off + 7] & 0xff) << 24);
            if (online < 0 || max <= 0 || max > 1000) {
                return null;
            }
            return new int[]{online, max};
        } catch (Throwable th) {
            return null;
        } finally {
            try {
                if (sock != null) {
                    sock.close();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private void loadNewsTicker() {
        final android.widget.TextView ticker = (android.widget.TextView) findViewById(R.id.home_news_ticker);
        if (ticker == null) {
            return;
        }
        ticker.setSelected(true); // marquee only scrolls while selected
        try {
            java.io.InputStream in = getAssets().open("launcher_config.json");
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] b = new byte[4096];
            int n;
            while ((n = in.read(b)) > 0) {
                bos.write(b, 0, n);
            }
            in.close();
            org.json.JSONObject cfg = new org.json.JSONObject(new String(bos.toByteArray(), "UTF-8"));
            org.json.JSONArray news = cfg.optJSONArray("news");
            if (news != null && news.length() > 0) {
                org.json.JSONObject e = news.getJSONObject(0);
                String t = e.optString("title", "");
                String x = e.optString("text", "");
                String line = ("\uD83D\uDCE2 " + t + "  \u2022  " + x).trim();
                if (line.length() > 1) {
                    ticker.setText(line);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void refreshVersionText() {
        try {
            android.widget.TextView v = (android.widget.TextView) findViewById(R.id.home_version_text);
            if (v != null) {
                String vn = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
                v.setText("v" + vn + "  \u2022  Brevo Mobile RP");
            }
        } catch (Throwable ignored) {
        }
    }

    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(5894);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        if (z) {
            hideSystemUI();
        }
    }
}
