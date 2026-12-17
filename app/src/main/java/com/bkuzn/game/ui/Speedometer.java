package com.bkuzn.game.ui;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Handler;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.exifinterface.media.ExifInterface;
import com.bkuzn.game.SAMP;
import com.bkuzn.launcher.util.SeekArc;
import com.bkuzn.launcher.util.Util;
import com.nvidia.devtech.NvEventQueueActivity;
import com.shadow.play.R;
import java.util.Locale;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class Speedometer {
    private static Speedometer instance;
    private Activity activity;
    private ImageView mBtnHazard;
    private ImageView mBtnTurnLeft;
    private ImageView mBtnTurnRight;
    private View mCapsuleContainer;
    private SeekArc mCarHpLine;
    private TextView mCarHpText;
    private SeekArc mFuelLine;
    private ProgressBar mFuelProgress;
    private TextView mFuelText;
    private TextView mGearText;
    private TextView mMileageText;
    private ImageView mSpeedBelt;
    private ImageView mSpeedEngine;
    private ProgressBar mSpeedGlowProgress;
    private RelativeLayout mSpeedLayout;
    private ImageView mSpeedLights;
    private SeekArc mSpeedLine;
    private ImageView mSpeedLock;
    private TextView mSpeedText;
    private View mWingLeft;
    private View mWingRight;
    private NvEventQueueActivity nvActivity;
    private final Handler handler = new Handler();
    private boolean mKeyboardVisible = false;
    private boolean mTurnLeftActive = false;
    private boolean mHazardActive = false;
    private boolean mTurnRightActive = false;
    private int mLastSpeed = -1;
    private int mLastFuel = -1;
    private int mLastHp = -1;
    private int mLastEngine = -1;
    private int mLastLight = -1;
    private int mLastBelt = -1;
    private int mLastLock = -1;
    private String mLastGear = "";
    private boolean mWingsVisible = true;

    public Speedometer(Activity activity) {
        this.activity = activity;
        if (activity instanceof NvEventQueueActivity) {
            this.nvActivity = (NvEventQueueActivity) activity;
        }
        instance = this;
        initializeViews();
        setupButtonClickListeners();
        setupKeyboardListener();
        RelativeLayout relativeLayout = this.mSpeedLayout;
        if (relativeLayout != null) {
            Util.HideLayout(relativeLayout, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendCommand(String str) {
        byte[] bytes = Hud.gate(str).getBytes();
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

    private void initializeViews() {
        this.mSpeedLayout = (RelativeLayout) this.activity.findViewById(R.id.speedometer);
        this.mCapsuleContainer = this.activity.findViewById(R.id.speed_capsule_container);
        this.mWingLeft = this.activity.findViewById(R.id.speed_wing_left);
        this.mWingRight = this.activity.findViewById(R.id.speed_wing_right);
        this.mSpeedText = (TextView) this.activity.findViewById(R.id.speed_text);
        this.mGearText = (TextView) this.activity.findViewById(R.id.speed_gear_text);
        this.mSpeedGlowProgress = (ProgressBar) this.activity.findViewById(R.id.speed_glow_progress);
        this.mFuelProgress = (ProgressBar) this.activity.findViewById(R.id.speed_fuel_progress);
        this.mCarHpLine = (SeekArc) this.activity.findViewById(R.id.speed_car_hp_line);
        this.mCarHpText = (TextView) this.activity.findViewById(R.id.speed_car_hp_text);
        this.mFuelLine = (SeekArc) this.activity.findViewById(R.id.speed_fuel_line);
        this.mFuelText = (TextView) this.activity.findViewById(R.id.speed_fuel_text);
        this.mBtnTurnLeft = (ImageView) this.activity.findViewById(R.id.speed_btn_turn_left);
        this.mBtnHazard = (ImageView) this.activity.findViewById(R.id.speed_btn_hazard);
        this.mBtnTurnRight = (ImageView) this.activity.findViewById(R.id.speed_btn_turn_right);
        this.mSpeedEngine = (ImageView) this.activity.findViewById(R.id.speed_engine_ico);
        this.mSpeedLights = (ImageView) this.activity.findViewById(R.id.speed_light_ico);
        this.mSpeedBelt = (ImageView) this.activity.findViewById(R.id.speed_belt_ico);
        this.mSpeedLock = (ImageView) this.activity.findViewById(R.id.speed_lock_ico);
        this.mSpeedLine = (SeekArc) this.activity.findViewById(R.id.speed_line);
        this.mMileageText = (TextView) this.activity.findViewById(R.id.speed_mileage_text);
    }

    private void setupButtonClickListeners() {
        View view = this.mCapsuleContainer;
        if (view != null) {
            view.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Speedometer.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    Speedometer.this.toggleWings();
                }
            });
        }
        ImageView imageView = this.mSpeedEngine;
        if (imageView != null) {
            imageView.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Speedometer.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    view2.startAnimation(AnimationUtils.loadAnimation(Speedometer.this.activity, R.anim.button_click));
                    Speedometer.this.sendCommand("/en");
                }
            });
        }
        ImageView imageView2 = this.mSpeedLights;
        if (imageView2 != null) {
            imageView2.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Speedometer.3
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    view2.startAnimation(AnimationUtils.loadAnimation(Speedometer.this.activity, R.anim.button_click));
                    Speedometer.this.sendCommand("/lights");
                }
            });
        }
        ImageView imageView3 = this.mSpeedLock;
        if (imageView3 != null) {
            imageView3.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Speedometer.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    view2.startAnimation(AnimationUtils.loadAnimation(Speedometer.this.activity, R.anim.button_click));
                    Speedometer.this.sendCommand("/lock");
                }
            });
        }
        ImageView imageView4 = this.mBtnTurnLeft;
        if (imageView4 != null) {
            imageView4.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Speedometer.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    view2.startAnimation(AnimationUtils.loadAnimation(Speedometer.this.activity, R.anim.button_click));
                    Speedometer speedometer = Speedometer.this;
                    speedometer.mTurnLeftActive = !speedometer.mTurnLeftActive;
                    Speedometer.this.mBtnTurnLeft.setColorFilter(Speedometer.this.mTurnLeftActive ? Color.parseColor("#FFB300") : -2130706433);
                }
            });
        }
        ImageView imageView5 = this.mBtnHazard;
        if (imageView5 != null) {
            imageView5.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Speedometer.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    view2.startAnimation(AnimationUtils.loadAnimation(Speedometer.this.activity, R.anim.button_click));
                    Speedometer speedometer = Speedometer.this;
                    speedometer.mHazardActive = !speedometer.mHazardActive;
                    Speedometer.this.mBtnHazard.setColorFilter(Speedometer.this.mHazardActive ? Color.parseColor("#FF335C") : -2130706433);
                }
            });
        }
        ImageView imageView6 = this.mBtnTurnRight;
        if (imageView6 != null) {
            imageView6.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.Speedometer.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    view2.startAnimation(AnimationUtils.loadAnimation(Speedometer.this.activity, R.anim.button_click));
                    Speedometer speedometer = Speedometer.this;
                    speedometer.mTurnRightActive = !speedometer.mTurnRightActive;
                    Speedometer.this.mBtnTurnRight.setColorFilter(Speedometer.this.mTurnRightActive ? Color.parseColor("#FFB300") : -2130706433);
                }
            });
        }
    }

    public void toggleWings() {
        this.mWingsVisible = !this.mWingsVisible;
        View view = this.mWingLeft;
        if (view != null) {
            view.animate().cancel();
            if (this.mWingsVisible) {
                this.mWingLeft.setVisibility(0);
                this.mWingLeft.setAlpha(0.0f);
                this.mWingLeft.setTranslationY(100.0f);
                this.mWingLeft.animate().translationY(0.0f).alpha(1.0f).setDuration(260L).setInterpolator(new DecelerateInterpolator(1.5f)).start();
            } else {
                this.mWingLeft.animate().translationY(100.0f).alpha(0.0f).setDuration(200L).setInterpolator(new AccelerateInterpolator()).withEndAction(new Runnable() { // from class: com.bkuzn.game.ui.Speedometer.8
                    @Override // java.lang.Runnable
                    public void run() {
                        if (Speedometer.this.mWingLeft != null) {
                            Speedometer.this.mWingLeft.setVisibility(8);
                        }
                    }
                }).start();
            }
        }
        View view2 = this.mWingRight;
        if (view2 != null) {
            view2.animate().cancel();
            if (this.mWingsVisible) {
                this.mWingRight.setVisibility(0);
                this.mWingRight.setAlpha(0.0f);
                this.mWingRight.setTranslationY(100.0f);
                this.mWingRight.animate().translationY(0.0f).alpha(1.0f).setDuration(260L).setInterpolator(new DecelerateInterpolator(1.5f)).start();
                return;
            }
            this.mWingRight.animate().translationY(100.0f).alpha(0.0f).setDuration(200L).setInterpolator(new AccelerateInterpolator()).withEndAction(new Runnable() { // from class: com.bkuzn.game.ui.Speedometer.9
                @Override // java.lang.Runnable
                public void run() {
                    if (Speedometer.this.mWingRight != null) {
                        Speedometer.this.mWingRight.setVisibility(8);
                    }
                }
            }).start();
        }
    }

    private void setupKeyboardListener() {
        final View viewFindViewById = this.activity.getWindow().getDecorView().findViewById(android.R.id.content);
        viewFindViewById.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.bkuzn.game.ui.Speedometer.10
            private boolean wasKeyboardOpened = false;
            private final int defaultKeyboardHeightDP = 100;
            private final int EstimatedKeyboardDP = 148;
            private final Rect rect = new Rect();

            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
            public void onGlobalLayout() {
                viewFindViewById.getWindowVisibleDisplayFrame(this.rect);
                int height = (int) ((viewFindViewById.getRootView().getHeight() - this.rect.bottom) / Speedometer.this.activity.getResources().getDisplayMetrics().density);
                Objects.requireNonNull(this);
                boolean z = height >= 148;
                if (z == this.wasKeyboardOpened) {
                    return;
                }
                this.wasKeyboardOpened = z;
                Speedometer.this.mKeyboardVisible = z;
                if (z) {
                    Speedometer.this.HideSpeed();
                }
            }
        });
    }

    private boolean isKeyboardVisible() {
        return this.mKeyboardVisible;
    }

    public static void UpdateFromNative(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        Speedometer speedometer = instance;
        if (speedometer != null) {
            speedometer.UpdateSpeedInfo(i, i2, i3, i4, i5, i6, i7, i8);
        }
    }

    public static void NativeUpdateSpeedometer(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        UpdateFromNative(i, i2, i3, i4, i5, i6, i7, i8);
    }

    public void UpdateSpeedInfo(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        String str;
        RelativeLayout relativeLayout = this.mSpeedLayout;
        if (relativeLayout != null && relativeLayout.getVisibility() != 0 && !isKeyboardVisible()) {
            ShowSpeed();
        }
        int i9 = i <= 260 ? i : 260;
        if (i9 < 0) {
            i9 = 0;
        }
        int i10 = i2;
        if (i10 > 100) {
            i10 = 100;
        }
        if (i10 < 0) {
            i10 = 0;
        }
        int i11 = i3 <= 100 ? i3 : 100;
        if (i11 < 0) {
            i11 = 0;
        }
        if (i9 != this.mLastSpeed) {
            this.mLastSpeed = i9;
            TextView textView = this.mSpeedText;
            if (textView != null) {
                textView.setText(String.format(Locale.US, "%03d", Integer.valueOf(i9)));
            }
            ProgressBar progressBar = this.mSpeedGlowProgress;
            if (progressBar != null) {
                progressBar.setProgress(i9);
            }
            SeekArc seekArc = this.mSpeedLine;
            if (seekArc != null) {
                seekArc.setProgress(i9);
            }
            if (i9 <= 0) {
                str = "N";
            } else if (i9 <= 25) {
                str = "1";
            } else if (i9 <= 55) {
                str = ExifInterface.GPS_MEASUREMENT_2D;
            } else if (i9 <= 90) {
                str = ExifInterface.GPS_MEASUREMENT_3D;
            } else {
                str = i9 <= 130 ? "4" : "5";
            }
            if (!str.equals(this.mLastGear)) {
                this.mLastGear = str;
                TextView textView2 = this.mGearText;
                if (textView2 != null) {
                    textView2.setText(str);
                }
            }
        }
        if (i11 != this.mLastHp) {
            this.mLastHp = i11;
            TextView textView3 = this.mCarHpText;
            if (textView3 != null) {
                textView3.setText(i11 + "%");
                if (i11 > 50) {
                    this.mCarHpText.setTextColor(-16715112);
                } else if (i11 > 20) {
                    this.mCarHpText.setTextColor(-19712);
                } else {
                    this.mCarHpText.setTextColor(-52388);
                }
            }
            SeekArc seekArc2 = this.mCarHpLine;
            if (seekArc2 != null) {
                seekArc2.setProgress(i11);
                if (i11 > 50) {
                    this.mCarHpLine.setProgressColor(-16715112);
                } else if (i11 > 20) {
                    this.mCarHpLine.setProgressColor(-19712);
                } else {
                    this.mCarHpLine.setProgressColor(-52388);
                }
            }
        }
        if (i10 != this.mLastFuel) {
            this.mLastFuel = i10;
            TextView textView4 = this.mFuelText;
            if (textView4 != null) {
                textView4.setText(i10 + "%");
            }
            ProgressBar progressBar2 = this.mFuelProgress;
            if (progressBar2 != null) {
                progressBar2.setProgress(i10);
            }
            SeekArc seekArc3 = this.mFuelLine;
            if (seekArc3 != null) {
                seekArc3.setProgress(i10);
            }
        }
        TextView textView5 = this.mMileageText;
        if (textView5 != null) {
            textView5.setText(String.format(Locale.US, "%06d", Integer.valueOf(i4)));
        }
        if (i5 != this.mLastEngine) {
            this.mLastEngine = i5;
            ImageView imageView = this.mSpeedEngine;
            if (imageView != null) {
                imageView.setColorFilter(i5 == 1 ? -16718337 : 1090519039);
            }
        }
        if (i6 != this.mLastLight) {
            this.mLastLight = i6;
            ImageView imageView2 = this.mSpeedLights;
            if (imageView2 != null) {
                imageView2.setColorFilter(i6 == 1 ? -13058568 : 1090519039);
            }
        }
        if (i7 != this.mLastBelt) {
            this.mLastBelt = i7;
            ImageView imageView3 = this.mSpeedBelt;
            if (imageView3 != null) {
                imageView3.setColorFilter(i7 == 1 ? -16715112 : -52388);
            }
        }
        if (i8 != this.mLastLock) {
            this.mLastLock = i8;
            ImageView imageView4 = this.mSpeedLock;
            if (imageView4 != null) {
                imageView4.setColorFilter(i8 != 1 ? 1090519039 : -19712);
            }
        }
    }

    public void ShowSpeed() {
        if (this.mSpeedLayout != null && !isKeyboardVisible()) {
            Util.ShowLayout(this.mSpeedLayout, false);
        }
        // Driving layout (v1.7.4): indicator + engine/light/lock wings stay
        // visible beside the speed capsule, like the reference screenshot.
        if (this.mWingLeft != null) {
            this.mWingLeft.setVisibility(0);
        }
        if (this.mWingRight != null) {
            this.mWingRight.setVisibility(0);
        }
        this.mWingsVisible = true;
        try {
            SAMP samp = SAMP.getInstance();
            if (samp == null || samp.getHud() == null) {
                return;
            }
            samp.getHud().clickCameraMode();
        } catch (Throwable unused) {
        }
    }

    public void HideSpeed() {
        RelativeLayout relativeLayout = this.mSpeedLayout;
        if (relativeLayout != null) {
            Util.HideLayout(relativeLayout, false);
        }
    }

    public RelativeLayout getSpeedLayout() {
        return this.mSpeedLayout;
    }

    public boolean isVisible() {
        RelativeLayout relativeLayout = this.mSpeedLayout;
        return relativeLayout != null && relativeLayout.getVisibility() == 0;
    }

    public void SetProbeg(float f) {
        TextView textView = this.mMileageText;
        if (textView != null) {
            textView.setText(String.format(Locale.US, "%06d", Integer.valueOf((int) f)));
        }
    }

    public static void cleanup() {
        Speedometer speedometer = instance;
        if (speedometer != null) {
            speedometer.handler.removeCallbacksAndMessages(null);
        }
        instance = null;
    }
}
