package com.bkuzn.game.ui;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.ImageView;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.shadow.play.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Native replica of the gamemode Tablet GUI (shadowplay_interact.inc):
// same panel, categories, tiles, descriptions, commands and colours.
// Tile taps send exactly the commands the TextDraw tablet runs.
public class TabletGui {
    public interface Cmd {
        void send(String cmd);
    }

    private static final int GREEN = 0xFF7ED321;
    private static final int DARK = 0xFF0A101C;
    private static final int CAT_BG = 0xFF16233A;
    private static final int TILE_BG = 0xFF142036;
    private static final int ROW_A = 0xFF1B2A3F;
    private static final int ROW_B = 0xFF142036;
    private static final int CLOSE_BG = 0xFF3A1B24;
    private static final int CLOSE_TXT = 0xFFFFB4B4;
    private static final int GREY = 0xFF8FA0B8;

    private static final String[] CAT = {"Player", "Transport", "Property", "Documents", "Organization", "Jobs", "Finance", "Settings"};
    private static final String[] SUB = {
            "View your information and manage your character.", "Your vehicles, GPS and keys.",
            "Houses, garages and family.", "Passport, licenses and help.",
            "Leaders and organization tools.", "Skills and work information.",
            "Bank, donate and rankings.", "Game and interface settings."};
    private static final String[] LABEL = {
            "Passport", "Personal Info", "Inventory", "Licenses", "Phone", "Actions",
            "My Vehicles", "Park Vehicle", "GPS", "Vehicle Key", "Vehicle Menu", "Messages",
            "My Home", "Go To House", "Go To Garage", "Family", "Family Cars", "Property",
            "Passport", "Licenses", "Medical Card", "Promo Code", "Help", "Quests",
            "Leaders", "Leader Menu", "Organization", "Business", "Achievements", "Events",
            "Skills", "GPS", "Quests", "Actions", "Help", "Taxi Work",
            "Bank", "Donate", "Top Money", "Promo Code", "My Accounts", "Store",
            "Help & Info", "Hide Speed", "Hide HUD", "Phone On/Off", "Voice Volume", "Support"};
    private static final String[] DESC = {
            "Show your passport.", "Your stats and level.", "Open your items.", "View your licenses.", "Contacts and calls.", "Daily actions.",
            "List your cars.", "Park the car.", "Open the map.", "Car key menu.", "Repair, refuel and more.", "Texts and chats.",
            "Open home menu.", "Set GPS to house.", "Set GPS to garage.", "Family menu.", "Family vehicles.", "Houses and apartments.",
            "Show your passport.", "View your licenses.", "Your medical card.", "Enter a code.", "Help and rules.", "Quest list.",
            "Online leaders.", "Organization tools.", "Your faction or OCG.", "Your business.", "Your progress.", "Server events.",
            "Your job skills.", "Set a route.", "Quest list.", "Daily actions.", "Help and rules.", "Start or stop taxi.",
            "Balance and ATMs.", "Donate store.", "Richest players.", "Enter a code.", "Your bank accounts.", "Premium packages.",
            "Guides and info.", "Hide speedometer.", "Hide interface.", "Toggle phone.", "Change volume.", "Ask the staff."};
    private static final String[] CMD = {
            "/spui passport", "/spui stats", "/inv", "/spui licenses", "/spph open phone", "/action",
            "/car", "/park", "/gps", "/key", "/spui vehicles", "/spph open msgs",
            "/home", "/house_go", "/garage_go", "/spui family", "/fcar", "/spui property",
            "/spui passport", "/spui licenses", "/medcard", "/promocode", "/help", "/quest",
            "/leaders", "/lmenu", "/spui organization", "/spui business", "/spui achievements", "/spui events",
            "/spui record", "/gps", "/quest", "/action", "/help", "/taxwork",
            "/spui bank", "/donate", "/topmoney", "/promocode", "/spbank", "/spui store",
            "/spui helpinfo", "/hidespeed", "/hide_hud", "/togphone", "/voice_volume", "/spui support"};

    private final View root;
    private final View panel;
    private final View bankPanel;
    private final View hudRoot;
    private final Cmd cmd;
    private final TextView clock;
    private final TextView title;
    private final TextView sub;
    private final TextView infoName;
    private final TextView infoBody;
    private final TextView bankSub;
    private final LinearLayout[] catRows = new LinearLayout[8];
    private final TextView[] catLabels = new TextView[8];
    private final ImageView[] catIcons = new ImageView[8];
    private final ImageView[] catChevs = new ImageView[8];
    private final LinearLayout[] tileViews = new LinearLayout[6];
    private final TextView[] tileLabels = new TextView[6];
    private final TextView[] tileDescs = new TextView[6];
    private final ImageView[] tileIcons = new ImageView[6];
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int cat = 0;

    private static final int[] CAT_ICON = {
            R.drawable.sp_ic_person, R.drawable.sp_ic_car, R.drawable.sp_ic_home, R.drawable.sp_ic_doc,
            R.drawable.sp_ic_group, R.drawable.sp_ic_work, R.drawable.sp_ic_bank, R.drawable.sp_ic_settings};

    private final Runnable clockTick = new Runnable() {
        @Override
        public void run() {
            if (root.getVisibility() != View.VISIBLE) return;
            updateClock();
            handler.postDelayed(this, 20000L);
        }
    };

    public TabletGui(View hudRoot, Cmd cmd) {
        this.hudRoot = hudRoot;
        this.cmd = cmd;
        this.root = hudRoot.findViewById(R.id.tablet_root);
        this.panel = hudRoot.findViewById(R.id.tablet_panel);
        this.bankPanel = hudRoot.findViewById(R.id.bank_panel);
        this.clock = (TextView) hudRoot.findViewById(R.id.tablet_clock);
        this.title = (TextView) hudRoot.findViewById(R.id.tablet_title);
        this.sub = (TextView) hudRoot.findViewById(R.id.tablet_sub);
        this.infoName = (TextView) hudRoot.findViewById(R.id.tablet_info_name);
        this.infoBody = (TextView) hudRoot.findViewById(R.id.tablet_info_body);
        this.bankSub = (TextView) hudRoot.findViewById(R.id.bank_sub);
        // Rounded tablet frame, header, info card and close button (reference design).
        panel.setBackground(round(0xF4080D18, 0xFF22324D, 18, 2));
        View header = hudRoot.findViewById(R.id.tablet_header);
        if (header != null) header.setBackground(round(0xFF0E1829, 0xFF1C2B45, 12, 1));
        View info = hudRoot.findViewById(R.id.tablet_info);
        if (info != null) info.setBackground(round(0xFF0F1A2E, 0xFF1C2B45, 12, 1));
        bankPanel.setBackground(round(0xEE0A101C, 0xFF22324D, 14, 1));
        buildSidebar(hudRoot);
        buildTiles(hudRoot);
        buildBank(hudRoot);
        View close = hudRoot.findViewById(R.id.tablet_close);
        close.setBackground(round(0xFF16233A, 0xFF2B3E5E, 18, 1));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hide();
            }
        });
    }

    private int dp(float v) {
        return (int) (v * root.getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable round(int fill, int stroke, float radiusDp, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0f) g.setStroke(Math.max(1, dp(strokeDp)), stroke);
        return g;
    }

    private TextView makeText(String text, float sp, int color, boolean bold) {
        TextView t = new TextView(root.getContext());
        t.setText(text);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        t.setIncludeFontPadding(false);
        return t;
    }

    private ImageView makeIcon(int res, int sizeDp, int color) {
        ImageView v = new ImageView(root.getContext());
        v.setImageResource(res);
        v.setColorFilter(color);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return v;
    }

    private int tileIconFor(String label) {
        String l = label.toLowerCase(Locale.US);
        if (l.contains("phone")) return R.drawable.sp_ic_phone;
        if (l.contains("trade")) return R.drawable.sp_ic_swap;
        if (l.contains("passport") || l.contains("licen") || l.contains("medical") || l.contains("promo")
                || l.contains("quest") || l.contains("help")) return R.drawable.sp_ic_doc;
        if (l.contains("vehicle") || l.contains("park") || l.contains("gps") || l.contains("key")) return R.drawable.sp_ic_car;
        if (l.contains("home") || l.contains("house") || l.contains("garage")) return R.drawable.sp_ic_home;
        if (l.contains("family") || l.contains("leader")) return R.drawable.sp_ic_group;
        if (l.contains("inventory") || l.contains("skill") || l.contains("find")) return R.drawable.sp_ic_work;
        if (l.contains("bank") || l.contains("donate") || l.contains("money")) return R.drawable.sp_ic_bank;
        if (l.contains("setting") || l.contains("hide") || l.contains("voice") || l.contains("action")
                || l.contains("fast") || l.contains("menu")) return R.drawable.sp_ic_settings;
        return R.drawable.sp_ic_person;
    }

    private void buildSidebar(View hudRoot) {
        LinearLayout sidebar = (LinearLayout) hudRoot.findViewById(R.id.tablet_sidebar);
        for (int i = 0; i < 8; i++) {
            final int idx = i;
            LinearLayout row = new LinearLayout(root.getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8), 0, dp(6), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
            lp.topMargin = dp(3);
            lp.rightMargin = dp(4);
            row.setLayoutParams(lp);
            row.setClickable(true);
            ImageView icon = makeIcon(CAT_ICON[i], 16, Color.WHITE);
            TextView label = makeText(CAT[i], 11.5f, Color.WHITE, true);
            LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tl.leftMargin = dp(7);
            label.setLayoutParams(tl);
            ImageView chev = makeIcon(R.drawable.sp_ic_chevron, 14, Color.WHITE);
            row.addView(icon);
            row.addView(label);
            row.addView(chev);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cat = idx;
                    refresh();
                }
            });
            sidebar.addView(row);
            catRows[i] = row;
            catLabels[i] = label;
            catIcons[i] = icon;
            catChevs[i] = chev;
        }
    }

    private void buildTiles(View hudRoot) {
        LinearLayout tiles = (LinearLayout) hudRoot.findViewById(R.id.tablet_tiles);
        for (int r = 0; r < 3; r++) {
            LinearLayout row = new LinearLayout(root.getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
            for (int c = 0; c < 2; c++) {
                final int i = r * 2 + c;
                LinearLayout tile = new LinearLayout(root.getContext());
                tile.setOrientation(LinearLayout.HORIZONTAL);
                tile.setGravity(Gravity.CENTER_VERTICAL);
                tile.setBackground(round(0xFF111C30, 0xFF1F3050, 12, 1));
                tile.setPadding(dp(8), dp(4), dp(6), dp(4));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                lp.leftMargin = dp(c == 0 ? 0 : 4);
                lp.rightMargin = dp(c == 0 ? 4 : 0);
                lp.topMargin = dp(r == 0 ? 0 : 4);
                lp.bottomMargin = dp(r == 2 ? 0 : 4);
                tile.setLayoutParams(lp);
                tile.setClickable(true);

                ImageView icon = makeIcon(R.drawable.sp_ic_person, 22, GREEN);
                LinearLayout text = new LinearLayout(root.getContext());
                text.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                tl.leftMargin = dp(8);
                text.setLayoutParams(tl);
                TextView label = makeText("", 12.5f, Color.WHITE, true);
                TextView desc = makeText("", 9.5f, GREY, false);
                desc.setMaxLines(2);
                text.addView(label);
                text.addView(desc);
                ImageView chev = makeIcon(R.drawable.sp_ic_chevron, 14, GREY);
                tile.addView(icon);
                tile.addView(text);
                tile.addView(chev);
                tile.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onTile(i);
                    }
                });
                row.addView(tile);
                tileViews[i] = tile;
                tileLabels[i] = label;
                tileDescs[i] = desc;
                tileIcons[i] = icon;
            }
            tiles.addView(row);
        }
    }

    private void buildBank(View hudRoot) {
        LinearLayout rows = (LinearLayout) hudRoot.findViewById(R.id.bank_rows);
        int[] icons = {R.drawable.sp_ic_bank, R.drawable.sp_ic_car, R.drawable.sp_ic_chevron, R.drawable.sp_ic_settings};
        String[] labels = {"Show Balance", "ATM Locations", "Back", "Close"};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            LinearLayout row = new LinearLayout(root.getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(37));
            lp.topMargin = dp(i == 0 ? 0 : 4);
            row.setLayoutParams(lp);
            row.setClickable(true);
            row.setPadding(dp(8), 0, dp(8), 0);
            int fg = Color.WHITE;
            if (i == 0) {
                row.setBackground(round(GREEN, GREEN, 10, 0));
                fg = DARK;
            } else if (i == 3) {
                row.setBackground(round(CLOSE_BG, 0xFF5A2A38, 10, 1));
                fg = CLOSE_TXT;
            } else {
                row.setBackground(round(TILE_BG, 0xFF1F3050, 10, 1));
            }
            ImageView icon = makeIcon(icons[i], 16, fg);
            TextView label = makeText(labels[i], 12.5f, fg, true);
            LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tl.leftMargin = dp(8);
            label.setLayoutParams(tl);
            ImageView chev = makeIcon(R.drawable.sp_ic_chevron, 14, fg);
            row.addView(icon);
            row.addView(label);
            row.addView(chev);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onBankRow(idx);
                }
            });
            rows.addView(row);
        }
    }

    public boolean isShown() {
        return root != null && root.getVisibility() == View.VISIBLE;
    }

    public void toggle() {
        if (isShown()) hide();
        else show();
    }

    private String[] srvInfo = null;

    public void setInfo(String[] f) {
        // f: I|name|level|exp|need|cash|bank|job|faction|phone
        if (f == null || f.length < 10) return;
        srvInfo = f;
        infoName.setText(f[1]);
        infoBody.setText("Level " + f[2] + "  (" + f[3] + "/" + f[4] + ")\n\nMoney\n$ " + f[5] + "\n\nBank\n$ " + f[6] + "\n\nJob\n" + f[7] + "\n\nFaction\n" + f[8] + "\n\nPhone\n" + f[9] + (f.length > 10 ? "\n\nStatus\n" + f[10] : ""));
    }

    public void show() {
        if (root == null) return;
        cmd.send("/spinfo");
        bankPanel.setVisibility(View.GONE);
        panel.setVisibility(View.VISIBLE);
        root.setVisibility(View.VISIBLE);
        refresh();
        handler.removeCallbacks(clockTick);
        handler.post(clockTick);
    }

    public void openCategory(int c) {
        if (c >= 0 && c < CAT.length) cat = c;
        show();
    }

    public void hide() {
        if (root == null) return;
        root.setVisibility(View.GONE);
        handler.removeCallbacks(clockTick);
    }

    private void updateClock() {
        if (clock != null) {
            clock.setText(new SimpleDateFormat("HH:mm   dd.MM.yyyy", Locale.US).format(new Date()));
        }
    }

    private String moneyText() {
        try {
            TextView b = (TextView) hudRoot.findViewById(R.id.hud_balance_text);
            if (b != null && b.getText() != null && b.getText().length() > 0) return b.getText().toString();
        } catch (Exception ignored) {
        }
        return "0";
    }

    private void refresh() {
        for (int i = 0; i < 8; i++) {
            boolean sel = i == cat;
            catRows[i].setBackground(round(sel ? GREEN : 0xFF111C30, sel ? GREEN : 0xFF1F3050, 12, 1));
            int fg = sel ? DARK : Color.WHITE;
            catLabels[i].setTextColor(fg);
            catIcons[i].setColorFilter(fg);
            catChevs[i].setColorFilter(fg);
        }
        title.setText(CAT[cat] + " Menu");
        sub.setText(SUB[cat]);
        for (int i = 0; i < 6; i++) {
            int idx = cat * 6 + i;
            if (LABEL[idx].isEmpty()) {
                tileViews[i].setVisibility(View.INVISIBLE);
            } else {
                tileViews[i].setVisibility(View.VISIBLE);
                tileLabels[i].setText(LABEL[idx]);
                tileDescs[i].setText(DESC[idx]);
                tileIcons[i].setImageResource(tileIconFor(LABEL[idx]));
            }
        }
        String name = "Player";
        int id = 0;
        try {
            String n = Damp.getNick();
            if (n != null && !n.isEmpty()) name = n;
            id = Damp.GetID();
        } catch (Exception ignored) {
        }
        if (srvInfo != null) { setInfo(srvInfo); updateClock(); return; }
        infoName.setText(name);
        infoBody.setText("ID " + id + "  \u2022 Online\n\nMoney\n$ " + moneyText() + "\n\nBank\n-\n\nJob\n-\n\nFaction\n-\n\nPhone\n-");
        updateClock();
    }

    private void onTile(int i) {
        String c = CMD[cat * 6 + i];
        if (c == null || c.isEmpty()) return;
        if ("#bank".equals(c)) {
            bankSub.setText("Cash $" + moneyText() + "   Bank $-");
            panel.setVisibility(View.GONE);
            bankPanel.setVisibility(View.VISIBLE);
            return;
        }
        hide();
        if ("#pass".equals(c)) {
            int id = 0;
            try {
                id = Damp.GetID();
            } catch (Exception ignored) {
            }
            cmd.send("/pass " + id);
        } else {
            cmd.send(c);
        }
    }

    private void onBankRow(int i) {
        if (i == 0) {
            hide();
            cmd.send("/spui stats");
        } else if (i == 1) {
            hide();
            cmd.send("/gps");
        } else if (i == 2) {
            bankPanel.setVisibility(View.GONE);
            panel.setVisibility(View.VISIBLE);
            refresh();
        } else {
            hide();
        }
    }
}
