package com.bkuzn.launcher.activity;

import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bkuzn.Settings;
import com.bkuzn.game.ui.Damp;
import com.bkuzn.launcher.Preferences;
import com.shadow.play.R;
import io.github.ytam.customtoast.CustomToast;
import java.io.File;
import org.ini4j.Wini;

/* JADX INFO: loaded from: classes.dex */
public class SettingsActivity extends AppCompatActivity {
    public Button back;
    public Button brp_launcher_reinstall;
    public ImageView imageViewDiscord;
    public ImageView imageViewVK;
    Boolean m_bTouched = false;
    public EditText nickname;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_settings);
        final Animation animationLoadAnimation = AnimationUtils.loadAnimation(this, R.anim.button_click);
        this.back = (Button) findViewById(R.id.brp_launcher_settings_back);
        this.brp_launcher_reinstall = (Button) findViewById(R.id.brp_launcher_reinstall);
        this.nickname = (EditText) findViewById(R.id.brp_launcher_settings_nick);
        this.imageViewVK = (ImageView) findViewById(R.id.imageViewVK);
        this.imageViewDiscord = (ImageView) findViewById(R.id.imageViewDiscord);
        if (Settings.URL_VK == null || Settings.URL_VK.isEmpty()) {
            this.imageViewVK.setVisibility(View.GONE);
        }
        if (Settings.URL_DS == null || Settings.URL_DS.isEmpty()) {
            this.imageViewDiscord.setVisibility(View.GONE);
        }
        Load();
        this.nickname.addTextChangedListener(new TextWatcher() { // from class: com.bkuzn.launcher.activity.SettingsActivity.1
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                SettingsActivity.this.m_bTouched = true;
                String[] strArr = {Settings.path_settings, Settings.getGamePath() + "/SAMP/settings.ini", Environment.getExternalStorageDirectory() + "/Android/Data/com.shadow.play/files/SAMP/settings.ini", Environment.getExternalStorageDirectory() + "/Android/data/com.shadow.play/files/SAMP/settings.ini", "/storage/emulated/0/Android/Data/com.shadow.play/files/SAMP/settings.ini", "/storage/emulated/0/Android/data/com.shadow.play/files/SAMP/settings.ini"};
                String string = SettingsActivity.this.nickname.getText().toString();
                String str = (Damp.IP == null || Damp.IP.isEmpty()) ? "188.127.241.74" : Damp.IP;
                int i4 = Damp.PORNO > 0 ? Damp.PORNO : 2924;
                for (int i5 = 0; i5 < 6; i5++) {
                    try {
                        File file = new File(strArr[i5]);
                        if (!file.exists()) {
                            if (file.getParentFile() != null) {
                                file.getParentFile().mkdirs();
                            }
                            file.createNewFile();
                        }
                        Wini wini = new Wini(file);
                        wini.put("client", "name", string);
                        wini.put("client", "host", str);
                        wini.put("client", "port", Integer.valueOf(i4));
                        wini.store();
                    } catch (Exception unused) {
                    }
                }
            }
        });
        this.back.setOnClickListener(new ViewOnClickListenerC0052AnonymousClass2());
        this.brp_launcher_reinstall.setOnClickListener(new ViewOnClickListenerC0053AnonymousClass3(animationLoadAnimation));
        Button button = (Button) findViewById(R.id.brp_launcher_reinit);
        if (button != null) {
            button.setOnClickListener(new ViewOnClickListenerC0054AnonymousClass4(animationLoadAnimation));
        }
        this.imageViewVK.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.launcher.activity.SettingsActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                view.startAnimation(animationLoadAnimation);
                SettingsActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(Settings.URL_VK)));
            }
        });
        this.imageViewDiscord.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.launcher.activity.SettingsActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                view.startAnimation(animationLoadAnimation);
                SettingsActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(Settings.URL_DS)));
            }
        });
        RadioButton radioButton = (RadioButton) findViewById(R.id.brp_launcher_settings_fps_on);
        RadioButton radioButton2 = (RadioButton) findViewById(R.id.brp_launcher_settings_fps_off);
        if (Preferences.getBoolean(this, "fps_enabled", true)) {
            radioButton.setChecked(true);
        } else {
            radioButton2.setChecked(true);
        }
        ((RadioGroup) findViewById(R.id.brp_launcher_settings_fps)).setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: com.bkuzn.launcher.activity.SettingsActivity.5
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public final void onCheckedChanged(RadioGroup radioGroup, int i) {
                SettingsActivity.this.m220lambda$onCreate$0$combkuznlauncheractivitySettingsActivity(radioGroup, i);
            }
        });
    }

    /* JADX INFO: renamed from: com.bkuzn.launcher.activity.SettingsActivity$AnonymousClass2, reason: case insensitive filesystem */
    class ViewOnClickListenerC0052AnonymousClass2 implements View.OnClickListener {
        ViewOnClickListenerC0052AnonymousClass2() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (SettingsActivity.this.m_bTouched.booleanValue()) {
                if (SettingsActivity.this.nickname.getText().toString().isEmpty()) {
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.SettingsActivity.AnonymousClass2.1
                        @Override // java.lang.Runnable
                        public final void run() {
                            ViewOnClickListenerC0052AnonymousClass2.this.m221lambda$onClick$0$combkuznlauncheractivitySettingsActivity$2();
                        }
                    });
                    return;
                } else if (!SettingsActivity.this.nickname.getText().toString().contains("_")) {
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.SettingsActivity.AnonymousClass2.2
                        @Override // java.lang.Runnable
                        public final void run() {
                            ViewOnClickListenerC0052AnonymousClass2.this.m222lambda$onClick$1$combkuznlauncheractivitySettingsActivity$2();
                        }
                    });
                    return;
                } else {
                    if (SettingsActivity.this.nickname.getText().toString().length() < 5) {
                        SettingsActivity.this.runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.SettingsActivity.AnonymousClass2.3
                            @Override // java.lang.Runnable
                            public final void run() {
                                ViewOnClickListenerC0052AnonymousClass2.this.m223lambda$onClick$2$combkuznlauncheractivitySettingsActivity$2();
                            }
                        });
                        return;
                    }
                    SettingsActivity.this.runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.SettingsActivity.AnonymousClass2.4
                        @Override // java.lang.Runnable
                        public final void run() {
                            ViewOnClickListenerC0052AnonymousClass2.this.m224lambda$onClick$3$combkuznlauncheractivitySettingsActivity$2();
                        }
                    });
                }
            }
            SettingsActivity.this.startActivity(new Intent(SettingsActivity.this.getApplicationContext(), (Class<?>) MainActivity.class));
            SettingsActivity.this.overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            SettingsActivity.this.finish();
        }

        void m221lambda$onClick$0$combkuznlauncheractivitySettingsActivity$2() {
            CustomToast.error(SettingsActivity.this.getApplicationContext(), "Please enter a nickname", 0);
        }

        void m222lambda$onClick$1$combkuznlauncheractivitySettingsActivity$2() {
            CustomToast.error(SettingsActivity.this.getApplicationContext(), "Nickname must contain an underscore \"_\"", 0);
        }

        void m223lambda$onClick$2$combkuznlauncheractivitySettingsActivity$2() {
            CustomToast.error(SettingsActivity.this.getApplicationContext(), "Nickname must be at least 5 characters", 0);
        }

        void m224lambda$onClick$3$combkuznlauncheractivitySettingsActivity$2() {
            CustomToast.info(SettingsActivity.this.getApplicationContext(), "Nickname saved successfully", 0);
        }
    }

    /* JADX INFO: renamed from: com.bkuzn.launcher.activity.SettingsActivity$AnonymousClass3, reason: case insensitive filesystem */
    class ViewOnClickListenerC0053AnonymousClass3 implements View.OnClickListener {
        final Animation val$animation;

        ViewOnClickListenerC0053AnonymousClass3(Animation animation) {
            this.val$animation = animation;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            view.startAnimation(this.val$animation);
            SettingsActivity.this.showCustomDialog("Reinstall Game", "All game cache will be deleted and downloaded again.\n\nYour nickname and settings will be preserved.", "Reinstall", true, new Runnable() { // from class: com.bkuzn.launcher.activity.SettingsActivity.AnonymousClass3.1
                @Override // java.lang.Runnable
                public final void run() {
                    ViewOnClickListenerC0053AnonymousClass3.this.m227lambda$onClick$2$combkuznlauncheractivitySettingsActivity$3();
                }
            });
        }

        void m227lambda$onClick$2$combkuznlauncheractivitySettingsActivity$3() {
            new Thread(new Runnable() { // from class: com.bkuzn.launcher.activity.SettingsActivity.AnonymousClass3.2
                @Override // java.lang.Runnable
                public final void run() {
                    ViewOnClickListenerC0053AnonymousClass3.this.m226lambda$onClick$1$combkuznlauncheractivitySettingsActivity$3();
                }
            }).start();
        }

        void m226lambda$onClick$1$combkuznlauncheractivitySettingsActivity$3() {
            File file = new File(Settings.GAME_PATH);
            if (file.exists()) {
                SettingsActivity.this.deleteRecursive(file, true);
            }
            SettingsActivity.this.runOnUiThread(new Runnable() { // from class: com.bkuzn.launcher.activity.SettingsActivity.AnonymousClass3.3
                @Override // java.lang.Runnable
                public final void run() {
                    ViewOnClickListenerC0053AnonymousClass3.this.m225lambda$onClick$0$combkuznlauncheractivitySettingsActivity$3();
                }
            });
        }

        void m225lambda$onClick$0$combkuznlauncheractivitySettingsActivity$3() {
            Intent intent = new Intent(SettingsActivity.this.getApplicationContext(), (Class<?>) LoaderActivity.class);
            intent.putExtra("force_verify", true);
            SettingsActivity.this.startActivity(intent);
            SettingsActivity.this.overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            SettingsActivity.this.finish();
        }
    }

    /* JADX INFO: renamed from: com.bkuzn.launcher.activity.SettingsActivity$AnonymousClass4, reason: case insensitive filesystem */
    class ViewOnClickListenerC0054AnonymousClass4 implements View.OnClickListener {
        final Animation val$animation;

        ViewOnClickListenerC0054AnonymousClass4(Animation animation) {
            this.val$animation = animation;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            view.startAnimation(this.val$animation);
            SettingsActivity.this.showCustomDialog("Reset Settings", "Nickname and password will be cleared.\nYou will need to enter them again.", "Reset", false, new Runnable() { // from class: com.bkuzn.launcher.activity.SettingsActivity.AnonymousClass4.1
                @Override // java.lang.Runnable
                public final void run() {
                    ViewOnClickListenerC0054AnonymousClass4.this.m228lambda$onClick$0$combkuznlauncheractivitySettingsActivity$4();
                }
            });
        }

        void m228lambda$onClick$0$combkuznlauncheractivitySettingsActivity$4() {
            try {
                File file = new File(Settings.path_settings);
                if (file.exists()) {
                    Wini wini = new Wini(file);
                    wini.put("client", "name", "");
                    wini.put("client", "password", "");
                    wini.store();
                }
                if (SettingsActivity.this.nickname != null) {
                    SettingsActivity.this.nickname.setText("");
                }
                Toast.makeText(SettingsActivity.this.getApplicationContext(), "Settings reset", 0).show();
            } catch (Exception unused) {
                Toast.makeText(SettingsActivity.this.getApplicationContext(), "Error", 0).show();
            }
        }
    }

    void m220lambda$onCreate$0$combkuznlauncheractivitySettingsActivity(RadioGroup radioGroup, int i) {
        Preferences.putBoolean(this, "fps_enabled", i == R.id.brp_launcher_settings_fps_on);
    }

    private void Load() {
        String str;
        String[] strArr = {Settings.path_settings, Settings.getGamePath() + "/SAMP/settings.ini", Environment.getExternalStorageDirectory() + "/Android/Data/com.shadow.play/files/SAMP/settings.ini", Environment.getExternalStorageDirectory() + "/Android/data/com.shadow.play/files/SAMP/settings.ini", "/storage/emulated/0/Android/Data/com.shadow.play/files/SAMP/settings.ini", "/storage/emulated/0/Android/data/com.shadow.play/files/SAMP/settings.ini"};
        for (int i = 0; i < 6; i++) {
            try {
                File file = new File(strArr[i]);
                if (file.exists() && (str = new Wini(file).get("client", "name")) != null && !str.trim().isEmpty()) {
                    this.nickname.setText(str.trim());
                    return;
                }
            } catch (Exception unused) {
            }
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

    public void showCustomDialog(String str, String str2, String str3, boolean z, final Runnable runnable) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(1);
        dialog.setContentView(R.layout.dialog_confirm);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.getWindow().setLayout(-1, -2);
        TextView textView = (TextView) dialog.findViewById(R.id.dialog_title);
        TextView textView2 = (TextView) dialog.findViewById(R.id.dialog_message);
        Button button = (Button) dialog.findViewById(R.id.dialog_cancel);
        Button button2 = (Button) dialog.findViewById(R.id.dialog_confirm);
        textView.setText(str);
        textView2.setText(str2);
        button2.setText(str3);
        if (!z) {
            button2.setBackgroundResource(R.drawable.settings_button_reset);
            button2.setTextColor(-44462);
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.launcher.activity.SettingsActivity.6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                dialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.launcher.activity.SettingsActivity.7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SettingsActivity.lambda$showCustomDialog$2(dialog, runnable, view);
            }
        });
        dialog.show();
    }

    static void lambda$showCustomDialog$2(Dialog dialog, Runnable runnable, View view) {
        dialog.dismiss();
        if (runnable != null) {
            runnable.run();
        }
    }

    public void deleteRecursive(File file, boolean z) {
        if (file.isDirectory()) {
            File[] fileArrListFiles = file.listFiles();
            if (fileArrListFiles != null) {
                for (File file2 : fileArrListFiles) {
                    String name = file2.getName();
                    if (!file2.isFile() || (!name.equals("settings.ini") && !name.equals("launcher_log.txt"))) {
                        if (file2.isDirectory() && name.equals("SAMP")) {
                            deleteRecursive(file2, false);
                        } else {
                            deleteRecursive(file2, false);
                        }
                    }
                }
            }
            if (z) {
                return;
            }
            file.delete();
            return;
        }
        file.delete();
    }
}
