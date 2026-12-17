package com.bkuzn.game.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

// Animated "Police Arrest & Dragging System" strip:
//   1 Handcuff -> 2 Escort / Drag -> 3 Put in Vehicle -> 4 Transport -> 5 Remove & Arrest -> 6 Jail
// Server line: [SPUI]AR|step|isOfficer(1/0)|suspectName   (sent to the officer and to the suspect)
// The strip slides in at the top of the screen, finished steps get a check mark, the current step
// pops and glows, and the strip fades out a few seconds after the last event.  It never takes touches.
public class ArrestFlowGui {
    private static final int LIME = 0xFF4CE65E;
    private static final String[] TITLES = {"Handcuff", "Escort / Drag", "Put in Vehicle", "Transport", "Remove & Arrest", "Jail"};
    private static final String[] ICONS = {"🔗", "🚶", "🚓", "🛣", "🚪", "🏛"};
    private static final String[] COP_MSG = {
            "You handcuffed the player", "You are escorting the player", "Player placed in vehicle",
            "Transporting the player...", "You removed the player from the vehicle", "Player sent to jail"};
    private static final String[] SUS_MSG = {
            "You were handcuffed", "You are being escorted", "You were placed in the vehicle",
            "You are being transported...", "You were removed from the vehicle", "You were sent to jail"};

    private final Context ctx;
    private final FrameLayout root;
    private final LinearLayout strip;
    private final View[] cards = new View[6];
    private final TextView[] marks = new TextView[6];
    private final TextView[] msgs = new TextView[6];
    private final View[] arrows = new View[5];
    private final TextView header;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private int current = 0;
    private boolean cop = true;
    private final Runnable hideLater = new Runnable() {
        @Override
        public void run() {
            fadeOut();
        }
    };

    public ArrestFlowGui(View hudRoot) {
        ctx = hudRoot.getContext();
        root = new FrameLayout(ctx);
        root.setVisibility(View.GONE);
        root.setClickable(false);
        root.setFocusable(false);
        ViewGroup host = (hudRoot.getParent() instanceof ViewGroup) ? (ViewGroup) hudRoot.getParent() : (ViewGroup) hudRoot;
        host.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setElevation(dp(40));

        strip = new LinearLayout(ctx);
        strip.setOrientation(LinearLayout.VERTICAL);
        strip.setPadding(dp(10), dp(6), dp(10), dp(8));
        strip.setBackground(box(0xE6070E16, 16, 0xFF1F3A4D, 1));
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        sp.topMargin = dp(6);
        root.addView(strip, sp);

        header = text("POLICE ARREST & DRAGGING SYSTEM", 10.5f, 0xFFC9D6E0, true);
        header.setPadding(dp(4), 0, 0, dp(5));
        strip.addView(header);

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        strip.addView(row);
        for (int i = 0; i < 6; i++) {
            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(8), dp(6), dp(8), dp(6));
            cards[i] = card;

            LinearLayout top = new LinearLayout(ctx);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);
            top.addView(text(ICONS[i], 15f, Color.WHITE, false));
            TextView t = text("  " + (i + 1) + ". " + TITLES[i], 10.5f, Color.WHITE, true);
            top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            marks[i] = text("", 12f, LIME, true);
            top.addView(marks[i]);
            card.addView(top);

            msgs[i] = text(COP_MSG[i], 9.5f, 0xFF8FE39A, false);
            msgs[i].setMaxLines(2);
            LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ml.topMargin = dp(5);
            card.addView(msgs[i], ml);

            row.addView(card, new LinearLayout.LayoutParams(dp(98), dp(62)));
            if (i < 5) {
                TextView ar = text("➜", 16f, 0xFF2EE6C8, true);
                ar.setPadding(dp(4), 0, dp(4), 0);
                arrows[i] = ar;
                row.addView(ar);
            }
        }
    }

    private int dp(float v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable box(int fill, float r, int stroke, float sw) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(r));
        if (sw > 0f) g.setStroke(Math.max(1, dp(sw)), stroke);
        return g;
    }

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    // f = fields after "[SPUI]":  AR | step | isOfficer | name
    public void handle(final String[] f) {
        root.post(new Runnable() {
            @Override
            public void run() {
                try {
                    int step = Integer.parseInt(f[1].trim());
                    boolean isCop = f.length > 2 && f[2].trim().equals("1");
                    String who = f.length > 3 ? f[3] : "";
                    event(step, isCop, who);
                } catch (Exception ignored) {
                }
            }
        });
    }

    private void event(int step, boolean isCop, String who) {
        if (step < 1 || step > 6) return;
        // a new arrest starts with step 1 (or after the previous one was finished)
        if (step == 1 || current >= 6) {
            for (int i = 0; i < 6; i++) paint(i, 0);
        }
        cop = isCop;
        String[] m = isCop ? COP_MSG : SUS_MSG;
        for (int i = 0; i < 6; i++) msgs[i].setText(m[i]);
        if (who != null && who.length() > 0) {
            header.setText("POLICE ARREST & DRAGGING SYSTEM  •  " + who.replace('_', ' '));
        } else {
            header.setText("POLICE ARREST & DRAGGING SYSTEM");
        }
        current = step;
        for (int i = 0; i < 6; i++) {
            if (i + 1 < step) paint(i, 2);
            else if (i + 1 == step) paint(i, 1);
            else paint(i, 0);
        }
        ui.removeCallbacks(hideLater);
        if (root.getVisibility() != View.VISIBLE) {
            root.setAlpha(0f);
            strip.setTranslationY(-dp(40));
            root.setVisibility(View.VISIBLE);
            root.bringToFront();
            root.animate().alpha(1f).setDuration(260).start();
            strip.animate().translationY(0f).setDuration(320).start();
        } else {
            root.animate().cancel();
            root.setAlpha(1f);
        }
        View c = cards[step - 1];
        c.setScaleX(0.82f);
        c.setScaleY(0.82f);
        c.animate().scaleX(1f).scaleY(1f).setDuration(380).setInterpolator(new android.view.animation.OvershootInterpolator(2.2f)).start();
        if (step >= 2 && arrows[step - 2] != null) {
            final View ar = arrows[step - 2];
            ar.setTranslationX(-dp(10));
            ar.animate().translationX(0f).setDuration(300).start();
        }
        ui.postDelayed(hideLater, step >= 6 ? 6000 : 15000);
    }

    // state: 0 pending, 1 active, 2 done
    private void paint(int i, int state) {
        View c = cards[i];
        if (state == 1) {
            c.setBackground(box(0xFF0F2A1F, 12, LIME, 2f));
            c.setAlpha(1f);
            marks[i].setText("");
        } else if (state == 2) {
            c.setBackground(box(0xFF0C1F18, 12, 0xFF2A6B3A, 1f));
            c.setAlpha(0.9f);
            marks[i].setText("✓");
        } else {
            c.setBackground(box(0xFF0E1822, 12, 0xFF22384A, 1f));
            c.setAlpha(0.45f);
            marks[i].setText("");
        }
        if (i < 5 && arrows[i] != null) {
            ((TextView) arrows[i]).setTextColor(state == 2 ? LIME : 0xFF2B4A5A);
        }
    }

    private void fadeOut() {
        root.animate().alpha(0f).setDuration(400).withEndAction(new Runnable() {
            @Override
            public void run() {
                root.setVisibility(View.GONE);
                current = 0;
            }
        }).start();
    }
}
