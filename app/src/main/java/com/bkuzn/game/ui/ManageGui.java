package com.bkuzn.game.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Native management screens for FAMILY (green), FACTION and OCG (purple).
// Server -> launcher hidden chat lines (see API/player/shadowplay_manage.inc):
//   [SPUI]MB|kind|org|rankName|rank|maxRank|boss|mask|notif|members|cap|online|storageOpen|level|cash
//   [SPUI]MN|notice   [SPUI]MM|acc|name|rank|rankName|online|level|warns   [SPUI]MR|rank|name|mask
//   [SPUI]MV|idx|name|loaded   [SPUI]MX|label|value   [SPUI]ME
// Launcher -> server: /spm <kind> <action> [args]
public class ManageGui {
    private static final int RIGHT_RECRUIT = 1, RIGHT_DISMISS = 2, RIGHT_RANKS = 4, RIGHT_STORAGE = 8,
            RIGHT_TRANSPORT = 16, RIGHT_REPRIMAND = 32, RIGHT_TREASURY = 64;

    private static final class Member {
        int acc, rank, online, level, warns;
        String name, rankName;
    }

    private static final class RankInfo {
        int rank, mask;
        String name;
    }

    private static final class Veh {
        int idx, loaded;
        String name;
    }

    private final Context ctx;
    private final View hudRoot;
    private final UiGui.Actions actions;
    private final FrameLayout root;
    private final Handler ui = new Handler(Looper.getMainLooper());

    // data
    private int kind = 1, rank, maxRank = 10, boss, mask, notif, members, cap, online, storageOpen, level;
    private String org = "", rankName = "", notice = "";
    private long cash;
    private final List<Member> list = new ArrayList<Member>();
    private final List<RankInfo> ranks = new ArrayList<RankInfo>();
    private final List<Veh> vehs = new ArrayList<Veh>();
    private final List<String[]> extras = new ArrayList<String[]>();

    // ui state
    private boolean open = false;
    private String page = "";
    private int selAcc = -1;
    private String query = "";
    private int rightsRank = 1;
    private int pendMask = -1;
    private LinearLayout rowsBox;
    private FrameLayout rightBox;
    private FrameLayout overlay;

    // theme
    private int cBg1, cBg2, cBg3, cAcc, cAcc2, cPanel, cStroke, cSub, cDanger = 0xFFE5484D, cWarn = 0xFFF5A524;

    public ManageGui(View hudRoot, UiGui.Actions actions) {
        this.ctx = hudRoot.getContext();
        this.hudRoot = hudRoot;
        this.actions = actions;
        root = new FrameLayout(ctx);
        root.setVisibility(View.GONE);
        root.setClickable(true);
        ViewGroup host = (hudRoot.getParent() instanceof ViewGroup) ? (ViewGroup) hudRoot.getParent() : (ViewGroup) hudRoot;
        host.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setElevation(dp(54));
    }

    public boolean isOpen() {
        return open;
    }

    // ------------------------------------------------------------ helpers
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

    private GradientDrawable grad(int a, int b, float r, int stroke, float sw) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{a, b});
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

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private LinearLayout.LayoutParams lpw(float weight) {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
    }

    private static int num(String s, int d) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return d;
        }
    }

    private static String money(long v) {
        return "$" + String.format(Locale.US, "%,d", v);
    }

    private void cmd(String c) {
        actions.send("/spm " + kind + " " + c);
    }

    private boolean can(int bit) {
        return boss == 1 || (mask & bit) != 0;
    }

    private void setTheme() {
        if (kind == 1) {
            cBg1 = 0xFF04140A;
            cBg2 = 0xFF0A2412;
            cBg3 = 0xFF051009;
            cAcc = 0xFF3DDC4F;
            cAcc2 = 0xFF138A2E;
            cPanel = 0xCC0B1A12;
            cStroke = 0xFF1D3B27;
            cSub = 0xFF9FB3A5;
        } else {
            cBg1 = 0xFF0A0420;
            cBg2 = 0xFF1B0A45;
            cBg3 = 0xFF0C0524;
            cAcc = 0xFF8B4DFF;
            cAcc2 = 0xFF5B21D6;
            cPanel = 0xCC120A2E;
            cStroke = 0xFF3B1F7A;
            cSub = 0xFFA89CC8;
        }
    }

    // ------------------------------------------------------------ protocol
    public void handle(final String[] f) {
        root.post(new Runnable() {
            @Override
            public void run() {
                parse(f);
            }
        });
    }

    private void parse(String[] f) {
        String k = f[0];
        if (k.equals("MB")) {
            if (f.length < 15) return;
            list.clear();
            ranks.clear();
            vehs.clear();
            extras.clear();
            notice = "";
            kind = num(f[1], 1);
            org = f[2];
            rankName = f[3];
            rank = num(f[4], 1);
            maxRank = num(f[5], 10);
            boss = num(f[6], 0);
            mask = num(f[7], 0);
            notif = num(f[8], 0);
            members = num(f[9], 0);
            cap = num(f[10], 0);
            online = num(f[11], 0);
            storageOpen = num(f[12], 1);
            level = num(f[13], 1);
            try {
                cash = Long.parseLong(f[14].trim());
            } catch (Exception e) {
                cash = 0;
            }
        } else if (k.equals("MN")) {
            notice = f.length > 1 ? f[1] : "";
        } else if (k.equals("MM")) {
            if (f.length < 8) return;
            Member m = new Member();
            m.acc = num(f[1], 0);
            m.name = f[2].replace('_', ' ');
            m.rank = num(f[3], 1);
            m.rankName = f[4];
            m.online = num(f[5], 0);
            m.level = num(f[6], 1);
            m.warns = num(f[7], 0);
            list.add(m);
        } else if (k.equals("MR")) {
            if (f.length < 4) return;
            RankInfo r = new RankInfo();
            r.rank = num(f[1], 1);
            r.name = f[2];
            r.mask = num(f[3], 0);
            ranks.add(r);
        } else if (k.equals("MV")) {
            if (f.length < 4) return;
            Veh v = new Veh();
            v.idx = num(f[1], 0);
            v.name = f[2];
            v.loaded = num(f[3], 0);
            vehs.add(v);
        } else if (k.equals("MX")) {
            if (f.length >= 3) extras.add(new String[]{f[1], f[2]});
        } else if (k.equals("ME")) {
            render();
        }
    }

    public void close(boolean notifyServer) {
        open = false;
        root.setVisibility(View.GONE);
        hudRoot.setVisibility(View.VISIBLE);
        hideIme();
        if (notifyServer) actions.send("/spclose");
    }

    private void hideIme() {
        try {
            InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(root.getWindowToken(), 0);
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------ pages
    private String[][] nav() {
        if (kind == 1) {
            return new String[][]{{"home", "Home", "🏠"}, {"members", "Members", "👥"}, {"ranks", "Ranks", "🏅"},
                    {"treasury", "Treasury", "🏛"}, {"garage", "Garage", "🚗"}, {"settings", "Settings", "⚙"}};
        }
        if (kind == 3) {
            return new String[][]{{"members", "Members", "👥"}, {"storage", "Storage", "📦"}, {"info", "OCG Info", "ℹ"}, {"ranks", "Ranks", "🏅"}};
        }
        return new String[][]{{"members", "Members", "👥"}, {"info", "Faction Info", "ℹ"}, {"ranks", "Ranks", "🏅"}};
    }

    private void go(String p) {
        page = p;
        selAcc = -1;
        pendMask = -1;
        render();
    }

    private void render() {
        setTheme();
        boolean valid = false;
        for (String[] n : nav()) if (n[0].equals(page)) valid = true;
        if (!valid) page = nav()[0][0];
        if (rightsRank < 1 || rightsRank > maxRank) rightsRank = 1;
        if (pendMask < 0) {
            pendMask = 0;
            for (RankInfo r : ranks) if (r.rank == rightsRank) pendMask = r.mask;
        }

        root.removeAllViews();
        overlay = null;
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{cBg1, cBg2, cBg3}));

        LinearLayout pageV = new LinearLayout(ctx);
        pageV.setOrientation(LinearLayout.VERTICAL);
        pageV.setPadding(dp(14), dp(8), dp(14), dp(8));
        root.addView(pageV, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        pageV.addView(topBar(), lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(50)));

        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        bl.topMargin = dp(8);
        pageV.addView(body, bl);

        body.addView(sidebar(), lp(dp(150), ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout content = new FrameLayout(ctx);
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        cl.leftMargin = dp(8);
        body.addView(content, cl);
        content.addView(pageContent(), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        if (kind != 1 && (page.equals("members") || page.equals("info") || page.equals("storage"))) {
            rightBox = new FrameLayout(ctx);
            LinearLayout.LayoutParams rl = lp(dp(205), ViewGroup.LayoutParams.MATCH_PARENT);
            rl.leftMargin = dp(8);
            body.addView(rightBox, rl);
            fillRight();
        } else {
            rightBox = null;
        }

        open = true;
        hudRoot.setVisibility(View.INVISIBLE);
        root.setVisibility(View.VISIBLE);
        root.bringToFront();
    }

    // ------------------------------------------------------------ chrome
    private View topBar() {
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        if (kind != 1) {
            TextView back = text("‹", 24f, Color.WHITE, true);
            back.setGravity(Gravity.CENTER);
            back.setBackground(box(cPanel, 24, cAcc, 1.5f));
            back.setOnClickListener(v -> {
                close(true);
                actions.openHub();
            });
            bar.addView(back, lp(dp(42), dp(42)));
        }

        LinearLayout t = new LinearLayout(ctx);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(dp(10), 0, 0, 0);
        if (kind == 1) {
            LinearLayout l1 = new LinearLayout(ctx);
            l1.addView(text("BREVO ", 18f, Color.WHITE, true));
            l1.addView(text("RP", 18f, cAcc, true));
            t.addView(l1);
            t.addView(text("FAMILY SYSTEM", 10f, cSub, false));
        } else {
            TextView title = text(kind == 3 ? "OCG Menu" : "Faction Menu", 20f, Color.WHITE, true);
            title.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD_ITALIC));
            t.addView(title);
            t.addView(text(kind == 3 ? "Manage your organization" : "Manage your faction members and more", 10f, cSub, false));
        }
        bar.addView(t, lpw(1f));

        if (kind != 1) {
            LinearLayout pill = new LinearLayout(ctx);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setPadding(dp(14), 0, dp(14), 0);
            pill.setBackground(box(cPanel, 22, cStroke, 1));
            pill.addView(text("👑", 18f, cAcc, false));
            LinearLayout pt = new LinearLayout(ctx);
            pt.setOrientation(LinearLayout.VERTICAL);
            pt.setPadding(dp(8), 0, 0, 0);
            pt.addView(text(org, 12.5f, Color.WHITE, true));
            pt.addView(text("Rank: " + rank + " (" + rankName + ")", 10.5f, cAcc, true));
            pill.addView(pt);
            bar.addView(pill, lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42)));

            FrameLayout bell = new FrameLayout(ctx);
            TextView bi = text("🔔", 17f, Color.WHITE, false);
            bi.setGravity(Gravity.CENTER);
            bi.setBackground(box(cPanel, 24, cStroke, 1));
            bell.addView(bi, new FrameLayout.LayoutParams(dp(42), dp(42)));
            if (notif > 0) {
                TextView badge = text(String.valueOf(notif), 9f, Color.WHITE, true);
                badge.setGravity(Gravity.CENTER);
                badge.setBackground(box(cDanger, 9, 0, 0));
                FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(dp(16), dp(16));
                bp.gravity = Gravity.END | Gravity.TOP;
                bell.addView(badge, bp);
            }
            bell.setOnClickListener(v -> showNotice());
            LinearLayout.LayoutParams bll = lp(dp(42), dp(42));
            bll.leftMargin = dp(10);
            bar.addView(bell, bll);
        } else {
            LinearLayout pill = new LinearLayout(ctx);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setPadding(dp(14), 0, dp(14), 0);
            pill.setBackground(box(cPanel, 22, cStroke, 1));
            pill.addView(text("💵 ", 15f, cAcc, false));
            pill.addView(text(money(cash), 13.5f, Color.WHITE, true));
            bar.addView(pill, lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)));
            LinearLayout lv = new LinearLayout(ctx);
            lv.setGravity(Gravity.CENTER_VERTICAL);
            lv.setPadding(dp(14), 0, dp(14), 0);
            lv.setBackground(box(cPanel, 22, cStroke, 1));
            lv.addView(text("⭐ ", 15f, 0xFFFFC53D, false));
            lv.addView(text("Level " + level, 13.5f, Color.WHITE, true));
            LinearLayout.LayoutParams ll = lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
            ll.leftMargin = dp(8);
            bar.addView(lv, ll);
        }

        TextView x = text("✕", 17f, Color.WHITE, true);
        x.setGravity(Gravity.CENTER);
        x.setBackground(box(cPanel, 24, cStroke, 1));
        x.setOnClickListener(v -> close(true));
        LinearLayout.LayoutParams xl = lp(dp(42), dp(42));
        xl.leftMargin = dp(10);
        bar.addView(x, xl);
        return bar;
    }

    private View sidebar() {
        LinearLayout side = new LinearLayout(ctx);
        side.setOrientation(LinearLayout.VERTICAL);
        side.setPadding(dp(8), dp(10), dp(8), dp(8));
        side.setBackground(box(cPanel, 16, cStroke, 1));

        // emblem
        String ini = "";
        for (String w : org.split(" ")) if (w.length() > 0 && ini.length() < 3 && Character.isLetter(w.charAt(0))) ini += Character.toUpperCase(w.charAt(0));
        if (ini.length() == 0) ini = "BR";
        TextView em = text(ini, ini.length() > 2 ? 15f : 19f, Color.WHITE, true);
        em.setGravity(Gravity.CENTER);
        GradientDrawable eg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{cAcc2, cAcc});
        eg.setShape(GradientDrawable.OVAL);
        eg.setStroke(dp(2), 0xFFFFFFFF);
        em.setBackground(eg);
        LinearLayout.LayoutParams el = lp(dp(64), dp(64));
        el.gravity = Gravity.CENTER_HORIZONTAL;
        side.addView(em, el);
        TextView nm = text(org, 11.5f, Color.WHITE, true);
        nm.setGravity(Gravity.CENTER);
        nm.setPadding(0, dp(6), 0, dp(8));
        side.addView(nm, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sv = new ScrollView(ctx);
        LinearLayout items = new LinearLayout(ctx);
        items.setOrientation(LinearLayout.VERTICAL);
        sv.addView(items);
        side.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        for (final String[] n : nav()) {
            boolean sel = n[0].equals(page);
            TextView b = text(n[2] + "  " + n[1], 12f, Color.WHITE, sel);
            b.setGravity(Gravity.CENTER_VERTICAL);
            b.setPadding(dp(10), 0, dp(6), 0);
            b.setBackground(sel ? grad(cAcc2, cAcc, 12, cAcc, 1) : box(0x33FFFFFF, 12, 0, 0));
            b.setOnClickListener(v -> go(n[0]));
            LinearLayout.LayoutParams bl = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
            bl.topMargin = dp(5);
            items.addView(b, bl);
        }
        return side;
    }

    // ------------------------------------------------------------ page switch
    private View pageContent() {
        if (page.equals("home")) return pageHome();
        if (page.equals("members")) return pageMembers();
        if (page.equals("ranks")) return pageRanks();
        if (page.equals("treasury")) return pageTreasury();
        if (page.equals("garage")) return pageGarage();
        if (page.equals("settings")) return pageSettings();
        if (page.equals("storage")) return pageStorage();
        return pageInfo();
    }

    private LinearLayout panel() {
        LinearLayout p = new LinearLayout(ctx);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(12), dp(10), dp(12), dp(10));
        p.setBackground(box(cPanel, 16, cStroke, 1));
        return p;
    }

    private View stat(String icon, String label, String value) {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.setPadding(dp(10), dp(8), dp(10), dp(8));
        c.setBackground(box(cPanel, 14, cStroke, 1));
        c.addView(text(icon, 20f, cAcc, false));
        LinearLayout t = new LinearLayout(ctx);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(dp(8), 0, 0, 0);
        t.addView(text(label, 10f, cSub, false));
        t.addView(text(value, 14.5f, Color.WHITE, true));
        c.addView(t);
        return c;
    }

    private TextView button(String label, int fill, int stroke, final Runnable r) {
        TextView b = text(label, 12f, Color.WHITE, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(12), 0, dp(12), 0);
        b.setBackground(box(fill, 12, stroke, stroke == 0 ? 0 : 1));
        b.setOnClickListener(v -> r.run());
        return b;
    }

    private LinearLayout row(View... views) {
        LinearLayout r = new LinearLayout(ctx);
        r.setOrientation(LinearLayout.HORIZONTAL);
        for (View v : views) {
            LinearLayout.LayoutParams l = lpw(1f);
            l.rightMargin = dp(6);
            r.addView(v, l);
        }
        return r;
    }

    // ------------------------------------------------------------ HOME (family)
    private View pageHome() {
        ScrollView sv = new ScrollView(ctx);
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        sv.addView(col);

        LinearLayout hero = new LinearLayout(ctx);
        hero.setOrientation(LinearLayout.HORIZONTAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setPadding(dp(16), dp(12), dp(16), dp(12));
        hero.setBackground(grad(0xFF0C2A16, 0xFF0A1B10, 18, cAcc, 1.5f));
        TextView shield = text("🛡", 44f, cAcc, false);
        hero.addView(shield);
        LinearLayout ht = new LinearLayout(ctx);
        ht.setOrientation(LinearLayout.VERTICAL);
        ht.setPadding(dp(14), 0, dp(10), 0);
        ht.addView(text("YOUR FAMILY", 10f, cAcc, true));
        TextView nm = text(org, 22f, Color.WHITE, true);
        ht.addView(nm);
        ht.addView(text(notice.length() > 0 ? "“" + notice + "”" : "No family notice set", 11.5f, cSub, false));
        ht.addView(text("👥 Members: " + members + (cap > 0 ? " / " + cap : ""), 11f, Color.WHITE, false));
        LinearLayout bar = new LinearLayout(ctx);
        bar.setBackground(box(0xFF14301D, 4, 0, 0));
        View fill = new View(ctx);
        fill.setBackground(box(cAcc, 4, 0, 0));
        float frac = cap > 0 ? Math.min(1f, members / (float) cap) : 0f;
        bar.addView(fill, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, Math.max(0.02f, frac)));
        bar.addView(new View(ctx), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, Math.max(0.01f, 1f - frac)));
        LinearLayout.LayoutParams bp = lp(dp(170), dp(6));
        bp.topMargin = dp(4);
        ht.addView(bar, bp);
        hero.addView(ht, lpw(1f));
        if (boss == 1) hero.addView(button("🔔  Notify Family", 0xFF0E3A1C, cAcc, () -> editNotice()), lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)));
        col.addView(hero);

        LinearLayout stats = new LinearLayout(ctx);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        String treasury = "-";
        String lvl = String.valueOf(level);
        for (String[] x : extras) {
            if (x[0].equals("Treasury")) treasury = money(num(x[1], 0));
            if (x[0].equals("Family level")) lvl = x[1];
        }
        View[] sv4 = {stat("🔒", "Treasury", treasury), stat("👥", "Members", members + (cap > 0 ? " / " + cap : "")),
                stat("📶", "Online", String.valueOf(online)), stat("🏆", "Family Level", lvl)};
        for (View v : sv4) {
            LinearLayout.LayoutParams l = lpw(1f);
            l.rightMargin = dp(6);
            stats.addView(v, l);
        }
        LinearLayout.LayoutParams sl = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sl.topMargin = dp(8);
        col.addView(stats, sl);

        LinearLayout top = panel();
        top.addView(text("🏆  Top Members", 14f, Color.WHITE, true));
        List<Member> sorted = new ArrayList<Member>(list);
        java.util.Collections.sort(sorted, (a, b) -> b.rank != a.rank ? b.rank - a.rank : b.level - a.level);
        for (int i = 0; i < Math.min(3, sorted.size()); i++) {
            Member m = sorted.get(i);
            LinearLayout r = new LinearLayout(ctx);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(0, dp(6), 0, dp(2));
            r.addView(text(String.valueOf(i + 1), 15f, i == 0 ? 0xFFFFC53D : (i == 1 ? 0xFFC0C8D0 : 0xFFCD7F32), true), lp(dp(26), ViewGroup.LayoutParams.WRAP_CONTENT));
            r.addView(avatar(m, 30), lp(dp(30), dp(30)));
            TextView n = text("  " + m.name, 13f, Color.WHITE, true);
            r.addView(n, lpw(1f));
            r.addView(pill(m.rankName), lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(22)));
            TextView lv = text("   Lv " + m.level, 13f, cAcc, true);
            r.addView(lv);
            top.addView(r);
        }
        LinearLayout.LayoutParams tl = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tl.topMargin = dp(8);
        col.addView(top, tl);
        return sv;
    }

    private View avatar(Member m, int size) {
        String ch = m.name.length() > 0 ? m.name.substring(0, 1).toUpperCase(Locale.US) : "?";
        TextView a = text(ch, size * 0.42f, Color.WHITE, true);
        a.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{cAcc2, cAcc});
        g.setShape(GradientDrawable.OVAL);
        g.setStroke(dp(1.5f), m.online == 1 ? 0xFF3DDC4F : 0xFF5A5A6A);
        a.setBackground(g);
        return a;
    }

    private TextView pill(String s) {
        TextView p = text(s, 10f, Color.WHITE, true);
        p.setGravity(Gravity.CENTER);
        p.setPadding(dp(8), 0, dp(8), 0);
        p.setBackground(box(0x33FFFFFF, 6, 0, 0));
        return p;
    }

    // ------------------------------------------------------------ MEMBERS
    private View pageMembers() {
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);

        // search + total
        LinearLayout sr = new LinearLayout(ctx);
        sr.setGravity(Gravity.CENTER_VERTICAL);
        final EditText search = new EditText(ctx);
        search.setHint("🔍  Search for player…");
        search.setHintTextColor(cSub);
        search.setTextColor(Color.WHITE);
        search.setTextSize(13f);
        search.setSingleLine(true);
        search.setText(query);
        search.setPadding(dp(14), 0, dp(14), 0);
        search.setBackground(box(cPanel, 14, cStroke, 1));
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                query = s.toString();
                fillRows();
            }
        });
        sr.addView(search, new LinearLayout.LayoutParams(0, dp(40), 1f));
        TextView tot = text("👥 Total Members: " + members + (cap > 0 ? " / " + cap : "") + "   🟢 " + online, 11.5f, Color.WHITE, true);
        tot.setPadding(dp(10), 0, 0, 0);
        sr.addView(tot);
        col.addView(sr, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));

        // header
        LinearLayout head = new LinearLayout(ctx);
        head.setPadding(dp(10), dp(8), dp(10), dp(6));
        head.addView(text("#", 10.5f, cSub, true), lp(dp(24), ViewGroup.LayoutParams.WRAP_CONTENT));
        head.addView(text("Player", 10.5f, cSub, true), lpw(2.2f));
        head.addView(text("Rank", 10.5f, cSub, true), lpw(1.6f));
        head.addView(text("Status", 10.5f, cSub, true), lpw(1.1f));
        head.addView(text("Actions", 10.5f, cSub, true), lp(dp(118), ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams hl = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hl.topMargin = dp(6);
        col.addView(head, hl);

        ScrollView sv = new ScrollView(ctx);
        rowsBox = new LinearLayout(ctx);
        rowsBox.setOrientation(LinearLayout.VERTICAL);
        sv.addView(rowsBox);
        sv.setBackground(box(cPanel, 14, cStroke, 1));
        col.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        fillRows();

        if (kind != 1) {
            TextView hint = text("ℹ  Manage ranks, promote/demote members and control your " + (kind == 3 ? "organization." : "faction."), 10.5f, cSub, false);
            hint.setPadding(dp(4), dp(6), 0, 0);
            col.addView(hint);
        }
        return col;
    }

    private void fillRows() {
        if (rowsBox == null) return;
        rowsBox.removeAllViews();
        String q = query.trim().toLowerCase(Locale.US);
        int n = 0;
        for (final Member m : list) {
            if (q.length() > 0 && !(m.name.toLowerCase(Locale.US).contains(q) || m.rankName.toLowerCase(Locale.US).contains(q) || String.valueOf(m.acc).equals(q))) continue;
            n++;
            LinearLayout r = new LinearLayout(ctx);
            r.setOrientation(LinearLayout.HORIZONTAL);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(dp(10), dp(6), dp(8), dp(6));
            r.setBackground(box(m.acc == selAcc ? 0x553A2A7A : 0x00000000, 10, m.acc == selAcc ? cAcc : 0, 1));
            r.addView(text(String.valueOf(n), 12f, cSub, true), lp(dp(24), ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout nm = new LinearLayout(ctx);
            nm.setGravity(Gravity.CENTER_VERTICAL);
            nm.addView(avatar(m, 32), lp(dp(32), dp(32)));
            LinearLayout nt = new LinearLayout(ctx);
            nt.setOrientation(LinearLayout.VERTICAL);
            nt.setPadding(dp(8), 0, 0, 0);
            nt.addView(text(m.name, 12.5f, Color.WHITE, true));
            nt.addView(text("Lv " + m.level + "  ·  Rep " + m.warns + "/3", 9.5f, m.warns > 0 ? cWarn : cSub, false));
            nm.addView(nt);
            r.addView(nm, lpw(2.2f));
            LinearLayout rk = new LinearLayout(ctx);
            rk.setGravity(Gravity.CENTER_VERTICAL);
            rk.addView(text(m.rank >= maxRank ? "👑 " : "⌃ ", 12f, cAcc, true));
            rk.addView(text(m.rankName, 11.5f, m.rank >= maxRank ? cAcc : Color.WHITE, m.rank >= maxRank));
            r.addView(rk, lpw(1.6f));
            TextView st = text("● " + (m.online == 1 ? "Online" : "Offline"), 11f, m.online == 1 ? 0xFF3DDC4F : 0xFF8A8A99, false);
            r.addView(st, lpw(1.1f));

            LinearLayout ac = new LinearLayout(ctx);
            ac.setGravity(Gravity.CENTER_VERTICAL);
            ac.addView(mini("▲", cAcc2, () -> cmd("up " + m.acc)), lp(dp(34), dp(30)));
            ac.addView(mini("▼", 0xFF9A5B12, () -> cmd("down " + m.acc)), lp(dp(34), dp(30)));
            ac.addView(mini("⋮", 0x44FFFFFF, () -> memberSheet(m)), lp(dp(34), dp(30)));
            ((LinearLayout.LayoutParams) ac.getChildAt(1).getLayoutParams()).leftMargin = dp(5);
            ((LinearLayout.LayoutParams) ac.getChildAt(2).getLayoutParams()).leftMargin = dp(5);
            r.addView(ac, lp(dp(118), ViewGroup.LayoutParams.WRAP_CONTENT));
            r.setOnClickListener(v -> {
                selAcc = m.acc;
                fillRows();
                fillRight();
            });
            rowsBox.addView(r);
        }
        if (n == 0) {
            TextView e = text("No members found", 12f, cSub, false);
            e.setPadding(dp(14), dp(14), 0, 0);
            rowsBox.addView(e);
        }
    }

    private TextView mini(String s, int fill, final Runnable r) {
        TextView b = text(s, 12f, Color.WHITE, true);
        b.setGravity(Gravity.CENTER);
        b.setBackground(box(fill, 9, 0, 0));
        b.setOnClickListener(v -> r.run());
        return b;
    }

    private void memberSheet(final Member m) {
        List<String> labels = new ArrayList<String>();
        List<Runnable> acts = new ArrayList<Runnable>();
        labels.add("Give reprimand");
        acts.add(() -> cmd("warn " + m.acc));
        labels.add("Remove reprimand");
        acts.add(() -> cmd("unwarn " + m.acc));
        labels.add("Dismiss from " + (kind == 1 ? "family" : (kind == 3 ? "organization" : "faction")));
        acts.add(() -> confirm("Dismiss " + m.name + "?", () -> cmd("kick " + m.acc)));
        if (boss == 1) {
            labels.add("Transfer leadership");
            acts.add(() -> confirm("Transfer leadership to " + m.name + "? You will drop one rank.", () -> cmd("transfer " + m.acc)));
        }
        sheet(m.name + "  ·  " + m.rankName, labels, acts);
    }

    private void fillRight() {
        if (rightBox == null) return;
        rightBox.removeAllViews();
        LinearLayout p = panel();
        ScrollView sv = new ScrollView(ctx);
        sv.addView(p);
        rightBox.addView(sv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        Member sel = null, leader = null;
        for (Member m : list) {
            if (m.acc == selAcc) sel = m;
            if (leader == null || m.rank > leader.rank) leader = m;
        }
        TextView on = text(org, 14f, Color.WHITE, true);
        on.setGravity(Gravity.CENTER);
        p.addView(on, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        Member show = sel != null ? sel : leader;
        if (show != null) {
            LinearLayout who = new LinearLayout(ctx);
            who.setGravity(Gravity.CENTER_VERTICAL);
            who.setPadding(0, dp(10), 0, dp(6));
            who.addView(avatar(show, 44), lp(dp(44), dp(44)));
            LinearLayout wt = new LinearLayout(ctx);
            wt.setOrientation(LinearLayout.VERTICAL);
            wt.setPadding(dp(8), 0, 0, 0);
            wt.addView(text(sel != null ? show.rankName : "Leader", 10.5f, cAcc, true));
            wt.addView(text(show.name, 13f, Color.WHITE, true));
            wt.addView(text("Lv " + show.level + " · Rep " + show.warns + "/3", 10f, cSub, false));
            who.addView(wt);
            p.addView(who);
        }
        p.addView(stat("👥", "Members", members + (cap > 0 ? " / " + cap : "")), lpTop(6));
        p.addView(stat("🟢", "Online", String.valueOf(online)), lpTop(6));
        for (String[] x : extras) {
            if (x[0].equals("Cash") || x[0].equals("Treasury")) {
                p.addView(stat("💵", kind == 1 ? "Family Cash" : "Cash", money(num(x[1], 0))), lpTop(6));
                break;
            }
        }

        LinearLayout nb = new LinearLayout(ctx);
        nb.setOrientation(LinearLayout.VERTICAL);
        nb.setPadding(dp(10), dp(8), dp(10), dp(8));
        nb.setBackground(box(0x33000000, 12, cStroke, 1));
        nb.addView(text("📣  " + (kind == 1 ? "Family" : (kind == 3 ? "OCG" : "Faction")) + " Notice", 11.5f, cAcc, true));
        TextView nt = text(notice.length() > 0 ? notice : "No notice set.", 10.5f, Color.WHITE, false);
        nt.setPadding(0, dp(4), 0, 0);
        nb.addView(nt);
        if (boss == 1) {
            TextView ed = text("Edit notice", 10.5f, cAcc, true);
            ed.setPadding(0, dp(6), 0, 0);
            ed.setOnClickListener(v -> editNotice());
            nb.addView(ed);
        }
        p.addView(nb, lpTop(8));

        if (can(RIGHT_RECRUIT)) {
            TextView inv = button("＋  Invite Player", cAcc2, cAcc, () -> askText("Invite player", "Player ID", true, 4, t -> cmd("invite " + t)));
            LinearLayout.LayoutParams il = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
            il.topMargin = dp(8);
            p.addView(inv, il);
        }
    }

    private LinearLayout.LayoutParams lpTop(int top) {
        LinearLayout.LayoutParams l = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        l.topMargin = dp(top);
        return l;
    }

    // ------------------------------------------------------------ RANKS / RIGHTS
    private String[][] rightsList() {
        if (kind == 1) {
            return new String[][]{{"1", "Recruitment", "Ability to invite family members", "👥"}, {"2", "Dismissal", "Ability to remove family members", "🚪"},
                    {"4", "Ranks", "Ability to promote/demote members", "🏅"}, {"64", "Treasury", "Manage funds and open/close the safe", "🏛"},
                    {"16", "Transport", "Ability to load/respawn family vehicles", "🚗"}, {"32", "Reprimands", "Authority to issue reprimands", "⚠"}};
        }
        if (kind == 3) {
            return new String[][]{{"1", "Recruitment", "Ability to recruit into the organization", "👥"}, {"2", "Dismissal", "Ability to dismiss members", "🚪"},
                    {"4", "Ranks", "Ability to promote/demote members", "🏅"}, {"8", "Warehouse", "Ability to open/close the warehouse", "📦"},
                    {"32", "Reprimands", "Ability to issue/remove reprimands", "⚠"}};
        }
        return new String[][]{{"1", "Recruitment", "Ability to recruit into the faction", "👥"}, {"2", "Dismissal", "Ability to dismiss faction members", "🚪"},
                {"4", "Ranks", "Ability to promote/demote members", "🏅"}, {"32", "Reprimands", "Ability to issue/remove reprimands", "⚠"}};
    }

    private View pageRanks() {
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);

        HorizontalScrollView hs = new HorizontalScrollView(ctx);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(ctx);
        hs.addView(chips);
        for (final RankInfo r : ranks) {
            boolean sel = r.rank == rightsRank;
            TextView c = text(r.rank + " · " + r.name, 11f, Color.WHITE, sel);
            c.setGravity(Gravity.CENTER);
            c.setPadding(dp(12), 0, dp(12), 0);
            c.setBackground(sel ? grad(cAcc2, cAcc, 14, cAcc, 1) : box(cPanel, 14, cStroke, 1));
            c.setOnClickListener(v -> {
                rightsRank = r.rank;
                pendMask = r.mask;
                render();
            });
            LinearLayout.LayoutParams cl = lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32));
            cl.rightMargin = dp(6);
            chips.addView(c, cl);
        }
        col.addView(hs, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(34)));

        LinearLayout p = panel();
        LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        pl.topMargin = dp(8);
        col.addView(p, pl);

        String rn = "Rank " + rightsRank;
        for (RankInfo r : ranks) if (r.rank == rightsRank) rn = r.name;
        LinearLayout hd = new LinearLayout(ctx);
        hd.setGravity(Gravity.CENTER_VERTICAL);
        hd.addView(text("RANK " + rightsRank + "  ·  " + rn.toUpperCase(Locale.US), 15f, Color.WHITE, true), lpw(1f));
        if (kind == 1 && boss == 1) {
            final int rr = rightsRank;
            hd.addView(button("✎ Rename", 0x33FFFFFF, cStroke, () -> askText("Rename rank " + rr, "New rank name", false, 24, t -> cmd("rankname " + rr + " " + t))), lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(30)));
        }
        p.addView(hd);

        boolean leaderRank = rightsRank >= maxRank;
        TextView note = text(leaderRank ? "The leader rank always has every right." : (boss == 1 ? "Tap a switch, then Save Changes." : "Only the leader can edit rights."), 10f, cSub, false);
        note.setPadding(0, dp(2), 0, dp(6));
        p.addView(note);

        ScrollView sv = new ScrollView(ctx);
        LinearLayout grid = new LinearLayout(ctx);
        grid.setOrientation(LinearLayout.VERTICAL);
        sv.addView(grid);
        p.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        String[][] rl = rightsList();
        for (int i = 0; i < rl.length; i += 2) {
            LinearLayout line = new LinearLayout(ctx);
            for (int j = i; j < Math.min(rl.length, i + 2); j++) {
                LinearLayout.LayoutParams l = lpw(1f);
                l.rightMargin = dp(8);
                line.addView(rightRow(rl[j], leaderRank), l);
            }
            grid.addView(line, lpTop(2));
        }

        if (boss == 1 && !leaderRank) {
            TextView save = button("✔  Save Changes", cAcc2, cAcc, () -> saveRights());
            LinearLayout.LayoutParams sl = lp(dp(170), dp(38));
            sl.gravity = Gravity.END;
            sl.topMargin = dp(6);
            p.addView(save, sl);
        }
        return col;
    }

    private View rightRow(final String[] r, final boolean leaderRank) {
        final int bit = num(r[0], 0);
        LinearLayout row = new LinearLayout(ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(8), dp(4), dp(8));
        row.addView(text(r[3], 18f, cAcc, false), lp(dp(30), ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout t = new LinearLayout(ctx);
        t.setOrientation(LinearLayout.VERTICAL);
        t.addView(text(r[1], 12.5f, Color.WHITE, true));
        t.addView(text(r[2], 9.5f, cSub, false));
        row.addView(t, lpw(1f));
        final boolean on = leaderRank || (pendMask & bit) != 0;
        final FrameLayout sw = new FrameLayout(ctx);
        sw.setBackground(box(on ? cAcc : 0xFF2A1A14, 14, 0, 0));
        View knob = new View(ctx);
        knob.setBackground(box(Color.WHITE, 12, 0, 0));
        FrameLayout.LayoutParams kp = new FrameLayout.LayoutParams(dp(22), dp(22));
        kp.gravity = on ? (Gravity.END | Gravity.CENTER_VERTICAL) : (Gravity.START | Gravity.CENTER_VERTICAL);
        kp.leftMargin = dp(3);
        kp.rightMargin = dp(3);
        sw.addView(knob, kp);
        row.addView(sw, lp(dp(50), dp(28)));
        if (boss == 1 && !leaderRank) {
            row.setOnClickListener(v -> {
                pendMask ^= bit;
                render();
            });
        }
        row.setBackground(box(0x00000000, 0, 0, 0));
        return row;
    }

    private void saveRights() {
        int old = 0;
        for (RankInfo r : ranks) if (r.rank == rightsRank) old = r.mask;
        int diff = old ^ pendMask;
        int delay = 0;
        for (final String[] r : rightsList()) {
            final int bit = num(r[0], 0);
            if ((diff & bit) == 0) continue;
            final String c = "perm " + rightsRank + " " + bit + " " + ((pendMask & bit) != 0 ? 1 : 0);
            ui.postDelayed(() -> cmd(c), delay);
            delay += 350;
        }
        if (delay == 0) toast("No changes to save.");
    }

    // ------------------------------------------------------------ TREASURY (family)
    private String extra(String label) {
        for (String[] x : extras) if (x[0].equals(label)) return x[1];
        return "0";
    }

    private View pageTreasury() {
        ScrollView sv = new ScrollView(ctx);
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        sv.addView(col);
        LinearLayout hero = panel();
        hero.setBackground(grad(0xFF0C2A16, 0xFF0A1B10, 18, cAcc, 1.5f));
        hero.addView(text("COMMON FUND", 10f, cAcc, true));
        hero.addView(text(money(num(extra("Treasury"), 0)), 28f, Color.WHITE, true));
        hero.addView(text(storageOpen == 1 ? "● The safe is open" : "● The safe is closed", 11f, storageOpen == 1 ? cAcc : cDanger, true));
        col.addView(hero);

        LinearLayout acts = new LinearLayout(ctx);
        acts.addView(button("⬇  Deposit", cAcc2, cAcc, () -> askText("Deposit money", "Amount", true, 9, t -> cmd("dep " + t))), lpwH(1f, 42));
        if (can(RIGHT_TREASURY)) {
            acts.addView(button("⬆  Withdraw", 0xFF7A4A0A, cWarn, () -> askText("Withdraw money", "Amount", true, 9, t -> cmd("wd " + t))), lpwH(1f, 42));
            acts.addView(button(storageOpen == 1 ? "🔒  Close safe" : "🔓  Open safe", 0x33FFFFFF, cStroke, () -> cmd("whtoggle")), lpwH(1f, 42));
        }
        col.addView(acts, lpTop(8));

        LinearLayout st = new LinearLayout(ctx);
        View[] v = {stat("💊", "Drugs", extra("Drugs") + " g"), stat("💉", "Heroin", extra("Heroin") + " g"), stat("👥", "Online", String.valueOf(online))};
        for (View x : v) {
            LinearLayout.LayoutParams l = lpw(1f);
            l.rightMargin = dp(6);
            st.addView(x, l);
        }
        col.addView(st, lpTop(8));
        return sv;
    }

    private LinearLayout.LayoutParams lpwH(float w, int h) {
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, dp(h), w);
        l.rightMargin = dp(6);
        return l;
    }

    // ------------------------------------------------------------ GARAGE (family)
    private View pageGarage() {
        ScrollView sv = new ScrollView(ctx);
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        sv.addView(col);
        if (vehs.isEmpty()) {
            LinearLayout p = panel();
            p.addView(text("🚗  No family vehicles", 14f, Color.WHITE, true));
            p.addView(text("Vehicles bought for the family will appear here.", 11f, cSub, false));
            col.addView(p);
            return sv;
        }
        for (int i = 0; i < vehs.size(); i += 2) {
            LinearLayout line = new LinearLayout(ctx);
            for (int j = i; j < Math.min(vehs.size(), i + 2); j++) {
                final Veh v = vehs.get(j);
                LinearLayout c = panel();
                c.addView(text("🚗  " + v.name, 13.5f, Color.WHITE, true));
                c.addView(text(v.loaded == 1 ? "● Loaded" : "● Not loaded", 10.5f, v.loaded == 1 ? cAcc : cSub, true));
                LinearLayout b = new LinearLayout(ctx);
                b.setPadding(0, dp(8), 0, 0);
                if (v.loaded == 1) {
                    b.addView(button("📍 Locate", cAcc2, cAcc, () -> cmd("veh " + v.idx + " locate")), lpwH(1f, 32));
                    if (can(RIGHT_TRANSPORT)) {
                        b.addView(button("↻ Respawn", 0xFF7A4A0A, cWarn, () -> confirm("Respawn " + v.name + " for $1000?", () -> cmd("veh " + v.idx + " respawn"))), lpwH(1f, 32));
                        b.addView(button("⏏ Unload", 0xFF5A1A1A, cDanger, () -> confirm("Unload " + v.name + " for $1000?", () -> cmd("veh " + v.idx + " unload"))), lpwH(1f, 32));
                    }
                } else if (can(RIGHT_TRANSPORT)) {
                    b.addView(button("⬆ Load vehicle", cAcc2, cAcc, () -> cmd("veh " + v.idx + " load")), lpwH(1f, 32));
                } else {
                    b.addView(text("Your rank cannot load vehicles", 10f, cSub, false));
                }
                c.addView(b);
                LinearLayout.LayoutParams cl = lpw(1f);
                cl.rightMargin = dp(8);
                line.addView(c, cl);
            }
            col.addView(line, lpTop(i == 0 ? 0 : 8));
        }
        return sv;
    }

    // ------------------------------------------------------------ SETTINGS (family)
    private View pageSettings() {
        ScrollView sv = new ScrollView(ctx);
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        sv.addView(col);
        LinearLayout p = panel();
        col.addView(p);
        p.addView(text("⚙  Family Settings", 14f, Color.WHITE, true));
        TextView sub = text(boss == 1 ? "Leader options" : "Only the leader can change these.", 10.5f, cSub, false);
        sub.setPadding(0, dp(2), 0, dp(6));
        p.addView(sub);
        if (boss == 1) {
            p.addView(settingBtn("📣  Family notice", "Shown to all members at login", () -> editNotice()), lpTop(6));
            p.addView(settingBtn("✎  Rename family", "Change the family name", () -> cmd("dlg name")), lpTop(6));
            p.addView(settingBtn("🎨  Family color", "Choose the family color", () -> cmd("dlg color")), lpTop(6));
            p.addView(settingBtn("🏠  Family house", "Set the family house", () -> cmd("dlg house")), lpTop(6));
            p.addView(settingBtn("⬆  Upgrades", "Capacity, vehicles and more", () -> cmd("dlg upgrade")), lpTop(6));
            p.addView(settingBtn("🏅  Rank names", "Rename ranks in the Ranks tab", () -> go("ranks")), lpTop(6));
        } else {
            p.addView(settingBtn("🚪  Leave family", "Leave this family permanently", () -> confirm("Leave " + org + "?", () -> cmd("leave"))), lpTop(6));
        }
        return sv;
    }

    private View settingBtn(String title, String sub, final Runnable r) {
        LinearLayout b = new LinearLayout(ctx);
        b.setOrientation(LinearLayout.VERTICAL);
        b.setPadding(dp(12), dp(8), dp(12), dp(8));
        b.setBackground(box(0x33000000, 12, cStroke, 1));
        b.addView(text(title, 12.5f, Color.WHITE, true));
        b.addView(text(sub, 10f, cSub, false));
        b.setOnClickListener(v -> r.run());
        return b;
    }

    // ------------------------------------------------------------ STORAGE (OCG)
    private View pageStorage() {
        ScrollView sv = new ScrollView(ctx);
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        sv.addView(col);
        LinearLayout hero = panel();
        hero.addView(text("WAREHOUSE", 10f, cAcc, true));
        hero.addView(text(storageOpen == 1 ? "● Open to members" : "● Closed", 18f, storageOpen == 1 ? cAcc : cDanger, true));
        if (can(RIGHT_STORAGE)) {
            LinearLayout.LayoutParams bl = lp(dp(180), dp(38));
            bl.topMargin = dp(8);
            hero.addView(button(storageOpen == 1 ? "🔒  Close warehouse" : "🔓  Open warehouse", cAcc2, cAcc, () -> cmd("whtoggle")), bl);
        }
        col.addView(hero);
        for (int i = 0; i < extras.size(); i += 2) {
            LinearLayout line = new LinearLayout(ctx);
            for (int j = i; j < Math.min(extras.size(), i + 2); j++) {
                String[] x = extras.get(j);
                String val = x[0].equals("Cash") ? money(num(x[1], 0)) : x[1];
                LinearLayout.LayoutParams l = lpw(1f);
                l.rightMargin = dp(8);
                line.addView(stat(x[0].equals("Cash") ? "💵" : (x[0].equals("Weapons") ? "🔫" : (x[0].equals("Ammo") ? "🔸" : "💊")), x[0], val), l);
            }
            col.addView(line, lpTop(8));
        }
        return sv;
    }

    // ------------------------------------------------------------ INFO (faction / OCG)
    private View pageInfo() {
        ScrollView sv = new ScrollView(ctx);
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        sv.addView(col);
        LinearLayout hero = panel();
        hero.addView(text(kind == 3 ? "ORGANIZATION" : "FACTION", 10f, cAcc, true));
        hero.addView(text(org, 22f, Color.WHITE, true));
        hero.addView(text("Your rank: " + rankName + " (" + rank + "/" + maxRank + ")", 11.5f, cAcc, true));
        col.addView(hero);
        LinearLayout st = new LinearLayout(ctx);
        View[] v = {stat("👥", "Members", String.valueOf(members)), stat("🟢", "Online", String.valueOf(online)), stat("🏅", "Ranks", String.valueOf(maxRank))};
        for (View x : v) {
            LinearLayout.LayoutParams l = lpw(1f);
            l.rightMargin = dp(6);
            st.addView(x, l);
        }
        col.addView(st, lpTop(8));
        LinearLayout nb = panel();
        nb.addView(text("📣  Notice", 12.5f, cAcc, true));
        nb.addView(text(notice.length() > 0 ? notice : "No notice set.", 12f, Color.WHITE, false));
        col.addView(nb, lpTop(8));
        return sv;
    }

    // ------------------------------------------------------------ notice / overlays
    private void showNotice() {
        List<String> l = new ArrayList<String>();
        List<Runnable> a = new ArrayList<Runnable>();
        if (boss == 1) {
            l.add("Edit notice");
            a.add(() -> editNotice());
        }
        sheet(notice.length() > 0 ? notice : "No notice is set.", l, a);
    }

    private void editNotice() {
        final int max = kind == 1 ? 32 : 60;
        askText("Notice for all members (max " + max + ")", "Type the notice", false, max, t -> cmd("notice " + t));
    }

    private void toast(String s) {
        try {
            android.widget.Toast.makeText(ctx, s, android.widget.Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }

    private FrameLayout newOverlay() {
        if (overlay != null) root.removeView(overlay);
        overlay = new FrameLayout(ctx);
        overlay.setBackgroundColor(0xAA000000);
        overlay.setClickable(true);
        overlay.setOnClickListener(v -> hideOverlay());
        root.addView(overlay, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return overlay;
    }

    private void hideOverlay() {
        if (overlay != null) {
            root.removeView(overlay);
            overlay = null;
        }
        hideIme();
    }

    private LinearLayout card(String title) {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        c.setBackground(box(0xFF140D2E, 18, cAcc, 1.5f));
        if (kind == 1) c.setBackground(box(0xFF0B1A12, 18, cAcc, 1.5f));
        c.setClickable(true);
        TextView t = text(title, 14f, Color.WHITE, true);
        t.setPadding(0, 0, 0, dp(8));
        c.addView(t);
        return c;
    }

    private void sheet(String title, List<String> labels, List<Runnable> acts) {
        FrameLayout o = newOverlay();
        LinearLayout c = card(title);
        for (int i = 0; i < labels.size(); i++) {
            final Runnable r = acts.get(i);
            TextView b = button(labels.get(i), 0x33FFFFFF, cStroke, () -> {
                hideOverlay();
                r.run();
            });
            c.addView(b, sized(dp(40)));
        }
        TextView cancel = button("Cancel", 0x22FFFFFF, 0, () -> hideOverlay());
        c.addView(cancel, sized(dp(38)));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(300), ViewGroup.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.CENTER;
        o.addView(c, p);
    }

    private LinearLayout.LayoutParams sized(int h) {
        LinearLayout.LayoutParams l = lp(ViewGroup.LayoutParams.MATCH_PARENT, h);
        l.topMargin = dp(6);
        return l;
    }

    private void confirm(String title, final Runnable yes) {
        FrameLayout o = newOverlay();
        LinearLayout c = card(title);
        LinearLayout r = new LinearLayout(ctx);
        r.addView(button("Cancel", 0x33FFFFFF, cStroke, () -> hideOverlay()), lpwH(1f, 40));
        r.addView(button("Confirm", cAcc2, cAcc, () -> {
            hideOverlay();
            yes.run();
        }), lpwH(1f, 40));
        c.addView(r, lpTop(8));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(300), ViewGroup.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.CENTER;
        o.addView(c, p);
    }

    private interface TextCb {
        void got(String t);
    }

    private void askText(String title, String hint, boolean numeric, int maxLen, final TextCb cb) {
        FrameLayout o = newOverlay();
        LinearLayout c = card(title);
        final EditText e = new EditText(ctx);
        e.setHint(hint);
        e.setHintTextColor(cSub);
        e.setTextColor(Color.WHITE);
        e.setTextSize(14f);
        e.setSingleLine(true);
        e.setPadding(dp(12), 0, dp(12), 0);
        e.setBackground(box(0x33000000, 12, cStroke, 1));
        e.setInputType(numeric ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT);
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLen)});
        c.addView(e, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)));
        LinearLayout r = new LinearLayout(ctx);
        r.addView(button("Cancel", 0x33FFFFFF, cStroke, () -> hideOverlay()), lpwH(1f, 40));
        r.addView(button("OK", cAcc2, cAcc, () -> {
            String t = e.getText().toString().trim();
            if (t.length() == 0) return;
            hideOverlay();
            cb.got(t);
        }), lpwH(1f, 40));
        c.addView(r, lpTop(8));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(320), ViewGroup.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        p.topMargin = dp(24);
        o.addView(c, p);
        e.requestFocus();
        e.postDelayed(() -> {
            try {
                InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.showSoftInput(e, InputMethodManager.SHOW_IMPLICIT);
            } catch (Throwable ignored) {
            }
        }, 150);
    }
}
