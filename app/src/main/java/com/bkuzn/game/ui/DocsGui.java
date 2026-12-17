package com.bkuzn.game.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

// Native documents: Passport booklet (paper pages, photo box, stamp) and Driver's licence card.
// Server -> launcher:
//   [SPUI]PP|name|age|sex|level|exp|need|status|phone
//   [SPUI]PQ|registration|organization|rank|job|marriage
//   [SPUI]PW|wanted|lawAbiding|skin|id        <- last message, shows the passport
//   [SPUI]PD|name|driving|fly|boat|weapon|accountId|level   (shows the licence card)
public class DocsGui {
    private final Context ctx;
    private final View hudRoot;
    private final UiGui.Actions actions;
    private final FrameLayout root;
    private boolean open;
    private String[] pp = new String[9], pq = new String[6];

    private static final int PAPER1 = 0xFFF3E9DA, PAPER2 = 0xFFE6D6BD, INK = 0xFF2B2A33, LABEL = 0xFF9A7B6A,
            RED = 0xFFC4313F, COVER = 0xFF5A2E22;

    public DocsGui(View hudRoot, UiGui.Actions actions) {
        this.ctx = hudRoot.getContext();
        this.hudRoot = hudRoot;
        this.actions = actions;
        root = new FrameLayout(ctx);
        root.setBackgroundColor(0xCC000000);
        root.setClickable(true);
        root.setVisibility(View.GONE);
        ViewGroup host = (hudRoot.getParent() instanceof ViewGroup) ? (ViewGroup) hudRoot.getParent() : (ViewGroup) hudRoot;
        host.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setElevation(dp(56));
    }

    public boolean isOpen() {
        return open;
    }

    private int dp(float v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }

    private static int num(String s, int d) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return d;
        }
    }

    private static String g(String[] f, int i) {
        return (f != null && i < f.length && f[i] != null) ? f[i] : "";
    }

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
        if (k.equals("PP")) {
            for (int i = 0; i < pp.length; i++) pp[i] = g(f, i + 1);
        } else if (k.equals("PQ")) {
            for (int i = 0; i < pq.length; i++) pq[i] = g(f, i + 1);
        } else if (k.equals("PW")) {
            showPassport(f);
        } else if (k.equals("PD")) {
            showLicense(f);
        } else if (k.equals("PK")) {
            showWorkbook(f);
        }
    }

    public void close(boolean notifyServer) {
        open = false;
        root.setVisibility(View.GONE);
        root.removeAllViews();
        hudRoot.setVisibility(View.VISIBLE);
        if (notifyServer) actions.send("/spclose");
    }

    private FrameLayout shell(View content) {
        root.removeAllViews();
        android.widget.ScrollView sv = new android.widget.ScrollView(ctx);
        sv.setVerticalScrollBarEnabled(false);
        sv.setFillViewport(true);
        FrameLayout wrap = new FrameLayout(ctx);
        wrap.setPadding(dp(14), dp(46), dp(14), dp(10));
        wrap.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        sv.addView(wrap, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(sv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        TextView x = new TextView(ctx);
        x.setText("\u2715");
        x.setTextSize(18f);
        x.setTextColor(Color.WHITE);
        x.setGravity(Gravity.CENTER);
        x.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        GradientDrawable xb = new GradientDrawable();
        xb.setShape(GradientDrawable.OVAL);
        xb.setColor(0xCC000000);
        xb.setStroke(dp(1), 0x66FFFFFF);
        x.setBackground(xb);
        x.setClickable(true);
        x.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                close(true);
            }
        });
        FrameLayout.LayoutParams xp = new FrameLayout.LayoutParams(dp(38), dp(38), Gravity.TOP | Gravity.END);
        xp.topMargin = dp(8);
        xp.rightMargin = dp(12);
        root.addView(x, xp);
        return wrap;
    }

    private void reveal() {
        if (!open) {
            open = true;
            hudRoot.setVisibility(View.GONE);
            root.setVisibility(View.VISIBLE);
            root.bringToFront();
        }
    }

    // ---------------------------------------------------------------- helpers
    private GradientDrawable box(int fill, float r) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(r));
        return d;
    }

    private TextView tv(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        t.setTypeface(Typeface.SERIF, bold ? Typeface.BOLD : Typeface.NORMAL);
        return t;
    }

    private TextView button(String s, int fill, final String cmd) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextSize(13f);
        t.setTextColor(Color.WHITE);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setBackground(box(fill, 14));
        t.setClickable(true);
        t.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (cmd == null) close(true);
                else actions.send(cmd);
            }
        });
        return t;
    }

    private View field(String label, String value, int valueColor) {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.VERTICAL);
        TextView l = tv(label.toUpperCase(Locale.US), 8.5f, LABEL, false);
        c.addView(l);
        TextView v = tv(value.length() == 0 ? "-" : value, 12.5f, valueColor, true);
        v.setSingleLine(true);
        v.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vp.topMargin = dp(1);
        c.addView(v, vp);
        View line = new View(ctx);
        line.setBackgroundColor(0x33000000);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.topMargin = dp(2);
        c.addView(line, lp);
        return c;
    }

    private LinearLayout.LayoutParams weight(int gapDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p.leftMargin = dp(gapDp);
        p.rightMargin = dp(gapDp);
        return p;
    }

    private LinearLayout row2(View a, View b) {
        LinearLayout r = new LinearLayout(ctx);
        r.addView(a, weight(4));
        r.addView(b, weight(4));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(5);
        r.setLayoutParams(p);
        return r;
    }

    private GradientDrawable paper() {
        GradientDrawable p = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{PAPER1, PAPER2});
        p.setCornerRadius(dp(8));
        return p;
    }

    /** Drawn photo placeholder + round red stamp (no third-party artwork). */
    private final class StampView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String text;

        StampView(Context c, String text) {
            super(c);
            this.text = text;
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), r = Math.min(w, h) / 2f - dp(3);
            c.save();
            c.rotate(-12f, w / 2, h / 2);
            p.setColor(0xB0C4313F);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(2));
            c.drawCircle(w / 2, h / 2, r, p);
            c.drawCircle(w / 2, h / 2, r * 0.62f, p);
            p.setStyle(Paint.Style.FILL);
            p.setTextSize(dp(8.5f));
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextAlign(Paint.Align.CENTER);
            Path arc = new Path();
            arc.addArc(new RectF(w / 2 - r * 0.81f, h / 2 - r * 0.81f, w / 2 + r * 0.81f, h / 2 + r * 0.81f), 160f, 220f);
            c.drawTextOnPath(text, arc, 0, 0, p);
            p.setTextSize(dp(20));
            c.drawText("★", w / 2, h / 2 + dp(7), p);
            c.restore();
        }
    }

    private final class PhotoView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean male;

        PhotoView(Context c, boolean male) {
            super(c);
            this.male = male;
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            p.setColor(0xFFD7DCE4);
            c.drawRoundRect(new RectF(0, 0, w, h), dp(4), dp(4), p);
            p.setColor(0xFF9AA3B2);
            c.drawCircle(w / 2, h * 0.38f, w * 0.20f, p);
            RectF body = new RectF(w * 0.18f, h * 0.62f, w * 0.82f, h * 1.05f);
            c.drawRoundRect(body, w * 0.3f, w * 0.3f, p);
            if (!male) {
                p.setColor(0xFF7E8798);
                c.drawArc(new RectF(w * 0.26f, h * 0.14f, w * 0.74f, h * 0.55f), 180f, 180f, true, p);
            }
        }
    }

    // ---------------------------------------------------------------- passport
    private void showPassport(String[] w) {
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);

        FrameLayout cover = new FrameLayout(ctx);
        cover.setBackground(box(COVER, 14));
        cover.setPadding(dp(7), dp(7), dp(7), dp(7));
        LinearLayout book = new LinearLayout(ctx);
        book.setOrientation(LinearLayout.HORIZONTAL);
        cover.addView(book, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String name = pp[0], sex = pp[2], status = pp[6];
        String sur = name, first = "";
        int us = name.indexOf('_');
        if (us > 0) {
            first = name.substring(0, us);
            sur = name.substring(us + 1);
        }
        boolean admin = !status.equals("Player") && status.length() > 0;
        boolean male = !sex.equalsIgnoreCase("Female");

        // left page
        LinearLayout left = new LinearLayout(ctx);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setBackground(paper());
        left.setPadding(dp(14), dp(10), dp(14), dp(10));
        TextView head = tv("CITIZEN PASSPORT", 12f, RED, true);
        head.setGravity(Gravity.CENTER);
        left.addView(head, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout mid = new LinearLayout(ctx);
        PhotoView photo = new PhotoView(ctx, male);
        LinearLayout.LayoutParams ph = new LinearLayout.LayoutParams(dp(88), dp(112));
        ph.topMargin = dp(8);
        mid.addView(photo, ph);
        LinearLayout idf = new LinearLayout(ctx);
        idf.setOrientation(LinearLayout.VERTICAL);
        idf.addView(field("Surname", sur, INK));
        LinearLayout.LayoutParams f2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        f2.topMargin = dp(6);
        idf.addView(field("First name", first, INK), f2);
        idf.addView(row2(field("Gender", sex, INK), field("Age", pp[1], INK)));
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ip.leftMargin = dp(10);
        ip.topMargin = dp(8);
        mid.addView(idf, ip);
        left.addView(mid);
        FrameLayout stampRow = new FrameLayout(ctx);
        stampRow.addView(new StampView(ctx, "BREVO • MOBILE RP"), new FrameLayout.LayoutParams(dp(84), dp(84), Gravity.END));
        TextView sid = tv("ID  " + String.format(Locale.US, "%05d", num(w.length > 4 ? w[4] : "0", 0)), 11f, LABEL, true);
        stampRow.addView(sid, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.BOTTOM));
        left.addView(stampRow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        book.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        View spine = new View(ctx);
        spine.setBackgroundColor(0xFFE3B2A6);
        book.addView(spine, new LinearLayout.LayoutParams(dp(5), ViewGroup.LayoutParams.MATCH_PARENT));

        // right page
        LinearLayout right = new LinearLayout(ctx);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setBackground(paper());
        right.setPadding(dp(14), dp(10), dp(14), dp(10));
        int lvl = num(pp[3], 0), exp = num(pp[4], 0), need = Math.max(1, num(pp[5], 1));
        right.addView(row2(field("Level", String.valueOf(lvl), INK), field("Experience", exp + " / " + need, INK)));
        right.addView(expBar(exp, need));
        right.addView(row2(field("Status", status, admin ? RED : INK), field("Phone", pp[7], INK)));
        right.addView(row2(field("Registration", pq[0], INK), field("Marital status", pq[4], INK)));
        right.addView(row2(field("Organization", pq[1], INK), field("Rank", pq[2], INK)));
        right.addView(row2(field("Workplace", pq[3], INK), field("Wanted level", g(w, 1), num(g(w, 1), 0) > 0 ? RED : INK)));
        right.addView(row2(field("Law-abiding", g(w, 2), INK), field("XP to next level", Math.max(0, need - exp) + " XP", INK)));
        book.addView(right, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        col.addView(cover, new LinearLayout.LayoutParams(Math.min(dp(700), ctx.getResources().getDisplayMetrics().widthPixels - dp(28)), ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(tabs("passport"), tabsLp());
        shell(col);
        reveal();
    }

    private View expBar(int exp, int need) {
        FrameLayout bar = new FrameLayout(ctx);
        bar.setBackground(box(0x22000000, 3));
        View fill = new View(ctx);
        fill.setBackground(box(0xFF3AA76D, 3));
        final int pct = Math.max(0, Math.min(100, exp * 100 / need));
        bar.addView(fill, new FrameLayout.LayoutParams(1, ViewGroup.LayoutParams.MATCH_PARENT));
        final View f = fill;
        bar.post(new Runnable() {
            @Override
            public void run() {
                ViewGroup.LayoutParams lp = f.getLayoutParams();
                lp.width = Math.max(dp(3), f.getParent() == null ? 0 : ((View) f.getParent()).getWidth() * pct / 100);
                f.setLayoutParams(lp);
            }
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
        p.topMargin = dp(4);
        p.leftMargin = dp(4);
        p.rightMargin = dp(4);
        bar.setLayoutParams(p);
        return bar;
    }

    // ---------------------------------------------------------------- driver licence
    private void showLicense(String[] f) {
        String name = g(f, 1);
        boolean drv = num(g(f, 2), 0) > 0, fly = num(g(f, 3), 0) > 0, boat = num(g(f, 4), 0) > 0, weap = num(g(f, 5), 0) > 0;
        int acc = num(g(f, 6), 0), lvl = num(g(f, 7), 0);
        String sur = name, first = "";
        int us = name.indexOf('_');
        if (us > 0) {
            first = name.substring(0, us);
            sur = name.substring(us + 1);
        }
        int availH = ctx.getResources().getDisplayMetrics().heightPixels - dp(150);
        int cardW = Math.min(Math.min(dp(560), ctx.getResources().getDisplayMetrics().widthPixels - dp(28)), (int) (availH * 1.62f));
        cardW = Math.max(cardW, dp(380));

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);

        FrameLayout card = new FrameLayout(ctx);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF173B7A, 0xFF0E2352, 0xFF0A1735});
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(1), 0x66FFFFFF);
        card.setBackground(bg);
        // holographic strip
        View holo = new View(ctx);
        GradientDrawable hg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0x0036E0C0, 0x6636E0C0, 0x663A7BFF, 0x66B36BFF, 0x00B36BFF});
        holo.setBackground(hg);
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(10), Gravity.TOP);
        hp.topMargin = dp(46);
        card.addView(holo, hp);

        LinearLayout inner = new LinearLayout(ctx);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(dp(18), dp(12), dp(18), dp(14));
        card.addView(inner, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout top = new FrameLayout(ctx);
        TextView logo = new TextView(ctx);
        logo.setText("B");
        logo.setTextColor(0xFF35D6B2);
        logo.setTextSize(13f);
        logo.setTypeface(Typeface.DEFAULT, Typeface.BOLD_ITALIC);
        logo.setGravity(Gravity.CENTER);
        GradientDrawable lg = new GradientDrawable();
        lg.setShape(GradientDrawable.OVAL);
        lg.setColor(0xFF7CFFB0);
        logo.setBackground(lg);
        top.addView(logo, new FrameLayout.LayoutParams(dp(30), dp(30), Gravity.START | Gravity.CENTER_VERTICAL));
        TextView t1 = new TextView(ctx);
        t1.setText("DRIVER LICENCE");
        t1.setTextColor(Color.WHITE);
        t1.setTextSize(15f);
        t1.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        FrameLayout.LayoutParams t1p = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.CENTER_VERTICAL);
        t1p.leftMargin = dp(40);
        top.addView(t1, t1p);
        TextView t2 = new TextView(ctx);
        t2.setText("BREVO MOBILE RP");
        t2.setTextColor(0xAAFFFFFF);
        t2.setTextSize(10f);
        top.addView(t2, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END | Gravity.CENTER_VERTICAL));
        inner.addView(top, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(34)));

        LinearLayout body = new LinearLayout(ctx);
        PhotoView photo = new PhotoView(ctx, true);
        LinearLayout.LayoutParams ph = new LinearLayout.LayoutParams(dp(92), dp(116));
        ph.topMargin = dp(22);
        body.addView(photo, ph);
        LinearLayout info = new LinearLayout(ctx);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(16), dp(20), 0, 0);
        info.addView(whiteLine("1. Surname", sur.replace('_', ' ')));
        info.addView(whiteLine("2. Given name", first));
        LinearLayout r = new LinearLayout(ctx);
        r.addView(whiteLine("3. Licence No.", String.format(Locale.US, "SP-%06d", acc)), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        r.addView(whiteLine("4. Level", String.valueOf(lvl)), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        info.addView(r);
        body.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        inner.addView(body);

        LinearLayout chips = new LinearLayout(ctx);
        chips.addView(chip("B", "Cars", drv), cw());
        chips.addView(chip("A", "Aircraft", fly), cw());
        chips.addView(chip("C", "Boats", boat), cw());
        chips.addView(chip("W", "Weapons", weap), cw());
        LinearLayout.LayoutParams chp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chp.topMargin = dp(8);
        inner.addView(chips, chp);
        col.addView(card, new LinearLayout.LayoutParams(cardW, ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(tabs("licenses"), tabsLp());
        shell(col);
        reveal();
    }


    // ---------------------------------------------------------------- bottom tab bar
    private LinearLayout.LayoutParams tabsLp() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(10);
        return p;
    }

    private View tabs(String current) {
        String[][] t = {{"passport", "Passport", "/spui passport"}, {"licenses", "Driver Licence", "/spui licenses"},
                {"workbook", "Employment Record", "/spui workbook"}, {"record", "Shooting Record", "/spui record"}};
        LinearLayout bar = new LinearLayout(ctx);
        bar.setGravity(Gravity.CENTER);
        for (String[] x : t) {
            boolean on = x[0].equals(current);
            TextView b = button(x[1], on ? 0xFF30A06A : 0x55FFFFFF, on ? null : x[2]);
            if (on) b.setOnClickListener(null);
            b.setTextSize(12f);
            b.setPadding(dp(12), 0, dp(12), 0);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
            p.leftMargin = dp(4);
            p.rightMargin = dp(4);
            bar.addView(b, p);
        }
        return bar;
    }

    // ---------------------------------------------------------------- employment record book
    private void showWorkbook(String[] f) {
        String name = g(f, 1), job = g(f, 2), org = g(f, 3), rank = g(f, 4), fam = g(f, 5);
        int lvl = num(g(f, 6), 0), warns = num(g(f, 7), 0), xpLeft = num(g(f, 8), 0);
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout cover = new FrameLayout(ctx);
        cover.setBackground(box(0xFF1C3557, 14));
        cover.setPadding(dp(7), dp(7), dp(7), dp(7));
        LinearLayout book = new LinearLayout(ctx);
        cover.addView(book, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout left = new LinearLayout(ctx);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setGravity(Gravity.CENTER_HORIZONTAL);
        left.setBackground(box(0xFF24456E, 8));
        left.setPadding(dp(14), dp(14), dp(14), dp(14));
        TextView ttl = tv("EMPLOYMENT\nRECORD", 17f, 0xFFE9C46A, true);
        ttl.setGravity(Gravity.CENTER);
        left.addView(ttl);
        PhotoView photo = new PhotoView(ctx, true);
        LinearLayout.LayoutParams pp2 = new LinearLayout.LayoutParams(dp(80), dp(100));
        pp2.topMargin = dp(10);
        left.addView(photo, pp2);
        TextView nm = tv(name.replace('_', ' '), 14f, Color.WHITE, true);
        nm.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        np.topMargin = dp(8);
        left.addView(nm, np);
        TextView lv = tv("Level " + lvl, 11f, 0xFFB9C7DA, false);
        left.addView(lv);
        left.addView(new StampView(ctx, "BREVO \u2022 LABOUR"), new LinearLayout.LayoutParams(dp(72), dp(72)));
        book.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        View sp = new View(ctx);
        sp.setBackgroundColor(0xFF0F2036);
        book.addView(sp, new LinearLayout.LayoutParams(dp(5), ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout right = new LinearLayout(ctx);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setBackground(paper());
        right.setPadding(dp(14), dp(10), dp(14), dp(10));
        right.addView(tv("RECORD OF WORK", 11f, RED, true));
        int n = 1;
        right.addView(entry(n++, "Registered as a citizen", "Level " + lvl + " \u00B7 " + xpLeft + " XP to next level"));
        if (job.length() > 0 && !job.equalsIgnoreCase("none") && !job.equals("-")) right.addView(entry(n++, "Employed: " + job, "Civilian job"));
        else right.addView(entry(n++, "Unemployed", "No civilian job"));
        if (org.length() > 0 && !org.equalsIgnoreCase("none") && !org.equals("-")) right.addView(entry(n++, "Member of " + org, "Rank: " + rank));
        if (!fam.equalsIgnoreCase("none") && fam.length() > 0) right.addView(entry(n++, "Family", fam));
        right.addView(entry(n++, warns > 0 ? "Reprimands: " + warns : "No reprimands", warns > 0 ? "Faction discipline" : "Clean record"));
        book.addView(right, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.4f));

        col.addView(cover, new LinearLayout.LayoutParams(Math.min(dp(700), ctx.getResources().getDisplayMetrics().widthPixels - dp(28)), ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(tabs("workbook"), tabsLp());
        shell(col);
        reveal();
    }

    private View entry(int no, String title, String sub) {
        LinearLayout r = new LinearLayout(ctx);
        r.setGravity(Gravity.CENTER_VERTICAL);
        TextView n = tv(String.valueOf(no), 12f, LABEL, true);
        n.setGravity(Gravity.CENTER);
        r.addView(n, new LinearLayout.LayoutParams(dp(24), ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.VERTICAL);
        c.addView(tv(title, 13f, INK, true));
        c.addView(tv(sub, 10.5f, LABEL, false));
        r.addView(c, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(7);
        r.setLayoutParams(p);
        r.setBackgroundColor(0x00000000);
        return r;
    }

    private LinearLayout.LayoutParams cw() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p.leftMargin = dp(3);
        p.rightMargin = dp(3);
        return p;
    }

    private View chip(String letter, String label, boolean on) {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER);
        c.setPadding(0, dp(5), 0, dp(5));
        c.setBackground(box(on ? 0x3329D977 : 0x33FF4D4D, 12));
        TextView l = new TextView(ctx);
        l.setText(letter + "  " + (on ? "\u2714" : "\u2716"));
        l.setTextSize(15f);
        l.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        l.setTextColor(on ? 0xFF7CFFB0 : 0xFFFF8A8A);
        l.setGravity(Gravity.CENTER);
        TextView t = new TextView(ctx);
        t.setText(label + (on ? "" : " \u00B7 none"));
        t.setTextSize(10f);
        t.setTextColor(0xCCFFFFFF);
        t.setGravity(Gravity.CENTER);
        c.addView(l);
        c.addView(t);
        return c;
    }

    private View whiteLine(String label, String value) {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.VERTICAL);
        TextView l = new TextView(ctx);
        l.setText(label.toUpperCase(Locale.US));
        l.setTextSize(8.5f);
        l.setTextColor(0xAAFFFFFF);
        TextView v = new TextView(ctx);
        v.setText(value);
        v.setTextSize(14f);
        v.setTextColor(Color.WHITE);
        v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        c.addView(l);
        c.addView(v);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.bottomMargin = dp(6);
        c.setLayoutParams(p);
        return c;
    }
}
