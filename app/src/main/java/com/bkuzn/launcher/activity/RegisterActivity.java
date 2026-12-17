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

public class RegisterActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); hideSystemUI(); setContentView(R.layout.activity_register);
        Button back = (Button) findViewById(R.id.back_btn);
        if (back != null) back.setOnClickListener(v -> finish());
        findViewById(R.id.register_login_link).setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        });
        final EditText nameIn = (EditText) findViewById(R.id.reg_name_input);
        final EditText emailIn = (EditText) findViewById(R.id.reg_email_input);
        final EditText p1 = (EditText) findViewById(R.id.reg_pass_input);
        final EditText p2 = (EditText) findViewById(R.id.reg_pass2_input);
        final CheckBox agree = (CheckBox) findViewById(R.id.reg_agree);
        findViewById(R.id.register_btn).setOnClickListener(v -> {
            String name = nameIn.getText().toString().trim();
            String email = emailIn.getText().toString().trim();
            if (name.isEmpty() || !name.contains("_") || name.length() < 5) { Toast.makeText(this, "Username must be Name_Lastname (min 5 letters)", Toast.LENGTH_LONG).show(); return; }
            if (!email.contains("@")) { Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show(); return; }
            if (p1.getText().toString().length() < 4) { Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show(); return; }
            if (!p1.getText().toString().equals(p2.getText().toString())) { Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show(); return; }
            if (!agree.isChecked()) { Toast.makeText(this, "Please agree to the Terms / Server Rules", Toast.LENGTH_SHORT).show(); return; }
            getSharedPreferences("shadowplay_ui", MODE_PRIVATE).edit()
                .putString("account_name", name).putString("account_email", email)
                .putString("char_name_1", name)
                .putInt("selected_char", 1)
                .putBoolean("auth_done", true).putBoolean("account_login", true).apply();
            try { com.bkuzn.launcher.utils.Utils.setPlayerNameTemp(name); } catch (Exception ignored) {}
            try {
                java.io.File f = new java.io.File(com.bkuzn.Settings.path_settings);
                if (f.exists()) { org.ini4j.Wini w = new org.ini4j.Wini(f); w.put("client", "name", name); w.store(); }
            } catch (Exception ignored) {}
            com.bkuzn.game.ui.Damp.setNick(name);
            com.bkuzn.game.ui.Damp.setPassword(p1.getText().toString());
            Toast.makeText(this, "Profile saved. The game server will create or verify your account.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(getApplicationContext(), MainActivity.class));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        });
    }

    private void hideSystemUI() { getWindow().getDecorView().setSystemUiVisibility(5894); }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) hideSystemUI(); }
}
