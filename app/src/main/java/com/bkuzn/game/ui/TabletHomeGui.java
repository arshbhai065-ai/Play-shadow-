package com.bkuzn.game.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// iPad-style tablet home screen: blurred wallpaper, rounded app icons in a 6-column grid,
// translucent dock, home indicator. Opened from the hub's Tablet card.
// Apps either send an existing server command or open one of the native screens.
public class TabletHomeGui {
    public interface Actions {
        void send(String cmd);
        void openTablet(int category);
        void openReport();
    }

    private static final int COLS = 6;

    private final Context ctx;
    private final Actions actions;
    private final FrameLayout root;
    private FrameLayout screen;
    private TextView clock;
    private TextView date;
    private TextView money;
    private FrameLayout overlay;

    public TabletHomeGui(View hudRoot, Actions actions) {
        this.ctx = hudRoot.getContext();
        this.actions = actions;
        root = new FrameLayout(ctx);
        root.setBackgroundColor(0xFF000000);
        root.setClickable(true);
        root.setVisibility(View.GONE);
        build();
        ViewGroup host = (hudRoot.getParent() instanceof ViewGroup) ? (ViewGroup) hudRoot.getParent() : (ViewGroup) hudRoot;
        host.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setElevation(dp(45));
    }

    private int dp(float v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int fill, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(r));
        return g;
    }

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        t.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        return t;
    }

    private Drawable wallpaper() {
        try {
            int id = ctx.getResources().getIdentifier("sp_tablet_wall", "drawable", ctx.getPackageName());
            if (id != 0) {
                Drawable d = ctx.getResources().getDrawable(id);
                if (d instanceof BitmapDrawable) {
                    // centre-crop behaviour
                    ((BitmapDrawable) d).setGravity(Gravity.FILL);
                }
                return d;
            }
        } catch (Throwable ignored) {
        }
        return new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF173A66, 0xFF0B1B38, 0xFF081426});
    }

    private static final class App {
        final String label, glyph, cmd;
        final int c1, c2;

        App(String label, String glyph, int c1, int c2, String cmd) {
            this.label = label;
            this.glyph = glyph;
            this.c1 = c1;
            this.c2 = c2;
            this.cmd = cmd;
        }
    }

    private View icon(final App a, int size) {
        LinearLayout cell = new LinearLayout(ctx);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView tile = new TextView(ctx);
        tile.setText(a.glyph);
        tile.setTextSize(size * 0.42f / 2.2f + 8f);
        tile.setGravity(Gravity.CENTER);
        tile.setTextColor(Color.WHITE);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{a.c1, a.c2});
        g.setCornerRadius(dp(size * 0.23f));
        tile.setBackground(g);
        cell.addView(tile, new LinearLayout.LayoutParams(dp(size), dp(size)));
        if (a.label != null && a.label.length() > 0) {
            TextView l = text(a.label, 12f, Color.WHITE, false);
            l.setShadowLayer(dp(2), 0, dp(1), 0xAA000000);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(5);
            cell.addView(l, lp);
        }
        cell.setClickable(true);
        cell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                run(a.cmd);
            }
        });
        return cell;
    }

    private void build() {
        // iPad bezel
        FrameLayout bezel = new FrameLayout(ctx);
        bezel.setPadding(dp(8), dp(8), dp(8), dp(8));
        root.addView(bezel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        screen = new FrameLayout(ctx);
        screen.setBackground(wallpaper());
        GradientDrawable clip = shape(0xFF000000, 26);
        screen.setBackground(wallpaper());
        screen.setClipToOutline(true);
        screen.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(26));
            }
        });
        bezel.addView(screen, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // dark scrim so icons stay readable
        View scrim = new View(ctx);
        scrim.setBackgroundColor(0x33000000);
        screen.addView(scrim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout page = new LinearLayout(ctx);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(26), dp(10), dp(26), dp(8));
        screen.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // status bar
        FrameLayout bar = new FrameLayout(ctx);
        clock = text("--:--", 13f, Color.WHITE, true);
        bar.addView(clock, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.CENTER_VERTICAL));
        date = text("", 13f, Color.WHITE, true);
        FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.CENTER_VERTICAL);
        dlp.leftMargin = dp(56);
        bar.addView(date, dlp);
        LinearLayout right = new LinearLayout(ctx);
        right.setGravity(Gravity.CENTER_VERTICAL);
        money = text("$0", 13f, 0xFF7CFF9B, true);
        right.addView(money);
        right.addView(text("   ▂▄▆█  🔋", 12f, Color.WHITE, false));
        TextView x = text("✕", 15f, Color.WHITE, true);
        x.setGravity(Gravity.CENTER);
        x.setBackground(shape(0x55000000, 14));
        x.setClickable(true);
        x.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hide();
            }
        });
        LinearLayout.LayoutParams xl = new LinearLayout.LayoutParams(dp(30), dp(28));
        xl.leftMargin = dp(12);
        right.addView(x, xl);
        bar.addView(right, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END | Gravity.CENTER_VERTICAL));
        page.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(30)));

        // app grid
        final String dow = new SimpleDateFormat("EEE d", Locale.US).format(new Date()).toUpperCase(Locale.US);
        App[] apps = {
                new App(dow, "📅", 0xFFFFFFFF, 0xFFE8E8EE, ""),
                new App("Profile", "👤", 0xFF6EA8FF, 0xFF2F6BE0, "/spui stats"),
                new App("Tasks", "✅", 0xFF4CD964, 0xFF1F9E3A, "/quest"),
                new App("Jobs", "💼", 0xFFB07A4A, 0xFF7A4B24, "/spui jobs"),
                new App("Family", "👪", 0xFFFF9F43, 0xFFE06A12, "/spui family"),
                new App("Organization", "🛡", 0xFF9B6BFF, 0xFF5B34C9, "/spui organization"),
                new App("Business", "🏢", 0xFF5AC8FA, 0xFF1E88C7, "/spui business"),
                new App("Bank", "🏦", 0xFF34C7A5, 0xFF108A70, "/spui bank"),
                new App("Vehicles", "🚗", 0xFFFF6B6B, 0xFFD02F3F, "/spui vehicles"),
                new App("Property", "🏠", 0xFFFFD60A, 0xFFE0A100, "/spui property"),
                new App("Ads", "📢", 0xFFFF7AB6, 0xFFD6358A, "@ads"),
                new App("Services", "🚓", 0xFF5E7CE2, 0xFF2D3FA8, "/spui services"),
                new App("Report", "🆘", 0xFFFF5A5F, 0xFFC4202A, "@report"),
                new App("Help", "❓", 0xFF8E8E93, 0xFF555559, "/spui helpinfo"),
                new App("Contacts", "📒", 0xFFBFC3CC, 0xFF7B808C, "/spph open contacts"),
                new App("Messages", "💬", 0xFF4CD964, 0xFF1F9E3A, "/spph open msgs"),
                new App("Jobs", "\uD83D\uDCBC", 0xFF5AC8FA, 0xFF1F7FA8, "/spjob"),
                new App("Quests", "\uD83C\uDFAF", 0xFF8CF03A, 0xFF4FBF1E, "/spquest"),
                new App("Daily", "\uD83C\uDF81", 0xFFF5B82E, 0xFFE08A12, "/spdaily"),
                new App("Market", "\uD83D\uDECD", 0xFFFF9F43, 0xFFE06A12, "/spmarket"),
                new App("Buyers", "\uD83D\uDCB0", 0xFF34C7A5, 0xFF108A70, "/spbuyers"),
                new App("GPS", "\uD83D\uDCCD", 0xFF5AC8FA, 0xFF1E88C7, "/spnav"),
                new App("Auction", "\uD83D\uDCE6", 0xFFB07CFF, 0xFF6A3FD0, "/spauction"),
                new App("Drift", "\uD83C\uDFCE", 0xFFFF6B6B, 0xFFD02F3F, "/spdrift"),
                new App("Government", "\uD83C\uDFDB", 0xFF9B6BFF, 0xFF5B34C9, "/spgov"),
                new App("Driving School", "\uD83D\uDE98", 0xFFFFD60A, 0xFFE0A100, "/spschool"),
                new App("Turf War", "\u2694", 0xFFFF453A, 0xFF9E1B14, "/spwar"),
                new App("Faction", "\uD83C\uDFF4", 0xFF4FC3F7, 0xFF1E7FB3, "/sporg"),
                new App("Locker", "\uD83D\uDD12", 0xFF81C784, 0xFF3F8F46, "/splocker"),
                new App("More", "\u2699", 0xFF8E8E93, 0xFF555559, "/spmore"),
                new App("Taxi", "🚕", 0xFFFFD60A, 0xFFE0A100, "/call 1001"),
                new App("Police 102", "🚨", 0xFF3A7BFF, 0xFF1A3FA8, "/call 102"),
        };
        LinearLayout grid = new LinearLayout(ctx);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setGravity(Gravity.CENTER_HORIZONTAL);
        int rows = (apps.length + COLS - 1) / COLS;
        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < COLS; c++) {
                int i = r * COLS + c;
                FrameLayout slot = new FrameLayout(ctx);
                if (i < apps.length) {
                    View ic = icon(apps[i], 56);
                    slot.addView(ic, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
                }
                row.addView(slot, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }
            grid.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        gp.topMargin = dp(6);
        android.widget.ScrollView gridScroll = new android.widget.ScrollView(ctx);
        gridScroll.setVerticalScrollBarEnabled(false);
        gridScroll.addView(grid, new android.widget.FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(gridScroll, gp);

        // dock
        LinearLayout dock = new LinearLayout(ctx);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(14), dp(6), dp(14), dp(6));
        dock.setBackground(shape(0x66FFFFFF, 26));
        App[] d = {
                new App("", "📞", 0xFF4CD964, 0xFF1F9E3A, "/spph open phone"),
                new App("", "💬", 0xFF5AC8FA, 0xFF1E88C7, "/spph open msgs"),
                new App("", "🗺", 0xFFFF9F43, 0xFFE06A12, "/spnav"),
                new App("", "🎒", 0xFF9B6BFF, 0xFF5B34C9, "/inv"),
                new App("", "👤", 0xFF6EA8FF, 0xFF2F6BE0, "/spui stats"),
                new App("", "❓", 0xFF8E8E93, 0xFF555559, "/spui helpinfo"),
        };
        for (App a : d) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = dp(9);
            lp.rightMargin = dp(9);
            dock.addView(icon(a, 48), lp);
        }
        LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dl.gravity = Gravity.CENTER_HORIZONTAL;
        page.addView(dock, dl);

        // home indicator
        View ind = new View(ctx);
        ind.setBackground(shape(0xDDFFFFFF, 3));
        LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(dp(130), dp(4));
        il.gravity = Gravity.CENTER_HORIZONTAL;
        il.topMargin = dp(8);
        page.addView(ind, il);
    }

    private void run(String a) {
        if (a == null || a.length() == 0) return;
        if (a.equals("@ads")) {
            askAd();
            return;
        }
        hide();
        if (a.equals("@report")) {
            actions.openReport();
        } else if (a.startsWith("@")) {
            try {
                actions.openTablet(Integer.parseInt(a.substring(1)));
            } catch (NumberFormatException ignored) {
            }
        } else {
            actions.send(a);
        }
    }

    private void askAd() {
        if (overlay != null) return;
        overlay = new FrameLayout(ctx);
        overlay.setBackgroundColor(0x99000000);
        overlay.setClickable(true);
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        c.setBackground(shape(0xF0102040, 22));
        c.addView(text("Advertisement", 17f, Color.WHITE, true));
        TextView sub = text("Your ad is shown to everyone in the city.", 12f, 0xFFB4C0D8, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.topMargin = dp(4);
        c.addView(sub, sp);
        final EditText e = new EditText(ctx);
        e.setHint("Enter your ad text");
        e.setHintTextColor(0xFFB4C0D8);
        e.setTextColor(Color.WHITE);
        e.setTextSize(14f);
        e.setSingleLine(true);
        e.setPadding(dp(12), 0, dp(12), 0);
        e.setBackground(shape(0x33000000, 12));
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        ep.topMargin = dp(10);
        c.addView(e, ep);
        LinearLayout r = new LinearLayout(ctx);
        TextView cancel = text("Cancel", 14f, Color.WHITE, true);
        cancel.setGravity(Gravity.CENTER);
        cancel.setBackground(shape(0x33FFFFFF, 14));
        cancel.setClickable(true);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeAd(e);
            }
        });
        r.addView(cancel, new LinearLayout.LayoutParams(0, dp(40), 1f));
        TextView ok = text("Publish", 14f, Color.WHITE, true);
        ok.setGravity(Gravity.CENTER);
        ok.setBackground(shape(0xFF0A84FF, 14));
        ok.setClickable(true);
        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String t = e.getText().toString().trim().replace('|', ' ');
                if (t.length() == 0) return;
                closeAd(e);
                hide();
                actions.send("/ad " + t);
            }
        });
        LinearLayout.LayoutParams okp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        okp.leftMargin = dp(8);
        r.addView(ok, okp);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        rp.topMargin = dp(12);
        c.addView(r, rp);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(340), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        p.topMargin = dp(24);
        overlay.addView(c, p);
        root.addView(overlay, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        e.requestFocus();
        e.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.showSoftInput(e, InputMethodManager.SHOW_IMPLICIT);
                } catch (Throwable ignored) {
                }
            }
        }, 150);
    }

    private void closeAd(View focus) {
        try {
            InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        } catch (Throwable ignored) {
        }
        if (overlay != null) {
            root.removeView(overlay);
            overlay = null;
        }
    }

    public void setInfo(String[] f) {
        if (f == null || f.length < 6) return;
        String st = f.length > 10 ? f[10] : "";
        boolean admin = st.length() > 0 && !st.equals("Player");
        money.setText((admin ? "\u2605 " + st + "   " : "") + "$" + f[5]);
        money.setTextColor(admin ? 0xFFFF8A8A : 0xFF7CFF9B);
    }

    public boolean isShown() {
        return root.getVisibility() == View.VISIBLE;
    }

    public void show() {
        Date now = new Date();
        clock.setText(new SimpleDateFormat("HH:mm", Locale.US).format(now));
        date.setText(new SimpleDateFormat("EEE MMM d", Locale.US).format(now));
        actions.send("/spinfo");
        root.setVisibility(View.VISIBLE);
        root.bringToFront();
    }

    public void hide() {
        if (overlay != null) {
            root.removeView(overlay);
            overlay = null;
        }
        root.setVisibility(View.GONE);
    }
}
