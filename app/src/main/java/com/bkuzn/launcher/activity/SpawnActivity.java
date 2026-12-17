package com.bkuzn.launcher.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.shadow.play.R;
import com.bkuzn.game.ui.Damp;

public class SpawnActivity extends AppCompatActivity {
    private static final String[] CHOICES = {"default", "last", "housing", "family", "faction"};
    private final View[] borders = new View[CHOICES.length];
    private String selected = "default";
    private int slot = 1;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        hideSystemUI();
        setContentView(R.layout.activity_spawn);
        SharedPreferences prefs = getSharedPreferences("shadowplay_ui", MODE_PRIVATE);
        slot = prefs.getInt("selected_char", 1);
        selected = prefs.getString("spawn_choice_" + slot, "default");
        if (!isKnownChoice(selected)) selected = "default";

        int[] cardIds = {R.id.spawn_card_default, R.id.spawn_card_last, R.id.spawn_card_housing,
                R.id.spawn_card_family, R.id.spawn_card_faction};
        int[] borderIds = {R.id.spawn_border_default, R.id.spawn_border_last, R.id.spawn_border_housing,
                R.id.spawn_border_family, R.id.spawn_border_faction};
        for (int i = 0; i < CHOICES.length; i++) {
            final String choice = CHOICES[i];
            borders[i] = findViewById(borderIds[i]);
            findViewById(cardIds[i]).setOnClickListener(v -> { selected = choice; refresh(); });
        }
        refresh();
        findViewById(R.id.back_btn).setOnClickListener(v -> finish());
        findViewById(R.id.spawn_confirm_btn).setOnClickListener(v -> {
            prefs.edit().putString("spawn_choice_" + slot, selected)
                    .putString("spawn_choice_label", labelFor(selected)).apply();
            // Saved here; once in game the server sends the hidden [SPSPAWN] marker and
            // SAMP.answerSpawnRequest() replies with /spawnchoice <code>.
            // The server still checks eligibility (housing / faction / family).
            Damp.spawnChoice = selected;
            // Enter the game on the FIRST tap: go straight to the loader.
            // (Previously this bounced through Home, where permission
            // checks could strand the player and need a second attempt.)
            com.bkuzn.Settings.m_bCalledFromSplash = false;
            Intent intent = new Intent(getApplicationContext(), LoaderActivity.class);
            intent.putExtra("sp_from_spawn", true);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        });
    }

    private void refresh() {
        for (int i = 0; i < CHOICES.length; i++)
            borders[i].setBackgroundResource(CHOICES[i].equals(selected)
                    ? R.drawable.sp_border_selected : R.drawable.sp_border_normal);
    }

    private static boolean isKnownChoice(String value) {
        for (String choice : CHOICES) if (choice.equals(value)) return true;
        return false;
    }

    private static String labelFor(String choice) {
        switch (choice) {
            case "last": return "Last Location";
            case "housing": return "Housing";
            case "family": return "Family Home";
            case "faction": return "Faction";
            default: return "City Start";
        }
    }

    private void hideSystemUI() { getWindow().getDecorView().setSystemUiVisibility(5894); }
    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) hideSystemUI();
    }
}
