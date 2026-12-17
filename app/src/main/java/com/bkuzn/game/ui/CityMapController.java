package com.bkuzn.game.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.bkuzn.game.SAMP;
import com.shadow.play.R;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * City Map screen logic: place icons (English names) from assets/map_points.json on the map image,
 * tap an icon for its name + "Set GPS mark", tap empty map for "Set GPS mark here", long-press to calibrate.
 * The GPS mark itself is created by the gamemode (/spgps x y), like every other navigator mark.
 */
public final class CityMapController {
    private static final class Cat { String id, name, icon; int color; int count; boolean on = true; }
    private static final class Pt { String name, cat; float x, y; TextView view; }

    private final Hud hud;
    private final View root;
    private final Context ctx;
    private final ImageView image;
    private final FrameLayout frame;
    private final FrameLayout layer;
    private final TextView pin;       // the existing "selected point" pin
    private final TextView you;       // player position
    private final LinearLayout card;
    private final TextView cardTitle, cardSub;
    private final TextView hint;
    private final Map<String, Cat> cats = new HashMap<>();
    private final List<Cat> catList = new ArrayList<>();
    private final List<Pt> pts = new ArrayList<>();
    private int artW = 960, artH = 592;
    private float px0 = 105, py0 = 365, x0 = -2243, y0 = 263, scale = 5.95f;
    private float selX, selY;
    private boolean hasSel;
    private final SharedPreferences prefs;
    private final android.os.Handler ui = new android.os.Handler(android.os.Looper.getMainLooper());

    public static void attach(View root, Hud hud) {
        try { new CityMapController(root, hud); } catch (Throwable t) { /* keep the plain map if anything fails */ }
    }

    private CityMapController(View root, Hud hud) throws Exception {
        this.root = root; this.hud = hud; this.ctx = root.getContext();
        image = (ImageView) root.findViewById(R.id.city_map_image);
        frame = (FrameLayout) root.findViewById(R.id.city_map_frame);
        pin = (TextView) root.findViewById(R.id.city_map_marker);
        hint = (TextView) root.findViewById(R.id.city_map_info);
        prefs = ctx.getSharedPreferences("shadowplay_map", Context.MODE_PRIVATE);
        loadData();
        layer = new FrameLayout(ctx);
        layer.setClipChildren(false);
        frame.addView(layer, frame.indexOfChild(pin), new FrameLayout.LayoutParams(-1, -1));
        you = chip("\u25CF", Color.parseColor("#2563EB"), 20);
        you.setVisibility(View.GONE);
        layer.addView(you);
        for (Pt p : pts) {
            Cat c = cats.get(p.cat);
            if (c == null) continue;
            p.view = chip(c.icon, c.color, 26);
            final Pt fp = p;
            p.view.setOnClickListener(v -> selectPoint(fp));
            layer.addView(p.view);
        }
        card = buildCard();
        cardTitle = (TextView) card.getChildAt(0);
        cardSub = (TextView) card.getChildAt(1);
        frame.addView(card, new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
        card.setVisibility(View.GONE);
        buildLegend();
        wireTouch();
        image.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> layoutAll());
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { layoutAll(); }
            @Override public void onViewDetachedFromWindow(View v) { ui.removeCallbacksAndMessages(null); }
        });
        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> { if (root.getVisibility() == View.VISIBLE) { layoutAll(); updateYou(); } });
        ui.postDelayed(new Runnable() { @Override public void run() { if (root.getVisibility() == View.VISIBLE) updateYou(); ui.postDelayed(this, 1000); } }, 1000);
    }

    // ---------------------------------------------------------------- data
    private void loadData() throws Exception {
        InputStream in = ctx.getAssets().open("map_points.json");
        byte[] b = new byte[in.available()]; int n = 0;
        while (n < b.length) { int r = in.read(b, n, b.length - n); if (r < 0) break; n += r; }
        in.close();
        JSONObject o = new JSONObject(new String(b, "UTF-8"));
        artW = o.optInt("art_w", 960); artH = o.optInt("art_h", 592);
        JSONObject c = o.getJSONObject("calib");
        px0 = (float) c.getDouble("px0"); py0 = (float) c.getDouble("py0");
        x0 = (float) c.getDouble("x0"); y0 = (float) c.getDouble("y0"); scale = (float) c.getDouble("units_per_px");
        // user calibration (long-press -> Calibrate) overrides the world origin
        if (prefs.contains("x0")) { x0 = prefs.getFloat("x0", x0); y0 = prefs.getFloat("y0", y0); }
        JSONArray ca = o.getJSONArray("categories");
        for (int i = 0; i < ca.length(); i++) {
            JSONObject j = ca.getJSONObject(i);
            Cat k = new Cat();
            k.id = j.getString("id"); k.name = j.getString("name"); k.icon = j.getString("icon"); k.color = Color.parseColor(j.getString("color"));
            cats.put(k.id, k);
        }
        JSONArray pa = o.getJSONArray("points");
        for (int i = 0; i < pa.length(); i++) {
            JSONObject j = pa.getJSONObject(i);
            Pt p = new Pt();
            p.name = j.getString("name"); p.cat = j.getString("cat"); p.x = (float) j.getDouble("x"); p.y = (float) j.getDouble("y");
            pts.add(p);
            Cat k = cats.get(p.cat);
            if (k != null) k.count++;
        }
        for (Object k : cats.values().toArray()) { Cat cc = (Cat) k; if (cc.count > 0) catList.add(cc); }
    }

    // ---------------------------------------------------------------- coordinates
    private float dp(float v) { return v * ctx.getResources().getDisplayMetrics().density; }

    /** art pixel -> view coordinates inside the image view (null if the image is not laid out yet). */
    private float[] artToView(float ax, float ay) {
        Drawable d = image.getDrawable();
        if (d == null || image.getWidth() == 0) return null;
        float[] p = {ax / artW * d.getIntrinsicWidth(), ay / artH * d.getIntrinsicHeight()};
        image.getImageMatrix().mapPoints(p);
        return p;
    }
    private float[] viewToArt(float vx, float vy) {
        Drawable d = image.getDrawable();
        if (d == null) return null;
        Matrix inv = new Matrix();
        if (!image.getImageMatrix().invert(inv)) return null;
        float[] p = {vx, vy};
        inv.mapPoints(p);
        return new float[]{p[0] / d.getIntrinsicWidth() * artW, p[1] / d.getIntrinsicHeight() * artH};
    }
    private float[] worldToArt(float x, float y) { return new float[]{px0 + (x - x0) / scale, py0 - (y - y0) / scale}; }
    private float[] artToWorld(float ax, float ay) { return new float[]{x0 + (ax - px0) * scale, y0 - (ay - py0) * scale}; }

    private void place(View v, float ax, float ay, boolean bottomAnchor) {
        float[] p = artToView(ax, ay);
        if (p == null) return;
        boolean inside = ax >= 0 && ay >= 0 && ax <= artW && ay <= artH;
        if (!inside) { v.setVisibility(View.GONE); return; }
        int w = v.getLayoutParams() != null && v.getLayoutParams().width > 0 ? v.getLayoutParams().width : (int) dp(26);
        int h = v.getLayoutParams() != null && v.getLayoutParams().height > 0 ? v.getLayoutParams().height : (int) dp(26);
        v.setX(p[0] - w / 2f);
        v.setY(bottomAnchor ? p[1] - h : p[1] - h / 2f);
    }

    private void layoutAll() {
        for (Pt p : pts) {
            if (p.view == null) continue;
            Cat c = cats.get(p.cat);
            float[] a = worldToArt(p.x, p.y);
            boolean inside = a[0] >= 0 && a[1] >= 0 && a[0] <= artW && a[1] <= artH;
            if (c == null || !c.on || !inside) { p.view.setVisibility(View.GONE); continue; }
            p.view.setVisibility(View.VISIBLE);
            place(p.view, a[0], a[1], false);
        }
        if (hasSel) { float[] a = worldToArt(selX, selY); pin.setVisibility(View.VISIBLE); place(pin, a[0], a[1], true); }
    }

    private void updateYou() {
        try {
            SAMP s = SAMP.getInstance();
            float[] c = s == null ? null : s.nativeGetPlayerCoords();
            if (c == null || c.length < 2) return;
            float[] a = worldToArt(c[0], c[1]);
            you.setVisibility(View.VISIBLE);
            place(you, a[0], a[1], false);
        } catch (Throwable ignored) { }
    }

    // ---------------------------------------------------------------- UI pieces
    private TextView chip(String glyph, int color, int sizeDp) {
        TextView t = new TextView(ctx);
        t.setText(glyph);
        t.setGravity(Gravity.CENTER);
        t.setTextSize(sizeDp >= 26 ? 13f : 11f);
        t.setTextColor(Color.WHITE);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        g.setStroke((int) dp(1.5f), Color.WHITE);
        t.setBackground(g);
        t.setLayoutParams(new FrameLayout.LayoutParams((int) dp(sizeDp), (int) dp(sizeDp)));
        return t;
    }

    private LinearLayout buildCard() {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding((int) dp(14), (int) dp(10), (int) dp(14), (int) dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#EE1E1146"));
        bg.setCornerRadius(dp(14));
        bg.setStroke((int) dp(1), Color.parseColor("#AA8B5CF6"));
        c.setBackground(bg);
        TextView title = new TextView(ctx);
        title.setTextColor(Color.WHITE); title.setTextSize(15f); title.setTypeface(null, android.graphics.Typeface.BOLD);
        TextView sub = new TextView(ctx);
        sub.setTextColor(Color.parseColor("#FFC4B5FD")); sub.setTextSize(11.5f);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, (int) dp(8), 0, 0);
        row.addView(button("SET GPS MARK", "#7C3AED", v -> sendGps()));
        row.addView(button("REMOVE MARK", "#475569", v -> { hud.sendServerCommand("/spgps off"); hasSel = false; pin.setVisibility(View.GONE); card.setVisibility(View.GONE); hint.setText("GPS mark removed"); }));
        row.addView(button("CLOSE", "#334155", v -> { card.setVisibility(View.GONE); }));
        c.addView(title); c.addView(sub); c.addView(row);
        c.setTag(row);
        return c;
    }

    private TextView button(String label, String color, View.OnClickListener l) {
        TextView b = new TextView(ctx);
        b.setText(label); b.setTextColor(Color.WHITE); b.setTextSize(11.5f); b.setTypeface(null, android.graphics.Typeface.BOLD);
        b.setGravity(Gravity.CENTER);
        b.setPadding((int) dp(12), (int) dp(8), (int) dp(12), (int) dp(8));
        GradientDrawable g = new GradientDrawable(); g.setColor(Color.parseColor(color)); g.setCornerRadius(dp(10));
        b.setBackground(g);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.rightMargin = (int) dp(6);
        b.setLayoutParams(lp);
        b.setOnClickListener(l);
        return b;
    }

    private void buildLegend() {
        View panel = root.findViewById(R.id.city_map_legend_panel);
        if (!(panel instanceof LinearLayout)) return;
        final LinearLayout lg = (LinearLayout) panel;
        View gps = root.findViewById(R.id.city_map_gps);
        TextView header = lg.getChildCount() > 0 && lg.getChildAt(0) instanceof TextView ? (TextView) lg.getChildAt(0) : null;
        for (int i = lg.getChildCount() - 1; i >= 0; i--) { View ch = lg.getChildAt(i); if (ch != header && ch != gps) lg.removeViewAt(i); }
        final android.widget.ScrollView sv = new android.widget.ScrollView(ctx);
        final LinearLayout rows = new LinearLayout(ctx);
        rows.setOrientation(LinearLayout.VERTICAL);
        sv.addView(rows);
        lg.addView(sv, header == null ? 0 : 1, new LinearLayout.LayoutParams(-1, 0, 1f));
        for (final Cat c : catList) {
            final TextView r = new TextView(ctx);
            r.setText(c.icon + "  " + c.name + " (" + c.count + ")");
            r.setTextColor(Color.WHITE); r.setTextSize(12.5f);
            r.setPadding((int) dp(6), (int) dp(7), (int) dp(6), (int) dp(7));
            r.setOnClickListener(v -> {
                c.on = !c.on;
                r.setAlpha(c.on ? 1f : 0.35f);
                layoutAll();
                hint.setText(c.name + (c.on ? " shown" : " hidden"));
            });
            rows.addView(r);
        }
        if (header != null) {
            header.setText("Legend  \u2304");
            header.setOnClickListener(v -> {
                boolean open = sv.getVisibility() == View.VISIBLE;
                sv.setVisibility(open ? View.GONE : View.VISIBLE);
                ((TextView) v).setText(open ? "Legend  \u2303" : "Legend  \u2304");
            });
        }
    }

    // ---------------------------------------------------------------- interaction
    private void selectPoint(Pt p) {
        selX = p.x; selY = p.y; hasSel = true;
        Cat c = cats.get(p.cat);
        cardTitle.setText((c != null ? c.icon + "  " : "") + p.name);
        cardSub.setText((c != null ? c.name : "") + "   X " + (int) p.x + "  Y " + (int) p.y);
        showCard(true);
        layoutAll();
    }

    private void showCard(boolean forPlace) {
        card.setVisibility(View.VISIBLE);
        card.bringToFront();
        View row = (View) card.getTag();
        if (row instanceof ViewGroup) ((ViewGroup) row).getChildAt(0).setVisibility(View.VISIBLE);
    }

    private void wireTouch() {
        final long[] down = new long[1];
        final float[] dxy = new float[2];
        final Runnable[] longPress = new Runnable[1];
        image.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    down[0] = System.currentTimeMillis(); dxy[0] = e.getX(); dxy[1] = e.getY();
                    final float lx = e.getX(), ly = e.getY();
                    longPress[0] = () -> { down[0] = -1; askCalibrate(lx, ly); };
                    ui.postDelayed(longPress[0], 700);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (Math.abs(e.getX() - dxy[0]) > dp(10) || Math.abs(e.getY() - dxy[1]) > dp(10)) ui.removeCallbacks(longPress[0]);
                    return true;
                case MotionEvent.ACTION_UP:
                    ui.removeCallbacks(longPress[0]);
                    if (down[0] > 0 && Math.abs(e.getX() - dxy[0]) < dp(10) && Math.abs(e.getY() - dxy[1]) < dp(10)) tapMap(e.getX(), e.getY());
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    ui.removeCallbacks(longPress[0]);
                    return true;
            }
            return true;
        });
    }

    private void tapMap(float vx, float vy) {
        float[] a = viewToArt(vx, vy);
        if (a == null || a[0] < 0 || a[1] < 0 || a[0] > artW || a[1] > artH) return;
        float[] w = artToWorld(a[0], a[1]);
        selX = w[0]; selY = w[1]; hasSel = true;
        cardTitle.setText("\uD83D\uDCCD  Selected location");
        cardSub.setText("X " + (int) w[0] + "  Y " + (int) w[1] + "   (hold on the map to calibrate)");
        showCard(false);
        layoutAll();
    }

    private void sendGps() {
        if (!hasSel) return;
        hud.sendServerCommand(String.format(Locale.US, "/spgps %d %d", (int) selX, (int) selY));
        hint.setText("GPS mark requested at X " + (int) selX + "  Y " + (int) selY);
        card.setVisibility(View.GONE);
        Toast.makeText(ctx, "GPS mark set - close the map to follow it", Toast.LENGTH_SHORT).show();
    }

    /** Long-press: "I am standing here" -> shifts the world origin so the player's real position lands on that spot. */
    private void askCalibrate(final float vx, final float vy) {
        float[] a = viewToArt(vx, vy);
        SAMP s = SAMP.getInstance();
        float[] me = null;
        try { me = s == null ? null : s.nativeGetPlayerCoords(); } catch (Throwable ignored) { }
        if (a == null || me == null || me.length < 2) { Toast.makeText(ctx, "Calibration needs you to be in the game world", Toast.LENGTH_SHORT).show(); return; }
        final float[] fa = a; final float[] fm = me;
        new android.app.AlertDialog.Builder(ctx)
            .setTitle("Calibrate map")
            .setMessage("Use this spot as your current position? Do this only if the blue dot is in the wrong place.")
            .setPositiveButton("Yes, I am here", (d, w) -> {
                // keep the scale; choose x0,y0 so that artToWorld(fa) == player position
                x0 = fm[0] - (fa[0] - px0) * scale;
                y0 = fm[1] + (fa[1] - py0) * scale;
                prefs.edit().putFloat("x0", x0).putFloat("y0", y0).apply();
                layoutAll(); updateYou();
                hint.setText("Map calibrated");
            })
            .setNeutralButton("Reset calibration", (d, w) -> { prefs.edit().clear().apply(); try { loadReset(); } catch (Exception ignored) { } layoutAll(); updateYou(); })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void loadReset() throws Exception {
        InputStream in = ctx.getAssets().open("map_points.json");
        byte[] b = new byte[in.available()]; int n = 0;
        while (n < b.length) { int r = in.read(b, n, b.length - n); if (r < 0) break; n += r; }
        in.close();
        JSONObject c = new JSONObject(new String(b, "UTF-8")).getJSONObject("calib");
        x0 = (float) c.getDouble("x0"); y0 = (float) c.getDouble("y0");
    }
}
