package com.bkuzn.launcher.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bkuzn.game.ui.Damp;
import com.bkuzn.launcher.skin.SkinCatalog;
import com.bkuzn.launcher.skin.SkinPreviewView;
import com.shadow.play.R;
import java.util.List;

/** First-time character creation: every Brevo skin (converted from the supplied DFF/TXD files) with a 3D preview. */
public class CharacterCreateActivity extends AppCompatActivity {
    private int slot = 1;
    private String gender = "male";
    private int index = 0;
    private List<SkinCatalog.Skin> skins;
    private SkinPreviewView preview;
    private EditText first, last;
    private TextView error, namePreview;
    private boolean busy;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        hideSystemUI();
        setContentView(R.layout.activity_character_create);
        slot = getIntent().getIntExtra("slot", 1);
        preview = (SkinPreviewView) findViewById(R.id.create_preview3d);
        first = (EditText) findViewById(R.id.create_first_input);
        last = (EditText) findViewById(R.id.create_last_input);
        error = (TextView) findViewById(R.id.create_error);
        namePreview = (TextView) findViewById(R.id.create_name_preview);
        findViewById(R.id.back_btn).setOnClickListener(v -> finish());
        findViewById(R.id.gender_male_btn).setOnClickListener(v -> setGender("male"));
        findViewById(R.id.gender_female_btn).setOnClickListener(v -> setGender("female"));
        findViewById(R.id.skin_prev_btn).setOnClickListener(v -> step(-1));
        findViewById(R.id.skin_next_btn).setOnClickListener(v -> step(1));
        int[] ids = {R.id.skin_1_btn, R.id.skin_2_btn, R.id.skin_3_btn};
        // the three chips became quick-jump buttons: -10 / random / +10
        ((Button) findViewById(R.id.skin_1_btn)).setText("-10");
        ((Button) findViewById(R.id.skin_2_btn)).setText("RANDOM");
        ((Button) findViewById(R.id.skin_3_btn)).setText("+10");
        findViewById(R.id.skin_1_btn).setOnClickListener(v -> step(-10));
        findViewById(R.id.skin_2_btn).setOnClickListener(v -> { if (skins != null && !skins.isEmpty()) { index = new java.util.Random().nextInt(skins.size()); showSkin(); } });
        findViewById(R.id.skin_3_btn).setOnClickListener(v -> step(10));
        TextWatcher tw = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
            @Override public void onTextChanged(CharSequence s, int a, int c, int d) { }
            @Override public void afterTextChanged(Editable e) { updateName(); }
        };
        first.addTextChangedListener(tw);
        last.addTextChangedListener(tw);
        findViewById(R.id.create_next_btn).setOnClickListener(v -> create());
        setGender("male");
    }

    @Override protected void onPause() { super.onPause(); preview.onPause(); }
    @Override protected void onStart() { super.onStart(); preview.onResume(); }

    private void setGender(String g) {
        gender = g;
        skins = SkinCatalog.byGender(this, g);
        index = 0;
        ((Button) findViewById(R.id.gender_male_btn)).setBackgroundResource("male".equals(g) ? R.drawable.sp2_chip_on : R.drawable.sp2_chip_off);
        ((Button) findViewById(R.id.gender_female_btn)).setBackgroundResource("female".equals(g) ? R.drawable.sp2_chip_on : R.drawable.sp2_chip_off);
        showSkin();
    }

    private void step(int d) {
        if (skins == null || skins.isEmpty()) return;
        index = ((index + d) % skins.size() + skins.size()) % skins.size();
        showSkin();
    }

    private void pick(int i) {
        if (skins != null && i < skins.size()) { index = i; showSkin(); }
    }

    private void showSkin() {
        if (skins == null || skins.isEmpty()) { error.setText("Skin resources are missing from this build."); return; }
        SkinCatalog.Skin s = skins.get(index);
        preview.setModel(s.model);
        ((TextView) findViewById(R.id.create_skin_label)).setText(s.label);
        ((TextView) findViewById(R.id.create_skin_meta)).setText("Skin ID " + s.id + "   |   " + (index + 1) + " / " + skins.size() + "   |   drag to rotate");
    }

    private static boolean validPart(String s) { return s.matches("[A-Za-z]{2,12}"); }

    private String capitalise(String s) {
        s = s.trim();
        return s.isEmpty() ? s : s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    private void updateName() {
        String f = first.getText().toString().trim(), l = last.getText().toString().trim();
        namePreview.setText("Nickname: " + (f.isEmpty() && l.isEmpty() ? "-" : capitalise(f) + "_" + capitalise(l)));
        error.setText("");
    }

    private void create() {
        if (busy) return;
        String f = first.getText().toString().trim(), l = last.getText().toString().trim();
        if (f.isEmpty() || l.isEmpty()) { error.setText("Enter a first name and a surname."); return; }
        if (!validPart(f) || !validPart(l)) { error.setText("Names: letters only, 2-12 characters each."); return; }
        if (skins == null || skins.isEmpty()) { error.setText("No skin selected."); return; }
        String name = capitalise(f) + "_" + capitalise(l);
        SkinCatalog.Skin s = skins.get(index);
        busy = true;
        getSharedPreferences("shadowplay_ui", MODE_PRIVATE).edit()
            .putString("char_name_" + slot, name)
            .putString("char_gender_" + slot, gender)
            .putString("char_skin_" + slot, s.label)
            .putInt("char_skin_id_" + slot, s.id)
            .putInt("selected_char", slot).apply();
        Damp.setNick(name);
        Damp.selectedSkinId = s.id;
        Damp.newCharacter = true;
        Damp.selectedGender = gender;
        Damp.skinSent = false;
        Damp.clearLoginState();
        try { com.bkuzn.launcher.utils.Utils.setPlayerNameTemp(name); } catch (Exception ignored) { }
        try {
            java.io.File file = new java.io.File(com.bkuzn.Settings.path_settings);
            if (file.exists()) {
                org.ini4j.Wini w = new org.ini4j.Wini(file);
                w.put("client", "name", name);
                w.store();
            }
        } catch (Exception ignored) { }
        // A brand-new nickname is registered by the gamemode's own registration dialogs, which stay authoritative.
        com.bkuzn.Settings.m_bCalledFromSplash = false;
        Intent it = new Intent(getApplicationContext(), LoaderActivity.class);
        it.putExtra("sp_from_spawn", true);
        startActivity(it);
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }

    private void hideSystemUI() { getWindow().getDecorView().setSystemUiVisibility(5894); }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) hideSystemUI(); }
}
