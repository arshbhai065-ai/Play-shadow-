package com.bkuzn.game.ui;

import android.R;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import com.bkuzn.game.SAMP;
import com.nvidia.devtech.NvEventQueueActivity;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class PauseOverlay {
    private final Activity mActivity;
    private Button mBtnChat;
    private Button mBtnFps;
    private TextView mClock;
    private TextView mCoords;
    private TextView mIdPing;
    private TextView mNick;
    private TextView mPauseTimer;
    private View mRoot;
    private Runnable mUpdateRunnable;
    private boolean mShown = false;
    private long mPauseStartTime = 0;
    private Handler mHandler = new Handler(Looper.getMainLooper());

    public PauseOverlay(Activity activity) {
        this.mActivity = activity;
        inflate();
    }

    private void inflate() {
        ViewGroup viewGroup = (ViewGroup) this.mActivity.findViewById(R.id.content);
        View viewInflate = LayoutInflater.from(this.mActivity).inflate(com.shadow.play.R.layout.pause_overlay, viewGroup, false);
        this.mRoot = viewInflate;
        viewGroup.addView(viewInflate);
        this.mNick = (TextView) this.mRoot.findViewById(com.shadow.play.R.id.pause_nick);
        this.mIdPing = (TextView) this.mRoot.findViewById(com.shadow.play.R.id.pause_id_ping);
        this.mCoords = (TextView) this.mRoot.findViewById(com.shadow.play.R.id.pause_coords);
        this.mClock = (TextView) this.mRoot.findViewById(com.shadow.play.R.id.pause_clock);
        this.mPauseTimer = (TextView) this.mRoot.findViewById(com.shadow.play.R.id.pause_timer);
        this.mBtnFps = (Button) this.mRoot.findViewById(com.shadow.play.R.id.pause_btn_fps);
        this.mBtnChat = (Button) this.mRoot.findViewById(com.shadow.play.R.id.pause_btn_chat);
        ((Button) this.mRoot.findViewById(com.shadow.play.R.id.pause_close)).setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.PauseOverlay.1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PauseOverlay.this.m194lambda$inflate$0$combkuzngameuiPauseOverlay(view);
            }
        });
        ((Button) this.mRoot.findViewById(com.shadow.play.R.id.pause_btn_reconnect)).setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.PauseOverlay.2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PauseOverlay.this.m195lambda$inflate$1$combkuzngameuiPauseOverlay(view);
            }
        });
        ((Button) this.mRoot.findViewById(com.shadow.play.R.id.pause_btn_fps)).setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.PauseOverlay.3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PauseOverlay.this.m196lambda$inflate$2$combkuzngameuiPauseOverlay(view);
            }
        });
        ((Button) this.mRoot.findViewById(com.shadow.play.R.id.pause_btn_chat)).setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.PauseOverlay.4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PauseOverlay.this.m197lambda$inflate$3$combkuzngameuiPauseOverlay(view);
            }
        });
        ((Button) this.mRoot.findViewById(com.shadow.play.R.id.pause_btn_exit)).setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.PauseOverlay.5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PauseOverlay.lambda$inflate$4(view);
            }
        });
        this.mRoot.setVisibility(8);
        this.mUpdateRunnable = new Runnable() { // from class: com.bkuzn.game.ui.PauseOverlay.6
            @Override // java.lang.Runnable
            public final void run() {
                PauseOverlay.this.m198lambda$inflate$5$combkuzngameuiPauseOverlay();
            }
        };
    }

    void m194lambda$inflate$0$combkuzngameuiPauseOverlay(View view) {
        closeFull();
    }

    void m195lambda$inflate$1$combkuzngameuiPauseOverlay(View view) {
        closeFull();
        sendCommand("/rec");
    }

    void m196lambda$inflate$2$combkuzngameuiPauseOverlay(View view) {
        SAMP samp = SAMP.getInstance();
        if (samp != null) {
            try {
                samp.nativeToggleFPS();
            } catch (Throwable unused) {
            }
            updateButtonStates();
        }
    }

    void m197lambda$inflate$3$combkuzngameuiPauseOverlay(View view) {
        SAMP samp = SAMP.getInstance();
        if (samp != null) {
            try {
                samp.nativeToggleChat();
            } catch (Throwable unused) {
            }
            updateButtonStates();
        }
    }

    static void lambda$inflate$4(View view) {
        SAMP samp = SAMP.getInstance();
        if (samp != null) {
            samp.exitGame();
        }
    }

    void m198lambda$inflate$5$combkuzngameuiPauseOverlay() {
        if (this.mShown) {
            updateInfo();
            this.mHandler.postDelayed(this.mUpdateRunnable, 500L);
        }
    }

    private void closeFull() {
        hide();
        SAMP samp = SAMP.getInstance();
        if (samp != null) {
            try {
                samp.nativeClosePauseMenu();
            } catch (Throwable unused) {
            }
        }
    }

    public void show() {
        if (this.mShown) {
            return;
        }
        this.mShown = true;
        this.mPauseStartTime = System.currentTimeMillis();
        this.mActivity.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.ui.PauseOverlay.7
            @Override // java.lang.Runnable
            public final void run() {
                PauseOverlay.this.m199lambda$show$6$combkuzngameuiPauseOverlay();
            }
        });
    }

    void m199lambda$show$6$combkuzngameuiPauseOverlay() {
        View view = this.mRoot;
        if (view != null) {
            view.setVisibility(0);
        }
        loadMapImage();
        updateInfo();
        updateButtonStates();
        this.mHandler.postDelayed(this.mUpdateRunnable, 500L);
    }

    public void hide() {
        if (this.mShown) {
            this.mShown = false;
            this.mHandler.removeCallbacks(this.mUpdateRunnable);
            this.mActivity.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.ui.PauseOverlay.8
                @Override // java.lang.Runnable
                public final void run() {
                    PauseOverlay.this.m193lambda$hide$7$combkuzngameuiPauseOverlay();
                }
            });
        }
    }

    void m193lambda$hide$7$combkuzngameuiPauseOverlay() {
        View view = this.mRoot;
        if (view != null) {
            view.setVisibility(8);
        }
    }

    public boolean isVisible() {
        return this.mShown;
    }

    private void updateInfo() {
        SAMP samp = SAMP.getInstance();
        if (samp == null) {
            return;
        }
        try {
            if (this.mClock != null) {
                this.mClock.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
            }
            if (this.mPauseTimer != null) {
                long jCurrentTimeMillis = (System.currentTimeMillis() - this.mPauseStartTime) / 1000;
                this.mPauseTimer.setText(String.format(Locale.US, "Paused: %d:%02d", Long.valueOf(jCurrentTimeMillis / 60), Long.valueOf(jCurrentTimeMillis % 60)));
            }
            float[] fArrNativeGetPlayerCoords = samp.nativeGetPlayerCoords();
            TextView textView = this.mCoords;
            if (textView != null && fArrNativeGetPlayerCoords != null && fArrNativeGetPlayerCoords.length == 3) {
                textView.setText(String.format(Locale.US, "X: %.1f   Y: %.1f   Z: %.1f", Float.valueOf(fArrNativeGetPlayerCoords[0]), Float.valueOf(fArrNativeGetPlayerCoords[1]), Float.valueOf(fArrNativeGetPlayerCoords[2])));
                updateMapMarker(fArrNativeGetPlayerCoords[0], fArrNativeGetPlayerCoords[1]);
            }
            String strNativeGetLocalPlayerNick = samp.nativeGetLocalPlayerNick();
            TextView textView2 = this.mNick;
            if (textView2 != null && strNativeGetLocalPlayerNick != null) {
                textView2.setText(strNativeGetLocalPlayerNick);
            }
            int iNativeGetLocalPlayerId = samp.nativeGetLocalPlayerId();
            int iNativeGetLocalPlayerPing = samp.nativeGetLocalPlayerPing();
            TextView textView3 = this.mIdPing;
            if (textView3 != null) {
                textView3.setText("ID: " + iNativeGetLocalPlayerId + "    Ping: " + iNativeGetLocalPlayerPing + " ms");
            }
        } catch (Throwable unused) {
        }
    }

    private void updateMapMarker(float f, float f2) {
        View viewFindViewById = this.mRoot.findViewById(com.shadow.play.R.id.pause_map_marker);
        View viewFindViewById2 = this.mRoot.findViewById(com.shadow.play.R.id.pause_map_container);
        if (viewFindViewById == null || viewFindViewById2 == null) {
            return;
        }
        int width = viewFindViewById2.getWidth();
        int height = viewFindViewById2.getHeight();
        if (width == 0 || height == 0) {
            return;
        }
        viewFindViewById.setX((width * ((f + 3000.0f) / 6000.0f)) - (viewFindViewById.getWidth() / 2.0f));
        viewFindViewById.setY((height * (1.0f - ((f2 + 3000.0f) / 6000.0f))) - (viewFindViewById.getHeight() / 2.0f));
    }

    private void loadMapImage() {
        Bitmap bitmapDecodeFile;
        ImageView imageView = (ImageView) this.mRoot.findViewById(com.shadow.play.R.id.pause_map_image);
        if (imageView == null) {
            return;
        }
        File file = new File("/storage/emulated/0/Android/data/com.shadow.play/files/map.png");
        if (!file.exists()) {
            file = new File("/storage/emulated/0/Android/Data/com.shadow.play/files/map.png");
        }
        if (file.exists() && (bitmapDecodeFile = BitmapFactory.decodeFile(file.getAbsolutePath())) != null) {
            imageView.setImageBitmap(bitmapDecodeFile);
        } else {
            imageView.setBackgroundColor(-15065554);
        }
    }

    private void updateButtonStates() {
        SAMP samp = SAMP.getInstance();
        if (samp == null) {
            return;
        }
        try {
            if (this.mBtnFps != null) {
                this.mBtnFps.setText(samp.nativeIsFPSVisible() ? "FPS: ON" : "FPS: OFF");
            }
            if (this.mBtnChat != null) {
                this.mBtnChat.setText(samp.nativeIsChatVisible() ? "Chat: ON" : "Chat: OFF");
            }
        } catch (Throwable unused) {
        }
    }

    private void sendCommand(String str) {
        try {
            byte[] bytes = str.getBytes();
            NvEventQueueActivity nvEventQueueActivity = NvEventQueueActivity.getInstance();
            if (nvEventQueueActivity != null) {
                nvEventQueueActivity.sendCommand(bytes);
            }
        } catch (Throwable unused) {
        }
    }
}
