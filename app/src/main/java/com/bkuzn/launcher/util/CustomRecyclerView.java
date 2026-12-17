package com.bkuzn.launcher.util;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import androidx.recyclerview.widget.RecyclerView;

/* JADX INFO: loaded from: classes.dex */
public class CustomRecyclerView extends RecyclerView {
    private boolean mEnableScrolling;

    public CustomRecyclerView(Context context) {
        super(context);
        this.mEnableScrolling = true;
    }

    public CustomRecyclerView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mEnableScrolling = true;
    }

    public CustomRecyclerView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mEnableScrolling = true;
    }

    @Override // androidx.recyclerview.widget.RecyclerView, android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        if (isEnableScrolling()) {
            return super.onInterceptTouchEvent(motionEvent);
        }
        return false;
    }

    @Override // androidx.recyclerview.widget.RecyclerView, android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (isEnableScrolling()) {
            return super.onTouchEvent(motionEvent);
        }
        return false;
    }

    public int getScrollForRecycler() {
        return computeVerticalScrollOffset();
    }

    public boolean isEnableScrolling() {
        return this.mEnableScrolling;
    }

    public void setEnableScrolling(boolean z) {
        this.mEnableScrolling = z;
    }
}
