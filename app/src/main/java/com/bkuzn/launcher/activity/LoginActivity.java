package com.bkuzn.launcher.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.shadow.play.R;

public class LoginActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); hideSystemUI(); setContentView(R.layout.activity_login);
        Button back = (Button) findViewById(R.id.back_btn);
        if (back != null) back.setOnClickListener(v -> finish());
        final EditText idIn = (EditText) findViewById(R.id.login_id_input);
        final EditText passIn = (EditText) findViewById(R.id.login_pass_input);
        findViewById(R.id.login_register_link).setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), RegisterActivity.class));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        });
        findViewById(R.id.login_btn).setOnClickListener(v -> {
            String id = idIn.getText().toString().trim();
            String pw = passIn.getText().toString();
            if (id.isEmpty() || pw.isEmpty()) { Toast.makeText(this, "Enter nickname/email and password", Toast.LENGTH_SHORT).show(); return; }
            SharedPreferences p = getSharedPreferences("shadowplay_ui", MODE_PRIVATE);
            // Existing game account (gamemode MySQL "accounts" table):
            // nickname players keep their character - slot 1 becomes their nickname.
            if (id.contains("_")) {
                p.edit().putString("char_name_1", id).putInt("selected_char", 1).apply();
                try { com.bkuzn.launcher.utils.Utils.setPlayerNameTemp(id); } catch (Exception ignored) {}
                try {
                    java.io.File f = new java.io.File(com.bkuzn.Settings.path_settings);
                    if (f.exists()) { org.ini4j.Wini w = new org.ini4j.Wini(f); w.put("client", "name", id); w.store(); }
                } catch (Exception ignored) {}
            }
            p.edit().putBoolean("auth_done", true).putBoolean("account_login", true).putString("account_id", id).apply();
            com.bkuzn.game.ui.Damp.setNick(id);
            com.bkuzn.game.ui.Damp.setPassword(pw);
            Toast.makeText(this, "Welcome back, " + id + "!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(getApplicationContext(), MainActivity.class));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        });
    }

    private void hideSystemUI() { getWindow().getDecorView().setSystemUiVisibility(5894); }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) hideSystemUI(); }
}
