package com.nvidia.devtech;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewParent;
import android.view.WindowManager;
import android.widget.FrameLayout;
import androidx.appcompat.app.AppCompatActivity;
import com.bkuzn.game.ui.Hud;
import com.bkuzn.game.ui.Speedometer;
import com.bkuzn.game.ui.tab.Tab;
import com.shadow.play.R;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import javax.microedition.khronos.egl.EGLSurface;
import javax.microedition.khronos.opengles.GL11;

/* JADX INFO: loaded from: classes2.dex */
public abstract class NvEventQueueActivity extends AppCompatActivity implements SensorEventListener, View.OnTouchListener {
    private static final int EGL_CONTEXT_CLIENT_VERSION = 12440;
    private static final int EGL_OPENGL_ES2_BIT = 4;
    private static final int EGL_OPENGL_ES3_BIT = 64;
    private static final int EGL_RENDERABLE_TYPE = 12352;
    private static NvEventQueueActivity instance;
    protected Handler handler = null;
    private int SwapBufferSkip = 0;
    protected boolean paused = false;
    protected boolean supportPauseResume = true;
    protected ClipboardManager mClipboardManager = null;
    protected int mSensorDelay = 1;
    protected Display display = null;
    FrameLayout mAndroidUI = null;
    EGL10 egl = null;
    GL11 gl = null;
    private boolean ranInit = false;
    protected EGLSurface eglSurface = null;
    protected EGLDisplay eglDisplay = null;
    protected EGLContext eglContext = null;
    protected EGLConfig eglConfig = null;
    protected SurfaceHolder cachedSurfaceHolder = null;
    private int surfaceWidth = 0;
    private int surfaceHeight = 0;
    protected boolean ResumeEventDone = false;
    private int fixedWidth = 0;
    private int fixedHeight = 0;
    private boolean HasGLExtensions = false;
    private String glVendor = null;
    private String glExtensions = null;
    private String glRenderer = null;
    private String glVersion = null;
    private boolean viewIsActive = false;
    private SurfaceView mSurfaceView = null;
    protected Tab mTab = null;
    protected Hud mHud = null;
    protected Speedometer mSpeedometer = null;
    private int mUseFullscreen = 0;
    protected int redSize = 5;
    protected int greenSize = 6;
    protected int blueSize = 5;
    protected int alphaSize = 0;
    protected int stencilSize = 0;
    protected int depthSize = 16;
    protected int[] configAttrs = null;
    protected int[] contextAttrs = null;

    public boolean IsPortrait() {
        return false;
    }

    public native boolean accelerometerEvent(float f, float f2, float f3);

    public native void changeConnection(boolean z);

    public native void cleanup();

    public native boolean customMultiTouchEvent(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8);

    public native void imeClosed();

    public native boolean init(boolean z);

    public native boolean keyEvent(int i, int i2, int i3, int i4, KeyEvent keyEvent);

    public native void lowMemoryEvent();

    public native boolean multiTouchEvent(int i, int i2, int i3, int i4, int i5, int i6, MotionEvent motionEvent);

    public native boolean multiTouchEvent4(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, MotionEvent motionEvent);

    public native void notifyChange(String str, int i);

    public native void nvAcquireTimeExtension();

    public native long nvGetSystemTime();

    @Override // android.hardware.SensorEventListener
    public void onAccuracyChanged(Sensor sensor, int i) {
    }

    @Override // android.hardware.SensorEventListener
    public void onSensorChanged(SensorEvent sensorEvent) {
    }

    public native void onTabClose();

    public native void pauseEvent();

    public native void postCleanup();

    public native boolean processTouchpadAsPointer(ViewParent viewParent, boolean z);

    public native void quitAndWait();

    public native void resumeEvent();

    public native void sendClientCommand(byte[] bArr);

    public native void sendCommand(byte[] bArr);

    public native void setWindowSize(int i, int i2);

    public native void togglePlayer(int i);

    public native boolean touchEvent(int i, int i2, int i3, MotionEvent motionEvent);

    public void showTab() {
        showTabWindow();
    }

    public void setFixedSize(int i, int i2) {
        this.fixedWidth = i;
        this.fixedHeight = i2;
    }

    private void processCutout() {
        if (Build.VERSION.SDK_INT < 28 || this.mUseFullscreen != 1) {
            return;
        }
        getWindow().getAttributes().layoutInDisplayCutoutMode = 1;
    }

    public static int dpToPx(Context context, float f) {
        return (int) TypedValue.applyDimension(1, f, context.getResources().getDisplayMetrics());
    }

    public static NvEventQueueActivity getInstance() {
        return instance;
    }

    void m403lambda$showTabWindow$0$comnvidiadevtechNvEventQueueActivity() {
        Tab tab = this.mTab;
        if (tab != null) {
            try {
                tab.show(true);
            } catch (Throwable th) {
                Log.e("NvEventQueueActivity", "showTab error: " + th.getMessage());
            }
        }
    }

    public void showTabWindow() {
        runOnUiThread(new Runnable() { // from class: com.nvidia.devtech.NvEventQueueActivity.1
            @Override // java.lang.Runnable
            public final void run() {
                NvEventQueueActivity.this.m403lambda$showTabWindow$0$comnvidiadevtechNvEventQueueActivity();
            }
        });
    }

    void m400lambda$setTabStat$1$comnvidiadevtechNvEventQueueActivity(int i, String str, int i2, int i3) {
        Tab tab = this.mTab;
        if (tab != null) {
            try {
                tab.setStat(Integer.valueOf(i), str, Integer.valueOf(i2), Integer.valueOf(i3));
            } catch (Throwable th) {
                Log.e("NvEventQueueActivity", "setTabStat error: " + th.getMessage());
            }
        }
    }

    public void setTabStat(final int i, final String str, final int i2, final int i3) {
        runOnUiThread(new Runnable() { // from class: com.nvidia.devtech.NvEventQueueActivity.2
            @Override // java.lang.Runnable
            public final void run() {
                NvEventQueueActivity.this.m400lambda$setTabStat$1$comnvidiadevtechNvEventQueueActivity(i, str, i2, i3);
            }
        });
    }

    public void updateHudInfo(final int i, final int i2, final int i3, final int i4, final int i5, final int i6, final int i7, final int i8, final int i9, final int i10, final int i11) {
        runOnUiThread(new Runnable() { // from class: com.nvidia.devtech.NvEventQueueActivity.3
            @Override // java.lang.Runnable
            public final void run() {
                NvEventQueueActivity.this.m404lambda$updateHudInfo$2$comnvidiadevtechNvEventQueueActivity(i, i2, i3, i4, i5, i6, i7, i8, i9, i10, i11);
            }
        });
    }

    void m404lambda$updateHudInfo$2$comnvidiadevtechNvEventQueueActivity(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11) {
        Hud hud = this.mHud;
        if (hud != null) {
            try {
                hud.UpdateHudInfo(i, i2, i3, i4, i5, i6, i7, i8, i9, i10, i11);
            } catch (Throwable th) {
                Log.e("NvEventQueueActivity", "updateHudInfo error: " + th.getMessage());
            }
        }
    }

    void m401lambda$showHud$3$comnvidiadevtechNvEventQueueActivity() {
        Hud hud = this.mHud;
        if (hud != null) {
            try {
                hud.ShowHud();
            } catch (Throwable th) {
                Log.e("NvEventQueueActivity", "showHud error: " + th.getMessage());
            }
        }
    }

    public void showHud() {
        runOnUiThread(new Runnable() { // from class: com.nvidia.devtech.NvEventQueueActivity.4
            @Override // java.lang.Runnable
            public final void run() {
                NvEventQueueActivity.this.m401lambda$showHud$3$comnvidiadevtechNvEventQueueActivity();
            }
        });
    }

    public void hideHud() {
        runOnUiThread(new Runnable() { // from class: com.nvidia.devtech.NvEventQueueActivity.5
            @Override // java.lang.Runnable
            public final void run() {
                NvEventQueueActivity.this.m397lambda$hideHud$4$comnvidiadevtechNvEventQueueActivity();
            }
        });
    }

    void m397lambda$hideHud$4$comnvidiadevtechNvEventQueueActivity() {
        Hud hud = this.mHud;
        if (hud != null) {
            try {
                hud.HideHud();
            } catch (Throwable th) {
                Log.e("NvEventQueueActivity", "hideHud error: " + th.getMessage());
            }
        }
    }

    void m405lambda$updateSpeedInfo$5$comnvidiadevtechNvEventQueueActivity(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        Speedometer speedometer = this.mSpeedometer;
        if (speedometer != null) {
            try {
                speedometer.UpdateSpeedInfo(i, i2, i3, i4, i5, i6, i7, i8);
            } catch (Throwable th) {
                Log.e("NvEventQueueActivity", "updateSpeedInfo error: " + th.getMessage());
            }
        }
    }

    public void updateSpeedInfo(final int i, final int i2, final int i3, final int i4, final int i5, final int i6, final int i7, final int i8) {
        runOnUiThread(new Runnable() { // from class: com.nvidia.devtech.NvEventQueueActivity.6
            @Override // java.lang.Runnable
            public final void run() {
                NvEventQueueActivity.this.m405lambda$updateSpeedInfo$5$comnvidiadevtechNvEventQueueActivity(i, i2, i3, i4, i5, i6, i7, i8);
            }
        });
    }

    void m402lambda$showSpeed$6$comnvidiadevtechNvEventQueueActivity() {
        Speedometer speedometer = this.mSpeedometer;
        if (speedometer != null) {
            try {
                speedometer.ShowSpeed();
            } catch (Throwable th) {
                Log.e("NvEventQueueActivity", "showSpeed error: " + th.getMessage());
            }
        }
    }

    public void showSpeed() {
        runOnUiThread(new Runnable() { // from class: com.nvidia.devtech.NvEventQueueActivity.7
            @Override // java.lang.Runnable
            public final void run() {
                NvEventQueueActivity.this.m402lambda$showSpeed$6$comnvidiadevtechNvEventQueueActivity();
            }
        });
    }

    public void hideSpeed() {
        runOnUiThread(new Runnable() { // from class: com.nvidia.devtech.NvEventQueueActivity.8
            @Override // java.lang.Runnable
            public final void run() {
                NvEventQueueActivity.this.m398lambda$hideSpeed$7$comnvidiadevtechNvEventQueueActivity();
            }
        });
    }

    void m398lambda$hideSpeed$7$comnvidiadevtechNvEventQueueActivity() {
        Speedometer speedometer = this.mSpeedometer;
        if (speedometer != null) {
            try {
                speedometer.HideSpeed();
            } catch (Throwable th) {
                Log.e("NvEventQueueActivity", "hideSpeed error: " + th.getMessage());
            }
        }
    }

    public void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(7942);
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        int pointerCount = motionEvent.getPointerCount();
        int x = 0;
        int y = 0;
        int x2 = 0;
        int y2 = 0;
        int x3 = 0;
        int y3 = 0;
        for (int i = 0; i < pointerCount; i++) {
            int pointerId = motionEvent.getPointerId(i);
            if (pointerId == 0) {
                x = (int) motionEvent.getX(i);
                y = (int) motionEvent.getY(i);
            } else if (pointerId == 1) {
                x2 = (int) motionEvent.getX(i);
                y2 = (int) motionEvent.getY(i);
            } else if (pointerId == 2) {
                x3 = (int) motionEvent.getX(i);
                y3 = (int) motionEvent.getY(i);
            }
        }
        customMultiTouchEvent(motionEvent.getActionMasked(), motionEvent.getPointerId(motionEvent.getActionIndex()), x, y, x2, y2, x3, y3);
        return true;
    }

    public class RawData {
        public byte[] data;
        public int length;

        public RawData() {
        }
    }

    public class RawTexture extends RawData {
        public int height;
        public int width;

        public RawTexture() {
            super();
        }
    }

    public RawData loadFile(String str) throws IOException {
        RawData rawData = new RawData();
        FileInputStream fileInputStream = null;
        try {
            try {
                fileInputStream = new FileInputStream("/data/" + str);
            } catch (Exception unused) {
            }
            int iAvailable = fileInputStream.available();
            rawData.length = iAvailable;
            rawData.data = new byte[iAvailable];
            fileInputStream.read(rawData.data);
            if (fileInputStream != null) {
                fileInputStream.close();
            }
        } catch (IOException unused2) {
            if (fileInputStream != null) {
                fileInputStream.close();
            }
        } catch (Throwable th) {
            if (fileInputStream != null) {
                try {
                    fileInputStream.close();
                } catch (Exception unused3) {
                }
            }
            throw th;
        }
        return rawData;
    }

    public RawTexture loadTexture(String str) throws IOException {
        InputStream inputStreamOpen;
        RawTexture rawTexture = new RawTexture();
        try {
            try {
                inputStreamOpen = new FileInputStream("/data/" + str);
            } catch (Exception unused) {
                inputStreamOpen = getAssets().open(str);
            }
        } catch (Exception unused2) {
            inputStreamOpen = null;
        }
        try {
            Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpen);
            rawTexture.width = bitmapDecodeStream.getWidth();
            rawTexture.height = bitmapDecodeStream.getHeight();
            int width = bitmapDecodeStream.getWidth() * bitmapDecodeStream.getHeight();
            int[] iArr = new int[width];
            bitmapDecodeStream.getPixels(iArr, 0, bitmapDecodeStream.getWidth(), 0, 0, bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight());
            int[] iArr2 = new int[bitmapDecodeStream.getWidth()];
            int width2 = bitmapDecodeStream.getWidth();
            int height = bitmapDecodeStream.getHeight();
            for (int i = 0; i < (height >> 1); i++) {
                int i2 = i * width2;
                System.arraycopy(iArr, i2, iArr2, 0, width2);
                int i3 = ((height - 1) - i) * width2;
                System.arraycopy(iArr, i3, iArr, i2, width2);
                System.arraycopy(iArr2, 0, iArr, i3, width2);
            }
            rawTexture.length = width * 4;
            rawTexture.data = new byte[rawTexture.length];
            int i4 = 0;
            int i5 = 0;
            for (int i6 = 0; i6 < height; i6++) {
                int i7 = 0;
                while (i7 < width2) {
                    int i8 = iArr[i4];
                    int i9 = i5 + 1;
                    rawTexture.data[i5] = (byte) ((i8 >> 16) & 255);
                    int i10 = i9 + 1;
                    rawTexture.data[i9] = (byte) ((i8 >> 8) & 255);
                    int i11 = i10 + 1;
                    rawTexture.data[i10] = (byte) ((i8 >> 0) & 255);
                    i5 = i11 + 1;
                    rawTexture.data[i11] = (byte) ((i8 >> 24) & 255);
                    i7++;
                    i4++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rawTexture;
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        System.out.println("**** onCreate");
        super.onCreate(bundle);
        instance = this;
        if (this.supportPauseResume) {
            System.out.println("Calling init(false)");
            init(false);
        }
        this.handler = new Handler();
        this.mClipboardManager = (ClipboardManager) getSystemService("clipboard");
        NvUtil.getInstance().setActivity(this);
        NvAPKFileHelper.getInstance().setContext(this);
        this.display = ((WindowManager) getSystemService("window")).getDefaultDisplay();
        getWindow().addFlags(1024);
        setRequestedOrientation(6);
        systemInit();
        hideSystemUI();
        getWindow().getDecorView().setOnSystemUiVisibilityChangeListener(new View.OnSystemUiVisibilityChangeListener() { // from class: com.nvidia.devtech.NvEventQueueActivity.9
            @Override // android.view.View.OnSystemUiVisibilityChangeListener
            public final void onSystemUiVisibilityChange(int i) {
                NvEventQueueActivity.this.m399lambda$onCreate$8$comnvidiadevtechNvEventQueueActivity(i);
            }
        });
        processCutout();
    }

    void m399lambda$onCreate$8$comnvidiadevtechNvEventQueueActivity(int i) {
        if ((i & 4) == 0) {
            hideSystemUI();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        if (z) {
            hideSystemUI();
        }
        super.onWindowFocusChanged(z);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        this.paused = false;
        super.onResume();
    }

    @Override // android.app.Activity
    public void onRestart() {
        super.onRestart();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        super.onStop();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        finishAndRemoveTask();
        super.onDestroy();
        systemCleanup();
    }

    public void mSleep(long j) {
        try {
            Thread.sleep(j);
        } catch (InterruptedException unused) {
        }
    }

    @Override // android.app.Activity
    public boolean onTouchEvent(MotionEvent motionEvent) {
        return super.onTouchEvent(motionEvent);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (i == 24 || i == 25) {
            return super.onKeyDown(i, keyEvent);
        }
        boolean zOnKeyDown = false;
        if (i != 89 && i != 85 && i != 90) {
            if (i != 82 && i != 4) {
                zOnKeyDown = super.onKeyDown(i, keyEvent);
            }
            if (!zOnKeyDown) {
                return keyEvent(keyEvent.getAction(), i, keyEvent.getUnicodeChar(), keyEvent.getMetaState(), keyEvent);
            }
        }
        return zOnKeyDown;
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyUp(int i, KeyEvent keyEvent) {
        if (i == 115) {
            keyEvent(keyEvent.isCapsLockOn() ? 3 : 4, 115, 0, 0, keyEvent);
        }
        if (i == 89 || i == 85 || i == 90) {
            return false;
        }
        boolean zOnKeyUp = super.onKeyUp(i, keyEvent);
        return zOnKeyUp ? zOnKeyUp : keyEvent(keyEvent.getAction(), i, keyEvent.getUnicodeChar(), keyEvent.getMetaState(), keyEvent);
    }

    public boolean InitEGLAndGLES2(int i) {
        boolean zInitEGL;
        System.out.println("InitEGLAndGLES2");
        if (this.cachedSurfaceHolder == null) {
            System.out.println("InitEGLAndGLES2 failed, cachedSurfaceHolder is null");
            return false;
        }
        if (this.eglContext == null) {
            if (i >= 3) {
                try {
                    zInitEGL = initEGL(3, 24);
                } catch (Exception unused) {
                    zInitEGL = false;
                }
                System.out.println("initEGL 3 " + zInitEGL);
            } else {
                zInitEGL = false;
            }
            if (!zInitEGL) {
                this.configAttrs = null;
                try {
                    zInitEGL = initEGL(2, 16);
                } catch (Exception unused2) {
                }
                System.out.println("initEGL 2 " + zInitEGL);
                if (!zInitEGL) {
                    zInitEGL = initEGL(2, 16);
                    System.out.println("initEGL 2 " + zInitEGL);
                }
            }
        } else {
            zInitEGL = true;
        }
        if (zInitEGL) {
            System.out.println("Should we create a surface?");
            if (!this.viewIsActive) {
                System.out.println("Yes! Calling create surface");
                createEGLSurface(this.cachedSurfaceHolder);
                System.out.println("Done creating surface");
            }
            this.viewIsActive = true;
            this.SwapBufferSkip = 1;
            return true;
        }
        System.out.println("initEGLAndGLES2 failed, core EGL init failure");
        return false;
    }

    public SurfaceView GetSurfaceView() {
        return this.mSurfaceView;
    }

    protected boolean systemInit() {
        System.out.println("ln systemInit");
        setContentView(R.layout.main_render_screen);
        SurfaceView surfaceView = (SurfaceView) findViewById(R.id.main_sv);
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                getWindow().setSustainedPerformanceMode(true);
            }
        } catch (Throwable unused) {
        }
        this.mSurfaceView = surfaceView;
        this.mAndroidUI = (FrameLayout) findViewById(R.id.ui_layout);
        SurfaceHolder holder = surfaceView.getHolder();
        holder.setType(2);
        holder.setKeepScreenOn(true);
        surfaceView.setFocusable(true);
        surfaceView.setFocusableInTouchMode(true);
        this.mSurfaceView.setOnTouchListener(this);
        try {
            this.mTab = new Tab(this);
        } catch (Throwable th) {
            System.out.println("Tab init error: " + th.getMessage());
        }
        try {
            this.mHud = new Hud(this);
        } catch (Throwable th2) {
            System.out.println("Hud init error: " + th2.getMessage());
        }
        try {
            this.mSpeedometer = new Speedometer(this);
        } catch (Throwable th3) {
            System.out.println("Speedometer init error: " + th3.getMessage());
        }
        DoResumeEvent();
        holder.addCallback(new SurfaceHolder.Callback() { // from class: com.nvidia.devtech.NvEventQueueActivity.10
            @Override // android.view.SurfaceHolder.Callback
            public void surfaceCreated(SurfaceHolder surfaceHolder) {
                System.out.println("systemInit.surfaceCreated");
                boolean z = NvEventQueueActivity.this.cachedSurfaceHolder == null;
                NvEventQueueActivity.this.cachedSurfaceHolder = surfaceHolder;
                if (NvEventQueueActivity.this.fixedWidth != 0 && NvEventQueueActivity.this.fixedHeight != 0) {
                    System.out.println("Setting fixed window size");
                    surfaceHolder.setFixedSize(NvEventQueueActivity.this.fixedWidth, NvEventQueueActivity.this.fixedHeight);
                }
                NvEventQueueActivity.this.ranInit = true;
                if (!NvEventQueueActivity.this.supportPauseResume && !NvEventQueueActivity.this.init(true)) {
                    NvEventQueueActivity.this.handler.post(new Runnable() { // from class: com.nvidia.devtech.NvEventQueueActivity.10.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Log.d("TAG", "ERR handler.post gl");
                        }
                    });
                }
                if (!z && NvEventQueueActivity.this.ResumeEventDone) {
                    System.out.println("entering resumeEvent");
                    NvEventQueueActivity.this.resumeEvent();
                    NvEventQueueActivity.this.paused = false;
                    System.out.println("returned from resumeEvent");
                }
                NvEventQueueActivity nvEventQueueActivity = NvEventQueueActivity.this;
                nvEventQueueActivity.setGameWindowSize(nvEventQueueActivity.surfaceWidth, NvEventQueueActivity.this.surfaceHeight);
            }

            @Override // android.view.SurfaceHolder.Callback
            public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
                System.out.println("Surface changed: " + i2 + ", " + i3);
                NvEventQueueActivity.this.surfaceWidth = i2;
                NvEventQueueActivity.this.surfaceHeight = i3;
                NvEventQueueActivity nvEventQueueActivity = NvEventQueueActivity.this;
                nvEventQueueActivity.setGameWindowSize(nvEventQueueActivity.surfaceWidth, NvEventQueueActivity.this.surfaceHeight);
            }

            @Override // android.view.SurfaceHolder.Callback
            public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
                System.out.println("systemInit.surfaceDestroyed");
                NvEventQueueActivity.this.viewIsActive = false;
                NvEventQueueActivity.this.pauseEvent();
                NvEventQueueActivity.this.paused = true;
                NvEventQueueActivity.this.destroyEGLSurface();
            }
        });
        return true;
    }

    public void DoResumeEvent() {
        new Thread(new Runnable() { // from class: com.nvidia.devtech.NvEventQueueActivity.11
            @Override // java.lang.Runnable
            public void run() {
                while (NvEventQueueActivity.this.cachedSurfaceHolder == null) {
                    NvEventQueueActivity.this.mSleep(1000L);
                }
                Log.d("TAG", "Call from DoResumeEvent");
                NvEventQueueActivity.this.resumeEvent();
                Log.d("TAG", "DoResumeEvent done");
                NvEventQueueActivity.this.ResumeEventDone = true;
            }
        }).start();
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r11v19 */
    /* JADX WARN: Type inference failed for: r11v2 */
    /* JADX WARN: Type inference failed for: r11v3 */
    /* JADX WARN: Type inference failed for: r15v2 */
    /* JADX WARN: Type inference failed for: r15v3, types: [int] */
    /* JADX WARN: Type inference failed for: r15v9 */
    /* JADX WARN: Type inference failed for: r4v0 */
    /* JADX WARN: Type inference failed for: r4v1, types: [boolean] */
    /* JADX WARN: Type inference failed for: r4v5 */
    public boolean initEGL(int i, int i2) {
        int i3;
        int iEglGetError;
        int r11;
        char c;
        int r4 = 0;
        boolean z = true;
        if (this.configAttrs == null) {
            this.configAttrs = new int[]{12344};
        }
        int[] iArr = this.configAttrs;
        this.configAttrs = new int[(iArr.length + 3) - 1];
        int i4 = 0;
        while (i4 < iArr.length - 1) {
            this.configAttrs[i4] = iArr[i4];
            i4++;
        }
        int i5 = i4 + 1;
        int[] iArr2 = this.configAttrs;
        iArr2[i4] = EGL_RENDERABLE_TYPE;
        if (i == 3) {
            i3 = i5 + 1;
            iArr2[i5] = 64;
        } else {
            i3 = i5 + 1;
            iArr2[i5] = 4;
        }
        iArr2[i3] = 12344;
        this.contextAttrs = new int[]{EGL_CONTEXT_CLIENT_VERSION, i, 12344};
        if (iArr2 == null) {
            this.configAttrs = new int[]{12344};
        }
        int[] iArr3 = this.configAttrs;
        this.configAttrs = new int[(iArr3.length + 13) - 1];
        int i6 = 0;
        while (i6 < iArr3.length - 1) {
            this.configAttrs[i6] = iArr3[i6];
            i6++;
        }
        int i7 = i6 + 1;
        int[] iArr4 = this.configAttrs;
        int i8 = 12324;
        iArr4[i6] = 12324;
        int i9 = i7 + 1;
        iArr4[i7] = this.redSize;
        int i10 = i9 + 1;
        int i11 = 12323;
        iArr4[i9] = 12323;
        int i12 = i10 + 1;
        iArr4[i10] = this.greenSize;
        int i13 = i12 + 1;
        iArr4[i12] = 12322;
        int i14 = i13 + 1;
        iArr4[i13] = this.blueSize;
        int i15 = i14 + 1;
        iArr4[i14] = 12321;
        int i16 = i15 + 1;
        iArr4[i15] = this.alphaSize;
        int i17 = i16 + 1;
        iArr4[i16] = 12326;
        int i18 = i17 + 1;
        iArr4[i17] = this.stencilSize;
        int i19 = i18 + 1;
        iArr4[i18] = 12325;
        iArr4[i19] = i2;
        iArr4[i19 + 1] = 12344;
        EGL10 egl10 = (EGL10) EGLContext.getEGL();
        this.egl = egl10;
        egl10.eglGetError();
        this.eglDisplay = this.egl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY);
        System.out.println("eglDisplay: " + this.eglDisplay + ", err: " + this.egl.eglGetError());
        boolean zEglInitialize = this.egl.eglInitialize(this.eglDisplay, new int[2]);
        System.out.println("EglInitialize returned: " + zEglInitialize);
        if (!zEglInitialize || (iEglGetError = this.egl.eglGetError()) != 12288) {
            return false;
        }
        System.out.println("eglInitialize err: " + iEglGetError);
        EGLConfig[] eGLConfigArr = new EGLConfig[20];
        int[] iArr5 = new int[1];
        this.egl.eglChooseConfig(this.eglDisplay, this.configAttrs, eGLConfigArr, 20, iArr5);
        System.out.println("eglChooseConfig err: " + this.egl.eglGetError());
        System.out.println("num_configs " + iArr5[0]);
        int i20 = 16777216;
        int[] iArr6 = new int[1];
        int i21 = 0;
        while (i21 < iArr5[r4]) {
            int r15 = r4;
            while (true) {
                if (r15 >= ((iArr3.length - (z ? 1 : 0)) >> (z ? 1 : 0))) {
                    r11 = z ? 1 : 0;
                    break;
                }
                int i22 = r15 * 2;
                this.egl.eglGetConfigAttrib(this.eglDisplay, eGLConfigArr[i21], this.configAttrs[i22], iArr6);
                int i23 = iArr6[r4];
                int[] iArr7 = this.configAttrs;
                int i24 = i22 + 1;
                if ((i23 & iArr7[i24]) != iArr7[i24]) {
                    r11 = r4;
                    break;
                }
                r15++;
            }
            if (r11 != 0) {
                this.egl.eglGetConfigAttrib(this.eglDisplay, eGLConfigArr[i21], i8, iArr6);
                int i25 = iArr6[r4];
                this.egl.eglGetConfigAttrib(this.eglDisplay, eGLConfigArr[i21], i11, iArr6);
                int i26 = iArr6[r4];
                this.egl.eglGetConfigAttrib(this.eglDisplay, eGLConfigArr[i21], 12322, iArr6);
                int i27 = iArr6[r4];
                this.egl.eglGetConfigAttrib(this.eglDisplay, eGLConfigArr[i21], 12321, iArr6);
                int i28 = iArr6[r4];
                this.egl.eglGetConfigAttrib(this.eglDisplay, eGLConfigArr[i21], 12325, iArr6);
                int i29 = iArr6[r4];
                c = 12326;
                this.egl.eglGetConfigAttrib(this.eglDisplay, eGLConfigArr[i21], 12326, iArr6);
                int iAbs = ((((Math.abs(i25 - this.redSize) + Math.abs(i26 - this.greenSize)) + Math.abs(i27 - this.blueSize)) + Math.abs(i28 - this.alphaSize)) << 16) + (Math.abs(i29 - i2) << 8) + Math.abs(iArr6[0] - this.stencilSize);
                if (iAbs < i20) {
                    int i30 = 0;
                    while (true) {
                        int[] iArr8 = this.configAttrs;
                        if (i30 >= ((iArr8.length - 1) >> 1)) {
                            break;
                        }
                        this.egl.eglGetConfigAttrib(this.eglDisplay, eGLConfigArr[i21], iArr8[i30 * 2], iArr6);
                        i30++;
                    }
                    this.eglConfig = eGLConfigArr[i21];
                    i20 = iAbs;
                }
                i21++;
                z = true;
            } else {
                c = 12326;
            }
            i21 += z ? 1 : 0;
            r4 = 0;
            i8 = 12324;
            i11 = 12323;
        }
        EGLConfig eGLConfig = this.eglConfig;
        if (eGLConfig == null) {
            this.configAttrs = null;
            return false;
        }
        this.eglContext = this.egl.eglCreateContext(this.eglDisplay, eGLConfig, EGL10.EGL_NO_CONTEXT, this.contextAttrs);
        System.out.println("eglCreateContext: " + this.egl.eglGetError());
        this.gl = (GL11) this.eglContext.getGL();
        return z;
    }

    public boolean createEGLSurface(SurfaceHolder surfaceHolder) {
        this.eglSurface = this.egl.eglCreateWindowSurface(this.eglDisplay, this.eglConfig, surfaceHolder, null);
        Log.d("dfs", "eglCreateWindowSurface err: " + this.egl.eglGetError());
        int[] iArr = new int[1];
        this.egl.eglQuerySurface(this.eglDisplay, this.eglSurface, 12375, iArr);
        this.surfaceWidth = iArr[0];
        this.egl.eglQuerySurface(this.eglDisplay, this.eglSurface, 12374, iArr);
        this.surfaceHeight = iArr[0];
        Log.d("dfs", "checking glVendor == null?");
        if (this.glVendor == null) {
            Log.d("dfs", "Making current and back");
            makeCurrent();
            unMakeCurrent();
        }
        Log.d("dfs", "Done create EGL surface");
        return true;
    }

    protected void destroyEGLSurface() {
        System.out.println("*** destroyEGLSurface");
        EGLDisplay eGLDisplay = this.eglDisplay;
        if (eGLDisplay != null && this.eglSurface != null) {
            this.egl.eglMakeCurrent(eGLDisplay, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT);
        }
        EGLSurface eGLSurface = this.eglSurface;
        if (eGLSurface != null) {
            this.egl.eglDestroySurface(this.eglDisplay, eGLSurface);
        }
        this.eglSurface = null;
    }

    protected void cleanupEGL() {
        System.out.println("cleanupEGL");
        destroyEGLSurface();
        EGLDisplay eGLDisplay = this.eglDisplay;
        if (eGLDisplay != null) {
            this.egl.eglMakeCurrent(eGLDisplay, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT);
        }
        EGLContext eGLContext = this.eglContext;
        if (eGLContext != null) {
            this.egl.eglDestroyContext(this.eglDisplay, eGLContext);
        }
        EGLDisplay eGLDisplay2 = this.eglDisplay;
        if (eGLDisplay2 != null) {
            this.egl.eglTerminate(eGLDisplay2);
        }
        this.eglDisplay = null;
        this.eglContext = null;
        this.eglSurface = null;
        this.ranInit = false;
        this.eglConfig = null;
        this.cachedSurfaceHolder = null;
        this.surfaceWidth = 0;
        this.surfaceHeight = 0;
    }

    public boolean swapBuffers() {
        int i = this.SwapBufferSkip;
        if (i > 0) {
            this.SwapBufferSkip = i - 1;
            System.out.println("swapBuffer wait");
            return true;
        }
        EGLSurface eGLSurface = this.eglSurface;
        if (eGLSurface == null) {
            System.out.println("eglSurface is NULL");
            return false;
        }
        if (this.egl.eglSwapBuffers(this.eglDisplay, eGLSurface)) {
            return true;
        }
        System.out.println("eglSwapBufferrr: " + this.egl.eglGetError());
        return false;
    }

    public boolean getSupportPauseResume() {
        return this.supportPauseResume;
    }

    public int getSurfaceWidth() {
        return this.surfaceWidth;
    }

    public int getSurfaceHeight() {
        return this.surfaceHeight;
    }

    public void GetGLExtensions() {
        GL11 gl11;
        if (this.HasGLExtensions || (gl11 = this.gl) == null || this.cachedSurfaceHolder == null) {
            return;
        }
        this.glVendor = gl11.glGetString(7936);
        this.glExtensions = this.gl.glGetString(7939);
        this.glRenderer = this.gl.glGetString(7937);
        this.glVersion = this.gl.glGetString(7938);
        System.out.println("Vendor: " + this.glVendor);
        System.out.println("Extensions " + this.glExtensions);
        System.out.println("Renderer: " + this.glRenderer);
        System.out.println("GIVersion: " + this.glVersion);
        if (this.glVendor != null) {
            this.HasGLExtensions = true;
        }
    }

    public boolean makeCurrent() {
        EGLContext eGLContext = this.eglContext;
        if (eGLContext == null) {
            System.out.println("eglContext is NULL");
            return false;
        }
        EGLSurface eGLSurface = this.eglSurface;
        if (eGLSurface == null) {
            System.out.println("eglSurface is NULL");
            return false;
        }
        if (!this.egl.eglMakeCurrent(this.eglDisplay, eGLSurface, eGLSurface, eGLContext)) {
            EGL10 egl10 = this.egl;
            EGLDisplay eGLDisplay = this.eglDisplay;
            EGLSurface eGLSurface2 = this.eglSurface;
            if (!egl10.eglMakeCurrent(eGLDisplay, eGLSurface2, eGLSurface2, this.eglContext)) {
                System.out.println("eglMakeCurrent err: " + this.egl.eglGetError());
                return false;
            }
        }
        GetGLExtensions();
        return true;
    }

    public int getOrientation() {
        return this.display.getOrientation();
    }

    public boolean unMakeCurrent() {
        if (this.egl.eglMakeCurrent(this.eglDisplay, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT)) {
            return true;
        }
        System.out.println("egl(Un)MakeCurrent err: " + this.egl.eglGetError());
        return false;
    }

    protected void systemCleanup() {
        if (this.ranInit) {
            cleanup();
        }
        cleanupEGL();
    }

    public byte[] getClipboardText() {
        ClipData.Item itemAt;
        CharSequence text;
        try {
            return ((this.mClipboardManager.getPrimaryClip() == null || (itemAt = this.mClipboardManager.getPrimaryClip().getItemAt(0)) == null || (text = itemAt.getText()) == null) ? " " : text.toString()).getBytes("windows-1251");
        } catch (UnsupportedEncodingException unused) {
            return null;
        }
    }

    public void setGameWindowSize(int i, int i2) {
        if ((!IsPortrait() || i <= i2) && (IsPortrait() || i2 <= i)) {
            setWindowSize(i, i2);
        } else {
            setWindowSize(i2, i);
        }
    }
}
