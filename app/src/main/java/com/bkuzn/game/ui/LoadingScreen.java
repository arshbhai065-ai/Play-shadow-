package com.bkuzn.game.ui;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.shadow.play.R;
import com.tuyenmonkey.mkloader.MKLoader;

/* JADX INFO: loaded from: classes.dex */
public class LoadingScreen {
    private Activity activity;
    private Button cancelButton;
    private TextView gameStatusText;
    private Runnable hideRunnable;
    private MKLoader loader;
    private LoadingCompleteListener loadingCompleteListener;
    private ConstraintLayout mainLayout;
    private boolean isVisible = false;
    private Handler handler = new Handler(Looper.getMainLooper());

    public interface LoadingCompleteListener {
        void onLoadingComplete();
    }

    public LoadingScreen(Activity activity) {
        this.activity = activity;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            initSync();
        } else {
            activity.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.1
                @Override // java.lang.Runnable
                public void run() {
                    LoadingScreen.this.initSync();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initSync() {
        if (this.mainLayout != null) {
            return;
        }
        try {
            m185lambda$initLoadingScreen$0$combkuzngameuiLoadingScreen();
        } catch (Throwable th) {
            Log.e("LoadingScreen", "initSync error", th);
        }
    }

    private void initLoadingScreen() {
        initSync();
    }

    void m185lambda$initLoadingScreen$0$combkuzngameuiLoadingScreen() {
        if (this.mainLayout != null) {
            return;
        }
        ConstraintLayout constraintLayout = null;
        try {
            try {
                constraintLayout = (ConstraintLayout) this.activity.getLayoutInflater().inflate(R.layout.game_load_screen, (ViewGroup) null);
            } catch (Throwable th) {
                Log.e("LoadingScreen", "Failed to inflate game_load_screen layout", th);
            }
            if (constraintLayout == null) {
                constraintLayout = new ConstraintLayout(this.activity);
                constraintLayout.setBackgroundColor(-16118249);
            }
            this.mainLayout = constraintLayout;
            try {
                this.loader = (MKLoader) constraintLayout.findViewById(R.id.MKLoader);
            } catch (Throwable unused) {
            }
            try {
                this.gameStatusText = (TextView) this.mainLayout.findViewById(R.id.textView2);
            } catch (Throwable unused2) {
            }
            try {
                this.cancelButton = (Button) this.mainLayout.findViewById(R.id.button);
            } catch (Throwable unused3) {
            }
            TextView textView = this.gameStatusText;
            if (textView != null) {
                textView.setText("Please wait...");
            }
            Activity activity = this.activity;
            if (activity != null && activity.getWindow() != null) {
                ViewGroup viewGroup = (ViewGroup) this.activity.getWindow().getDecorView().getRootView();
                if (viewGroup == null) {
                    viewGroup = (ViewGroup) this.activity.getWindow().getDecorView();
                }
                if (viewGroup != null && this.mainLayout.getParent() == null) {
                    viewGroup.addView(this.mainLayout, new FrameLayout.LayoutParams(-1, -1));
                }
            }
            this.mainLayout.setVisibility(8);
            this.mainLayout.setAlpha(0.0f);
        } catch (Throwable th2) {
            Log.e("LoadingScreen", "initLoadingScreen error", th2);
        }
    }

    public void setLoadingCompleteListener(LoadingCompleteListener loadingCompleteListener) {
        this.loadingCompleteListener = loadingCompleteListener;
    }

    public void setCancelButtonListener(View.OnClickListener onClickListener) {
        Button button = this.cancelButton;
        if (button != null) {
            button.setOnClickListener(onClickListener);
        }
    }

    public void showCancelButton(final boolean z) {
        this.handler.post(new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.2
            @Override // java.lang.Runnable
            public final void run() {
                LoadingScreen.this.m190lambda$showCancelButton$1$combkuzngameuiLoadingScreen(z);
            }
        });
    }

    void m190lambda$showCancelButton$1$combkuzngameuiLoadingScreen(boolean z) {
        Button button = this.cancelButton;
        if (button != null) {
            button.setVisibility(z ? 0 : 8);
        }
    }

    public void setCancelButtonText(final String str) {
        this.handler.post(new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.3
            @Override // java.lang.Runnable
            public final void run() {
                LoadingScreen.this.m186lambda$setCancelButtonText$2$combkuzngameuiLoadingScreen(str);
            }
        });
    }

    void m186lambda$setCancelButtonText$2$combkuzngameuiLoadingScreen(String str) {
        Button button = this.cancelButton;
        if (button != null) {
            button.setText(str);
        }
    }

    public void hide() {
        this.handler.post(new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.4
            @Override // java.lang.Runnable
            public final void run() {
                LoadingScreen.this.m182lambda$hide$4$combkuzngameuiLoadingScreen();
            }
        });
    }

    void m182lambda$hide$4$combkuzngameuiLoadingScreen() {
        try {
            ConstraintLayout constraintLayout = this.mainLayout;
            if (constraintLayout == null || !this.isVisible) {
                return;
            }
            constraintLayout.animate().alpha(0.0f).setDuration(500L).withEndAction(new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.5
                @Override // java.lang.Runnable
                public final void run() {
                    LoadingScreen.this.m181lambda$hide$3$combkuzngameuiLoadingScreen();
                }
            }).start();
            Runnable runnable = this.hideRunnable;
            if (runnable != null) {
                this.handler.removeCallbacks(runnable);
                this.hideRunnable = null;
            }
        } catch (Throwable unused) {
            m181lambda$hide$3$combkuzngameuiLoadingScreen();
        }
    }

    void m181lambda$hide$3$combkuzngameuiLoadingScreen() {
        try {
            ConstraintLayout constraintLayout = this.mainLayout;
            if (constraintLayout != null) {
                constraintLayout.setVisibility(8);
                this.mainLayout.setAlpha(0.0f);
            }
            MKLoader mKLoader = this.loader;
            if (mKLoader != null) {
                mKLoader.setVisibility(8);
            }
            this.isVisible = false;
            LoadingCompleteListener loadingCompleteListener = this.loadingCompleteListener;
            if (loadingCompleteListener != null) {
                loadingCompleteListener.onLoadingComplete();
            }
        } catch (Throwable unused) {
        }
    }

    public void hideImmediately() {
        this.handler.post(new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.6
            @Override // java.lang.Runnable
            public final void run() {
                LoadingScreen.this.m183lambda$hideImmediately$5$combkuzngameuiLoadingScreen();
            }
        });
    }

    void m183lambda$hideImmediately$5$combkuzngameuiLoadingScreen() {
        try {
            ConstraintLayout constraintLayout = this.mainLayout;
            if (constraintLayout != null) {
                constraintLayout.setVisibility(8);
                this.mainLayout.setAlpha(0.0f);
            }
            MKLoader mKLoader = this.loader;
            if (mKLoader != null) {
                mKLoader.setVisibility(8);
            }
            this.isVisible = false;
            Runnable runnable = this.hideRunnable;
            if (runnable != null) {
                this.handler.removeCallbacks(runnable);
                this.hideRunnable = null;
            }
        } catch (Throwable unused) {
        }
    }

    public void show() {
        this.handler.post(new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.7
            @Override // java.lang.Runnable
            public final void run() {
                LoadingScreen.this.m189lambda$show$7$combkuzngameuiLoadingScreen();
            }
        });
    }

    void m189lambda$show$7$combkuzngameuiLoadingScreen() {
        if (this.mainLayout == null) {
            initSync();
        }
        ConstraintLayout constraintLayout = this.mainLayout;
        if (constraintLayout == null || this.isVisible) {
            return;
        }
        constraintLayout.setAlpha(1.0f);
        this.mainLayout.setVisibility(0);
        this.mainLayout.bringToFront();
        this.isVisible = true;
        Runnable runnable = new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.8
            @Override // java.lang.Runnable
            public final void run() {
                LoadingScreen.this.m188lambda$show$6$combkuzngameuiLoadingScreen();
            }
        };
        this.hideRunnable = runnable;
        this.handler.postDelayed(runnable, 50000L);
    }

    void m188lambda$show$6$combkuzngameuiLoadingScreen() {
        if (this.isVisible) {
            hide();
        }
    }

    public void setLoadingText(final String str) {
        this.handler.post(new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.9
            @Override // java.lang.Runnable
            public final void run() {
                LoadingScreen.this.m187lambda$setLoadingText$8$combkuzngameuiLoadingScreen(str);
            }
        });
    }

    void m187lambda$setLoadingText$8$combkuzngameuiLoadingScreen(String str) {
        TextView textView = this.gameStatusText;
        if (textView != null) {
            textView.setText(str);
        }
    }

    public void hideWhenHudShown() {
        this.handler.post(new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.10
            @Override // java.lang.Runnable
            public final void run() {
                LoadingScreen.this.m184lambda$hideWhenHudShown$9$combkuzngameuiLoadingScreen();
            }
        });
    }

    void m184lambda$hideWhenHudShown$9$combkuzngameuiLoadingScreen() {
        if (this.isVisible) {
            hide();
        }
    }

    public void showForDuration(final long j) {
        this.handler.post(new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.11
            @Override // java.lang.Runnable
            public final void run() {
                LoadingScreen.this.m192lambda$showForDuration$11$combkuzngameuiLoadingScreen(j);
            }
        });
    }

    void m192lambda$showForDuration$11$combkuzngameuiLoadingScreen(long j) {
        if (this.mainLayout == null) {
            initSync();
        }
        ConstraintLayout constraintLayout = this.mainLayout;
        if (constraintLayout == null || this.isVisible) {
            return;
        }
        constraintLayout.setAlpha(1.0f);
        this.mainLayout.setVisibility(0);
        this.mainLayout.bringToFront();
        this.isVisible = true;
        Runnable runnable = new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.12
            @Override // java.lang.Runnable
            public final void run() {
                LoadingScreen.this.m191lambda$showForDuration$10$combkuzngameuiLoadingScreen();
            }
        };
        this.hideRunnable = runnable;
        this.handler.postDelayed(runnable, j);
    }

    void m191lambda$showForDuration$10$combkuzngameuiLoadingScreen() {
        if (this.isVisible) {
            hide();
        }
    }

    public boolean isVisible() {
        return this.isVisible;
    }

    public View getView() {
        return this.mainLayout;
    }

    public TextView getStatusTextView() {
        return this.gameStatusText;
    }

    public MKLoader getLoader() {
        return this.loader;
    }

    public Button getCancelButton() {
        return this.cancelButton;
    }

    public void destroy() {
        this.handler.post(new Runnable() { // from class: com.bkuzn.game.ui.LoadingScreen.13
            @Override // java.lang.Runnable
            public final void run() {
                LoadingScreen.this.m180lambda$destroy$12$combkuzngameuiLoadingScreen();
            }
        });
    }

    void m180lambda$destroy$12$combkuzngameuiLoadingScreen() {
        try {
            ConstraintLayout constraintLayout = this.mainLayout;
            if (constraintLayout != null) {
                constraintLayout.setVisibility(8);
                ViewGroup viewGroup = (ViewGroup) this.mainLayout.getParent();
                if (viewGroup != null) {
                    viewGroup.removeView(this.mainLayout);
                }
                this.mainLayout = null;
            }
            Runnable runnable = this.hideRunnable;
            if (runnable != null) {
                this.handler.removeCallbacks(runnable);
                this.hideRunnable = null;
            }
        } catch (Throwable unused) {
        }
    }
}
