package com.bkuzn.game.ui;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.MotionEvent;

// Tap-and-hold on the 3D world: after HOLD_MS without moving, the normalized screen
// position is sent to the gamemode (/sptap x y aspect). The server projects its camera
// onto nearby players/vehicles and opens the native tap menu for the one that was touched.
// Touches are only observed (never consumed), so camera and controls keep working.
public class WorldTap {
    private static final long HOLD_MS = 550L;

    private final Hud hud;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private float downX, downY;
    private int pointerId = -1;
    private int w = 1, h = 1;
    private float moveSlop = 24f;
    private Runnable pending;

    public WorldTap(Hud hud) {
        this.hud = hud;
    }

    private boolean overlayShown() {
        try {
            if (hud.hubGui != null && hud.hubGui.isShown()) return true;
            if (hud.tabletGui != null && hud.tabletGui.isShown()) return true;
            if (hud.uiGui != null && hud.uiGui.isShown()) return true;
            if (hud.tabletHomeGui != null && hud.tabletHomeGui.isShown()) return true;
            if (hud.reportGui != null && hud.reportGui.isShown()) return true;
        } catch (Throwable ignored) {
        }
        return false;
    }

    private void cancel() {
        if (pending != null) {
            handler.removeCallbacks(pending);
            pending = null;
        }
        pointerId = -1;
    }

    public void onTouch(MotionEvent ev, Activity act) {
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            cancel();
            if (overlayShown()) return;
            DisplayMetrics dm = act.getResources().getDisplayMetrics();
            w = Math.max(1, dm.widthPixels);
            h = Math.max(1, dm.heightPixels);
            moveSlop = 12f * dm.density;
            downX = ev.getX();
            downY = ev.getY();
            float nx = downX / w, ny = downY / h;
            // ignore the HUD zones: left joystick/buttons, right buttons, top bar
            if (nx < 0.22f || nx > 0.86f || ny < 0.16f || ny > 0.92f) return;
            pointerId = ev.getPointerId(0);
            final float fx = nx, fy = ny, aspect = (float) w / (float) h;
            pending = new Runnable() {
                @Override
                public void run() {
                    pending = null;
                    pointerId = -1;
                    if (overlayShown()) return;
                    hud.sendServerCommand(String.format(java.util.Locale.US, "/sptap %.3f %.3f %.3f", fx, fy, aspect));
                }
            };
            handler.postDelayed(pending, HOLD_MS);
        } else if (pending != null) {
            if (action == MotionEvent.ACTION_MOVE) {
                int idx = ev.findPointerIndex(pointerId);
                if (idx < 0) {
                    cancel();
                    return;
                }
                if (Math.abs(ev.getX(idx) - downX) > moveSlop || Math.abs(ev.getY(idx) - downY) > moveSlop) cancel();
            } else {
                cancel();
            }
        }
    }
}
