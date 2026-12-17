package com.bkuzn.launcher.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bkuzn.game.ui.Damp;
import com.shadow.play.R;

/**
 * CHARACTER -> PASSWORD. The password is held in memory only and is answered once to the gamemode's own login
 * dialog (see DialogManager.show). The gamemode verifies it; a wrong password makes the gamemode ask again.
 */
public class PasswordActivity extends AppCompatActivity {
    private int slot = 1;
    private boolean visible, submitting;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        hideSystemUI();
        setContentView(R.layout.activity_password);
        slot = getIntent().getIntExtra("slot", 1);
        SharedPreferences p = getSharedPreferences("shadowplay_ui", MODE_PRIVATE);
        ((TextView) findViewById(R.id.pass_char_name)).setText("Character: " + p.getString("char_name_" + slot, "Character"));
        ((TextView) findViewById(R.id.pass_server_name)).setText("Server: " + p.getString("selected_server_name", com.bkuzn.Settings.PR_NAME));
        findViewById(R.id.back_btn).setOnClickListener(v -> { if (!submitting) finish(); });
        final EditText input = (EditText) findViewById(R.id.pass_input_1);
        final Button toggle = (Button) findViewById(R.id.pass_toggle_btn);
        final TextView error = (TextView) findViewById(R.id.pass_error);
        toggle.setOnClickListener(v -> {
            visible = !visible;
            int sel = input.getSelectionEnd();
            input.setInputType(InputType.TYPE_CLASS_TEXT | (visible ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD : InputType.TYPE_TEXT_VARIATION_PASSWORD));
            input.setSelection(Math.max(0, sel));
            toggle.setText(visible ? "HIDE" : "SHOW");
        });
        final Runnable submit = () -> {
            if (submitting) return;
            String pw = input.getText().toString();
            if (pw.isEmpty()) { error.setText("Enter your account password."); return; }
            error.setText("");
            submitting = true;
            findViewById(R.id.pass_continue_btn).setEnabled(false);
            findViewById(R.id.pass_continue_btn).setBackgroundResource(R.drawable.sp2_btn_off);
            ((Button) findViewById(R.id.pass_continue_btn)).setText("CONNECTING...");
            findViewById(R.id.pass_progress).setVisibility(View.VISIBLE);
            Damp.newCharacter = false;
            Damp.armAutoLogin(pw);
            try { getSharedPreferences("shadowplay_ui", MODE_PRIVATE).edit().putString("sp_login_pw", pw).apply(); } catch (Throwable ignored) { }
            input.setText("");
            p.edit().remove("char_pass_" + slot).putInt("selected_char", slot).apply();
            startActivity(new Intent(getApplicationContext(), SpawnActivity.class));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        };
        findViewById(R.id.pass_continue_btn).setOnClickListener(v -> submit.run());
        input.setOnEditorActionListener((v, actionId, e) -> { if (actionId == EditorInfo.IME_ACTION_DONE) { submit.run(); return true; } return false; });
    }

    private void hideSystemUI() { getWindow().getDecorView().setSystemUiVisibility(5894); }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) hideSystemUI(); }
}
