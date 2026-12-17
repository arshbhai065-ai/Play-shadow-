package com.bkuzn.launcher.activity;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.bkuzn.Settings;
import com.bkuzn.game.ui.Damp;
import com.bkuzn.launcher.Preferences;
import com.bkuzn.launcher.config.LauncherConfig;
import com.bkuzn.launcher.model.News;
import com.bkuzn.launcher.model.Servers;
import com.bkuzn.launcher.network.Lists;
import com.bkuzn.launcher.utils.Utils;
import com.shadow.play.R;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

/* JADX INFO: loaded from: classes.dex */
public class SplashActivity extends AppCompatActivity {
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_splash);
        final LinearLayout linearLayout = (LinearLayout) findViewById(R.id.brp_launcher_privacy);
        Button button = (Button) linearLayout.findViewById(R.id.brp_launcher_privacy_ok);
        Button button2 = (Button) linearLayout.findViewById(R.id.brp_launcher_privacy_decline);
        TextView textView = (TextView) linearLayout.findViewById(R.id.brp_launcher_privacy_link);
        AnimationUtils.loadAnimation(getApplicationContext(), R.anim.btn_click);
        Log.i("ShadowPlayRP", "Splash started");
        if (Preferences.getString(getApplicationContext(), Preferences.FIRST_START).isEmpty()) {
            runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.SplashActivity.1
                @Override // java.lang.Runnable
                public void run() {
                    Utils.ShowView(linearLayout, true);
                }
            });
        } else if (isOnline(this)) {
            runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.SplashActivity.2
                @Override // java.lang.Runnable
                public final void run() {
                    SplashActivity.this.m232lambda$onCreate$0$combkuznlauncheractivitySplashActivity();
                }
            });
        } else {
            Utils.ShowView((ConstraintLayout) findViewById(R.id.brp_launcher_not_internet), true);
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.launcher.activity.SplashActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Preferences.putString(SplashActivity.this.getApplicationContext(), Preferences.FIRST_START, "true");
                Utils.HideView(linearLayout, true);
                new Timer().schedule(new TimerTask() { // from class: com.bkuzn.launcher.activity.SplashActivity.3.1
                    @Override // java.util.TimerTask, java.lang.Runnable
                    public void run() {
                        SplashActivity.this.DoIt();
                    }
                }, 500L);
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.launcher.activity.SplashActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Utils.HideView(linearLayout, true);
                SplashActivity.this.finish();
            }
        });
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.launcher.activity.SplashActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SplashActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(Settings.privacyLink)));
            }
        });
    }

    void m232lambda$onCreate$0$combkuznlauncheractivitySplashActivity() {
        new Timer().schedule(new TimerTask() { // from class: com.bkuzn.launcher.activity.SplashActivity.6
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SplashActivity.this.DoIt();
            }
        }, 500L);
    }

    public void DoIt() {
        Lists.slist = new ArrayList();
        Lists.nlist = new ArrayList();
        new Thread(new Runnable() { // from class: com.bkuzn.launcher.activity.SplashActivity.7
            @Override // java.lang.Runnable
            public final void run() {
                SplashActivity.this.m231lambda$DoIt$3$combkuznlauncheractivitySplashActivity();
            }
        }).start();
    }

    void m231lambda$DoIt$3$combkuznlauncheractivitySplashActivity() {
        LauncherConfig launcherConfig = LauncherConfig.get();
        boolean zLoadFromUrl = launcherConfig.loadFromUrl(getApplicationContext(), getString(R.string.config_url));
        if (!zLoadFromUrl || !launcherConfig.isLoaded) {
            if (launcherConfig.servers.isEmpty()) {
                launcherConfig.servers.add(new LauncherConfig.ServerEntry("Brevo Mobile RP", "188.127.241.74", 2924, true, 0, 50));
            }
            launcherConfig.isLoaded = true;
            zLoadFromUrl = true;
        }
        if (zLoadFromUrl && launcherConfig.isLoaded) {
            Lists.slist.clear();
            for (LauncherConfig.ServerEntry serverEntry : launcherConfig.servers) {
                Lists.slist.add(new Servers(serverEntry.ip, serverEntry.port, Boolean.valueOf(serverEntry.x2), serverEntry.name, serverEntry.online, serverEntry.maxOnline));
            }
            if (Lists.slist.isEmpty()) {
                Lists.slist.add(new Servers("188.127.241.74", 2924, false, "Brevo Mobile RP", 0, 100));
            }
            for (LauncherConfig.NewsEntry newsEntry : launcherConfig.news) {
                Lists.nlist.add(new News(newsEntry.imageUrl, newsEntry.title));
            }
            if (!launcherConfig.servers.isEmpty()) {
                Damp.setIP(launcherConfig.servers.get(0).ip);
                Damp.setPort(launcherConfig.servers.get(0).port);
            } else {
                Damp.setIP("188.127.241.74");
                Damp.setPort(2924);
            }
            Settings.PR_NAME = launcherConfig.projectName;
            if (!launcherConfig.donateUrl.isEmpty()) {
                Settings.URL_DONATE = launcherConfig.donateUrl;
            }
            if (!launcherConfig.vkUrl.isEmpty()) {
                Settings.URL_VK = launcherConfig.vkUrl;
            }
            if (!launcherConfig.discordUrl.isEmpty()) {
                Settings.URL_DS = launcherConfig.discordUrl;
            }
            if (!launcherConfig.privacyUrl.isEmpty()) {
                Settings.privacyLink = launcherConfig.privacyUrl;
            }
        } else {
            Damp.isCorrupted = true;
            Log.e("BRP", "launcher_config.json load failed");
        }
        runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.SplashActivity.8
            @Override // java.lang.Runnable
            public final void run() {
                SplashActivity.this.m230lambda$DoIt$2$combkuznlauncheractivitySplashActivity();
            }
        });
    }

    void m230lambda$DoIt$2$combkuznlauncheractivitySplashActivity() {
        if (Damp.isCorrupted.booleanValue()) {
            final ConstraintLayout constraintLayout = (ConstraintLayout) findViewById(R.id.brp_launcher_not_internet);
            if (constraintLayout != null) {
                TextView textView = (TextView) findViewById(R.id.error_title);
                TextView textView2 = (TextView) findViewById(R.id.error_subtitle);
                LauncherConfig.get();
                if (isOnline(this)) {
                    if (textView != null) {
                        textView.setText("Launcher Unavailable");
                    }
                    if (textView2 != null) {
                        textView2.setText("Service temporarily unavailable.\nPlease try again later.");
                    }
                } else {
                    if (textView != null) {
                        textView.setText("No Connection");
                    }
                    if (textView2 != null) {
                        textView2.setText("Check your internet connection\nand try again");
                    }
                }
                constraintLayout.setVisibility(0);
                constraintLayout.animate().alpha(1.0f).setDuration(300L).start();
                Button button = (Button) findViewById(R.id.error_retry_btn);
                if (button != null) {
                    button.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.launcher.activity.SplashActivity.9
                        @Override // android.view.View.OnClickListener
                        public final void onClick(View view) {
                            SplashActivity.this.m229lambda$DoIt$1$combkuznlauncheractivitySplashActivity(constraintLayout, view);
                        }
                    });
                    return;
                }
                return;
            }
            return;
        }
        new Timer().schedule(new TimerTask() { // from class: com.bkuzn.launcher.activity.SplashActivity.10
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                if (Utils.isGameInstalled()) {
                    SplashActivity.this.startActivity(new Intent(SplashActivity.this.getApplicationContext(), (Class<?>) MainActivity.class));
                } else {
                    SplashActivity.this.startActivity(new Intent(SplashActivity.this.getApplicationContext(), (Class<?>) PreLoadActivity.class));
                    Settings.m_bCalledFromSplash = true;
                }
                SplashActivity.this.overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                SplashActivity.this.finish();
            }
        }, 1500L);
    }

    void m229lambda$DoIt$1$combkuznlauncheractivitySplashActivity(ConstraintLayout constraintLayout, View view) {
        constraintLayout.setVisibility(8);
        Damp.isCorrupted = false;
        DoIt();
    }

    public static boolean isOnline(Context context) {
        NetworkInfo activeNetworkInfo = ((ConnectivityManager) context.getSystemService("connectivity")).getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnectedOrConnecting();
    }
}
