package com.bkuzn.game.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Native inventory (green Brevo Mobile RP inventory screen).
// Server -> launcher (hidden chat lines, see shadowplay_interact.inc):
//   [SPUI]IV|cash|gp|used|capacity|mass|maxMass     begin (gp = -1 hides the GP chip)
//   [SPUI]IT|slot|itemId|name|count|massEach|type|desc
//   [SPUI]IE                                        end -> draw
// Launcher -> server: /spinv use <slot>, /spinv drop <slot>, /spclose
public class InventoryGui {
    private static final int LIME = 0xFF3DDC4F;
    private static final int LIME_DARK = 0xFF138A2E;
    private static final String[] CATS = {"All Items", "Clothing", "Accessories", "Weapons", "Items", "Crafting"};

    private static final class Item {
        int slot, id, count, type;
        String name, desc, cat, icon;
        float mass;
    }

    private final Context ctx;
    private final View hudRoot;
    private final UiGui.Actions actions;
    private final FrameLayout root;
    private final List<Item> items = new ArrayList<Item>();
    // crafting recipes sent by the server: {index, name, ingredients, cost, can}
    private final List<String[]> recipes = new ArrayList<String[]>();
    private String query = "";
    private String cash = "0";
    private String gp = "-1";
    private int used, cap = 24, maxMass = 50;
    private float mass;
    private int selSlot = -1;
    private int catIndex = 0;
    private boolean open = false;

    public InventoryGui(View hudRoot, UiGui.Actions actions) {
        this.ctx = hudRoot.getContext();
        this.hudRoot = hudRoot;
        this.actions = actions;
        root = new FrameLayout(ctx);
        root.setVisibility(View.GONE);
        root.setClickable(true);
        ViewGroup host = (hudRoot.getParent() instanceof ViewGroup) ? (ViewGroup) hudRoot.getParent() : (ViewGroup) hudRoot;
        host.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setElevation(dp(52));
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

    private GradientDrawable grad(int a, int b, float r, int stroke, float sw) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{a, b});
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

    public boolean isOpen() {
        return open;
    }

    // ------------------------------------------------------------ protocol
    // f = the "|" split fields after "[SPUI]", f[0] is IV / IT / IE
    public void handle(final String[] f) {
        root.post(new Runnable() {
            @Override
            public void run() {
                parse(f);
            }
        });
    }

    private static int num(String s, int d) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return d;
        }
    }

    private static float flt(String s, float d) {
        try {
            return Float.parseFloat(s.trim());
        } catch (Exception e) {
            return d;
        }
    }

    private void parse(String[] f) {
        String k = f[0];
        if (k.equals("CR")) {
            if (f.length >= 6) recipes.add(new String[]{f[1], f[2], f[3], f[4], f[5]});
            return;
        }
        if (k.equals("IV")) {
            items.clear();
            recipes.clear();
            cash = f.length > 1 ? f[1] : "0";
            gp = f.length > 2 ? f[2] : "-1";
            used = f.length > 3 ? num(f[3], 0) : 0;
            cap = f.length > 4 ? num(f[4], 24) : 24;
            mass = f.length > 5 ? flt(f[5], 0f) : 0f;
            maxMass = f.length > 6 ? num(f[6], 50) : 50;
        } else if (k.equals("IT")) {
            if (f.length < 7) return;
            Item it = new Item();
            it.slot = num(f[1], -1);
            it.id = num(f[2], 0);
            it.name = f[3];
            it.count = num(f[4], 1);
            it.mass = flt(f[5], 0f);
            it.type = num(f[6], 1);
            it.desc = f.length > 7 ? f[7] : "";
            classify(it);
            if (it.slot >= 0) items.add(it);
        } else if (k.equals("IE")) {
            render();
        }
    }

    // ------------------------------------------------------------ item look
    private static boolean has(String s, String... keys) {
        for (String k : keys) if (s.contains(k)) return true;
        return false;
    }

    private void classify(Item it) {
        String n = it.name == null ? "" : it.name.toLowerCase(Locale.US);
        String icon = "📦";
        String cat = "Items";
        if (it.type == 2 || has(n, "accessor", "hat", "glasses", "mask", "cap ", "backpack", "helmet", "bandana", "scarf")) {
            cat = "Accessories";
            icon = has(n, "backpack") ? "🎒" : (has(n, "glass") ? "🕶" : "🎩");
        }
        if (it.type == 3 || has(n, "cloth", "shirt", "jacket", "jeans", "skin", "outfit", "shoes")) {
            cat = "Clothing";
            icon = "👕";
        }
        if (has(n, "pistol", "gun", "rifle", "shotgun", "deagle", "colt", "uzi", "mp5", "tec-9", "ak-47", "m4", "sniper", "knife", "bat", "weapon", "ammo", "grenade", "taser", "stun", "ax", "katana")) {
            cat = "Weapons";
            icon = has(n, "knife", "ax", "katana", "bat") ? "🔪" : "🔫";
        }
        if (has(n, "first aid", "aid kit", "medkit", "bandage", "pill", "water", "burger", "food", "bread", "pizza", "cola", "beer", "juice", "energy", "meat", "fish", "fruit", "vitamin", "sandwich", "drink", "eat", "coffee", "chips", "apple", "painkiller", "antidote")) {
            cat = "Items";
            if (has(n, "water", "cola", "juice", "drink", "beer", "coffee")) icon = "💧";
            else if (has(n, "burger", "pizza", "sandwich", "bread", "food", "meat", "fish", "chips", "apple", "fruit")) icon = "🍔";
            else icon = "🧰";
        }
        if (has(n, "phone")) icon = "📱";
        else if (has(n, "key")) icon = "🔑";
        else if (has(n, "radio", "walkie")) icon = "📻";
        else if (has(n, "money", "cash", "dollar")) icon = "💵";
        else if (has(n, "vest", "armor", "armour")) icon = "🛡";
        else if (has(n, "vip", "premium")) icon = "👑";
        else if (has(n, "passport", "licen", "card", "ticket", "id ")) icon = "🪪";
        else if (has(n, "gift", "box", "case", "chest")) icon = "🎁";
        else if (has(n, "flower", "bouquet")) icon = "💐";
        else if (has(n, "repair", "tool", "wrench")) icon = "🔧";
        else if (has(n, "clock", "watch")) icon = "⌚";
        else if (has(n, "camera")) icon = "📷";
        else if (has(n, "parachute")) icon = "🪂";
        if (cat.equals("Items") && has(n, "ore", "metal", "iron", "steel", "wood", "plank", "thread", "fabric", "blueprint", "ruby", "sapphire", "emerald", "diamond", "pearl", "gem", "stone", "scrap", "part", "chip", "material", "resource", "craft", "plastic", "rubber", "leather")) {
            cat = "Crafting";
            icon = has(n, "ruby", "sapphire", "emerald", "diamond", "pearl", "gem") ? "\uD83D\uDC8E" : "\uD83E\uDDF1";
        }
        // virtual items sent by the gamemode: 21 documents, 22 owned cars, 23 outfit, 24 guns in hand
        if (it.type == 21) {
            cat = "Items";
            icon = has(n, "medical") ? "\uD83E\uDE7A" : "\uD83E\uDEAA";
        } else if (it.type == 22) {
            cat = "Items";
            icon = "\uD83D\uDE97";
        } else if (it.type == 23) {
            cat = "Clothing";
            icon = "\uD83D\uDC55";
        } else if (it.type == 24) {
            cat = "Weapons";
            icon = has(n, "knife", "bat", "katana", "shovel", "club", "chainsaw") ? "\uD83D\uDD2A" : "\uD83D\uDD2B";
        }
        it.cat = cat;
        it.icon = icon;
    }

    private boolean visible(Item it) {
        if (catIndex != 0 && !it.cat.equals(CATS[catIndex])) return false;
        return query.length() == 0 || (it.name != null && it.name.toLowerCase(Locale.US).contains(query.toLowerCase(Locale.US)));
    }

    private void askSearch() {
        try {
            final android.widget.EditText et = new android.widget.EditText(ctx);
            et.setText(query);
            et.setSingleLine(true);
            et.setHint("Item name");
            new android.app.AlertDialog.Builder(ctx)
                    .setTitle("Search inventory")
                    .setView(et)
                    .setPositiveButton("Search", new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface d, int w) {
                            query = et.getText().toString().trim();
                            selSlot = -1;
                            render();
                        }
                    })
                    .setNeutralButton("Clear", new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface d, int w) {
                            query = "";
                            selSlot = -1;
                            render();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        } catch (Exception ignored) {
        }
    }

    private int countCat(int ci) {
        if (ci == 0) return items.size();
        int c = 0;
        for (Item it : items) if (it.cat.equals(CATS[ci])) c++;
        return c;
    }

    private Item selected() {
        for (Item it : items) if (it.slot == selSlot) return it;
        return null;
    }

    // ------------------------------------------------------------ render
    private void render() {
        if (selected() == null) {
            selSlot = -1;
            for (Item it : items) {
                if (visible(it)) {
                    selSlot = it.slot;
                    break;
                }
            }
        }
        root.removeAllViews();
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF04140A, 0xFF0A2412, 0xFF051009}));

        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        int w = Math.max(dm.widthPixels, dm.heightPixels);

        LinearLayout page = new LinearLayout(ctx);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(10), dp(18), dp(10));
        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        page.addView(topBar(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(46)));

        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        bl.topMargin = dp(8);
        page.addView(body, bl);

        int leftW = Math.min(dp(190), (int) (w * 0.2f));
        int rightW = Math.min(dp(280), (int) (w * 0.3f));
        body.addView(categories(), new LinearLayout.LayoutParams(leftW, ViewGroup.LayoutParams.MATCH_PARENT));

        int centerW = w - leftW - rightW - dp(36 + 24);
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        cl.leftMargin = dp(10);
        cl.rightMargin = dp(10);
        body.addView(grid(centerW), cl);

        body.addView(detail(), new LinearLayout.LayoutParams(rightW, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout foot = new LinearLayout(ctx);
        foot.setOrientation(LinearLayout.HORIZONTAL);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        foot.setPadding(dp(16), 0, dp(16), 0);
        foot.setBackground(box(0xCC0B1A12, 22, 0xFF1D3B27, 1));
        foot.addView(text("🎒", 18f, LIME, false));
        LinearLayout a = new LinearLayout(ctx);
        a.setOrientation(LinearLayout.VERTICAL);
        a.setPadding(dp(8), 0, dp(18), 0);
        a.addView(text(used + " / " + cap, 14f, Color.WHITE, true));
        a.addView(text("Inventory Space", 9.5f, 0xFF9FB3A5, false));
        foot.addView(a);
        LinearLayout b = new LinearLayout(ctx);
        b.setOrientation(LinearLayout.VERTICAL);
        b.setPadding(dp(18), 0, 0, 0);
        b.addView(text(String.format(Locale.US, "%.1f / %d kg", mass, maxMass), 14f, mass > maxMass ? 0xFFFF6B6B : Color.WHITE, true));
        b.addView(text("Weight", 9.5f, 0xFF9FB3A5, false));
        foot.addView(b);
        LinearLayout.LayoutParams fl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(44));
        fl.topMargin = dp(8);
        page.addView(foot, fl);

        open = true;
        hudRoot.setVisibility(View.INVISIBLE);
        root.setVisibility(View.VISIBLE);
        root.bringToFront();
    }

    private View topBar() {
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        View accent = new View(ctx);
        accent.setBackground(box(LIME, 3, 0, 0));
        bar.addView(accent, new LinearLayout.LayoutParams(dp(5), dp(38)));

        LinearLayout t = new LinearLayout(ctx);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(dp(12), 0, 0, 0);
        t.addView(text("INVENTORY", 22f, Color.WHITE, true));
        LinearLayout sub = new LinearLayout(ctx);
        sub.setOrientation(LinearLayout.HORIZONTAL);
        sub.addView(text("BREVO ", 10f, 0xFFC9D6CC, true));
        sub.addView(text("RP", 10f, LIME, true));
        t.addView(sub);
        bar.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout pill = new LinearLayout(ctx);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(16), 0, dp(16), 0);
        pill.setBackground(box(0xCC0B1A12, 22, 0xFF1D3B27, 1));
        pill.addView(text("💵", 15f, LIME, false));
        TextView c = text("  $" + money(cash), 15f, LIME, true);
        pill.addView(c);
        if (!gp.equals("-1")) {
            pill.addView(text("   |   ", 15f, 0xFF3A5A44, false));
            pill.addView(text("GP ", 12f, 0xFFFFC53D, true));
            pill.addView(text(gp, 15f, Color.WHITE, true));
        }
        bar.addView(pill, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)));

        TextView close = text("CLOSE  ✕", 13f, Color.WHITE, true);
        close.setGravity(Gravity.CENTER);
        close.setPadding(dp(18), 0, dp(18), 0);
        close.setBackground(box(0xCC0B1A12, 22, 0xFF2D4A37, 1));
        close.setClickable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                close(true);
            }
        });
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
        cl.leftMargin = dp(12);
        bar.addView(close, cl);
        return bar;
    }

    private static String money(String raw) {
        try {
            return String.format(Locale.US, "%,d", Long.parseLong(raw.trim()));
        } catch (Exception e) {
            return raw;
        }
    }

    private View categories() {
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < CATS.length; i++) {
            final int ci = i;
            boolean on = i == catIndex;
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), 0, dp(8), 0);
            if (on) row.setBackground(grad(0xFF1BA83A, 0xFF0F6B25, 14, 0xFF6BFF8A, 1.5f));
            else row.setBackground(box(0xAA0D1B14, 14, 0xFF1A3324, 1));
            String ic = i == 0 ? "\uD83D\uDCBC" : i == 1 ? "\uD83D\uDC55" : i == 2 ? "\uD83C\uDFA9" : i == 3 ? "\uD83D\uDD2B" : i == 4 ? "\uD83E\uDDC3" : "\uD83E\uDDF1";
            row.addView(text(ic, 17f, Color.WHITE, false));
            LinearLayout tx = new LinearLayout(ctx);
            tx.setOrientation(LinearLayout.VERTICAL);
            tx.setPadding(dp(10), 0, 0, 0);
            tx.addView(text(CATS[i], 13f, Color.WHITE, true));
            tx.addView(text(countCat(i) + " items", 10f, on ? 0xFFD6F5DD : 0xFF8FA597, false));
            row.addView(tx);
            row.setClickable(true);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    catIndex = ci;
                    selSlot = -1;
                    render();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            lp.bottomMargin = dp(6);
            col.addView(row, lp);
        }
        LinearLayout sr = new LinearLayout(ctx);
        sr.setGravity(Gravity.CENTER_VERTICAL);
        sr.setPadding(dp(12), 0, dp(8), 0);
        sr.setBackground(box(0xAA0D1B14, 14, 0xFF1A3324, 1));
        sr.addView(text("\uD83D\uDD0D", 17f, Color.WHITE, false));
        TextView st = text(query.length() == 0 ? "  Search" : "  " + query, 13f, Color.WHITE, true);
        sr.addView(st);
        sr.setClickable(true);
        sr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                askSearch();
            }
        });
        col.addView(sr, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(46)));
        return col;
    }

    private View grid(int availW) {
        final int cols = 4;
        int gap = dp(8);
        int cell = Math.max(dp(52), Math.min(dp(96), (availW - gap * (cols - 1) - dp(24)) / cols));

        List<Item> shown = new ArrayList<Item>();
        for (Item it : items) if (visible(it)) shown.add(it);
        int total = shown.size();
        if (catIndex == 0) total = Math.max(total, cap);
        if (catIndex == 5) total = shown.size();
        int rows = (total + cols - 1) / cols;

        LinearLayout holder = new LinearLayout(ctx);
        holder.setOrientation(LinearLayout.VERTICAL);
        holder.setPadding(dp(10), dp(10), dp(10), dp(10));
        for (int r = 0; r < rows; r++) {
            LinearLayout line = new LinearLayout(ctx);
            line.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                View v;
                if (idx < shown.size()) v = cellView(shown.get(idx), cell);
                else if (idx < total) v = emptyCell(cell);
                else v = new View(ctx);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(cell, cell);
                lp.rightMargin = c < cols - 1 ? gap : 0;
                lp.bottomMargin = gap;
                line.addView(v, lp);
            }
            holder.addView(line);
        }
        if (catIndex == 5) {
            holder.addView(text("RECIPES", 11f, LIME, true), 0);
            int pos = 1;
            for (String[] rc : recipes) {
                holder.addView(recipeCard(rc), pos++);
            }
            if (recipes.isEmpty()) holder.addView(text("No recipes available", 12f, 0xFF8FA597, false), pos++);
            TextView mh = text("YOUR MATERIALS", 11f, LIME, true);
            mh.setPadding(0, dp(8), 0, dp(6));
            holder.addView(mh, pos);
        } else if (shown.isEmpty() && catIndex != 0) {
            TextView e = text("No items in this category", 12f, 0xFF8FA597, false);
            e.setPadding(dp(6), dp(6), 0, 0);
            holder.addView(e, 0);
        }
        ScrollView sv = new ScrollView(ctx);
        sv.setVerticalScrollBarEnabled(false);
        sv.setBackground(box(0x880A160F, 18, 0xFF1A3324, 1));
        sv.addView(holder);
        return sv;
    }

    private View recipeCard(final String[] rc) {
        boolean can = rc[4].equals("1");
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(6), dp(10), dp(6));
        row.setBackground(grad(0xFF152A1F, 0xFF0D1B14, 14, can ? LIME : 0xFF24402F, can ? 1.5f : 1));
        LinearLayout tx = new LinearLayout(ctx);
        tx.setOrientation(LinearLayout.VERTICAL);
        tx.addView(text(rc[1], 14f, Color.WHITE, true));
        tx.addView(text("Needs: " + rc[2], 10.5f, 0xFFB5C4BA, false));
        tx.addView(text("Fee: $" + rc[3], 10.5f, 0xFFFFC53D, false));
        row.addView(tx, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView go = text(can ? "CRAFT" : "MISSING", 12f, can ? 0xFF04140A : 0xFF8FA597, true);
        go.setGravity(Gravity.CENTER);
        go.setBackground(can ? grad(0xFF2FE05A, 0xFF16A83A, 12, 0xFF8CFFA6, 1) : box(0xFF101B15, 12, 0xFF2D4A37, 1));
        if (can) {
            go.setClickable(true);
            go.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    actions.send("/spcraft " + rc[0]);
                }
            });
        }
        row.addView(go, new LinearLayout.LayoutParams(dp(78), dp(34)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        row.setLayoutParams(lp);
        return row;
    }

    private View emptyCell(int cell) {
        FrameLayout f = new FrameLayout(ctx);
        f.setBackground(box(0x9910221A, 14, 0xFF1A3324, 1));
        TextView p = text("+", 20f, 0xFF2D4A37, false);
        p.setGravity(Gravity.CENTER);
        f.addView(p, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return f;
    }

    private View cellView(final Item it, int cell) {
        boolean on = it.slot == selSlot;
        FrameLayout f = new FrameLayout(ctx);
        if (on) f.setBackground(grad(0xFF12301D, 0xFF0B1F14, 14, LIME, 2.5f));
        else f.setBackground(grad(0xFF152A1F, 0xFF0D1B14, 14, 0xFF24402F, 1));
        TextView ic = text(it.icon, cell / 3.1f / ctx.getResources().getDisplayMetrics().density * 1.05f, Color.WHITE, false);
        ic.setGravity(Gravity.CENTER);
        f.addView(ic, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        TextView cnt = text("×" + it.count, 12f, Color.WHITE, true);
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
        cp.setMargins(0, 0, dp(8), dp(5));
        f.addView(cnt, cp);
        f.setClickable(true);
        f.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selSlot = it.slot;
                render();
            }
        });
        return f;
    }

    private View detail() {
        LinearLayout p = new LinearLayout(ctx);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(16), dp(12), dp(16), dp(14));
        p.setBackground(grad(0xCC0F2A1B, 0xCC08140D, 20, 0xFF1D3B27, 1));
        final Item it = selected();
        if (it == null) {
            TextView e = text("Select an item", 14f, 0xFF8FA597, true);
            e.setGravity(Gravity.CENTER);
            p.addView(e, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return p;
        }
        FrameLayout art = new FrameLayout(ctx);
        art.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0x00000000, 0x6616A83A}));
        TextView big = text(it.icon, 54f, Color.WHITE, false);
        big.setGravity(Gravity.CENTER);
        art.addView(big, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        p.addView(art, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView name = text(it.name, 20f, Color.WHITE, true);
        name.setMaxLines(2);
        LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nl.topMargin = dp(8);
        p.addView(name, nl);
        TextView desc = text(it.desc, 11.5f, 0xFFB5C4BA, false);
        desc.setMaxLines(3);
        LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dl.topMargin = dp(4);
        dl.bottomMargin = dp(6);
        p.addView(desc, dl);

        p.addView(infoRow("🏷", "Type:", it.cat, LIME));
        if (it.slot < 1000) {
            p.addView(infoRow("⚖", "Weight:", String.format(Locale.US, "%.1f kg", it.mass * it.count), Color.WHITE));
            p.addView(infoRow("📦", "Quantity:", String.valueOf(it.count), Color.WHITE));
        }

        LinearLayout btns = new LinearLayout(ctx);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        TextView drop = text("🗑  Drop", 14f, Color.WHITE, true);
        drop.setGravity(Gravity.CENTER);
        drop.setBackground(box(0xFF101B15, 14, 0xFF2D4A37, 1));
        drop.setClickable(true);
        drop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                actions.send("/spinv drop " + it.slot);
            }
        });
        TextView use = text("➔  Use", 14f, 0xFF04140A, true);
        use.setGravity(Gravity.CENTER);
        use.setBackground(grad(0xFF2FE05A, 0xFF16A83A, 14, 0xFF8CFFA6, 1));
        use.setClickable(true);
        use.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                actions.send("/spinv use " + it.slot);
            }
        });
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, dp(44), 1f);
        l1.rightMargin = dp(6);
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, dp(44), 1.25f);
        if (it.slot < 1000) btns.addView(drop, l1);
        btns.addView(use, l2);
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bl.topMargin = dp(10);
        p.addView(btns, bl);
        return p;
    }

    private View infoRow(String icon, String label, String value, int valueColor) {
        LinearLayout r = new LinearLayout(ctx);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(0, dp(3), 0, dp(3));
        r.addView(text(icon, 13f, 0xFF9FB3A5, false));
        TextView l = text("  " + label, 12.5f, 0xFFB5C4BA, false);
        r.addView(l, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        r.addView(text(value, 12.5f, valueColor, true));
        return r;
    }

    // ------------------------------------------------------------ close
    public void close(boolean notifyServer) {
        if (!open && root.getVisibility() != View.VISIBLE) return;
        open = false;
        root.setVisibility(View.GONE);
        hudRoot.setVisibility(View.VISIBLE);
        if (notifyServer) actions.send("/spclose");
    }
}
