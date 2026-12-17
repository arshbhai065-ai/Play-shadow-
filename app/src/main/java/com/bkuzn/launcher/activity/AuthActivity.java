package com.bkuzn.launcher.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.shadow.play.R;

public class AuthActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); hideSystemUI(); setContentView(R.layout.activity_auth);
        View.OnClickListener go = v -> {
            String mode = "guest";
            if (v.getId() == R.id.auth_google_btn) mode = "google";
            if (v.getId() == R.id.auth_email_btn) { startActivity(new Intent(getApplicationContext(), LoginActivity.class)); overridePendingTransition(R.anim.fade_in, R.anim.fade_out); return; }
            getSharedPreferences("shadowplay_ui", MODE_PRIVATE).edit().putBoolean("auth_done", true).putString("auth_mode", mode).apply();
            Toast.makeText(this, "Signed in (" + mode + ") - welcome to Brevo Mobile RP!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(getApplicationContext(), MainActivity.class));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        };
        findViewById(R.id.auth_google_btn).setOnClickListener(go);
        findViewById(R.id.auth_guest_btn).setOnClickListener(go);
        findViewById(R.id.auth_email_btn).setOnClickListener(go);
    }
    private void hideSystemUI() { getWindow().getDecorView().setSystemUiVisibility(5894); }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) hideSystemUI(); }
}
