package com.bkuzn.game.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.shadow.play.R;
import java.util.ArrayList;
import java.util.List;

// Native screens driven by the gamemode.  The server sends hidden chat lines
// "[SPUI]B|screen|title|sub", "[SPUI]R|label|value", "[SPUI]A|label|cmd|style", "[SPUI]E"
// (see API/player/shadowplay_interact.inc) and this class draws them as real Android views:
//   screen "actions"  -> right-hand action list (player / vehicle / organization tap menus)
//   any other screen  -> centered card with info rows + buttons (passport, licenses, record book...)
// Every button sends its command back to the server as a chat command.
public class UiGui {
    public interface Actions {
        void send(String cmd);
        void openHub();
        void openTablet();
        void setInfo(String[] f);
    }

    private static final int LIME = 0xFF6FE02E;

    private final Context ctx;
    private final Actions actions;
    private final FrameLayout root;
    private String screen = "";
    private String title = "";
    private String sub = "";
    private final List<String[]> rows = new ArrayList<String[]>();
    private final List<String[]> acts = new ArrayList<String[]>();
    private boolean closeSent = false;
    private InventoryGui inventory;
    private ArrestFlowGui arrestFlow;
    private ManageGui manage;
    private PhoneGui phone;
    private DocsGui docs;
    private android.widget.TextView promptView;
    private String promptCmd = "";

    public UiGui(View hudRoot, Actions actions) {
        this.ctx = hudRoot.getContext();
        this.actions = actions;
        try {
            inventory = new InventoryGui(hudRoot, actions);
        } catch (Throwable ignored) {
        }
        try {
            arrestFlow = new ArrestFlowGui(hudRoot);
        } catch (Throwable ignored) {
        }
        try {
            manage = new ManageGui(hudRoot, actions);
        } catch (Throwable ignored) {
        }
        try {
            phone = new PhoneGui(hudRoot, actions);
        } catch (Throwable ignored) {
        }
        try {
            docs = new DocsGui(hudRoot, actions);
        } catch (Throwable ignored) {
        }
        try {
            buildPrompt(hudRoot);
        } catch (Throwable ignored) {
        }
        root = new FrameLayout(ctx);
        root.setVisibility(View.GONE);
        ViewGroup host = (hudRoot.getParent() instanceof ViewGroup) ? (ViewGroup) hudRoot.getParent() : (ViewGroup) hudRoot;
        host.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setElevation(dp(50));
    }

    private int dp(float v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable grad(int[] colors, GradientDrawable.Orientation o, float r, int stroke, float sw) {
        GradientDrawable g = new GradientDrawable(o, colors);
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

    // ------------------------------------------------------------ protocol
    public void handle(final String raw) {
        root.post(new Runnable() {
            @Override
            public void run() {
                parse(raw);
            }
        });
    }

    private void parse(String raw) {
        int i = raw.indexOf("[SPUI]");
        if (i < 0) return;
        String p = raw.substring(i + 6).replaceAll("\\{[0-9A-Fa-f]{6}\\}", "").trim();
        if (p.length() == 0) return;
        String[] f = p.split("\\|", -1);
        String k = f[0];
        if (k.equals("IV") || k.equals("IT") || k.equals("IE")) {
            if (inventory != null) inventory.handle(f);
            return;
        }
        if (k.equals("MB") || k.equals("MN") || k.equals("MM") || k.equals("MR") || k.equals("MV") || k.equals("MX") || k.equals("ME")) {
            if (manage != null) manage.handle(f);
            return;
        }
        if (k.equals("PP") || k.equals("PQ") || k.equals("PW") || k.equals("PD") || k.equals("PK")) {
            if (docs != null) docs.handle(f);
            return;
        }
        if (k.length() >= 2 && k.charAt(0) == 'P' && "PH PC PL PS PE PT PX PTE".indexOf(k) >= 0) {
            if (phone != null) phone.handle(f);
            return;
        }
        if (k.equals("PR")) {
            final String label = f.length > 1 ? f[1] : "";
            final String cmd = f.length > 2 ? f[2] : "";
            if (promptView != null) {
                promptView.post(new Runnable() {
                    @Override
                    public void run() {
                        promptCmd = cmd;
                        if (label.length() == 0) {
                            promptView.setVisibility(View.GONE);
                        } else {
                            promptView.setText(label);
                            promptView.setVisibility(View.VISIBLE);
                        }
                    }
                });
            }
            return;
        }
        if (k.equals("AR")) {
            if (arrestFlow != null) arrestFlow.handle(f);
            return;
        }
        if (k.equals("B")) {
            screen = f.length > 1 ? f[1] : "";
            title = f.length > 2 ? f[2] : "";
            sub = f.length > 3 ? f[3] : "";
            rows.clear();
            acts.clear();
        } else if (k.equals("R")) {
            if (f.length >= 3) rows.add(new String[]{f[1], f[2]});
        } else if (k.equals("A")) {
            if (f.length >= 3) acts.add(new String[]{f[1], f[2], f.length > 3 ? f[3] : "0"});
        } else if (k.equals("E")) {
            render();
        } else if (k.equals("HUB")) {
            hide(false);
            actions.openHub();
        } else if (k.equals("TABLET")) {
            hide(false);
            actions.openTablet();
        } else if (k.equals("X")) {
            if (inventory != null && inventory.isOpen()) inventory.close(false);
            if (manage != null && manage.isOpen()) manage.close(false);
            if (phone != null && phone.isOpen()) phone.close(false);
            if (docs != null && docs.isOpen()) docs.close(false);
            hide(false);
        } else if (k.equals("I")) {
            actions.setInfo(f);
        }
    }

    // ------------------------------------------------------------ render
    private void render() {
        root.removeAllViews();
        root.setBackgroundColor(0);
        root.setClickable(false);
        closeSent = false;
        if (screen.equals("actions")) renderActions();
        else if (screen.equals("bank")) renderBank();
        else if (screen.equals("quests")) renderQuests();
        else if (screen.equals("gps")) renderGps();
        else renderCard();
        root.setVisibility(View.VISIBLE);
        root.bringToFront();
    }

    // ------------------------------------------------------------ shared card chrome
    private LinearLayout panelCard(int widthDp, String ttl, String subtitle) {
        root.setBackgroundColor(0xB0000000);
        root.setClickable(true);
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(12), dp(16), dp(14));
        card.setBackground(grad(new int[]{0xFF0F1A2A, 0xFF080E16}, GradientDrawable.Orientation.TOP_BOTTOM, 18, 0xFF2B3D58, 1.5f));
        card.setClickable(true);
        LinearLayout head = new LinearLayout(ctx);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout tt = new LinearLayout(ctx);
        tt.setOrientation(LinearLayout.VERTICAL);
        tt.addView(text(ttl, 17f, Color.WHITE, true));
        if (subtitle != null && subtitle.length() > 0) {
            LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sl.topMargin = dp(2);
            tt.addView(text(subtitle, 11f, 0xFF8FA0B8, false), sl);
        }
        head.addView(tt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView x = text("✕", 15f, 0xFFFFB4B4, true);
        x.setGravity(Gravity.CENTER);
        x.setBackground(grad(new int[]{0xFF2A1B20, 0xFF2A1B20}, GradientDrawable.Orientation.TOP_BOTTOM, 16, 0xFF5A2B35, 1));
        x.setClickable(true);
        x.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        head.addView(x, new LinearLayout.LayoutParams(dp(32), dp(32)));
        card.addView(head);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(widthDp), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        root.addView(card, lp);
        return card;
    }

    private String rowValue(String label) {
        for (String[] r : rows) if (r[0].equals(label)) return r[1];
        return "-";
    }

    private View tile(String cap, String val, int accent, float big) {
        LinearLayout t = new LinearLayout(ctx);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(dp(12), dp(8), dp(12), dp(8));
        t.setBackground(grad(new int[]{0xFF14223A, 0xFF0E182A}, GradientDrawable.Orientation.TOP_BOTTOM, 12, accent, 1.2f));
        t.addView(text(cap, 9.5f, 0xFF8FA0B8, true));
        LinearLayout.LayoutParams vl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vl.topMargin = dp(2);
        t.addView(text(val, big, Color.WHITE, true), vl);
        return t;
    }

    private View chip(final String label, final String cmd, int style) {
        TextView c = text(label, 11.5f, style == 1 ? 0xFF06140A : Color.WHITE, true);
        c.setGravity(Gravity.CENTER);
        if (style == 1) c.setBackground(grad(new int[]{0xFF8CF03A, 0xFF4FBF1E}, GradientDrawable.Orientation.TOP_BOTTOM, 10, 0xFFB6FF6A, 1));
        else c.setBackground(grad(new int[]{0xFF1B2A3F, 0xFF121C2C}, GradientDrawable.Orientation.TOP_BOTTOM, 10, 0xFF2B3D58, 1));
        c.setClickable(true);
        c.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                press(cmd);
            }
        });
        return c;
    }

    private LinearLayout chipRow(String caption, String prefix) {
        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(text(caption, 10f, 0xFF8FA0B8, true));
        LinearLayout r = new LinearLayout(ctx);
        r.setOrientation(LinearLayout.HORIZONTAL);
        for (String[] a : acts) {
            if (!a[1].startsWith(prefix)) continue;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(34), 1f);
            lp.leftMargin = dp(r.getChildCount() == 0 ? 0 : 6);
            lp.topMargin = dp(4);
            r.addView(chip(a[0].replace("Deposit ", "").replace("Withdraw ", ""), a[1], 1), lp);
        }
        wrap.addView(r);
        return wrap;
    }

    // ------------------------------------------------------------ bank
    private void renderBank() {
        LinearLayout card = panelCard(480, "BANK", sub);
        // credit-card style balance header (same look as the tablet bank)
        LinearLayout cc = new LinearLayout(ctx);
        cc.setOrientation(LinearLayout.VERTICAL);
        cc.setPadding(dp(16), dp(12), dp(16), dp(12));
        cc.setBackground(grad(new int[]{0xFF1FA58A, 0xFF1B4F9C}, GradientDrawable.Orientation.TL_BR, 16, 0xFF5FE0C4, 1.2f));
        LinearLayout top = new LinearLayout(ctx);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(text("BREVO BANK", 10.5f, 0xCCFFFFFF, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(text("\uD83D\uDCB3", 18f, Color.WHITE, false));
        cc.addView(top);
        LinearLayout.LayoutParams bl2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bl2.topMargin = dp(10);
        cc.addView(text("AVAILABLE BALANCE", 9.5f, 0xB0FFFFFF, true), bl2);
        cc.addView(text(rowValue("Main Bank Balance"), 28f, Color.WHITE, true));
        LinearLayout.LayoutParams ccl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ccl.topMargin = dp(10);
        card.addView(cc, ccl);
        LinearLayout tiles = new LinearLayout(ctx);
        tiles.setOrientation(LinearLayout.HORIZONTAL);
        tiles.addView(tile("CASH ON HAND", rowValue("Cash On Hand"), 0xFFF5B82E, 16f), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams t3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        t3.leftMargin = dp(8);
        tiles.addView(tile("DEPOSIT ACCOUNT", rowValue("Deposit Account"), 0xFF6EA8FF, 16f), t3);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tl.topMargin = dp(8);
        card.addView(tiles, tl);
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cl.topMargin = dp(10);
        card.addView(chipRow("DEPOSIT CASH TO BANK", "/spbk dep"), cl);
        card.addView(chipRow("WITHDRAW TO CASH", "/spbk wd"), cl);
        LinearLayout bot = new LinearLayout(ctx);
        bot.setOrientation(LinearLayout.HORIZONTAL);
        for (String[] a : acts) {
            if (a[1].startsWith("/spbk") || a[1].equals("/spclose")) continue;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f);
            lp.leftMargin = dp(bot.getChildCount() == 0 ? 0 : 6);
            bot.addView(button(a[0], a[1], 0, false), lp);
        }
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bl.topMargin = dp(12);
        card.addView(bot, bl);
    }

    // ------------------------------------------------------------ GPS navigator
    private static final String[] GPS_ICONS = {"\u2692", "\uD83C\uDFDB", "\uD83D\uDE97", "\uD83D\uDEE1", "\uD83D\uDD76", "\uD83C\uDFE8", "\uD83D\uDE95", "\uD83D\uDE9A", "\uD83D\uDD27", "\uD83C\uDFB0"};

    private LinearLayout gridRow(LinearLayout parent) {
        LinearLayout r = new LinearLayout(ctx);
        r.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(6);
        parent.addView(r, lp);
        return r;
    }

    private View gpsTile(String icon, String label, final String cmd, boolean accent) {
        LinearLayout t = new LinearLayout(ctx);
        t.setOrientation(LinearLayout.HORIZONTAL);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(10), 0, dp(10), 0);
        t.setBackground(grad(new int[]{accent ? 0xFF16314A : 0xFF14223A, accent ? 0xFF0F2036 : 0xFF0E182A}, GradientDrawable.Orientation.TOP_BOTTOM, 12, accent ? 0xFF3C6FA8 : 0xFF1C2B45, 1));
        TextView ic = text(icon, 17f, Color.WHITE, false);
        ic.setGravity(Gravity.CENTER);
        t.addView(ic, new LinearLayout.LayoutParams(dp(28), ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nl.leftMargin = dp(6);
        TextView nm = text(label, 12f, Color.WHITE, true);
        nm.setSingleLine(true);
        t.addView(nm, nl);
        t.setClickable(true);
        t.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                press(cmd);
            }
        });
        return t;
    }

    private void renderGps() {
        LinearLayout card = panelCard(500, title.length() > 0 ? title : "GPS NAVIGATOR", sub);
        boolean main = false;
        for (String[] a : acts) if (a[1].startsWith("/spnav near")) main = true;
        if (main) {
            LinearLayout.LayoutParams cap = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cap.topMargin = dp(10);
            card.addView(text("NEAREST TO YOU", 10f, 0xFF8FA0B8, true), cap);
            String[] nearIcons = {"\uD83C\uDFEA", "\uD83D\uDC55", "\uD83D\uDC8D", "\uD83C\uDF78", "\uD83C\uDFE7", "\u26FD", "\uD83C\uDF54", "\uD83D\uDD2B"};
            int n = 0;
            LinearLayout row = null;
            for (String[] a : acts) {
                if (!a[1].startsWith("/spnav near")) continue;
                if (n % 2 == 0) row = gridRow(card);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(40), 1f);
                if (n % 2 == 1) lp.leftMargin = dp(6);
                row.addView(gpsTile(nearIcons[n % nearIcons.length], a[0].replace("Nearest ", ""), a[1], true), lp);
                n++;
            }
            LinearLayout.LayoutParams cap2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cap2.topMargin = dp(12);
            card.addView(text("PLACES", 10f, 0xFF8FA0B8, true), cap2);
            n = 0;
            row = null;
            for (String[] a : acts) {
                if (!a[1].startsWith("/spnav cat")) continue;
                if (n % 2 == 0) row = gridRow(card);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
                if (n % 2 == 1) lp.leftMargin = dp(6);
                row.addView(gpsTile(GPS_ICONS[n % GPS_ICONS.length], a[0], a[1], false), lp);
                n++;
            }
        } else {
            for (String[] a : acts) {
                if (!a[1].startsWith("/spnav go")) continue;
                LinearLayout row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12), 0, dp(8), 0);
                row.setBackground(grad(new int[]{0xFF14223A, 0xFF0E182A}, GradientDrawable.Orientation.TOP_BOTTOM, 12, 0xFF1C2B45, 1));
                LinearLayout nm = new LinearLayout(ctx);
                nm.setOrientation(LinearLayout.VERTICAL);
                nm.addView(text(a[0], 13.5f, Color.WHITE, true));
                nm.addView(text(rowValue(a[0]) + " away", 10.5f, 0xFF8FA0B8, false));
                row.addView(nm, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(chip("SET GPS", a[1], 1), new LinearLayout.LayoutParams(dp(84), dp(32)));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
                lp.topMargin = dp(6);
                card.addView(row, lp);
            }
        }
        LinearLayout bot = new LinearLayout(ctx);
        bot.setOrientation(LinearLayout.HORIZONTAL);
        for (String[] a : acts) {
            if (a[1].startsWith("/spnav near") || a[1].startsWith("/spnav go")) continue;
            if (main && a[1].startsWith("/spnav cat")) continue;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f);
            lp.leftMargin = dp(bot.getChildCount() == 0 ? 0 : 6);
            bot.addView(button(a[0], a[1], a[1].equals("/spnav off") ? 1 : 0, false), lp);
        }
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bl.topMargin = dp(12);
        card.addView(bot, bl);
    }

    private void askBankAmount() {
        final android.widget.EditText in = new android.widget.EditText(ctx);
        in.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        in.setHint("Amount");
        new android.app.AlertDialog.Builder(ctx)
                .setTitle("Bank - custom amount")
                .setView(in)
                .setPositiveButton("Deposit", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int w) {
                        String s = in.getText().toString().trim();
                        if (s.length() > 0) actions.send("/spbk dep " + s);
                    }
                })
                .setNegativeButton("Withdraw", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int w) {
                        String s = in.getText().toString().trim();
                        if (s.length() > 0) actions.send("/spbk wd " + s);
                    }
                })
                .show();
    }

    // ------------------------------------------------------------ quests
    private void renderQuests() {
        LinearLayout card = panelCard(480, "QUESTS", sub);
        int done = 0, total = rows.size();
        for (String[] r : rows) if (r[1].equals("Claimed")) done++;
        FrameLayout bar = new FrameLayout(ctx);
        bar.setBackground(grad(new int[]{0xFF14223A, 0xFF14223A}, GradientDrawable.Orientation.TOP_BOTTOM, 6, 0xFF1C2B45, 1));
        View fill = new View(ctx);
        fill.setBackground(grad(new int[]{0xFF8CF03A, 0xFF4FBF1E}, GradientDrawable.Orientation.LEFT_RIGHT, 6, 0, 0));
        int w = total == 0 ? 0 : (int) (dp(448) * (done / (float) total));
        bar.addView(fill, new FrameLayout.LayoutParams(Math.max(w, dp(6)), dp(10)));
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(10));
        bl.topMargin = dp(10);
        card.addView(bar, bl);
        LinearLayout list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            final boolean claimed = r[1].equals("Claimed");
            final boolean ready = r[1].startsWith("Ready");
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), 0, dp(10), 0);
            row.setBackground(grad(new int[]{claimed ? 0xFF10231A : 0xFF14223A, claimed ? 0xFF0B1A12 : 0xFF0E182A}, GradientDrawable.Orientation.TOP_BOTTOM, 10, ready ? 0xFF6FE02E : 0xFF1C2B45, ready ? 1.5f : 1));
            TextView ic = text(claimed ? "✓" : (ready ? "!" : String.valueOf(i + 1)), 13f, claimed ? LIME : (ready ? 0xFFF5B82E : 0xFF8FA0B8), true);
            ic.setGravity(Gravity.CENTER);
            row.addView(ic, new LinearLayout.LayoutParams(dp(26), dp(26)));
            LinearLayout mid = new LinearLayout(ctx);
            mid.setOrientation(LinearLayout.VERTICAL);
            mid.setPadding(dp(8), 0, 0, 0);
            mid.addView(text(r[0], 12.5f, claimed ? 0xFF8FA0B8 : Color.WHITE, true));
            String reward = r[1].startsWith("Ready! ") ? r[1].substring(7) : r[1];
            if (!claimed) mid.addView(text("Reward: " + reward, 10.5f, 0xFF8FA0B8, false));
            row.addView(mid, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            String cmd = "/spquest " + (i + 1);
            if (ready) row.addView(chip("CLAIM", cmd, 1), new LinearLayout.LayoutParams(dp(70), dp(28)));
            else row.addView(text(claimed ? "DONE" : "LOCKED", 10f, claimed ? LIME : 0xFF6B7A90, true));
            LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
            rl.topMargin = dp(5);
            list.addView(row, rl);
        }
        ScrollView sv = new ScrollView(ctx);
        sv.addView(list);
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(210));
        sl.topMargin = dp(6);
        card.addView(sv, sl);
    }

    private View button(final String label, final String cmd, int style, boolean showChevron) {
        LinearLayout b = new LinearLayout(ctx);
        b.setOrientation(LinearLayout.HORIZONTAL);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setPadding(dp(14), 0, dp(12), 0);
        int fg = Color.WHITE;
        if (style == 1) {
            b.setBackground(grad(new int[]{0xFF8CF03A, 0xFF4FBF1E}, GradientDrawable.Orientation.TOP_BOTTOM, 12, 0xFFB6FF6A, 1));
            fg = 0xFF06140A;
        } else if (style == 2) {
            b.setBackground(grad(new int[]{0xFF3A1B24, 0xFF2A1218}, GradientDrawable.Orientation.TOP_BOTTOM, 12, 0xFF5A2B35, 1));
            fg = 0xFFFFB4B4;
        } else {
            b.setBackground(grad(new int[]{0xFF1B2A3F, 0xFF121C2C}, GradientDrawable.Orientation.TOP_BOTTOM, 12, 0xFF2B3D58, 1));
        }
        TextView t = text(label, 13f, fg, true);
        b.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (showChevron && style != 2) {
            ImageView c = new ImageView(ctx);
            c.setImageResource(R.drawable.sp_ic_chevron);
            c.setColorFilter(fg);
            b.addView(c, new LinearLayout.LayoutParams(dp(16), dp(16)));
        }
        b.setClickable(true);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                press(cmd);
            }
        });
        return b;
    }

    private void press(String cmd) {
        if (cmd.equals("!bankcustom")) {
            askBankAmount();
            return;
        }
        root.setVisibility(View.GONE);
        closeSent = true;
        if (cmd.equals("/spclose")) {
            actions.send("/spclose");
        } else {
            actions.send(cmd);
        }
    }

    private void dismiss() {
        root.setVisibility(View.GONE);
        if (screen.equals("actions")) actions.send("/spact -1");
        else actions.send("/spclose");
    }

    // Grand Mobile style tap menu: dimmed world, "AVAILABLE ACTIONS", staggered cream cards on the right, round X at the bottom
    private void renderActions() {
        root.setBackgroundColor(0x66000000);
        root.setClickable(true);
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.END);
        TextView head = text("AVAILABLE ACTIONS", 12f, Color.WHITE, true);
        head.setShadowLayer(4f, 0f, 1f, 0xFF000000);
        LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hl.rightMargin = dp(44);
        hl.bottomMargin = dp(6);
        col.addView(head, hl);
        int n = 0;
        for (final String[] a : acts) {
            int style = 0;
            try {
                style = Integer.parseInt(a[2]);
            } catch (NumberFormatException ignored) {
            }
            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(12), 0, dp(12), 0);
            card.setBackground(grad(new int[]{0xF2F1EAD6, 0xF2E3DAC0}, GradientDrawable.Orientation.TOP_BOTTOM, 7, 0x00000000, 0));
            card.setClickable(true);
            ActIcon ic = new ActIcon(ctx, a[0]);
            card.addView(ic, new LinearLayout.LayoutParams(dp(24), dp(24)));
            TextView t = text(a[0].toUpperCase(), 14f, 0xFF2A2018, true);
            t.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
            t.setLetterSpacing(0.04f);
            LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tl.leftMargin = dp(10);
            card.addView(t, tl);
            if (style == 3) {
                TextView ar = text("\u2192", 16f, 0xFF2A2018, true);
                card.addView(ar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            final String cmd = a[1];
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    press(cmd);
                }
            });
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(dp(190), dp(36));
            cl.topMargin = dp(5);
            cl.rightMargin = dp(((n++ % 3) == 1) ? 4 : (n % 3 == 0 ? 22 : 12));
            col.addView(card, cl);
        }
        ScrollView sv = new ScrollView(ctx);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(col);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(240), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END);
        lp.topMargin = dp(10);
        lp.bottomMargin = dp(60);
        root.addView(sv, lp);

        TextView x = text("\u2715", 20f, 0xFF111111, true);
        x.setGravity(Gravity.CENTER);
        x.setBackground(grad(new int[]{0xFFFFFFFF, 0xFFFFFFFF}, GradientDrawable.Orientation.TOP_BOTTOM, 26, 0, 0));
        x.setClickable(true);
        x.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        FrameLayout.LayoutParams xl = new FrameLayout.LayoutParams(dp(52), dp(52), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        xl.bottomMargin = dp(8);
        root.addView(x, xl);
    }

    // small line icons drawn with Canvas (chosen from the action label)
    private static class ActIcon extends View {
        private final String k;
        private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        ActIcon(Context c, String label) {
            super(c);
            this.k = label.toLowerCase();
            p.setColor(0xFF2A2018);
        }

        private boolean has(String... w) {
            for (String s : w) if (k.contains(s)) return true;
            return false;
        }

        @Override
        protected void onDraw(android.graphics.Canvas c) {
            float w = getWidth(), h = getHeight();
            p.setStyle(android.graphics.Paint.Style.FILL);
            p.setStrokeWidth(w * 0.09f);
            if (has("car", "vehicle", "transport", "trunk")) {
                c.drawRoundRect(new android.graphics.RectF(w * .05f, h * .42f, w * .95f, h * .72f), w * .1f, w * .1f, p);
                c.drawRoundRect(new android.graphics.RectF(w * .22f, h * .2f, w * .78f, h * .5f), w * .12f, w * .12f, p);
                p.setColor(0xFFE9E0C8);
                c.drawCircle(w * .27f, h * .74f, w * .1f, p);
                c.drawCircle(w * .73f, h * .74f, w * .1f, p);
                p.setColor(0xFF2A2018);
            } else if (has("house", "apartment", "property", "business")) {
                android.graphics.Path a = new android.graphics.Path();
                a.moveTo(w * .5f, h * .08f);
                a.lineTo(w * .96f, h * .5f);
                a.lineTo(w * .82f, h * .5f);
                a.lineTo(w * .82f, h * .92f);
                a.lineTo(w * .18f, h * .92f);
                a.lineTo(w * .18f, h * .5f);
                a.lineTo(w * .04f, h * .5f);
                a.close();
                c.drawPath(a, p);
            } else if (has("licen", "passport", "document", "record", "card", " id", "show id")) {
                c.drawRoundRect(new android.graphics.RectF(w * .12f, h * .12f, w * .88f, h * .88f), w * .1f, w * .1f, p);
                p.setColor(0xFFE9E0C8);
                c.drawCircle(w * .35f, h * .4f, w * .09f, p);
                c.drawRect(w * .5f, h * .34f, w * .76f, h * .4f, p);
                c.drawRect(w * .24f, h * .62f, w * .76f, h * .68f, p);
                p.setColor(0xFF2A2018);
            } else if (has("family", "organization", "accept", "kick", "player")) {
                c.drawCircle(w * .5f, h * .3f, w * .17f, p);
                c.drawRoundRect(new android.graphics.RectF(w * .15f, h * .54f, w * .85f, h * .95f), w * .25f, w * .25f, p);
            } else if (has("offer", "money", "pay", "sell", "trade", "shake")) {
                c.drawCircle(w * .5f, h * .5f, w * .42f, p);
                p.setColor(0xFFE9E0C8);
                p.setTextAlign(android.graphics.Paint.Align.CENTER);
                p.setTypeface(Typeface.DEFAULT_BOLD);
                p.setTextSize(h * .62f);
                c.drawText(has("trade", "shake") ? "\u21C4" : "$", w * .5f, h * .7f, p);
                p.setColor(0xFF2A2018);
            } else if (has("repair")) {
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                p.setStrokeWidth(w * .16f);
                c.drawLine(w * .2f, h * .82f, w * .66f, h * .36f, p);
                c.drawCircle(w * .72f, h * .28f, w * .15f, p);
            } else if (has("refuel", "fuel")) {
                c.drawRoundRect(new android.graphics.RectF(w * .15f, h * .1f, w * .65f, h * .92f), w * .08f, w * .08f, p);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                c.drawLine(w * .65f, h * .35f, w * .88f, h * .5f, p);
                c.drawLine(w * .88f, h * .5f, w * .88f, h * .8f, p);
            } else if (has("lock")) {
                c.drawRoundRect(new android.graphics.RectF(w * .18f, h * .45f, w * .82f, h * .92f), w * .1f, w * .1f, p);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(w * .12f);
                c.drawArc(new android.graphics.RectF(w * .3f, h * .08f, w * .7f, h * .7f), 180f, 180f, false, p);
            } else if (has("tie", "rope")) {
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(w * .1f);
                c.drawOval(new android.graphics.RectF(w * .05f, h * .25f, w * .8f, h * .6f), p);
                c.drawOval(new android.graphics.RectF(w * .2f, h * .4f, w * .95f, h * .75f), p);
            } else if (has("bag", "rob")) {
                c.drawCircle(w * .5f, h * .62f, w * .34f, p);
                c.drawRect(w * .36f, h * .12f, w * .64f, h * .34f, p);
            } else if (has("escort")) {
                c.drawRoundRect(new android.graphics.RectF(w * .2f, h * .3f, w * .8f, h * .95f), w * .2f, w * .2f, p);
                for (int i = 0; i < 4; i++) c.drawRoundRect(new android.graphics.RectF(w * (.2f + i * .15f), h * .05f, w * (.3f + i * .15f), h * .5f), w * .05f, w * .05f, p);
            } else {
                c.drawCircle(w * .5f, h * .5f, w * .3f, p);
            }
        }
    }

    // centered info card (passport, licenses, record book, ...)
    private void renderCard() {
        root.setBackgroundColor(0xB0000000);
        root.setClickable(true);
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(14), dp(18), dp(14));
        card.setBackground(grad(new int[]{0xFF0F1A2A, 0xFF080E16}, GradientDrawable.Orientation.TOP_BOTTOM, 18, 0xFF2B3D58, 1.5f));
        card.setClickable(true);

        LinearLayout head = new LinearLayout(ctx);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout tt = new LinearLayout(ctx);
        tt.setOrientation(LinearLayout.VERTICAL);
        tt.addView(text(title, 18f, Color.WHITE, true));
        TextView sb = text(sub, 11f, 0xFF8FA0B8, false);
        LinearLayout.LayoutParams sbl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sbl.topMargin = dp(3);
        tt.addView(sb, sbl);
        head.addView(tt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView x = text("✕", 16f, 0xFFFFB4B4, true);
        x.setGravity(Gravity.CENTER);
        x.setBackground(grad(new int[]{0xFF2A1B20, 0xFF2A1B20}, GradientDrawable.Orientation.TOP_BOTTOM, 17, 0xFF5A2B35, 1));
        x.setClickable(true);
        x.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        head.addView(x, new LinearLayout.LayoutParams(dp(34), dp(34)));
        card.addView(head);

        View line = new View(ctx);
        line.setBackgroundColor(0xFF1E3350);
        LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        ll.topMargin = dp(10);
        ll.bottomMargin = dp(8);
        card.addView(line, ll);

        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout rowsCol = new LinearLayout(ctx);
        rowsCol.setOrientation(LinearLayout.VERTICAL);
        for (String[] r : rows) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), 0, dp(12), 0);
            row.setBackground(grad(new int[]{0xFF14223A, 0xFF0E182A}, GradientDrawable.Orientation.TOP_BOTTOM, 10, 0xFF1C2B45, 1));
            TextView l = text(r[0], 11.5f, 0xFF8FA0B8, false);
            row.addView(l, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            int vc = Color.WHITE;
            if (r[1].equals("Yes")) vc = LIME;
            else if (r[1].equals("No")) vc = 0xFFFF7A7A;
            TextView v = text(r[1], 12f, vc, true);
            v.setGravity(Gravity.END);
            row.addView(v, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(32));
            rl.topMargin = dp(4);
            rowsCol.addView(row, rl);
        }
        ScrollView rsv = new ScrollView(ctx);
        rsv.addView(rowsCol);
        LinearLayout.LayoutParams rcl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f);
        body.addView(rsv, rcl);

        LinearLayout actCol = new LinearLayout(ctx);
        actCol.setOrientation(LinearLayout.VERTICAL);
        for (String[] a : acts) {
            int style = 0;
            try {
                style = Integer.parseInt(a[2]);
            } catch (NumberFormatException ignored) {
            }
            LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36));
            bl.topMargin = dp(5);
            actCol.addView(button(a[0], a[1], style, true), bl);
        }
        LinearLayout.LayoutParams acl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        acl.leftMargin = dp(14);
        body.addView(actCol, acl);
        card.addView(body);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(440), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        root.addView(card, lp);
    }

    public void hide(boolean notify) {
        if (root.getVisibility() == View.VISIBLE) {
            root.setVisibility(View.GONE);
            root.setBackgroundColor(0);
            root.setClickable(false);
            if (notify) dismiss();
        }
    }

    public boolean isShown() {
        return root.getVisibility() == View.VISIBLE;
    }

    /** True while any UI panel (menus, phone, manage) is open - used so the Back key does not open the map over it. */
    public boolean anyPanelOpen() {
        return isShown() || (phone != null && phone.isOpen()) || (docs != null && docs.isOpen()) || (manage != null && manage.isOpen());
    }

    // English "Press ALT" / "Press H" pill (replaces the Russian texture). Tapping it runs the action,
    // but doors, shops and exits already trigger by themselves when the player walks into them.
    private void buildPrompt(View hudRoot) {
        final float d = ctx.getResources().getDisplayMetrics().density;
        promptView = new android.widget.TextView(ctx);
        promptView.setTextColor(0xFFFFFFFF);
        promptView.setTextSize(15f);
        promptView.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        promptView.setGravity(android.view.Gravity.CENTER);
        promptView.setIncludeFontPadding(false);
        promptView.setPadding((int) (26 * d), 0, (int) (26 * d), 0);
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF2E9BFF, 0xFF1565D8});
        g.setCornerRadius(24 * d);
        g.setStroke((int) (1.5f * d), 0xFF8CC8FF);
        promptView.setBackground(g);
        promptView.setVisibility(View.GONE);
        promptView.setElevation(30 * d);
        promptView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (promptCmd != null && promptCmd.length() > 0) actions.send(promptCmd);
            }
        });
        android.view.ViewGroup host = (hudRoot.getParent() instanceof android.view.ViewGroup) ? (android.view.ViewGroup) hudRoot.getParent() : (android.view.ViewGroup) hudRoot;
        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(-2, (int) (44 * d), android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = (int) (46 * d);
        host.addView(promptView, lp);
    }
}
