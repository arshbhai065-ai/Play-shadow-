package com.bkuzn.launcher.activity;

import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.shadow.play.R;
import org.json.JSONArray;
import org.json.JSONObject;

// SC transaction history. Records are written ONLY by the verified
// backend purchase flow (see SC_BACKEND.md) into
// shadowplay_ui/sc_transactions as a JSON array. When empty, an
// honest empty state is shown - never fake records.
public class ScHistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        hideSystemUI();
        setContentView(R.layout.activity_sc_history);
        Button back = (Button) findViewById(R.id.back_btn);
        if (back != null) back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        LinearLayout list = (LinearLayout) findViewById(R.id.history_list);
        if (list == null) return;
        SharedPreferences p = getSharedPreferences("shadowplay_ui", MODE_PRIVATE);
        String raw = p.getString("sc_transactions", "");
        boolean any = false;
        if (raw != null && !raw.isEmpty()) {
            try {
                JSONArray arr = new JSONArray(raw);
                for (int i = arr.length() - 1; i >= 0; i--) {
                    JSONObject o = arr.getJSONObject(i);
                    TextView t = new TextView(this);
                    t.setText(o.optString("id", "-") + "  •  " + o.optString("pack", "")
                            + "\n" + o.optInt("sc", 0) + " SC  •  \u20B9" + o.optInt("amount", 0)
                            + "  •  " + o.optString("status", "")
                            + "\n" + o.optString("date", ""));
                    t.setTextColor(0xFFFFFFFF);
                    t.setTextSize(12.5f);
                    t.setPadding(dp(12), dp(9), dp(12), dp(9));
                    t.setBackgroundResource(R.drawable.sp_card);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    lp.bottomMargin = dp(8);
                    t.setLayoutParams(lp);
                    list.addView(t);
                    any = true;
                }
            } catch (Exception ignored) {
            }
        }
        if (!any) {
            TextView t = new TextView(this);
            t.setText("No transactions yet.\nCompleted SC purchases will appear here.");
            t.setTextColor(0xB3FFFFFF);
            t.setTextSize(13);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            list.addView(t);
        }
    }

    private int dp(float v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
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
