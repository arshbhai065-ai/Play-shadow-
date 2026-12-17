package com.bkuzn.game.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.content.Intent;
import android.net.Uri;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.shadow.play.R;
import java.util.Locale;

// Brevo main menu (/menu, HUD Menu button).
// Dark 3x3 card grid: Character, Navigator, Inventory / Tablet, Faction, Family / Report, Red Report, Settings.
// Every card sends an existing server command or opens an existing native screen,
// so nothing new is needed in the gamemode.
public class HubGui {
    public interface Actions {
        void send(String cmd);
        void openTablet(int category);
        void openReport();
        void openReportTab(boolean help);
        void openTabletHome();
    }

    // Brand green: title bar, "GAME MENU" label and money. Change here to recolour them all.
    private static final int GREEN = 0xFF6FE02E;

    private static final int PANEL = 0xFF0F131A;
    private static final int TEXT_DIM = 0xFF8FA0B8;

    private final View hudRoot;
    private final Actions actions;
    private final Context ctx;
    private final FrameLayout root;
    private TextView profName;
    private TextView profMoney;

    public HubGui(View hudRoot, Actions actions) {
        this.hudRoot = hudRoot;
        this.actions = actions;
        this.ctx = hudRoot.getContext();

        root = new FrameLayout(ctx);
        root.setClickable(true);
        root.setFocusable(true);
        root.setVisibility(View.GONE);
        root.setBackground(grad(GradientDrawable.Orientation.TL_BR, new int[]{0xFF05080B, 0xFF090C11, 0xFF160A0E}, 0, 0, 0));
        build();

        ViewGroup host = (hudRoot.getParent() instanceof ViewGroup) ? (ViewGroup) hudRoot.getParent() : (ViewGroup) hudRoot;
        host.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setElevation(dp(40));
    }

    // ---------------------------------------------------------------- helpers
    private int dp(float v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable grad(GradientDrawable.Orientation o, int[] colors, float radiusDp, int stroke, float strokeDp) {
        GradientDrawable g = new GradientDrawable(o, colors);
        g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0f) g.setStroke(Math.max(1, dp(strokeDp)), stroke);
        return g;
    }

    private GradientDrawable solid(int color, float radiusDp, int stroke, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0f) g.setStroke(Math.max(1, dp(strokeDp)), stroke);
        return g;
    }

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        t.setSingleLine(true);
        t.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        return t;
    }

    private ImageView icon(int res, int sizeDp, int color) {
        ImageView v = new ImageView(ctx);
        v.setImageResource(res);
        v.setColorFilter(color);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return v;
    }

    // slightly dim a view while it is pressed (cards and buttons)
    private void pressFeedback(final View v) {
        v.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent e) {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) view.setAlpha(0.72f);
                else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) view.setAlpha(1f);
                return false;
            }
        });
    }

    // mix 'accent' into the dark panel colour: f = 0 -> panel, 1 -> accent
    private int tint(int accent, float f) {
        int r = (int) (Color.red(PANEL) * (1 - f) + Color.red(accent) * f);
        int g = (int) (Color.green(PANEL) * (1 - f) + Color.green(accent) * f);
        int b = (int) (Color.blue(PANEL) * (1 - f) + Color.blue(accent) * f);
        return Color.rgb(r, g, b);
    }

    private int alpha(int color, int a) {
        return (color & 0x00FFFFFF) | (a << 24);
    }

    // ---------------------------------------------------------------- build
    private void build() {
        LinearLayout page = new LinearLayout(ctx);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(10), dp(16), dp(10));
        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        page.addView(buildTopBar(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));

        View line = new View(ctx);
        line.setBackgroundColor(0x1FFFFFFF);
        LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
        ll.topMargin = dp(8);
        page.addView(line, ll);

        // row 1
        LinearLayout r1 = row();
        r1.addView(card("Character", "Stats & Licenses", R.drawable.sp_ic_person, "@0", 0xFF4F8DF7), cellParams(0));
        r1.addView(card("Navigator", "GPS Waypoints", R.drawable.sp_hub_pin, "/spnav", 0xFF2FD070), cellParams(10));
        r1.addView(card("Inventory", "Weapons & Items", R.drawable.sp_hub_bag, "/inv", 0xFFF5B82E), cellParams(10));
        page.addView(r1, rowParams());

        // row 2
        LinearLayout r2 = row();
        r2.addView(card("Tablet", "Phone, Bank & Car", R.drawable.sp_hub_tablet, "!tablet", 0xFF2BB8D6), cellParams(0));
        r2.addView(card("Faction", "Roster & Duty", R.drawable.sp_hub_shield, "/spui organization", 0xFFA06BF0), cellParams(10));
        r2.addView(card("Family", "Syndicate & Clan", R.drawable.sp_ic_group, "/spui family", 0xFFE0609E), cellParams(10));
        page.addView(r2, rowParams());

        // row 3
        LinearLayout r3 = row();
        r3.addView(card("Report", "Ask Staff / Help", R.drawable.sp_hub_chat, "!report_help", 0xFF2FC9A8), cellParams(0));
        r3.addView(card("Red Report", "Rule Violation", R.drawable.sp_hub_warning, "!report_rule", 0xFFEF4444), cellParams(10));
        r3.addView(card("Settings", "Graphics & Audio", R.drawable.sp_ic_settings, "/setting", 0xFFB4BCC8), cellParams(10));
        page.addView(r3, rowParams());
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(ctx);
        r.setOrientation(LinearLayout.HORIZONTAL);
        return r;
    }

    private LinearLayout.LayoutParams rowParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        lp.topMargin = dp(8);
        return lp;
    }

    private LinearLayout.LayoutParams cellParams(int leftDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        lp.leftMargin = dp(leftDp);
        return lp;
    }

    private View buildTopBar() {
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        // green accent bar + title
        View accent = new View(ctx);
        accent.setBackground(solid(GREEN, 2, 0, 0));
        bar.addView(accent, new LinearLayout.LayoutParams(dp(4), dp(30)));

        LinearLayout title = new LinearLayout(ctx);
        title.setOrientation(LinearLayout.VERTICAL);
        title.setGravity(Gravity.CENTER_VERTICAL);
        TextView t1 = text("BREVO MOBILE RP", 17f, Color.WHITE, true);
        t1.setLetterSpacing(0.08f);
        title.addView(t1);
        TextView t2 = text("GAME MENU", 9f, GREEN, true);
        t2.setLetterSpacing(0.2f);
        LinearLayout.LayoutParams t2p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        t2p.topMargin = dp(3);
        title.addView(t2, t2p);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
        tp.leftMargin = dp(10);
        bar.addView(title, tp);

        View spacer = new View(ctx);
        bar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        // name + money pill
        LinearLayout prof = new LinearLayout(ctx);
        prof.setOrientation(LinearLayout.HORIZONTAL);
        prof.setGravity(Gravity.CENTER_VERTICAL);
        prof.setPadding(dp(14), 0, dp(14), 0);
        prof.setBackground(solid(0xFF111620, 10, 0xFF232B38, 1));
        profName = text("Player", 12f, Color.WHITE, true);
        prof.addView(profName);
        profMoney = text("$0", 12f, GREEN, true);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mp.leftMargin = dp(12);
        prof.addView(profMoney, mp);
        prof.setClickable(true);
        prof.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                run("@0");
            }
        });
        pressFeedback(prof);
        LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        bar.addView(prof, pl);

        // CLOSE button
        LinearLayout close = new LinearLayout(ctx);
        close.setOrientation(LinearLayout.HORIZONTAL);
        close.setGravity(Gravity.CENTER);
        close.setPadding(dp(16), 0, dp(14), 0);
        close.setBackground(solid(0xFF161B26, 10, 0xFF2A3342, 1));
        close.addView(text("CLOSE", 12f, Color.WHITE, true));
        ImageView x = icon(R.drawable.sp_hub_close, 15, Color.WHITE);
        LinearLayout.LayoutParams xp = new LinearLayout.LayoutParams(dp(15), dp(15));
        xp.leftMargin = dp(6);
        close.addView(x, xp);
        close.setClickable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hide();
            }
        });
        pressFeedback(close);
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        cl.leftMargin = dp(10);
        bar.addView(close, cl);
        return bar;
    }

    private View card(String title, String sub, int iconRes, final String action, int accent) {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.setPadding(dp(14), dp(8), dp(10), dp(8));
        c.setBackground(grad(GradientDrawable.Orientation.TL_BR, new int[]{tint(accent, 0.17f), PANEL}, 14, alpha(accent, 0x4D), 1));

        // icon tile
        FrameLayout tile = new FrameLayout(ctx);
        tile.setBackground(solid(alpha(accent, 0x2E), 11, alpha(accent, 0x66), 1));
        ImageView ic = icon(iconRes, 22, accent);
        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER);
        tile.addView(ic, ip);
        c.addView(tile, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout tx = new LinearLayout(ctx);
        tx.setOrientation(LinearLayout.VERTICAL);
        tx.addView(text(title, 14.5f, Color.WHITE, true));
        TextView d = text(sub, 10f, TEXT_DIM, false);
        LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dl.topMargin = dp(3);
        tx.addView(d, dl);
        LinearLayout.LayoutParams txp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        txp.leftMargin = dp(10);
        c.addView(tx, txp);

        c.setClickable(true);
        c.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                run(action);
            }
        });
        pressFeedback(c);
        return c;
    }

    // ---------------------------------------------------------------- actions
    private void run(String a) {
        hide();
        if (a != null && a.startsWith("http")) {
            try {
                ctx.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(a)));
            } catch (Throwable ignored) {
            }
            return;
        }
        if (a.startsWith("@")) {
            try {
                actions.openTablet(Integer.parseInt(a.substring(1)));
            } catch (NumberFormatException ignored) {
            }
        } else if (a.equals("!tablet")) {
            actions.openTabletHome();
        } else if (a.equals("!report_help")) {
            actions.openReportTab(true);
        } else if (a.equals("!report_rule")) {
            actions.openReportTab(false);
        } else if (a.equals("!report")) {
            actions.openReport();
        } else {
            actions.send(a);
        }
    }

    public boolean isShown() {
        return root.getVisibility() == View.VISIBLE;
    }

    public void toggle() {
        if (isShown()) hide();
        else show();
    }

    private static String money(long v) {
        return String.format(Locale.US, "$%,d", v);
    }

    public void setInfo(String[] f) {
        // f: I|name|level|exp|need|cash|bank|job|faction|phone
        if (f == null || f.length < 2 || profName == null) return;
        profName.setText(f[1]);
        if (f.length > 5 && profMoney != null) {
            try {
                profMoney.setText(money(Long.parseLong(f[5].trim())));
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public void show() {
        actions.send("/spinfo");
        try {
            TextView n = (TextView) hudRoot.findViewById(R.id.hud_player_name);
            if (n != null && n.getText() != null && n.getText().length() > 0) profName.setText(n.getText());
            if (SpUiData.hasData) profMoney.setText(money(SpUiData.money));
        } catch (Throwable ignored) {
        }
        // background HUD (minimap, buttons, money, ...) is switched off while the menu is open
        hudRoot.setVisibility(View.INVISIBLE);
        root.setVisibility(View.VISIBLE);
        root.bringToFront();
    }

    public void hide() {
        root.setVisibility(View.GONE);
        hudRoot.setVisibility(View.VISIBLE);
    }
}
