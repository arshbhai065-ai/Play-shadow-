package com.bkuzn.launcher.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bkuzn.launcher.skin.SkinCatalog;
import com.bkuzn.launcher.skin.SkinPreviewView;
import com.shadow.play.R;

/** SERVER -> CHARACTER SELECTION. Characters are the launcher's saved profiles (the gamemode has no character-list protocol). */
public class CharacterSelectActivity extends AppCompatActivity {
    private int focus = 1;
    private SkinPreviewView preview;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        hideSystemUI();
        setContentView(R.layout.activity_character_select);
        preview = (SkinPreviewView) findViewById(R.id.char_preview);
        findViewById(R.id.back_btn).setOnClickListener(v -> finish());
        SharedPreferences p = prefs();
        // Existing player: if the game already has a nickname, slot 1 IS that character.
        try {
            if (p.getString("char_name_1", "").isEmpty()) {
                String pn = com.bkuzn.launcher.utils.Utils.getPlayerName();
                if (pn != null && pn.contains("_") && pn.length() >= 5) p.edit().putString("char_name_1", pn).apply();
            }
        } catch (Exception ignored) { }
        focus = Math.max(1, Math.min(3, p.getInt("selected_char", 1)));
        for (int i = 1; i <= 3; i++) {
            final int slot = i;
            findViewById(idOf("char_slot_" + i)).setOnClickListener(v -> { focus = slot; refresh(); });
        }
        findViewById(R.id.char_action_btn).setOnClickListener(v -> act());
        TextView srv = (TextView) findViewById(R.id.char_server);
        srv.setText(p.getString("selected_server_name", ""));
    }

    @Override protected void onResume() { super.onResume(); refresh(); }
    @Override protected void onPause() { super.onPause(); if (preview != null) preview.onPause(); }
    @Override protected void onStart() { super.onStart(); if (preview != null) preview.onResume(); }

    private SharedPreferences prefs() { return getSharedPreferences("shadowplay_ui", MODE_PRIVATE); }
    private int idOf(String n) { return getResources().getIdentifier(n, "id", getPackageName()); }

    private void refresh() {
        SharedPreferences p = prefs();
        for (int i = 1; i <= 3; i++) {
            String name = p.getString("char_name_" + i, "");
            TextView nm = (TextView) findViewById(idOf("char_slot_name_" + i));
            TextView sub = (TextView) findViewById(idOf("char_slot_sub_" + i));
            View card = findViewById(idOf("char_slot_" + i));
            boolean empty = name == null || name.isEmpty();
            nm.setText(empty ? "CREATE +" : name);
            sub.setText(empty ? "Slot " + i : "Slot " + i + (p.contains("stats_level_" + name) ? "  |  Lv " + p.getInt("stats_level_" + name, 0) : ""));
            card.setBackgroundResource(i == focus ? R.drawable.sp2_glass_sel : R.drawable.sp2_glass);
        }
        String name = p.getString("char_name_" + focus, "");
        TextView cn = (TextView) findViewById(R.id.char_name), cm = (TextView) findViewById(R.id.char_meta), ci = (TextView) findViewById(R.id.char_id);
        Button action = (Button) findViewById(R.id.char_action_btn);
        if (name == null || name.isEmpty()) {
            cn.setText("Empty slot"); cm.setText("Create a new character"); ci.setText("");
            action.setText("CREATE");
            preview.setVisibility(View.INVISIBLE);
            return;
        }
        action.setText("SELECT");
        cn.setText(name);
        int skinId = p.getInt("char_skin_id_" + focus, -1);
        SkinCatalog.Skin skin = SkinCatalog.byId(this, skinId);
        String gender = p.getString("char_gender_" + focus, "");
        StringBuilder meta = new StringBuilder();
        if (!gender.isEmpty()) meta.append("male".equals(gender) || "Boy".equals(gender) ? "Male" : "Female");
        meta.append(skin != null ? "  |  " + skin.label : "  |  Skin not recorded");
        if (p.contains("stats_level_" + name)) meta.append("  |  Level ").append(p.getInt("stats_level_" + name, 0));
        cm.setText(meta.toString());
        ci.setText("Slot " + focus + (skinId >= 0 ? "  |  Skin ID " + skinId : ""));
        if (skin != null) { preview.setVisibility(View.VISIBLE); preview.setModel(skin.model); }
        else preview.setVisibility(View.INVISIBLE);
    }

    private void act() {
        SharedPreferences p = prefs();
        String name = p.getString("char_name_" + focus, "");
        Intent it;
        if (name == null || name.isEmpty()) {
            it = new Intent(getApplicationContext(), CharacterCreateActivity.class);
        } else {
            it = new Intent(getApplicationContext(), PasswordActivity.class);
            it.putExtra("mode", "login");
            selectPlayerName(name, focus);
        }
        it.putExtra("slot", focus);
        startActivity(it);
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }

    private void selectPlayerName(String name, int slot) {
        prefs().edit().putInt("selected_char", slot).apply();
        try { com.bkuzn.launcher.utils.Utils.setPlayerNameTemp(name); } catch (Exception ignored) { }
        try { com.bkuzn.game.ui.Damp.setNick(name); } catch (Exception ignored) { }
        try {
            java.io.File f = new java.io.File(com.bkuzn.Settings.path_settings);
            if (f.exists()) {
                org.ini4j.Wini ini = new org.ini4j.Wini(f);
                ini.put("client", "name", name);
                ini.store();
            }
        } catch (Exception ignored) { }
    }

    private void hideSystemUI() { getWindow().getDecorView().setSystemUiVisibility(5894); }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) hideSystemUI(); }
}
