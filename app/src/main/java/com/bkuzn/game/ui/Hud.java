package com.bkuzn.game.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.ToggleButton;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.bkuzn.Settings;
import com.bkuzn.game.SAMP;
import com.bkuzn.launcher.Preferences;
import com.bkuzn.launcher.utils.Utils;
import com.nvidia.devtech.NvEventQueueActivity;
import com.shadow.play.R;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;

/* JADX INFO: loaded from: classes.dex */
public class Hud {
    private static final SimpleDateFormat DATE_FORMATTER;
    private static final DecimalFormat MONEY_FORMATTER;
    private static final SimpleDateFormat TIME_FORMATTER;
    public Activity activity;
    public ConstraintLayout brp_hud_main;
    private Context context;
    public TextView hud_ammo_text;
    public ProgressBar hud_armour_pb;
    public TextView hud_armour_text;
    public TextView hud_balance_text;
    public View hud_btn_camera;
    public View hud_btn_chat;
    public View hud_btn_gps;
    public View hud_btn_inventory;
    public View hud_btn_menu;
    public TabletGui tabletGui;
    public HubGui hubGui;
    public UiGui uiGui;
    public ReportGui reportGui;
    public TabletHomeGui tabletHomeGui;
    public WorldTap worldTap = new WorldTap(this);
    public View hud_btn_phone;
    public View hud_btn_settings;
    public ImageView hud_bullet;
    public TextView hud_date_text;
    public ProgressBar hud_eat_pb;
    public TextView hud_eat_text;
    public ImageView hud_fist_icon;
    public TextView hud_fps_text;
    public ProgressBar hud_health_pb;
    public TextView hud_health_text;
    public TextView hud_max_ammo_text;
    public TextView hud_online_text;
    public TextView hud_player_id;
    public TextView hud_player_name;
    public RadarGaugeView hud_radar_gauge_view;
    public ImageView hud_star_1;
    public ImageView hud_star_2;
    public ImageView hud_star_3;
    public ImageView hud_star_4;
    public ImageView hud_star_5;
    public TextView hud_time_text;
    public TextView hud_toast_notice;
    public View imageView4;
    public View imageView6;
    public View imageView8;
    public View imageView9;
    private Runnable mNoticeDismissRunnable;
    public ConstraintLayout main_hud;
    private View cityMapRootView;
    private NvEventQueueActivity nvActivity;
    public ToggleButton toggleButton;
    private String playerName = "Player";
    private int playerId = 0;
    private int currentWeaponId = -1;
    private int currentAmmo = -1;
    private int currentAmmoInClip = -1;
    private boolean isFirstShow = true;
    private int fpsFrameCount = 0;
    private long fpsLastTime = System.currentTimeMillis();
    private boolean fpsEnabled = true;
    private int mLastHealth = -1;
    private int mLastArmor = -1;
    private int mLastEat = -1;
    private int mLastMoney = -1;
    private int mLastWanted = -1;
    private int mLastPlayerId = -1;
    private long mLastTimeUpdate = 0;
    private final Handler mMainHandler = new Handler(Looper.getMainLooper());

    public static int getWeaponDrawableRes(int i) {
        switch (i) {
            case 1:
                return R.drawable.weapon_1;
            case 2:
                return R.drawable.weapon_2;
            case 3:
                return R.drawable.weapon_3;
            case 4:
                return R.drawable.weapon_4;
            case 5:
                return R.drawable.weapon_5;
            case 6:
                return R.drawable.weapon_6;
            case 7:
                return R.drawable.weapon_7;
            case 8:
                return R.drawable.weapon_8;
            case 9:
                return R.drawable.weapon_9;
            case 10:
                return R.drawable.weapon_10;
            case 11:
                return R.drawable.weapon_11;
            case 12:
                return R.drawable.weapon_12;
            case 13:
                return R.drawable.weapon_13;
            case 14:
                return R.drawable.weapon_14;
            case 15:
                return R.drawable.weapon_15;
            case 16:
                return R.drawable.weapon_16;
            case 17:
                return R.drawable.weapon_17;
            case 18:
                return R.drawable.weapon_18;
            case 19:
            case 20:
            default:
                return R.drawable.weapon_0;
            case 21:
                return R.drawable.weapon_21;
            case 22:
                return R.drawable.weapon_22;
            case 23:
                return R.drawable.weapon_23;
            case 24:
                return R.drawable.weapon_24;
            case 25:
                return R.drawable.weapon_25;
            case 26:
                return R.drawable.weapon_26;
            case 27:
                return R.drawable.weapon_27;
            case 28:
                return R.drawable.weapon_28;
            case 29:
                return R.drawable.weapon_29;
            case 30:
                return R.drawable.weapon_30;
            case 31:
                return R.drawable.weapon_31;
            case 32:
                return R.drawable.weapon_32;
            case 33:
                return R.drawable.weapon_33;
            case 34:
                return R.drawable.weapon_34;
            case 35:
                return R.drawable.weapon_35;
            case 36:
                return R.drawable.weapon_36;
            case 37:
                return R.drawable.weapon_37;
            case 38:
                return R.drawable.weapon_38;
            case 39:
                return R.drawable.weapon_39;
            case 40:
                return R.drawable.weapon_40;
            case 41:
                return R.drawable.weapon_41;
            case 42:
                return R.drawable.weapon_42;
            case 43:
                return R.drawable.weapon_43;
            case 44:
                return R.drawable.weapon_44;
            case 45:
                return R.drawable.weapon_45;
            case 46:
                return R.drawable.weapon_46;
        }
    }

    native void SetRadarBgPos(float f, float f2, float f3, float f4);

    public native void clickCameraMode();

    native void nativePressKey(int i);

    native void nativeSetRadarPos(float f, float f2, float f3, float f4);

    static {
        DecimalFormatSymbols decimalFormatSymbols = new DecimalFormatSymbols(Locale.US);
        decimalFormatSymbols.setGroupingSeparator(' '); // Brevo design: "$ 8 777 295"
        MONEY_FORMATTER = new DecimalFormat("#,###", decimalFormatSymbols);
        TimeZone timeZone = TimeZone.getTimeZone("Asia/Kolkata");
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.US);
        DATE_FORMATTER = simpleDateFormat;
        simpleDateFormat.setTimeZone(timeZone);
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("HH:mm 'IST'", Locale.US);
        TIME_FORMATTER = simpleDateFormat2;
        simpleDateFormat2.setTimeZone(timeZone);
    }

    public int[] getScreenSize() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        if (Build.VERSION.SDK_INT >= 30) {
            this.activity.getDisplay().getRealMetrics(displayMetrics);
        } else {
            ((WindowManager) this.activity.getSystemService("window")).getDefaultDisplay().getMetrics(displayMetrics);
        }
        return new int[]{displayMetrics.widthPixels, displayMetrics.heightPixels};
    }

    private class ConvertViewCoordsToGta {
        /* synthetic */ ConvertViewCoordsToGta(Hud hud, AnonymousClass1 anonymousClass1) {
            this();
        }

        private ConvertViewCoordsToGta() {
        }

        class Data {
            float height;
            float width;
            float x;
            float y;

            Data(float f, float f2, float f3, float f4) {
                this.x = f;
                this.y = f2;
                this.width = f3;
                this.height = f4;
            }
        }

        Data convertCoordsToGta(Data data) {
            int[] screenSize = Hud.this.getScreenSize();
            float f = screenSize[0];
            float f2 = screenSize[1];
            Data data2 = new Data(0.0f, 0.0f, 0.0f, 0.0f);
            float f3 = data.x / f;
            float f4 = data.y / f2;
            data2.x = f3 * 640.0f;
            data2.y = f4 * 480.0f;
            float f5 = data.width / f;
            float f6 = data.height / f2;
            data2.width = f5 * 640.0f * 0.895f;
            data2.height = f6 * 480.0f;
            return data2;
        }
    }

    public void updateRadarPosition(View view) {
        if (view == null) {
            return;
        }
        int width = view.getWidth();
        int height = view.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        int[] iArr = new int[2];
        view.getLocationOnScreen(iArr);
        ConvertViewCoordsToGta convertViewCoordsToGta = new ConvertViewCoordsToGta(this, null);
        Objects.requireNonNull(convertViewCoordsToGta);
        ConvertViewCoordsToGta.Data dataConvertCoordsToGta = convertViewCoordsToGta.convertCoordsToGta(convertViewCoordsToGta.new Data(iArr[0], iArr[1], width, height));
        try {
            nativeSetRadarPos(dataConvertCoordsToGta.x, dataConvertCoordsToGta.y, dataConvertCoordsToGta.width, dataConvertCoordsToGta.height);
            SetRadarBgPos(dataConvertCoordsToGta.x, dataConvertCoordsToGta.y, dataConvertCoordsToGta.width, dataConvertCoordsToGta.height);
        } catch (Throwable th) {
            Log.e("Hud", "Error updating radar position", th);
        }
    }

    public Hud(Activity activity) {
        this.activity = activity;
        this.main_hud = (ConstraintLayout) activity.findViewById(R.id.bhud_main);
        try {
            this.nvActivity = NvEventQueueActivity.getInstance();
        } catch (Exception unused) {
        }
        if (this.main_hud == null) {
            return;
        }
        initializeViews();
        loadPlayerNameFromSettings();
        HideHud();
        setInitialValues();
        setupButtonClickListeners();
    }

    /* JADX INFO: Access modifiers changed from: private */
    // Brevo: citizens cannot type commands. Buttons of the UI send every command through the
    // server's "/spx <token> <command>" gateway; the token must match SP_UI_TOKEN in new.pwn.
    public static final String SP_UI_TOKEN = "k7Qx2mV9";

    public static String gate(String str) {
        if (str != null && str.startsWith("/") && !str.startsWith("/spx ")) {
            return "/spx " + SP_UI_TOKEN + " " + str;
        }
        return str;
    }

    /** True while the City Map screen is on screen. */
    public boolean isCityMapOpen() {
        return this.cityMapRootView != null && this.cityMapRootView.getVisibility() == 0;
    }

    public void closeCityMap() {
        if (this.cityMapRootView != null) this.cityMapRootView.setVisibility(8);
        dismissNativePauseMenu();
    }

    private void dismissNativePauseMenu() {
        try {
            if (this.activity instanceof com.bkuzn.game.SAMP) {
                ((com.bkuzn.game.SAMP) this.activity).nativeClosePauseMenu();
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Android Back key: instead of the GTA pause menu (Resume / Settings / Back) the City Map is toggled.
     * Returns true when the key was handled here; false lets the game handle it as before.
     */
    public boolean handleBackForMap(boolean dialogShown) {
        try {
            if (isCityMapOpen()) { closeCityMap(); return true; }
            if (dialogShown || this.cityMapRootView == null || this.main_hud == null) return false;
            if (this.main_hud.getVisibility() != 0) return false;
            if (this.hubGui != null && this.hubGui.isShown()) return false;
            if (this.tabletGui != null && this.tabletGui.isShown()) return false;
            if (this.tabletHomeGui != null && this.tabletHomeGui.isShown()) return false;
            if (this.reportGui != null && this.reportGui.isShown()) return false;
            if (this.uiGui != null && this.uiGui.anyPanelOpen()) return false;
            openCityMap();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Opens the City Map screen (replaces the native GTA pause/map menu). */
    public void openCityMap() {
        try {
            if (this.main_hud != null) this.main_hud.setVisibility(0);
            if (this.cityMapRootView != null) {
                this.cityMapRootView.setVisibility(0);
                this.cityMapRootView.bringToFront();
                dismissNativePauseMenu();
            }
        } catch (Throwable ignored) {
        }
    }

    public void sendServerCommand(String str) {
        byte[] bytes = gate(str).getBytes();
        NvEventQueueActivity nvEventQueueActivity = this.nvActivity;
        if (nvEventQueueActivity != null) {
            nvEventQueueActivity.sendClientCommand(bytes);
        } else {
            try {
                NvEventQueueActivity.getInstance().sendClientCommand(bytes);
            } catch (Exception unused) {
            }
        }
    }

    /* JADX INFO: renamed from: com.bkuzn.game.ui.Hud$1, reason: invalid class name */
    class AnonymousClass1 implements Runnable {
        final /* synthetic */ String val$text;

        AnonymousClass1(String str) {
            this.val$text = str;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (Hud.this.hud_toast_notice == null) {
                return;
            }
            if (Hud.this.mNoticeDismissRunnable != null) {
                Hud.this.mMainHandler.removeCallbacks(Hud.this.mNoticeDismissRunnable);
            }
            Hud.this.hud_toast_notice.setText(this.val$text);
            Hud.this.hud_toast_notice.setAlpha(0.0f);
            Hud.this.hud_toast_notice.setVisibility(0);
            Hud.this.hud_toast_notice.animate().alpha(1.0f).setDuration(180L).start();
            Hud.this.mNoticeDismissRunnable = new Runnable() { // from class: com.bkuzn.game.ui.Hud.1.1
                @Override // java.lang.Runnable
                public void run() {
                    if (Hud.this.hud_toast_notice != null) {
                        Hud.this.hud_toast_notice.animate().alpha(0.0f).setDuration(250L).withEndAction(new Runnable() { // from class: com.bkuzn.game.ui.Hud.1.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (Hud.this.hud_toast_notice != null) {
                                    Hud.this.hud_toast_notice.setVisibility(8);
                                }
                            }
                        }).start();
                    }
                }
            };
            Hud.this.mMainHandler.postDelayed(Hud.this.mNoticeDismissRunnable, 2000L);
        }
    }

    public void showInGameNotice(String str) {
        this.activity.runOnUiThread(new AnonymousClass1(str));
    }

    private void setupButtonClickListeners() {
        View view;
        View view2 = this.hud_btn_chat;
        if (view2 != null) {
            view2.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view3) {
                    view3.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                    try {
                        SAMP samp = SAMP.getInstance();
                        if (samp == null || samp.getChatView() == null) {
                            return;
                        }
                        samp.getChatView().toggleChat();
                    } catch (Throwable unused) {
                    }
                }
            });
        }
        View view3 = this.hud_btn_menu;
        if (view3 != null) {
            view3.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.3
                @Override // android.view.View.OnClickListener
                public void onClick(View view4) {
                    view4.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                    // Brevo: the Menu button opens the native Home hub
                    if (Hud.this.hubGui != null) {
                        Hud.this.hubGui.toggle();
                    } else {
                        Hud.this.sendServerCommand("/menu");
                    }
                }
            });
        }
        View view4 = this.hud_btn_inventory;
        if (view4 != null) {
            view4.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view5) {
                    view5.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                    Hud.this.sendServerCommand("/inv");
                }
            });
        }
        View view5 = this.hud_btn_phone;
        if (view5 != null) {
            view5.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view6) {
                    view6.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                    Hud.this.sendServerCommand("/alt");
                }
            });
        }
        View view6 = this.hud_btn_gps;
        if (view6 != null) {
            view6.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view7) {
                    view7.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                    Hud.this.sendServerCommand("/gps");
                }
            });
        }
        View view7 = this.hud_btn_camera;
        if (view7 != null) {
            view7.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view8) {
                    try {
                        view8.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                        Hud.this.clickCameraMode();
                    } catch (Throwable th) {
                        Log.e("HUD", "clickCameraMode error", th);
                    }
                }
            });
        }
        View view8 = this.hud_btn_settings;
        if (view8 != null) {
            view8.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.8
                @Override // android.view.View.OnClickListener
                public void onClick(View view9) {
                    view9.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                    Hud.this.sendServerCommand("/setting");
                }
            });
        }
        TextView textView = this.hud_online_text;
        if (textView != null && (view = (View) textView.getParent()) != null) {
            view.setClickable(true);
            view.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.9
                @Override // android.view.View.OnClickListener
                public void onClick(View view9) {
                    view9.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                    Hud.this.sendServerCommand("/tab");
                }
            });
        }
        ToggleButton toggleButton = this.toggleButton;
        if (toggleButton != null) {
            toggleButton.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.10
                @Override // android.view.View.OnClickListener
                public void onClick(View view9) {
                    view9.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                    int i = Hud.this.imageView4 != null && Hud.this.imageView4.getVisibility() != 0 ? 0 : 4;
                    if (Hud.this.imageView4 != null) {
                        Hud.this.imageView4.setVisibility(i);
                    }
                    if (Hud.this.imageView6 != null) {
                        Hud.this.imageView6.setVisibility(i);
                    }
                    if (Hud.this.imageView8 != null) {
                        Hud.this.imageView8.setVisibility(i);
                    }
                    if (Hud.this.imageView9 != null) {
                        Hud.this.imageView9.setVisibility(i);
                    }
                }
            });
        }
        View view9 = this.imageView4;
        if (view9 != null) {
            view9.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.11
                @Override // android.view.View.OnClickListener
                public void onClick(View view10) {
                    view10.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                    Hud.this.nativePressKey(0);
                }
            });
        }
        View view10 = this.imageView6;
        if (view10 != null) {
            view10.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.12
                @Override // android.view.View.OnClickListener
                public void onClick(View view11) {
                    view11.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                    Hud.this.nativePressKey(1);
                }
            });
        }
        View view11 = this.imageView8;
        if (view11 != null) {
            view11.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.13
                @Override // android.view.View.OnClickListener
                public void onClick(View view12) {
                    view12.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                    Hud.this.nativePressKey(2);
                }
            });
        }
        View view12 = this.imageView9;
        if (view12 != null) {
            view12.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Hud.14
                @Override // android.view.View.OnClickListener
                public void onClick(View view13) {
                    view13.startAnimation(AnimationUtils.loadAnimation(Hud.this.activity, R.anim.button_click));
                    Hud.this.nativePressKey(3);
                }
            });
        }
    }

    private void loadPlayerNameFromSettings() {
        try {
            String playerName = Utils.getPlayerName();
            if (playerName != null && !playerName.trim().isEmpty()) {
                this.playerName = playerName.trim();
                return;
            }
        } catch (Exception unused) {
        }
        try {
            File[] fileArr = {new File(Settings.path_settings), new File(Environment.getExternalStorageDirectory(), "Android/data/com.shadow.play/files/SAMP/settings.ini"), new File(Environment.getExternalStorageDirectory(), "Android/Data/com.shadow.play/files/SAMP/settings.ini"), new File("/sdcard/Android/data/com.shadow.play/files/SAMP/settings.ini"), new File("/sdcard/Android/Data/com.shadow.play/files/SAMP/settings.ini"), new File(this.activity.getExternalFilesDir(null), "SAMP/settings.ini")};
            for (int i = 0; i < 6; i++) {
                File file = fileArr[i];
                if (file != null && file.exists()) {
                    BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
                    boolean zEqualsIgnoreCase = false;
                    while (true) {
                        String line = bufferedReader.readLine();
                        if (line != null) {
                            String strTrim = line.trim();
                            if (strTrim.startsWith("[") && strTrim.endsWith("]")) {
                                zEqualsIgnoreCase = strTrim.equalsIgnoreCase("[client]");
                            } else if (zEqualsIgnoreCase && strTrim.toLowerCase().startsWith("name")) {
                                String[] strArrSplit = strTrim.split("=", 2);
                                if (strArrSplit.length >= 2) {
                                    String strTrim2 = strArrSplit[1].trim();
                                    if (!strTrim2.isEmpty()) {
                                        this.playerName = strTrim2;
                                        bufferedReader.close();
                                        return;
                                    }
                                } else {
                                    continue;
                                }
                            }
                        } else {
                            bufferedReader.close();
                            break;
                        }
                    }
                }
            }
        } catch (IOException unused2) {
        }
    }

    private void initializeViews() {
        this.brp_hud_main = (ConstraintLayout) this.main_hud.findViewById(R.id.brp_hud_main);
        this.hud_health_pb = (ProgressBar) this.main_hud.findViewById(R.id.hud_health_pb);
        this.hud_armour_pb = (ProgressBar) this.main_hud.findViewById(R.id.hud_armour_pb);
        this.hud_eat_pb = (ProgressBar) this.main_hud.findViewById(R.id.hud_eat_pb);
        this.hud_health_text = (TextView) this.main_hud.findViewById(R.id.hud_health_text);
        this.hud_armour_text = (TextView) this.main_hud.findViewById(R.id.hud_armour_text);
        this.hud_eat_text = (TextView) this.main_hud.findViewById(R.id.hud_eat_text);
        this.hud_balance_text = (TextView) this.main_hud.findViewById(R.id.hud_balance_text);
        this.hud_ammo_text = (TextView) this.main_hud.findViewById(R.id.hud_ammo_text);
        this.hud_max_ammo_text = (TextView) this.main_hud.findViewById(R.id.hud_max_ammo_text);
        this.hud_date_text = (TextView) this.main_hud.findViewById(R.id.hud_date_text);
        this.hud_time_text = (TextView) this.main_hud.findViewById(R.id.hud_time_text);
        this.hud_online_text = (TextView) this.main_hud.findViewById(R.id.hud_online_text);
        this.hud_fist_icon = (ImageView) this.main_hud.findViewById(R.id.hud_fist_icon);
        this.hud_bullet = (ImageView) this.main_hud.findViewById(R.id.hud_bullet);
        this.hud_star_1 = (ImageView) this.main_hud.findViewById(R.id.hud_star_1);
        this.hud_star_2 = (ImageView) this.main_hud.findViewById(R.id.hud_star_2);
        this.hud_star_3 = (ImageView) this.main_hud.findViewById(R.id.hud_star_3);
        this.hud_star_4 = (ImageView) this.main_hud.findViewById(R.id.hud_star_4);
        this.hud_star_5 = (ImageView) this.main_hud.findViewById(R.id.hud_star_5);
        this.hud_player_name = (TextView) this.main_hud.findViewById(R.id.hud_player_name);
        this.hud_player_id = (TextView) this.main_hud.findViewById(R.id.hud_player_id);
        this.hud_fps_text = (TextView) this.main_hud.findViewById(R.id.hud_fps_text);
        this.hud_radar_gauge_view = (RadarGaugeView) this.main_hud.findViewById(R.id.hud_radar_gauge_view);
        try {
            this.tabletGui = new TabletGui(this.main_hud, new TabletGui.Cmd() {
                @Override
                public void send(String c) {
                    Hud.this.sendServerCommand(c);
                }
            });
        } catch (Throwable ignored) {
        }
        try {
            this.hubGui = new HubGui(this.main_hud, new HubGui.Actions() {
                @Override
                public void send(String c) {
                    Hud.this.sendServerCommand(c);
                }

                @Override
                public void openReport() {
                    if (Hud.this.reportGui != null) Hud.this.reportGui.show();
                }

                @Override
                public void openReportTab(boolean help) {
                    if (Hud.this.reportGui != null) Hud.this.reportGui.show(help);
                }

                @Override
                public void openTabletHome() {
                    if (Hud.this.tabletHomeGui != null) Hud.this.tabletHomeGui.show();
                }

                @Override
                public void openTablet(int category) {
                    if (Hud.this.tabletGui != null) {
                        Hud.this.tabletGui.openCategory(category);
                    } else {
                        Hud.this.sendServerCommand("/tablet");
                    }
                }
            });
        } catch (Throwable ignored) {
        }
        try {
            this.tabletHomeGui = new TabletHomeGui(this.main_hud, new TabletHomeGui.Actions() {
                @Override
                public void send(String c) {
                    Hud.this.sendServerCommand(c);
                }

                @Override
                public void openTablet(int category) {
                    if (Hud.this.tabletGui != null) Hud.this.tabletGui.openCategory(category);
                    else Hud.this.sendServerCommand("/tablet");
                }

                @Override
                public void openReport() {
                    if (Hud.this.reportGui != null) Hud.this.reportGui.show();
                }
            });
        } catch (Throwable ignored) {
        }
        try {
            this.reportGui = new ReportGui(this.main_hud, new ReportGui.Sender() {
                @Override
                public void send(String c) {
                    Hud.this.sendServerCommand(c);
                }
            });
        } catch (Throwable ignored) {
        }
        try {
            this.uiGui = new UiGui(this.main_hud, new UiGui.Actions() {
                @Override
                public void send(String c) {
                    Hud.this.sendServerCommand(c);
                }

                @Override
                public void openHub() {
                    if (Hud.this.hubGui != null) Hud.this.hubGui.show();
                }

                @Override
                public void openTablet() {
                    if (Hud.this.tabletHomeGui != null) Hud.this.tabletHomeGui.show();
                    else if (Hud.this.tabletGui != null) Hud.this.tabletGui.show();
                }

                @Override
                public void setInfo(String[] f) {
                    if (Hud.this.tabletGui != null) Hud.this.tabletGui.setInfo(f);
                    if (Hud.this.hubGui != null) Hud.this.hubGui.setInfo(f);
                    if (Hud.this.reportGui != null) Hud.this.reportGui.setInfo(f);
                    if (Hud.this.tabletHomeGui != null) Hud.this.tabletHomeGui.setInfo(f);
                }
            });
        } catch (Throwable ignored) {
        }
        final View viewFindViewById = this.main_hud.findViewById(R.id.map);
        final View cityMapRoot = this.main_hud.findViewById(R.id.city_map_root);
        this.cityMapRootView = cityMapRoot;
        if (viewFindViewById != null) {
            viewFindViewById.setClickable(true);
            viewFindViewById.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Hud.this.openCityMap();
                }
            });
        }
        if (cityMapRoot != null) {
            View close = cityMapRoot.findViewById(R.id.city_map_close);
            if (close != null) close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { Hud.this.closeCityMap(); }
            });
            View supportBtn = cityMapRoot.findViewById(R.id.city_map_support);
            if (supportBtn != null) supportBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cityMapRoot.setVisibility(8);
                    Hud.this.sendServerCommand("/report");
                }
            });
            View settingsBtn = cityMapRoot.findViewById(R.id.city_map_settings);
            if (settingsBtn != null) settingsBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        ((com.bkuzn.game.SAMP) v.getContext()).showSettingsPanel();
                    } catch (Throwable ignored) {
                    }
                }
            });
            View exitBtn = cityMapRoot.findViewById(R.id.city_map_exit);
            if (exitBtn != null) exitBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(final View v) {
                    new android.app.AlertDialog.Builder(v.getContext())
                        .setTitle("Leave the game?")
                        .setPositiveButton("Exit", new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface d, int w) {
                                try {
                                    ((com.bkuzn.game.SAMP) v.getContext()).exitGame();
                                } catch (Throwable ignored) {
                                }
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
                }
            });
            final android.widget.TextView mapInfo = (android.widget.TextView) cityMapRoot.findViewById(R.id.city_map_info);
            final android.view.View mapMarker = cityMapRoot.findViewById(R.id.city_map_marker);
            final android.view.View mapImage = cityMapRoot.findViewById(R.id.city_map_image);
            if (mapImage != null) {
                mapImage.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, android.view.MotionEvent e) {
                        if (e.getAction() == android.view.MotionEvent.ACTION_UP) {
                            if (mapMarker != null) {
                                android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(60, 60);
                                lp.leftMargin = (int) e.getX() - 30;
                                lp.topMargin = (int) e.getY() - 52;
                                mapMarker.setLayoutParams(lp);
                                mapMarker.setVisibility(0);
                            }
                            if (mapInfo != null) mapInfo.setText("GPS marker set here - tap OPEN GPS for city routes");
                        }
                        return true;
                    }
                });
            }
            android.view.View legendPanel = cityMapRoot.findViewById(R.id.city_map_legend_panel);
            if (legendPanel instanceof android.view.ViewGroup) {
                android.view.ViewGroup lg = (android.view.ViewGroup) legendPanel;
                for (int li = 1; li < lg.getChildCount(); li++) {
                    final android.view.View row = lg.getChildAt(li);
                    if (row instanceof android.widget.TextView && row.getId() != R.id.city_map_gps) {
                        row.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (mapInfo != null) mapInfo.setText(((android.widget.TextView) row).getText().toString().trim());
                            }
                        });
                    }
                }
            }
            View gps = cityMapRoot.findViewById(R.id.city_map_gps);
            if (gps != null) gps.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cityMapRoot.setVisibility(8);
                    Hud.this.sendServerCommand("/gps");
                }
            });
        }
        if (cityMapRoot != null) CityMapController.attach(cityMapRoot, this);
        if (viewFindViewById != null) {
            viewFindViewById.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.bkuzn.game.ui.Hud.15
                @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
                public void onGlobalLayout() {
                    Hud.this.updateRadarPosition(viewFindViewById);
                }
            });
            viewFindViewById.addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: com.bkuzn.game.ui.Hud.16
                @Override // android.view.View.OnLayoutChangeListener
                public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                    Hud.this.updateRadarPosition(view);
                }
            });
        }
        this.hud_btn_chat = this.main_hud.findViewById(R.id.hud_btn_chat);
        this.hud_btn_menu = this.main_hud.findViewById(R.id.hud_btn_menu);
        this.hud_btn_inventory = this.main_hud.findViewById(R.id.hud_btn_inventory);
        this.hud_btn_phone = this.main_hud.findViewById(R.id.hud_btn_phone);
        this.hud_btn_gps = this.main_hud.findViewById(R.id.hud_btn_gps);
        this.hud_btn_settings = this.main_hud.findViewById(R.id.hud_btn_settings);
        this.hud_btn_camera = this.main_hud.findViewById(R.id.hud_btn_camera);
        this.hud_toast_notice = (TextView) this.main_hud.findViewById(R.id.hud_toast_notice);
        startFpsCounter();
        this.imageView4 = this.main_hud.findViewById(R.id.imageView4);
        this.imageView6 = this.main_hud.findViewById(R.id.imageView6);
        this.imageView8 = this.main_hud.findViewById(R.id.imageView8);
        this.imageView9 = this.main_hud.findViewById(R.id.imageView9);
        this.toggleButton = (ToggleButton) this.main_hud.findViewById(R.id.toggleButton);
        TextView textView = (TextView) this.main_hud.findViewById(R.id.hud_project_name);
        if (textView != null) {
            textView.setText("Brevo Mobile RP");
        }
        View viewFindViewById2 = this.main_hud.findViewById(R.id.brp_hud_x2);
        if (viewFindViewById2 != null) {
            viewFindViewById2.setVisibility(Damp.GetX2Status() ? 0 : 8);
        }
    }

    private void setInitialValues() {
        loadPlayerNameFromSettings();
        TextView textView = this.hud_health_text;
        if (textView != null) {
            textView.setText("100");
        }
        ProgressBar progressBar = this.hud_health_pb;
        if (progressBar != null) {
            progressBar.setProgress(100);
        }
        TextView textView2 = this.hud_armour_text;
        if (textView2 != null) {
            textView2.setText("100");
        }
        ProgressBar progressBar2 = this.hud_armour_pb;
        if (progressBar2 != null) {
            progressBar2.setProgress(100);
        }
        RadarGaugeView radarGaugeView = this.hud_radar_gauge_view;
        if (radarGaugeView != null) {
            radarGaugeView.setHealth(100);
            this.hud_radar_gauge_view.setArmor(100);
        }
        TextView textView3 = this.hud_eat_text;
        if (textView3 != null) {
            textView3.setText("100");
        }
        ProgressBar progressBar3 = this.hud_eat_pb;
        if (progressBar3 != null) {
            progressBar3.setProgress(100);
        }
        TextView textView4 = this.hud_balance_text;
        if (textView4 != null) {
            textView4.setText("0");
        }
        TextView textView5 = this.hud_ammo_text;
        if (textView5 != null) {
            textView5.setText("0");
        }
        TextView textView6 = this.hud_max_ammo_text;
        if (textView6 != null) {
            textView6.setText("/0");
        }
        TextView textView7 = this.hud_online_text;
        if (textView7 != null) {
            textView7.setText("0");
        }
        TextView textView8 = this.hud_player_name;
        if (textView8 != null) {
            textView8.setText(this.playerName.replace("_", " "));
        }
        TextView textView9 = this.hud_player_id;
        if (textView9 != null) {
            textView9.setText("ID 0");
        }
        updateWantedStars(0);
        updateDateTime();
    }

    private void updateDateTime() {
        Date date = new Date();
        TextView textView = this.hud_date_text;
        if (textView != null) {
            textView.setText(DATE_FORMATTER.format(date));
        }
        TextView textView2 = this.hud_time_text;
        if (textView2 != null) {
            textView2.setText(TIME_FORMATTER.format(date));
        }
    }

    private void startFpsCounter() {
        boolean z = Preferences.getBoolean(this.activity, "fps_enabled", true);
        this.fpsEnabled = z;
        TextView textView = this.hud_fps_text;
        if (textView != null) {
            textView.setVisibility(z ? 0 : 8);
            this.hud_fps_text.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.bkuzn.game.ui.Hud.17
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    Hud.this.toggleFps();
                    return true;
                }
            });
        }
    }

    private void updateFps() {
        if (!this.fpsEnabled || this.hud_fps_text == null) {
            return;
        }
        this.fpsFrameCount++;
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = jCurrentTimeMillis - this.fpsLastTime;
        if (j >= 1000) {
            this.hud_fps_text.setText("FPS: " + ((int) ((((long) this.fpsFrameCount) * 1000) / j)));
            this.fpsFrameCount = 0;
            this.fpsLastTime = jCurrentTimeMillis;
        }
    }

    public void toggleFps() {
        boolean z = !this.fpsEnabled;
        this.fpsEnabled = z;
        Preferences.putBoolean(this.activity, "fps_enabled", z);
        TextView textView = this.hud_fps_text;
        if (textView != null) {
            textView.setVisibility(this.fpsEnabled ? 0 : 8);
        }
    }

    public void updatePlayerInfo(String str, int i) {
        String str2;
        if (str != null && !str.trim().isEmpty()) {
            this.playerName = str.trim();
        }
        this.playerId = i;
        TextView textView = this.hud_online_text;
        if (textView != null) {
            textView.setText(String.valueOf(i));
        }
        TextView textView2 = this.hud_player_id;
        if (textView2 != null) {
            textView2.setText(String.valueOf(i));
        }
        TextView textView3 = this.hud_player_name;
        if (textView3 == null || (str2 = this.playerName) == null) {
            return;
        }
        textView3.setText(str2.replace("_", " "));
    }

    public void UpdateHudInfo(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11) {
        try {
            updateFps();
            if (i != this.mLastHealth) {
                this.mLastHealth = i;
                TextView textView = this.hud_health_text;
                if (textView != null) {
                    textView.setText(String.format(Locale.US, "%02d", Integer.valueOf(i)));
                }
                ProgressBar progressBar = this.hud_health_pb;
                if (progressBar != null) {
                    progressBar.setProgress(i);
                }
                RadarGaugeView radarGaugeView = this.hud_radar_gauge_view;
                if (radarGaugeView != null) {
                    radarGaugeView.setHealth(i);
                }
            }
            if (i2 != this.mLastArmor) {
                this.mLastArmor = i2;
                TextView textView2 = this.hud_armour_text;
                if (textView2 != null) {
                    textView2.setText(String.format(Locale.US, "%02d", Integer.valueOf(i2)));
                }
                ProgressBar progressBar2 = this.hud_armour_pb;
                if (progressBar2 != null) {
                    progressBar2.setProgress(i2);
                }
                RadarGaugeView radarGaugeView2 = this.hud_radar_gauge_view;
                if (radarGaugeView2 != null) {
                    radarGaugeView2.setArmor(i2);
                }
            }
            if (i8 != this.mLastEat) {
                this.mLastEat = i8;
                TextView textView3 = this.hud_eat_text;
                if (textView3 != null) {
                    textView3.setText(String.format(Locale.US, "%02d", Integer.valueOf(i8)));
                }
                ProgressBar progressBar3 = this.hud_eat_pb;
                if (progressBar3 != null) {
                    progressBar3.setProgress(i8);
                }
            }
            if (i6 != this.mLastMoney) {
                this.mLastMoney = i6;
                TextView textView4 = this.hud_balance_text;
                if (textView4 != null) {
                    textView4.setText(MONEY_FORMATTER.format(i6));
                }
            }
            if (i3 != this.currentWeaponId || i4 != this.currentAmmo || i5 != this.currentAmmoInClip) {
                this.currentWeaponId = i3;
                this.currentAmmo = i4;
                this.currentAmmoInClip = i5;
                updateWeaponAndAmmo(i3, i4, i5);
            }
            if (i7 != this.mLastWanted) {
                this.mLastWanted = i7;
                updateWantedStars(i7);
            }
            if (i11 != this.mLastPlayerId) {
                this.mLastPlayerId = i11;
                this.playerId = i11;
                TextView textView5 = this.hud_online_text;
                if (textView5 != null) {
                    textView5.setText(String.valueOf(i11));
                }
                TextView textView6 = this.hud_player_id;
                if (textView6 != null) {
                    textView6.setText(String.valueOf(i11));
                }
            }
            if (this.hud_player_name != null) {
                String str = this.playerName;
                if (str == null || str.equals("Player")) {
                    loadPlayerNameFromSettings();
                }
                this.hud_player_name.setText(this.playerName.replace("_", " "));
            }
            long jCurrentTimeMillis = System.currentTimeMillis();
            if (jCurrentTimeMillis - this.mLastTimeUpdate >= 1000) {
                this.mLastTimeUpdate = jCurrentTimeMillis;
                updateDateTime();
            }
        } catch (Throwable th) {
            Log.e("Hud", "UpdateHudInfo error", th);
        }
    }

    private void updateWeaponAndAmmo(int i, int i2, int i3) {
        ImageView imageView = this.hud_fist_icon;
        if (imageView != null) {
            imageView.setVisibility(0);
            this.hud_fist_icon.setImageResource(getWeaponDrawableRes(i));
        }
        ConstraintLayout constraintLayout = this.main_hud;
        View viewFindViewById = constraintLayout != null ? constraintLayout.findViewById(R.id.hud_ammo_layout) : null;
        if (i <= 1 || i >= 44) {
            TextView textView = this.hud_ammo_text;
            if (textView != null) {
                textView.setVisibility(8);
            }
            TextView textView2 = this.hud_max_ammo_text;
            if (textView2 != null) {
                textView2.setVisibility(8);
            }
            ImageView imageView2 = this.hud_bullet;
            if (imageView2 != null) {
                imageView2.setVisibility(8);
            }
            if (viewFindViewById != null) {
                viewFindViewById.setVisibility(8);
                return;
            }
            return;
        }
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(0);
        }
        TextView textView3 = this.hud_ammo_text;
        if (textView3 != null) {
            textView3.setVisibility(0);
            this.hud_ammo_text.setText(String.format(Locale.US, "%02d", Integer.valueOf(i3)));
        }
        TextView textView4 = this.hud_max_ammo_text;
        if (textView4 != null) {
            textView4.setVisibility(0);
            this.hud_max_ammo_text.setText(String.format(Locale.US, "/%d", Integer.valueOf(i2)));
        }
        ImageView imageView3 = this.hud_bullet;
        if (imageView3 != null) {
            imageView3.setVisibility(0);
        }
    }

    public void updateAmmoOnFire() {
        int i;
        if (this.currentWeaponId == 0 || (i = this.currentAmmoInClip) <= 0) {
            return;
        }
        this.currentAmmoInClip = i - 1;
        TextView textView = this.hud_ammo_text;
        if (textView == null || textView.getVisibility() != 0) {
            return;
        }
        this.hud_ammo_text.setText(String.format(Locale.US, "%02d", Integer.valueOf(this.currentAmmoInClip)));
    }

    public void updateAmmoOnReload(int i, int i2) {
        this.currentAmmoInClip = i;
        this.currentAmmo = i2;
        if (this.currentWeaponId != 0) {
            TextView textView = this.hud_ammo_text;
            if (textView != null && textView.getVisibility() == 0) {
                this.hud_ammo_text.setText(String.format(Locale.US, "%02d", Integer.valueOf(this.currentAmmoInClip)));
            }
            TextView textView2 = this.hud_max_ammo_text;
            if (textView2 == null || textView2.getVisibility() != 0) {
                return;
            }
            this.hud_max_ammo_text.setText(String.format(Locale.US, "/%d", Integer.valueOf(this.currentAmmo)));
        }
    }

    private void updateWantedStars(int i) {
        setWantedStarState(this.hud_star_1, i >= 1);
        setWantedStarState(this.hud_star_2, i >= 2);
        setWantedStarState(this.hud_star_3, i >= 3);
        setWantedStarState(this.hud_star_4, i >= 4);
        setWantedStarState(this.hud_star_5, i >= 5);
    }

    private void setWantedStarState(ImageView imageView, boolean z) {
        if (imageView != null) {
            imageView.setImageResource(z ? R.drawable.ic_star : R.drawable.ic_starnew_on);
        }
    }

    public void ShowHud() {
        try {
            ConstraintLayout constraintLayout = this.main_hud;
            if (constraintLayout != null) {
                constraintLayout.setVisibility(0);
                if (this.isFirstShow) {
                    this.isFirstShow = false;
                    sendHudShownBroadcast();
                }
            }
        } catch (Throwable th) {
            Log.e("Hud", "ShowHud error", th);
        }
    }

    public void HideHud() {
        try {
            ConstraintLayout constraintLayout = this.main_hud;
            if (constraintLayout != null) {
                constraintLayout.setVisibility(4);
            }
        } catch (Throwable th) {
            Log.e("Hud", "HideHud error", th);
        }
    }

    private void sendHudShownBroadcast() {
        try {
            this.activity.sendBroadcast(new Intent("HUD_SHOWN"));
        } catch (Exception unused) {
        }
    }

    public void setWeaponVisibility(boolean z) {
        ImageView imageView = this.hud_fist_icon;
        if (imageView != null) {
            imageView.setVisibility(z ? 0 : 4);
        }
        if (z && this.currentWeaponId != 0) {
            TextView textView = this.hud_ammo_text;
            if (textView != null) {
                textView.setVisibility(0);
            }
            TextView textView2 = this.hud_max_ammo_text;
            if (textView2 != null) {
                textView2.setVisibility(0);
            }
            ImageView imageView2 = this.hud_bullet;
            if (imageView2 != null) {
                imageView2.setVisibility(0);
                return;
            }
            return;
        }
        if (z) {
            return;
        }
        TextView textView3 = this.hud_ammo_text;
        if (textView3 != null) {
            textView3.setVisibility(4);
        }
        TextView textView4 = this.hud_max_ammo_text;
        if (textView4 != null) {
            textView4.setVisibility(4);
        }
        ImageView imageView3 = this.hud_bullet;
        if (imageView3 != null) {
            imageView3.setVisibility(4);
        }
    }

    public void setHealthVisibility(boolean z) {
        int i = z ? 0 : 4;
        TextView textView = this.hud_health_text;
        if (textView != null) {
            textView.setVisibility(i);
        }
        ProgressBar progressBar = this.hud_health_pb;
        if (progressBar != null) {
            progressBar.setVisibility(i);
        }
        RadarGaugeView radarGaugeView = this.hud_radar_gauge_view;
        if (radarGaugeView != null) {
            radarGaugeView.setVisibility(i);
        }
    }

    public void setArmourVisibility(boolean z) {
        int i = z ? 0 : 4;
        TextView textView = this.hud_armour_text;
        if (textView != null) {
            textView.setVisibility(i);
        }
        ProgressBar progressBar = this.hud_armour_pb;
        if (progressBar != null) {
            progressBar.setVisibility(i);
        }
    }

    public void setEatVisibility(boolean z) {
        TextView textView = this.hud_eat_text;
        if (textView == null || this.hud_eat_pb == null) {
            return;
        }
        int i = z ? 0 : 4;
        textView.setVisibility(i);
        this.hud_eat_pb.setVisibility(i);
    }

    public void setMoneyVisibility(boolean z) {
        TextView textView = this.hud_balance_text;
        if (textView != null) {
            textView.setVisibility(z ? 0 : 4);
        }
    }

    public void setButtonsVisibility(boolean z) {
        int i = z ? 0 : 4;
        View view = this.imageView4;
        if (view != null) {
            view.setVisibility(i);
        }
        View view2 = this.imageView6;
        if (view2 != null) {
            view2.setVisibility(i);
        }
        View view3 = this.imageView8;
        if (view3 != null) {
            view3.setVisibility(i);
        }
        View view4 = this.imageView9;
        if (view4 != null) {
            view4.setVisibility(i);
        }
        ToggleButton toggleButton = this.toggleButton;
        if (toggleButton != null) {
            toggleButton.setVisibility(i);
        }
        View view5 = this.hud_btn_chat;
        if (view5 != null) {
            view5.setVisibility(i);
        }
        View view6 = this.hud_btn_menu;
        if (view6 != null) {
            view6.setVisibility(i);
        }
        View view7 = this.hud_btn_inventory;
        if (view7 != null) {
            view7.setVisibility(i);
        }
        View view8 = this.hud_btn_phone;
        if (view8 != null) {
            view8.setVisibility(i);
        }
    }

    public ToggleButton getToggleButton() {
        return this.toggleButton;
    }

    public View getButtonB() {
        return this.imageView4;
    }

    public View getButtonY() {
        return this.imageView6;
    }

    public View getButtonN() {
        return this.imageView8;
    }

    public View getButtonH() {
        return this.imageView9;
    }
}
