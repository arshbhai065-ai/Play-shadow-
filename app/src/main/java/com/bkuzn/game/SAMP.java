package com.bkuzn.game;

import android.app.ActivityManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.WindowManager;
import com.bkuzn.game.ui.AttachEdit;
import com.bkuzn.game.ui.ChatView;
import com.bkuzn.game.ui.CustomKeyboard;
import com.bkuzn.game.ui.Hud;
import com.bkuzn.game.ui.LoadingScreen;
import com.bkuzn.game.ui.PauseOverlay;
import com.bkuzn.game.ui.dialog.DialogManager;
import com.bkuzn.game.ui.tab.Tab;
import com.bkuzn.launcher.config.LauncherConfig;
import com.bkuzn.launcher.utils.Utils;
import com.bumptech.glide.load.Key;
import com.google.common.net.HttpHeaders;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.HttpsURLConnection;
import org.ini4j.Wini;

/* JADX INFO: loaded from: classes.dex */
public class SAMP extends GTASA implements CustomKeyboard.InputListener, HeightProvider.HeightListener {
    private static final String TAG = "SAMP";
    private static SAMP instance;
    private AttachEdit mAttachEdit;
    private ChatView mChatView;
    private DialogManager mDialog;
    private HeightProvider mHeightProvider;
    private CustomKeyboard mKeyboard;
    private LoadingScreen mLoadingScreen;
    private PauseOverlay mPauseOverlay;
    private boolean isInitializing = false;
    private boolean isInitialized = false;
    private Handler mHandler = new Handler();
    private volatile boolean _inputInProgress = false;

    private void clearServerFromSettings() {
    }

    private native void onInputEnd(byte[] bArr);

    public native void initializeSAMP();

    public native void nativeClosePauseMenu();

    public native int nativeGetLocalPlayerId();

    public native String nativeGetLocalPlayerNick();

    public native int nativeGetLocalPlayerPing();

    public native float[] nativeGetPlayerCoords();

    public native boolean nativeIsChatVisible();

    public native boolean nativeIsFPSVisible();

    public native void nativeToggleChat();

    public native void nativeToggleFPS();

    public native void onEventBackPressed();

    public native void sendDialogResponse(int i, int i2, int i3, byte[] bArr);

    public static SAMP getInstance() {
        return instance;
    }

    public ChatView getChatView() {
        return this.mChatView;
    }

    @Override // android.app.Activity
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        // Brevo: tap-and-hold on the 3D world opens the player/vehicle tap menu
        try {
            if (this.mHud != null && this.mHud.worldTap != null) this.mHud.worldTap.onTouch(motionEvent, this);
        } catch (Throwable ignored) {
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    public Hud getHud() {
        return this.mHud;
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity
    public void showTab() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.1
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mTab != null) {
                    try {
                        SAMP.this.mTab.show(true);
                    } catch (Throwable th) {
                        Log.e(SAMP.TAG, "showTab error: " + th.getMessage());
                    }
                }
            }
        });
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity
    public void showTabWindow() {
        showTab();
    }

    public void hideTab() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.2
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mTab != null) {
                    try {
                        SAMP.this.mTab.close();
                    } catch (Throwable th) {
                        Log.e(SAMP.TAG, "hideTab error: " + th.getMessage());
                    }
                }
            }
        });
    }

    public void clearTab() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.3
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mTab != null) {
                    try {
                        SAMP.this.mTab.clearStat();
                    } catch (Throwable th) {
                        Log.e(SAMP.TAG, "clearTab error: " + th.getMessage());
                    }
                }
            }
        });
    }

    public void setTab(final int i, final String str, final int i2, final int i3) {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.4
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mTab != null) {
                    try {
                        SAMP.this.mTab.setStat(Integer.valueOf(i), str, Integer.valueOf(i2), Integer.valueOf(i3));
                    } catch (Throwable th) {
                        Log.e(SAMP.TAG, "setTab error: " + th.getMessage());
                    }
                }
            }
        });
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity
    public void setTabStat(int i, String str, int i2, int i3) {
        setTab(i, str, i2, i3);
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity
    public void updateHudInfo(final int i, final int i2, final int i3, final int i4, final int i5, final int i6, final int i7, final int i8, int i9, int i10, int i11) {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.5
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mHud != null) {
                    try {
                        SAMP.this.mHud.UpdateHudInfo(i, i2, i4, i5, 0, i6, i7, i3, 0, 0, i8);
                    } catch (Throwable th) {
                        Log.e(SAMP.TAG, "updateHudInfo error: " + th.getMessage());
                    }
                }
            }
        });
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity
    public void showHud() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.6
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mHud != null) {
                    try {
                        SAMP.this.mHud.ShowHud();
                    } catch (Throwable th) {
                        Log.e(SAMP.TAG, "showHud error: " + th.getMessage());
                    }
                }
            }
        });
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity
    public void hideHud() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.7
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mHud != null) {
                    try {
                        SAMP.this.mHud.HideHud();
                    } catch (Throwable th) {
                        Log.e(SAMP.TAG, "hideHud error: " + th.getMessage());
                    }
                }
            }
        });
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity
    public void updateSpeedInfo(final int i, final int i2, final int i3, final int i4, final int i5, final int i6, final int i7, final int i8) {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.8
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mSpeedometer != null) {
                    try {
                        SAMP.this.mSpeedometer.UpdateSpeedInfo(i, i2, i3, i8, i4, i5, i7, i6);
                    } catch (Throwable th) {
                        Log.e(SAMP.TAG, "updateSpeedInfo error: " + th.getMessage());
                    }
                }
            }
        });
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity
    public void showSpeed() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.9
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mSpeedometer != null) {
                    try {
                        SAMP.this.mSpeedometer.ShowSpeed();
                    } catch (Throwable th) {
                        Log.e(SAMP.TAG, "showSpeed error: " + th.getMessage());
                    }
                }
            }
        });
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity
    public void hideSpeed() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.10
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mSpeedometer != null) {
                    try {
                        SAMP.this.mSpeedometer.HideSpeed();
                    } catch (Throwable th) {
                        Log.e(SAMP.TAG, "hideSpeed error: " + th.getMessage());
                    }
                }
            }
        });
    }

    public void showLoadingScreen() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.11
            @Override // java.lang.Runnable
            public void run() {
                try {
                    if (SAMP.this.mLoadingScreen != null) {
                        SAMP.this.mLoadingScreen.show();
                        SAMP.this.mHandler.postDelayed(new Runnable() { // from class: com.bkuzn.game.SAMP.11.1
                            @Override // java.lang.Runnable
                            public void run() {
                                try {
                                    if (SAMP.this.mLoadingScreen == null || !SAMP.this.mLoadingScreen.isVisible()) {
                                        return;
                                    }
                                    SAMP.this.mLoadingScreen.hide();
                                } catch (Throwable unused) {
                                }
                            }
                        }, 50000L);
                    }
                } catch (Throwable th) {
                    Log.e(SAMP.TAG, "showLoadingScreen error: " + th.getMessage(), th);
                }
            }
        });
    }

    public void hideLoadingScreen() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.12
            @Override // java.lang.Runnable
            public void run() {
                try {
                    if (SAMP.this.mLoadingScreen == null || !SAMP.this.mLoadingScreen.isVisible()) {
                        return;
                    }
                    SAMP.this.mLoadingScreen.hide();
                } catch (Throwable th) {
                    Log.e(SAMP.TAG, "hideLoadingScreen error: " + th.getMessage(), th);
                }
            }
        });
    }

    private void syncDeviceState() {
        new Thread(new Runnable() { // from class: com.bkuzn.game.SAMP.13
            @Override // java.lang.Runnable
            public final void run() {
                SAMP.this.m141lambda$syncDeviceState$0$combkuzngameSAMP();
            }
        }).start();
    }

    void m141lambda$syncDeviceState$0$combkuzngameSAMP() {
        try {
            String string = Settings.Secure.getString(getContentResolver(), "android_id");
            HttpsURLConnection httpsURLConnection = (HttpsURLConnection) new URL("".replace("launcher_config.json", "web/stats.php")).openConnection();
            httpsURLConnection.setRequestMethod("POST");
            httpsURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json");
            httpsURLConnection.setRequestProperty("User-Agent", "BRP/612622272");
            httpsURLConnection.setDoOutput(true);
            httpsURLConnection.setConnectTimeout(5000);
            httpsURLConnection.setReadTimeout(5000);
            httpsURLConnection.getOutputStream().write(("{\"device_id\":\"" + string + "\",\"version\":\"1.0\",\"config_url\":\"\"}").getBytes());
            httpsURLConnection.getOutputStream().close();
            httpsURLConnection.getResponseCode();
            httpsURLConnection.disconnect();
        } catch (Exception unused) {
        }
    }

    public void setPauseState(final boolean z) {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.14
            @Override // java.lang.Runnable
            public void run() {
                if (z) {
                    // The GTA pause/map menu is replaced by the City Map screen.
                    try {
                        if (SAMP.this.mHud != null) {
                            SAMP.this.mHud.openCityMap();
                            SAMP.this.nativeClosePauseMenu();
                        }
                    } catch (Throwable ignored) {
                    }
                    if (SAMP.this.mDialog != null) {
                        SAMP.this.mDialog.hideWithoutReset();
                    }
                    if (SAMP.this.mAttachEdit != null) {
                        SAMP.this.mAttachEdit.hideWithoutReset();
                        return;
                    }
                    return;
                }
                if (SAMP.this.mDialog != null && SAMP.this.mDialog.isShow) {
                    SAMP.this.mDialog.showWithOldContent();
                }
                if (SAMP.this.mAttachEdit == null || !SAMP.this.mAttachEdit.isShow) {
                    return;
                }
                SAMP.this.mAttachEdit.showWithoutReset();
            }
        });
    }

    public void exitGame() {
        // Brevo Firebase guard: never let Crashlytics kill the game on exit.
        try { FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(false); } catch (Throwable ignored) { }
        finishAndRemoveTask();
        System.exit(0);
    }

    public void showPauseOverlay() {
        if (this.mHud != null) {
            this.mHud.openCityMap();
        }
    }

    // Launcher settings panel (reconnect / FPS / chat), opened from the City Map gear icon.
    public void showSettingsPanel() {
        PauseOverlay pauseOverlay = this.mPauseOverlay;
        if (pauseOverlay != null) {
            pauseOverlay.show();
        }
    }

    public void hidePauseOverlay() {
        PauseOverlay pauseOverlay = this.mPauseOverlay;
        if (pauseOverlay != null) {
            pauseOverlay.hide();
        }
    }

    public void showDialog(final int i, final int i2, byte[] bArr, byte[] bArr2, byte[] bArr3, byte[] bArr4) {
        final String strDecodeSAMPString = decodeSAMPString(bArr);
        final String strDecodeSAMPString2 = decodeSAMPString(bArr2);
        final String strDecodeSAMPString3 = decodeSAMPString(bArr3);
        final String strDecodeSAMPString4 = decodeSAMPString(bArr4);
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.15
            @Override // java.lang.Runnable
            public final void run() {
                SAMP.this.m140lambda$showDialog$1$combkuzngameSAMP(i, i2, strDecodeSAMPString, strDecodeSAMPString2, strDecodeSAMPString3, strDecodeSAMPString4);
            }
        });
    }

    public void showDialog(final int i, final int i2, final String str, final String str2, final String str3, final String str4) {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.16
            @Override // java.lang.Runnable
            public void run() {
                SAMP.this.m140lambda$showDialog$1$combkuzngameSAMP(i, i2, str, str2, str3, str4);
            }
        });
    }

    public void showDialogWindow(int i, int i2, byte[] bArr, byte[] bArr2, byte[] bArr3, byte[] bArr4) {
        showDialog(i, i2, bArr, bArr2, bArr3, bArr4);
    }

    public void showDialogWindow(int i, int i2, String str, String str2, String str3, String str4) {
        showDialog(i, i2, str, str2, str3, str4);
    }

    public void hideDialog() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.17
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mDialog != null) {
                    SAMP.this.mDialog.Hide();
                }
            }
        });
    }

    public void closeDialog() {
        hideDialog();
    }

    void m140lambda$showDialog$1$combkuzngameSAMP(int i, int i2, String str, String str2, String str3, String str4) {
        try {
            DialogManager dialogManager = this.mDialog;
            if (dialogManager != null) {
                dialogManager.show(i, i2, str, str2, str3, str4);
            }
            ChatView chatView = this.mChatView;
            if (chatView == null || !chatView.isInputActive()) {
                return;
            }
            this.mChatView.hideInput();
        } catch (Throwable th) {
            Log.e(TAG, "showDialog error: " + th.getMessage(), th);
        }
    }

    @Override // com.bkuzn.game.ui.CustomKeyboard.InputListener
    public void OnInputEnd(String str) {
        byte[] bytes;
        if (str == null || str.isEmpty() || this._inputInProgress) {
            return;
        }
        this._inputInProgress = true;
        try {
            try {
                bytes = str.getBytes("windows-1251");
            } catch (Exception unused) {
                bytes = str.getBytes();
            }
            if (bytes != null && bytes.length > 0) {
                try {
                    if (str.startsWith("/")) {
                        sendClientCommand(bytes);
                    } else {
                        onInputEnd(bytes);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "onInputEnd error: " + e.getMessage());
                } catch (UnsatisfiedLinkError e2) {
                    Log.e(TAG, e2.getMessage());
                }
            }
        } finally {
            this._inputInProgress = false;
        }
    }

    public void showKeyboard() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.18
            @Override // java.lang.Runnable
            public void run() {
                Log.d("AXL", "showKeyboard() -> opening ChatView custom keyboard");
                if (SAMP.this.mChatView != null) {
                    SAMP.this.mChatView.showInput();
                }
            }
        });
    }

    public void hideKeyboard() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.19
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mChatView != null) {
                    SAMP.this.mChatView.hideInput();
                }
            }
        });
    }

    public void addChatMessageToView(final byte[] bArr, final int i) {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.20
            @Override // java.lang.Runnable
            public final void run() {
                SAMP.this.m136lambda$addChatMessageToView$2$combkuzngameSAMP(bArr, i);
            }
        });
    }

    public static String decodeSAMPString(byte[] bArr) {
        if (bArr == null || bArr.length == 0) {
            return "";
        }
        try {
            try {
                CharsetDecoder charsetDecoderNewDecoder = StandardCharsets.UTF_8.newDecoder();
                charsetDecoderNewDecoder.onMalformedInput(CodingErrorAction.REPORT);
                charsetDecoderNewDecoder.onUnmappableCharacter(CodingErrorAction.REPORT);
                return charsetDecoderNewDecoder.decode(ByteBuffer.wrap(bArr)).toString();
            } catch (Exception unused) {
                return new String(bArr, StandardCharsets.ISO_8859_1);
            }
        } catch (Exception unused2) {
            try {
                return new String(bArr, "windows-1251");
            } catch (java.io.UnsupportedEncodingException e) {
                return new String(bArr);
            }
        }
    }

    void m136lambda$addChatMessageToView$2$combkuzngameSAMP(byte[] bArr, int i) {
        String text = decodeSAMPString(bArr);
        // Brevo: the server asks for the spawn choice with a hidden marker.
        // Answer with the choice made on the launcher Spawn screen and keep the marker out of chat.
        if (text != null && text.contains("[SPUI]")) {
            try {
                if (this.mHud != null && this.mHud.uiGui != null) this.mHud.uiGui.handle(text);
            } catch (Throwable ignored) {
            }
            return;
        }
        if (text != null && text.contains("[SPLOGIN]")) {
            answerLoginRequest();
            return;
        }
        if (text != null && text.contains("[SPSKIN]")) {
            answerSkinRequest();
            return;
        }
        if (text != null && text.contains("[SPSPAWN]")) {
            answerSpawnRequest();
            return;
        }
        if (this.mChatView != null) {
            this.mChatView.addMessage(text, i);
        }
    }

    // The server asks for the password with the hidden [SPLOGIN] marker instead of its own dialog.
    // Answer once with the password typed on the launcher Password screen (memory first, then the
    // persisted copy). If none is available the server opens its dialog after 3 seconds.
    private void answerLoginRequest() {
        try {
            String pw = com.bkuzn.game.ui.Damp.password_login;
            android.content.SharedPreferences prefs = getSharedPreferences("shadowplay_ui", MODE_PRIVATE);
            if (pw == null || pw.length() == 0) pw = prefs.getString("sp_login_pw", "");
            if (pw != null && pw.length() > 0) {
                sendClientCommand(Hud.gate("/spauth " + pw).getBytes());
                com.bkuzn.game.ui.Damp.takeAutoLoginPassword();
                prefs.edit().remove("sp_login_pw").apply();
            }
        } catch (Throwable ignored) {
        }
    }

    // New account: the server announces its first (random) skin with [SPSKIN]; answer with the skin chosen in the
    // 3D character creator. The server validates it (6 allowed skins, gender must match) and applies it.
    private void answerSkinRequest() {
        try {
            if (com.bkuzn.game.ui.Damp.newCharacter && !com.bkuzn.game.ui.Damp.skinSent && com.bkuzn.game.ui.Damp.selectedSkinId > 0) {
                com.bkuzn.game.ui.Damp.skinSent = true;
                sendClientCommand(Hud.gate("/spskin " + com.bkuzn.game.ui.Damp.selectedSkinId).getBytes());
            }
        } catch (Throwable ignored) {
        }
    }

    // 1 = city start, 2 = last location, 3 = housing, 4 = faction, 5 = family
    private void answerSpawnRequest() {
        try {
            // Brevo durable login session: login succeeded - drop the persisted password.
            try { getSharedPreferences("shadowplay_ui", MODE_PRIVATE).edit().remove("sp_login_pw").apply(); } catch (Throwable ignored) { }
            String choice = com.bkuzn.game.ui.Damp.spawnChoice;
            if (choice == null || choice.equals("train")) {
                android.content.SharedPreferences prefs = getSharedPreferences("shadowplay_ui", MODE_PRIVATE);
                int slot = prefs.getInt("selected_char", 1);
                choice = prefs.getString("spawn_choice_" + slot, "default");
            }
            int code = 1;
            if ("last".equals(choice)) code = 2;
            else if ("housing".equals(choice)) code = 3;
            else if ("faction".equals(choice)) code = 4;
            else if ("family".equals(choice)) code = 5;
            sendClientCommand(Hud.gate("/spawnchoice " + code).getBytes());
        } catch (Throwable ignored) {
        }
    }

    public void addPlayerChatMessage(final byte[] bArr, final int i, final byte[] bArr2) {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.21
            @Override // java.lang.Runnable
            public final void run() {
                SAMP.this.m137lambda$addPlayerChatMessage$3$combkuzngameSAMP(bArr, bArr2, i);
            }
        });
    }

    void m137lambda$addPlayerChatMessage$3$combkuzngameSAMP(byte[] bArr, byte[] bArr2, int i) {
        if (this.mChatView != null) {
            this.mChatView.addChatMessage(decodeSAMPString(bArr), i, decodeSAMPString(bArr2));
        }
    }

    public void showChatView() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.22
            @Override // java.lang.Runnable
            public final void run() {
                SAMP.this.m139lambda$showChatView$4$combkuzngameSAMP();
            }
        });
    }

    void m139lambda$showChatView$4$combkuzngameSAMP() {
        ChatView chatView = this.mChatView;
        if (chatView != null) {
            chatView.showChat();
        }
    }

    public void hideChatView() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.23
            @Override // java.lang.Runnable
            public final void run() {
                SAMP.this.m138lambda$hideChatView$5$combkuzngameSAMP();
            }
        });
    }

    void m138lambda$hideChatView$5$combkuzngameSAMP() {
        ChatView chatView = this.mChatView;
        if (chatView != null) {
            chatView.hideChat();
        }
    }

    public void toggleChatView() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.24
            @Override // java.lang.Runnable
            public final void run() {
                SAMP.this.m142lambda$toggleChatView$6$combkuzngameSAMP();
            }
        });
    }

    void m142lambda$toggleChatView$6$combkuzngameSAMP() {
        ChatView chatView = this.mChatView;
        if (chatView != null) {
            chatView.toggleChat();
        }
    }

    public void showEditObject() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.25
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mAttachEdit != null) {
                    SAMP.this.mAttachEdit.show();
                }
            }
        });
    }

    public void hideEditObject() {
        runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.26
            @Override // java.lang.Runnable
            public void run() {
                if (SAMP.this.mAttachEdit != null) {
                    SAMP.this.mAttachEdit.hide();
                }
            }
        });
    }

    private void setFullScreenMode() {
        getWindow().getDecorView().setSystemUiVisibility(5894);
        getWindow().setFlags(512, 512);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams attributes = getWindow().getAttributes();
            attributes.layoutInDisplayCutoutMode = 1;
            getWindow().setAttributes(attributes);
        }
    }

    private void performRealSampInitialization() {
        if (this.isInitializing || this.isInitialized) {
            return;
        }
        this.isInitializing = true;
        new Thread(new Runnable() { // from class: com.bkuzn.game.SAMP.27
            @Override // java.lang.Runnable
            public void run() {
                try {
                    try {
                        Thread.sleep(5000L);
                            SAMP.this.isInitialized = true;
                            SAMP.this.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.SAMP.27.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    SAMP.this.getSharedPreferences("game_prefs", 0).edit().putBoolean("hud_shown", true).apply();
                                }
                            });
                    } catch (InterruptedException e2) {
                        Log.e(SAMP.TAG, "performRealSampInitialization interrupted: " + e2.getMessage());
                    } catch (Exception e) {
                        Log.e(SAMP.TAG, "performRealSampInitialization error: " + e.getMessage());
                    }
                } finally {
                    SAMP.this.isInitializing = false;
                }
            }
        }).start();
    }

    private void writeSettingsTo(File file) {
        try {
            if (!file.exists()) {
                file.mkdirs();
            }
            File file2 = new File(file, "settings.ini");
            String playerName = Utils.getPlayerName();
            String strTrim = (playerName == null || playerName.trim().isEmpty()) ? "Player" : playerName.trim();
            String str = "";
            if (file2.exists()) {
                try {
                    Wini wini = new Wini(file2);
                    String str2 = wini.get("client", "name");
                    if (str2 != null && !str2.trim().isEmpty()) {
                        strTrim = str2.trim();
                    }
                    String str3 = wini.get("client", "password");
                    if (str3 != null) {
                        str = str3;
                    }
                } catch (Exception unused) {
                }
            }
            String activeIp = LauncherConfig.getActiveIp(this);
            int activePort = LauncherConfig.getActivePort(this);
            try {
                ActivityManager activityManager = (ActivityManager) getSystemService("activity");
                if (activityManager != null && !activityManager.isLowRamDevice()) {
                    ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
                    activityManager.getMemoryInfo(memoryInfo);
                    if (memoryInfo.totalMem > 0) {
                        long j = memoryInfo.totalMem;
                    }
                }
            } catch (Throwable unused2) {
            }
            StringBuilder sb = new StringBuilder();
            sb.append("[client]\n");
            sb.append("name=").append(strTrim).append("\n");
            sb.append("host=").append(activeIp).append("\n");
            sb.append("port=").append(activePort).append("\n");
            if (!str.isEmpty()) {
                sb.append("password=").append(str).append("\n");
            }
            sb.append("\n[gui]\n");
            sb.append("androidkeyboard=true\n");
            sb.append("androidKeyboard=true\n");
            sb.append("keyboard=1\n");
            sb.append("fpsinfo=false\n");
            sb.append("fps=true\n");
            sb.append("FPSLimit=60\n");
            sb.append("cutout=false\n");
            sb.append("firstperson=true\n");
            sb.append("hparmourtext=true\n");
            sb.append("Font=arial.ttf\n");
            sb.append("PassengerTextureSize=20\n");
            sb.append("snow=false\n");
            sb.append("\n[debug]\n");
            sb.append("debug=false\n");
            sb.append("online=true\n");
            FileOutputStream fileOutputStream = new FileOutputStream(file2, false);
            fileOutputStream.write(sb.toString().getBytes(Key.STRING_CHARSET_NAME));
            fileOutputStream.flush();
            fileOutputStream.close();
            Log.i(TAG, "Server written to: " + file2.getAbsolutePath() + " -> " + activeIp + ":" + activePort);
        } catch (Throwable th) {
            Log.e(TAG, "writeSettingsTo error for " + file + ": " + th.getMessage());
        }
    }

    private void ensureCustomDataFiles() {
        extractAssetToDirs("data/timecyc.dat");
        extractAssetToDirs("data/colorcycle.dat");
        removeCorruptedGtaSaSet();
        extractAssetToDirsIfMissing("launcher_config.json");
        extractAssetToDirsIfMissing("data/peds.ide");
        extractAssetToDirsIfMissing("models/vincent.dff");
        extractAssetToDirsIfMissing("models/vincent.txd");
        extractAssetToDirsIfMissing("models/yosemite.dff");
        extractAssetToDirsIfMissing("models/yosemite.txd");
        extractAssetToDirsIfMissing("models/mesa.dff");
        extractAssetToDirsIfMissing("models/mesa.txd");
        extractAssetToDirsIfMissing("models/windsor.dff");
        extractAssetToDirsIfMissing("models/windsor.txd");
    }

    private void removeCorruptedGtaSaSet() {
        String[] strArr = {"/storage/emulated/0/Android/data/com.shadow.play/files", "/storage/emulated/0/Android/Data/com.shadow.play/files", Environment.getExternalStorageDirectory() + "/Android/data/com.shadow.play/files", Environment.getExternalStorageDirectory() + "/Android/Data/com.shadow.play/files"};
        for (int i = 0; i < 4; i++) {
            try {
                File file = new File(strArr[i], "gta_sa.set");
                if (file.exists()) {
                    file.delete();
                    Log.i(TAG, "Deleted gta_sa.set to prevent crash: " + file.getAbsolutePath());
                }
            } catch (Throwable unused) {
            }
        }
        try {
            File externalFilesDir = getExternalFilesDir(null);
            if (externalFilesDir != null) {
                File file2 = new File(externalFilesDir, "gta_sa.set");
                if (file2.exists()) {
                    file2.delete();
                }
            }
        } catch (Throwable unused2) {
        }
    }

    private void extractAssetToDirsIfMissing(String str) {
        String[] strArr = {"/storage/emulated/0/Android/data/com.shadow.play/files", "/storage/emulated/0/Android/Data/com.shadow.play/files", Environment.getExternalStorageDirectory() + "/Android/data/com.shadow.play/files", Environment.getExternalStorageDirectory() + "/Android/Data/com.shadow.play/files"};
        for (int i = 0; i < 4; i++) {
            File file = new File(strArr[i], str);
            if (!file.exists()) {
                extractAssetToFile(str, file);
            }
        }
    }

    private void extractAssetToDirs(String str) {
        extractAssetToFile(str, new File(Environment.getExternalStorageDirectory(), "Android/data/com.shadow.play/files/" + str));
        extractAssetToFile(str, new File(Environment.getExternalStorageDirectory(), "Android/Data/com.shadow.play/files/" + str));
        extractAssetToFile(str, new File("/storage/emulated/0/Android/data/com.shadow.play/files/" + str));
        extractAssetToFile(str, new File("/storage/emulated/0/Android/Data/com.shadow.play/files/" + str));
        try {
            File externalFilesDir = getExternalFilesDir(null);
            if (externalFilesDir != null) {
                extractAssetToFile(str, new File(externalFilesDir, str));
            }
        } catch (Throwable unused) {
        }
    }

    private void extractAssetToFile(String str, File file) {
        try {
            InputStream inputStreamOpen = getAssets().open(str);
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            byte[] bArr = new byte[8192];
            while (true) {
                int i = inputStreamOpen.read(bArr);
                if (i > 0) {
                    fileOutputStream.write(bArr, 0, i);
                } else {
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    inputStreamOpen.close();
                    Log.i(TAG, "Extracted asset " + str + " -> " + file.getAbsolutePath());
                    return;
                }
            }
        } catch (Throwable th) {
            Log.e(TAG, "extractAssetToFile error: " + th.getMessage());
        }
    }

    private void ensureSettingsIni() {
        writeSettingsTo(new File(Environment.getExternalStorageDirectory(), "Android/data/com.shadow.play/files/SAMP"));
        writeSettingsTo(new File(Environment.getExternalStorageDirectory(), "Android/Data/com.shadow.play/files/SAMP"));
        writeSettingsTo(new File("/storage/emulated/0/Android/data/com.shadow.play/files/SAMP"));
        writeSettingsTo(new File("/storage/emulated/0/Android/Data/com.shadow.play/files/SAMP"));
        try {
            File externalFilesDir = getExternalFilesDir(null);
            if (externalFilesDir != null) {
                writeSettingsTo(new File(externalFilesDir, TAG));
            }
        } catch (Throwable unused) {
        }
    }

    @Override // com.bkuzn.game.GTASA, com.wardrumstudios.utils.WarMedia, com.nvidia.devtech.NvEventQueueActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        Log.i(TAG, "**** onCreate");
        try {
            ensureCustomDataFiles();
        } catch (Throwable th) {
            Log.e(TAG, "ensureCustomDataFiles error: " + th.getMessage(), th);
        }
        try {
            ensureSettingsIni();
        } catch (Throwable th2) {
            Log.e(TAG, "ensureSettingsIni error: " + th2.getMessage(), th2);
        }
        try {
            setFullScreenMode();
        } catch (Throwable th3) {
            Log.e(TAG, "setFullScreenMode error: " + th3.getMessage(), th3);
        }
        try {
            super.onCreate(bundle);
        } catch (Throwable th4) {
            Log.e(TAG, "super.onCreate error: " + th4.getMessage(), th4);
        }
        instance = this;
        // Brevo durable login session: re-arm auto-login from the password
        // persisted by the launcher Password screen, so the login dialog can
        // still be answered after the game activity/process was recreated.
        try { String spw = getSharedPreferences("shadowplay_ui", MODE_PRIVATE).getString("sp_login_pw", ""); if (spw != null && spw.length() > 0) { com.bkuzn.game.ui.Damp.armAutoLogin(spw); } } catch (Throwable ignored) { }
        try {
            this.mLoadingScreen = new LoadingScreen(this);
            showLoadingScreen();
        } catch (Throwable th5) {
            Log.e(TAG, "LoadingScreen error", th5);
        }
        try {
            this.mKeyboard = new CustomKeyboard(this);
        } catch (Throwable th6) {
            Log.e(TAG, "CustomKeyboard error", th6);
        }
        try {
            this.mChatView = new ChatView(this, new ChatView.InputListener() { // from class: com.bkuzn.game.SAMP.28
                @Override // com.bkuzn.game.ui.ChatView.InputListener
                public void onChatInput(String str) {
                    SAMP.this.OnInputEnd(str);
                }
            });
        } catch (Throwable th7) {
            Log.e(TAG, "ChatView error", th7);
        }
        try {
            this.mDialog = new DialogManager(this);
        } catch (Throwable th8) {
            Log.e(TAG, "DialogManager error", th8);
        }
        try {
            this.mAttachEdit = new AttachEdit(this);
        } catch (Throwable th9) {
            Log.e(TAG, "AttachEdit error", th9);
        }
        try {
            this.mPauseOverlay = new PauseOverlay(this);
        } catch (Throwable th10) {
            Log.e(TAG, "PauseOverlay error", th10);
        }
        try {
            this.mTab = new Tab(this);
        } catch (Throwable th11) {
            Log.e(TAG, "Tab error", th11);
        }
        performRealSampInitialization();
        try {
            initializeSAMP();
        } catch (Throwable th12) {
            Log.e(TAG, "initializeSAMP error: " + th12.getMessage(), th12);
        }
    }

    @Override // com.bkuzn.game.GTASA, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        Log.i(TAG, "**** onStart");
        super.onStart();
    }

    @Override // com.bkuzn.game.GTASA, com.nvidia.devtech.NvEventQueueActivity, android.app.Activity
    public void onRestart() {
        Log.i(TAG, "**** onRestart");
        super.onRestart();
    }

    @Override // com.bkuzn.game.GTASA, com.nvidia.devtech.NvEventQueueActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        Log.i(TAG, "**** onResume");
        super.onResume();
        setFullScreenMode();
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity, android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        if (z) {
            getWindow().getDecorView().setSystemUiVisibility(5894);
        }
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        if (backToMap()) {
            return;
        }
        super.onBackPressed();
        onEventBackPressed();
    }

    // Back key opens/closes the launcher City Map instead of the GTA pause menu.
    private boolean backToMap() {
        try {
            return this.mHud != null && this.mHud.handleBackForMap(this.mDialog != null && this.mDialog.isShow);
        } catch (Throwable t) {
            return false;
        }
    }

    @Override // com.bkuzn.game.GTASA, com.nvidia.devtech.NvEventQueueActivity, androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (i == 4) {
            if (backToMap()) {
                return true;
            }
            onEventBackPressed();
        }
        return super.onKeyDown(i, keyEvent);
    }

    @Override // com.bkuzn.game.GTASA, com.nvidia.devtech.NvEventQueueActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        Log.i(TAG, "**** onPause");
        super.onPause();
    }

    @Override // com.bkuzn.game.GTASA, com.nvidia.devtech.NvEventQueueActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        Log.i(TAG, "**** onStop");
        super.onStop();
    }

    @Override // com.bkuzn.game.GTASA, com.nvidia.devtech.NvEventQueueActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        Log.i(TAG, "**** onDestroy");
        super.onDestroy();
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
        LoadingScreen loadingScreen = this.mLoadingScreen;
        if (loadingScreen != null) {
            loadingScreen.destroy();
        }
        clearServerFromSettings();
        instance = null;
    }

    @Override // com.bkuzn.game.HeightProvider.HeightListener
    public void onHeightChanged(int i, int i2) {
        DialogManager dialogManager = this.mDialog;
        if (dialogManager != null) {
            dialogManager.onHeightChanged(i2);
        }
    }
}
