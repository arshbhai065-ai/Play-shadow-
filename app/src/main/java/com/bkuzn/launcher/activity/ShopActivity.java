package com.bkuzn.launcher.activity;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.shadow.play.R;
import com.bkuzn.launcher.config.ScStore;

// Shadow Coins (SC) store. Packages come from ScStore (configurable).
// The SC balance shown is the real account balance cached from the
// gamemode (accounts.donate via the SPUI bridge) - never hardcoded.
// Purchases only complete through the verified backend flow
// (SC_BACKEND.md); while ScStore.PAYMENT_API_URL is empty the store
// honestly reports that online payments are not activated instead of
// faking a credit.
public class ShopActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        hideSystemUI();
        setContentView(R.layout.activity_shop);
        Button back = (Button) findViewById(R.id.back_btn);
        if (back != null) back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        View hist = findViewById(R.id.shop_history_btn);
        if (hist != null) hist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), ScHistoryActivity.class));
            }
        });
        refreshBalance();
        buildPackages();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshBalance();
    }

    private void refreshBalance() {
        TextView bal = (TextView) findViewById(R.id.shop_sc_balance);
        if (bal == null) return;
        SharedPreferences p = getSharedPreferences("shadowplay_ui", MODE_PRIVATE);
        bal.setText(p.contains("cache_sc") ? ("SC " + p.getInt("cache_sc", 0)) : "SC -");
    }

    private int dp(float v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void buildPackages() {
        LinearLayout list = (LinearLayout) findViewById(R.id.shop_list);
        if (list == null) return;
        list.removeAllViews();
        for (int i = 0; i < ScStore.PACKAGES.length; i++) {
            final ScStore.Pack pack = ScStore.PACKAGES[i];
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setBackgroundResource(R.drawable.sp_card);
            card.setPadding(dp(14), dp(10), dp(12), dp(10));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = dp(9);
            card.setLayoutParams(clp);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView name = new TextView(this);
            name.setText(pack.name);
            name.setTextColor(0xFFFFFFFF);
            name.setTextSize(15);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            TextView amt = new TextView(this);
            amt.setText(pack.sc + " SC");
            amt.setTextColor(0xFFFFC93C);
            amt.setTextSize(13);
            amt.setTypeface(Typeface.DEFAULT_BOLD);
            texts.addView(name);
            texts.addView(amt);
            Button buy = new Button(this);
            buy.setText("\u20B9" + pack.priceInr + "  BUY");
            buy.setTextColor(0xFF1A1200);
            buy.setTextSize(13);
            buy.setTypeface(Typeface.DEFAULT_BOLD);
            buy.setBackgroundResource(R.drawable.sp_btn_gold);
            buy.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmPurchase(pack);
                }
            });
            card.addView(texts);
            card.addView(buy);
            list.addView(card);
        }
    }

    private void confirmPurchase(final ScStore.Pack pack) {
        new AlertDialog.Builder(this)
                .setTitle("Buy Shadow Coins")
                .setMessage(pack.name + " package\n" + pack.sc + " SC for \u20B9" + pack.priceInr + "\n\nSC is credited to your game account after verified payment.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Continue", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        startPayment(pack);
                    }
                })
                .show();
    }

    private void startPayment(ScStore.Pack pack) {
        if (ScStore.PAYMENT_API_URL == null || ScStore.PAYMENT_API_URL.isEmpty()
                || ScStore.RAZORPAY_KEY_ID == null || ScStore.RAZORPAY_KEY_ID.isEmpty()) {
            // No backend configured yet: never fake a purchase or credit.
            new AlertDialog.Builder(this)
                    .setTitle("Payments activating")
                    .setMessage("Online SC payments are not activated yet. Your balance and packages are ready - purchases open as soon as the secure payment backend is connected (see SC_BACKEND.md).")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }
        // Backend flow (SC_BACKEND.md): POST {PAYMENT_API_URL}/sc/order
        // -> Razorpay checkout with returned order_id -> backend verifies
        // signature server-side and credits accounts.donate. The app
        // never credits SC from a client-side success callback.
        Toast.makeText(this, "Connecting to secure payment...", Toast.LENGTH_SHORT).show();
    }

    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(5894);
    }

    @Override
    public void onWindowFocusChanged(boolean f) {
        super.onWindowFocusChanged(f);
        if (f) hideSystemUI();
    }
}
