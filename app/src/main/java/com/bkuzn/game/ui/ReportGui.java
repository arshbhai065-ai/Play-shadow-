package com.bkuzn.game.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// "Brevo Mobile RP - Complaints" screen (native). Help / Complaints tabs, filter list on the left,
// "Create complaint" form on the right. A complaint is sent to the administrators through the
// gamemode's existing /report command; the list shows the complaints this device has created.
public class ReportGui {
    public interface Sender {
        void send(String cmd);
    }

    private static final int YELLOW = 0xFFFACC15;
    private static final String[] FILTERS = {"CREATE COMPLAINT", "ALL COMPLAINTS", "NOT REVIEWED", "COMMENT RECEIVED", "REVIEWED", "AGAINST ME", "FROM ME"};

    private final Context ctx;
    private final Sender sender;
    private final FrameLayout root;
    private final SharedPreferences prefs;
    private String name = "Player";
    private String money = "$0";
    private boolean helpTab = false;
    private int filter = 0;
    private String status = "";

    public ReportGui(View hudRoot, Sender sender) {
        this.ctx = hudRoot.getContext();
        this.sender = sender;
        this.prefs = ctx.getSharedPreferences("shadowplay_ui", Context.MODE_PRIVATE);
        root = new FrameLayout(ctx);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF0A0C10, 0xFF0D0F14, 0xFF1A0C10}));
        root.setClickable(true);
        root.setVisibility(View.GONE);
        ViewGroup host = (hudRoot.getParent() instanceof ViewGroup) ? (ViewGroup) hudRoot.getParent() : (ViewGroup) hudRoot;
        host.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setElevation(dp(60));
    }

    private int dp(float v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable box(int color, float r, int stroke, float sw) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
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

    public void setInfo(String[] f) {
        // I|name|level|exp|need|cash|bank|...
        if (f == null || f.length < 6) return;
        name = f[1];
        money = "$" + f[5];
    }

    public void show() {
        show(false);
    }

    // help = true opens the HELP tab (ask staff), false opens COMPLAINTS (rule violation)
    public void show(boolean help) {
        status = "";
        helpTab = help;
        filter = 0;
        build();
        root.setVisibility(View.VISIBLE);
        root.bringToFront();
    }

    public boolean isShown() {
        return root.getVisibility() == View.VISIBLE;
    }

    public void hide() {
        root.setVisibility(View.GONE);
    }

    // ------------------------------------------------------------ build
    private void build() {
        root.removeAllViews();
        LinearLayout page = new LinearLayout(ctx);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(10), dp(16), dp(10));
        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        page.addView(header(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));
        page.addView(line(), lineParams());
        page.addView(tabs(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(34)));
        page.addView(line(), lineParams());

        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.HORIZONTAL);
        if (helpTab) {
            body.addView(helpPanel(), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        } else {
            body.addView(filterColumn(), new LinearLayout.LayoutParams(dp(150), ViewGroup.LayoutParams.MATCH_PARENT));
            LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            pl.leftMargin = dp(10);
            body.addView(filter == 0 ? formPanel() : listPanel(), pl);
        }
        page.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private View line() {
        View v = new View(ctx);
        v.setBackgroundColor(0xFF1B1F27);
        return v;
    }

    private LinearLayout.LayoutParams lineParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lp.topMargin = dp(4);
        lp.bottomMargin = dp(4);
        return lp;
    }

    private View header() {
        LinearLayout h = new LinearLayout(ctx);
        h.setOrientation(LinearLayout.HORIZONTAL);
        h.setGravity(Gravity.CENTER_VERTICAL);

        View bar = new View(ctx);
        bar.setBackgroundColor(0xFFE11D2E);
        h.addView(bar, new LinearLayout.LayoutParams(dp(4), dp(32)));
        LinearLayout tt = new LinearLayout(ctx);
        tt.setOrientation(LinearLayout.VERTICAL);
        tt.addView(text("BREVO MOBILE RP", 17f, Color.WHITE, true));
        tt.addView(text("COMPLAINTS", 10f, 0xFFE11D2E, true));
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tl.leftMargin = dp(8);
        h.addView(tt, tl);

        LinearLayout who = new LinearLayout(ctx);
        who.setOrientation(LinearLayout.HORIZONTAL);
        who.setGravity(Gravity.CENTER_VERTICAL);
        who.setPadding(dp(12), 0, dp(12), 0);
        who.setBackground(box(0xFF11141B, 10, 0xFF232833, 1));
        who.addView(text(name, 12f, Color.WHITE, true));
        TextView m = text(money, 12f, 0xFF22C55E, true);
        LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ml.leftMargin = dp(10);
        who.addView(m, ml);
        h.addView(who, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));

        TextView close = text("CLOSE  ✕", 12f, Color.WHITE, true);
        close.setGravity(Gravity.CENTER);
        close.setPadding(dp(16), 0, dp(16), 0);
        close.setBackground(box(0xFF151922, 10, 0xFF2A303C, 1));
        close.setClickable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hide();
            }
        });
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        cl.leftMargin = dp(10);
        h.addView(close, cl);
        return h;
    }

    private View tabs() {
        LinearLayout t = new LinearLayout(ctx);
        t.setOrientation(LinearLayout.HORIZONTAL);
        t.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = text("←", 15f, Color.WHITE, true);
        back.setGravity(Gravity.CENTER);
        back.setBackground(box(0xFF151922, 16, 0xFF2A303C, 1));
        back.setClickable(true);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hide();
            }
        });
        t.addView(back, new LinearLayout.LayoutParams(dp(32), dp(32)));

        t.addView(tab("HELP", helpTab, true), tabParams());
        t.addView(tab("COMPLAINTS", !helpTab, false), tabParams());

        View sp = new View(ctx);
        t.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));
        t.addView(text("Synced with Brevo Mobile RP", 10.5f, 0xFF8B93A3, false));
        return t;
    }

    private LinearLayout.LayoutParams tabParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(30));
        lp.leftMargin = dp(10);
        return lp;
    }

    private View tab(String label, boolean active, final boolean help) {
        TextView v = text(label, 11.5f, active ? Color.WHITE : 0xFF8B93A3, true);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(16), 0, dp(16), 0);
        v.setBackground(active ? box(0xFF262B36, 10, 0xFF3A404D, 1) : box(0x00000000, 10, 0x00000000, 0));
        v.setClickable(true);
        v.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View x) {
                helpTab = help;
                status = "";
                build();
            }
        });
        return v;
    }

    private View filterColumn() {
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < FILTERS.length; i++) {
            final int idx = i;
            boolean on = i == filter;
            TextView b = text(FILTERS[i], 10.5f, on ? 0xFF111111 : 0xFFD1D5DB, true);
            b.setGravity(Gravity.CENTER);
            b.setBackground(on ? box(YELLOW, 10, YELLOW, 0) : box(0xFF12151C, 10, 0xFF232833, 1));
            b.setClickable(true);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    filter = idx;
                    status = "";
                    build();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            lp.topMargin = dp(5);
            col.addView(b, lp);
        }
        return col;
    }

    private LinearLayout panel() {
        LinearLayout p = new LinearLayout(ctx);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(14), dp(10), dp(14), dp(10));
        p.setBackground(box(0xFF10131A, 16, 0xFF232833, 1));
        return p;
    }

    private EditText field(String hint, boolean multi) {
        EditText e = new EditText(ctx);
        e.setHint(hint);
        e.setHintTextColor(0xFF5B6272);
        e.setTextColor(Color.WHITE);
        e.setTextSize(12.5f);
        e.setBackground(box(0xFF0B0D12, 10, 0xFF1D222C, 1));
        e.setPadding(dp(12), dp(8), dp(12), dp(8));
        e.setInputType(multi ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE) : InputType.TYPE_CLASS_TEXT);
        if (multi) e.setGravity(Gravity.TOP | Gravity.START);
        return e;
    }

    private View formPanel() {
        LinearLayout p = panel();
        LinearLayout top = new LinearLayout(ctx);
        top.setOrientation(LinearLayout.HORIZONTAL);
        TextView t = text("Create complaint", 14f, Color.WHITE, true);
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(text(new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.US).format(new Date()), 11f, 0xFF8B93A3, true));
        p.addView(top);

        ScrollView sv = new ScrollView(ctx);
        LinearLayout f = new LinearLayout(ctx);
        f.setOrientation(LinearLayout.VERTICAL);

        f.addView(label("Description"));
        final EditText desc = field("Describe what happened", true);
        f.addView(desc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(70)));
        f.addView(label("Nickname"));
        final EditText nick = field("Player_Name", false);
        f.addView(nick, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36)));
        f.addView(label("Violated rule points"));
        final EditText pts = field("e.g. 2.1, 3.4", false);
        f.addView(pts, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36)));
        sv.addView(f);
        p.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout bottom = new LinearLayout(ctx);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        final TextView st = text(status, 11.5f, 0xFF4ADE80, true);
        bottom.addView(st, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView create = text("CREATE COMPLAINT", 12f, 0xFF111111, true);
        create.setGravity(Gravity.CENTER);
        create.setPadding(dp(18), 0, dp(18), 0);
        create.setBackground(box(YELLOW, 12, YELLOW, 0));
        create.setClickable(true);
        create.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submit(desc.getText().toString().trim(), nick.getText().toString().trim(), pts.getText().toString().trim(), st);
            }
        });
        bottom.addView(create, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)));
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bl.topMargin = dp(8);
        p.addView(bottom, bl);
        return p;
    }

    private TextView label(String s) {
        TextView t = text(s, 11f, 0xFF8B93A3, true);
        t.setPadding(0, dp(8), 0, dp(3));
        return t;
    }

    private void submit(String desc, String nick, String pts, TextView st) {
        if (desc.length() < 5 || nick.length() < 3) {
            st.setTextColor(0xFFFF7A7A);
            st.setText("Fill in the description and the nickname.");
            return;
        }
        String msg = "COMPLAINT vs " + nick + (pts.length() > 0 ? " [rules " + pts + "]" : "") + ": " + desc.replace('\n', ' ');
        if (msg.length() > 125) msg = msg.substring(0, 125);
        sender.send("/report " + msg);
        // remember it for the "FROM ME" / "ALL" lists
        String old = prefs.getString("complaints", "");
        String entry = new SimpleDateFormat("dd.MM HH:mm", Locale.US).format(new Date()) + "\t" + nick + "\t" + desc.replace('\n', ' ').replace('\t', ' ');
        prefs.edit().putString("complaints", entry + "\n" + old).apply();
        st.setTextColor(0xFF4ADE80);
        st.setText("Complaint sent to the administration.");
    }

    private View listPanel() {
        LinearLayout p = panel();
        p.addView(text(FILTERS[filter].substring(0, 1) + FILTERS[filter].substring(1).toLowerCase(Locale.US), 14f, Color.WHITE, true));
        LinearLayout list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);
        List<String[]> items = new ArrayList<String[]>();
        if (filter == 1 || filter == 6 || filter == 2) {
            String all = prefs.getString("complaints", "");
            for (String l : all.split("\n")) {
                String[] a = l.split("\t");
                if (a.length >= 3) items.add(a);
            }
        }
        if (items.isEmpty()) {
            TextView e = text("No complaints here yet.", 12f, 0xFF8B93A3, false);
            e.setPadding(0, dp(14), 0, 0);
            list.addView(e);
        }
        for (String[] a : items) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp(12), dp(8), dp(12), dp(8));
            row.setBackground(box(0xFF0B0D12, 10, 0xFF1D222C, 1));
            row.addView(text(a[1] + "   •   " + a[0], 12f, Color.WHITE, true));
            TextView d = text(a[2], 11f, 0xFF9CA3AF, false);
            d.setPadding(0, dp(3), 0, 0);
            row.addView(d);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(6);
            list.addView(row, lp);
        }
        ScrollView sv = new ScrollView(ctx);
        sv.addView(list);
        p.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return p;
    }

    private View helpPanel() {
        LinearLayout p = panel();
        p.addView(text("Help", 14f, Color.WHITE, true));
        TextView body = text("Use COMPLAINTS to report a player who broke the server rules: describe what happened, enter the player's nickname and the rule points. "
                + "Administrators receive it immediately.\n\nFor a general question use the button below. "
                + "Please do not send the same complaint twice - wait for an answer.", 12f, 0xFFD1D5DB, false);
        body.setPadding(0, dp(10), 0, dp(14));
        p.addView(body);
        TextView ask = text("ASK AN ADMINISTRATOR", 12f, 0xFF111111, true);
        ask.setGravity(Gravity.CENTER);
        ask.setBackground(box(YELLOW, 12, YELLOW, 0));
        ask.setClickable(true);
        ask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hide();
                sender.send("/report");
            }
        });
        p.addView(ask, new LinearLayout.LayoutParams(dp(220), dp(38)));
        return p;
    }
}
