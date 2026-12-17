package com.bkuzn.game.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/* JADX INFO: loaded from: classes.dex */
public class RadarGaugeView extends View {
    private float mAnimatedArmor;
    private float mAnimatedHealth;
    private final RectF mArcRect;
    private int mArmor;
    private ValueAnimator mArmorAnimator;
    private Paint mArmorPaint;
    private Paint mBeltBorderPaint;
    private Paint mBeltPaint;
    private float mBeltWidth;
    private Paint mBezelRingPaint;
    private float mDensity;
    private int mHealth;
    private ValueAnimator mHealthAnimator;
    private Paint mHealthPaint;
    private Paint mNorthBadgeBgPaint;
    private Paint mNorthBadgeStrokePaint;
    private Paint mNorthTextPaint;
    private float mPulseAlpha;
    private ValueAnimator mPulseAnimator;
    private float mStrokeWidth;
    private Paint mTrackArmorPaint;
    private Paint mTrackHealthPaint;

    public RadarGaugeView(Context context) {
        super(context);
        this.mHealth = 100;
        this.mArmor = 100;
        this.mAnimatedHealth = 100.0f;
        this.mAnimatedArmor = 100.0f;
        this.mArcRect = new RectF();
        this.mBeltWidth = 7.0f;
        this.mStrokeWidth = 3.5f;
        this.mDensity = 1.0f;
        this.mPulseAlpha = 1.0f;
        init();
    }

    public RadarGaugeView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mHealth = 100;
        this.mArmor = 100;
        this.mAnimatedHealth = 100.0f;
        this.mAnimatedArmor = 100.0f;
        this.mArcRect = new RectF();
        this.mBeltWidth = 7.0f;
        this.mStrokeWidth = 3.5f;
        this.mDensity = 1.0f;
        this.mPulseAlpha = 1.0f;
        init();
    }

    public RadarGaugeView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mHealth = 100;
        this.mArmor = 100;
        this.mAnimatedHealth = 100.0f;
        this.mAnimatedArmor = 100.0f;
        this.mArcRect = new RectF();
        this.mBeltWidth = 7.0f;
        this.mStrokeWidth = 3.5f;
        this.mDensity = 1.0f;
        this.mPulseAlpha = 1.0f;
        init();
    }

    private void init() {
        float f = getResources().getDisplayMetrics().density;
        this.mDensity = f;
        this.mBeltWidth = 7.0f * f;
        this.mStrokeWidth = f * 3.5f;
        Paint paint = new Paint(1);
        this.mBeltPaint = paint;
        paint.setStyle(Paint.Style.STROKE);
        this.mBeltPaint.setStrokeWidth(this.mBeltWidth);
        this.mBeltPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mBeltPaint.setColor(-234353644);
        Paint paint2 = new Paint(1);
        this.mBeltBorderPaint = paint2;
        paint2.setStyle(Paint.Style.STROKE);
        this.mBeltBorderPaint.setStrokeWidth(this.mDensity * 1.0f);
        this.mBeltBorderPaint.setColor(872415231);
        Paint paint3 = new Paint(1);
        this.mBezelRingPaint = paint3;
        paint3.setStyle(Paint.Style.STROKE);
        this.mBezelRingPaint.setStrokeWidth(this.mDensity * 1.0f);
        this.mBezelRingPaint.setColor(536929791);
        Paint paint4 = new Paint(1);
        this.mTrackArmorPaint = paint4;
        paint4.setStyle(Paint.Style.STROKE);
        this.mTrackArmorPaint.setStrokeWidth(this.mStrokeWidth);
        this.mTrackArmorPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mTrackArmorPaint.setColor(721420287);
        Paint paint5 = new Paint(1);
        this.mTrackHealthPaint = paint5;
        paint5.setStyle(Paint.Style.STROKE);
        this.mTrackHealthPaint.setStrokeWidth(this.mStrokeWidth);
        this.mTrackHealthPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mTrackHealthPaint.setColor(822029908);
        Paint paint6 = new Paint(1);
        this.mArmorPaint = paint6;
        paint6.setStyle(Paint.Style.STROKE);
        this.mArmorPaint.setStrokeWidth(this.mStrokeWidth);
        this.mArmorPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mArmorPaint.setColor(-1);
        Paint paint7 = new Paint(1);
        this.mHealthPaint = paint7;
        paint7.setStyle(Paint.Style.STROKE);
        this.mHealthPaint.setStrokeWidth(this.mStrokeWidth);
        this.mHealthPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mHealthPaint.setColor(-10688998);
        Paint paint8 = new Paint(1);
        this.mNorthBadgeBgPaint = paint8;
        paint8.setStyle(Paint.Style.FILL);
        this.mNorthBadgeBgPaint.setColor(-301264613);
        Paint paint9 = new Paint(1);
        this.mNorthBadgeStrokePaint = paint9;
        paint9.setStyle(Paint.Style.STROKE);
        this.mNorthBadgeStrokePaint.setStrokeWidth(this.mDensity * 1.2f);
        this.mNorthBadgeStrokePaint.setColor(-866327014);
        Paint paint10 = new Paint(1);
        this.mNorthTextPaint = paint10;
        paint10.setColor(-1);
        this.mNorthTextPaint.setTextSize(this.mDensity * 7.5f);
        this.mNorthTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, 1));
        this.mNorthTextPaint.setTextAlign(Paint.Align.CENTER);
        setupPulseAnimator();
    }

    private void setupPulseAnimator() {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.35f, 1.0f);
        this.mPulseAnimator = valueAnimatorOfFloat;
        valueAnimatorOfFloat.setDuration(600L);
        this.mPulseAnimator.setRepeatCount(-1);
        this.mPulseAnimator.setRepeatMode(2);
        this.mPulseAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.bkuzn.game.ui.RadarGaugeView.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                RadarGaugeView.this.mPulseAlpha = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                if (RadarGaugeView.this.mHealth <= 25) {
                    RadarGaugeView.this.invalidate();
                }
            }
        });
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        float f = (this.mBeltWidth / 2.0f) + (this.mDensity * 2.0f);
        this.mArcRect.set(f, f, i - f, i2 - f);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth() / 2.0f;
        float height = getHeight() / 2.0f;
        float fMin = Math.min(width, height);
        float f = this.mBeltWidth;
        float f2 = fMin - ((f / 2.0f) + (this.mDensity * 2.0f));
        canvas.drawCircle(width, height, (f / 2.0f) + f2, this.mBezelRingPaint);
        canvas.drawArc(this.mArcRect, -100.0f, -160.0f, false, this.mBeltPaint);
        canvas.drawArc(this.mArcRect, -80.0f, 160.0f, false, this.mBeltPaint);
        canvas.drawArc(this.mArcRect, -100.0f, -160.0f, false, this.mTrackArmorPaint);
        canvas.drawArc(this.mArcRect, -80.0f, 160.0f, false, this.mTrackHealthPaint);
        float f3 = this.mAnimatedArmor;
        if (f3 > 0.0f) {
            canvas.drawArc(this.mArcRect, -100.0f, (Math.min(100.0f, f3) / 100.0f) * (-160.0f), false, this.mArmorPaint);
        }
        if (this.mAnimatedHealth > 0.0f) {
            if (this.mHealth <= 25) {
                this.mHealthPaint.setAlpha((int) (this.mPulseAlpha * 255.0f));
            } else {
                this.mHealthPaint.setAlpha(255);
            }
            canvas.drawArc(this.mArcRect, -80.0f, (Math.min(100.0f, this.mAnimatedHealth) / 100.0f) * 160.0f, false, this.mHealthPaint);
        }
        float f4 = this.mDensity;
        float f5 = 6.0f * f4;
        float f6 = (height - f2) - (f4 * 1.0f);
        canvas.drawCircle(width, f6, f5, this.mNorthBadgeBgPaint);
        canvas.drawCircle(width, f6, f5, this.mNorthBadgeStrokePaint);
        Rect rect = new Rect();
        this.mNorthTextPaint.getTextBounds("N", 0, 1, rect);
        canvas.drawText("N", width, f6 + (rect.height() / 2.0f), this.mNorthTextPaint);
    }

    public void setHealth(int i) {
        if (i < 0) {
            i = 0;
        }
        if (i > 100) {
            i = 100;
        }
        if (this.mHealth != i) {
            this.mHealth = i;
            if (i <= 25) {
                if (!this.mPulseAnimator.isRunning()) {
                    this.mPulseAnimator.start();
                }
            } else if (this.mPulseAnimator.isRunning()) {
                this.mPulseAnimator.cancel();
                this.mPulseAlpha = 1.0f;
            }
            ValueAnimator valueAnimator = this.mHealthAnimator;
            if (valueAnimator != null) {
                valueAnimator.cancel();
            }
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.mAnimatedHealth, i);
            this.mHealthAnimator = valueAnimatorOfFloat;
            valueAnimatorOfFloat.setDuration(220L);
            this.mHealthAnimator.setInterpolator(new DecelerateInterpolator());
            this.mHealthAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.bkuzn.game.ui.RadarGaugeView.2
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                    RadarGaugeView.this.mAnimatedHealth = ((Float) valueAnimator2.getAnimatedValue()).floatValue();
                    RadarGaugeView.this.invalidate();
                }
            });
            this.mHealthAnimator.start();
        }
    }

    public void setArmor(int i) {
        if (i < 0) {
            i = 0;
        }
        if (i > 100) {
            i = 100;
        }
        if (this.mArmor != i) {
            this.mArmor = i;
            ValueAnimator valueAnimator = this.mArmorAnimator;
            if (valueAnimator != null) {
                valueAnimator.cancel();
            }
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.mAnimatedArmor, i);
            this.mArmorAnimator = valueAnimatorOfFloat;
            valueAnimatorOfFloat.setDuration(220L);
            this.mArmorAnimator.setInterpolator(new DecelerateInterpolator());
            this.mArmorAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.bkuzn.game.ui.RadarGaugeView.3
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                    RadarGaugeView.this.mAnimatedArmor = ((Float) valueAnimator2.getAnimatedValue()).floatValue();
                    RadarGaugeView.this.invalidate();
                }
            });
            this.mArmorAnimator.start();
        }
    }

    public int getHealth() {
        return this.mHealth;
    }

    public int getArmor() {
        return this.mArmor;
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ValueAnimator valueAnimator = this.mHealthAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
        ValueAnimator valueAnimator2 = this.mArmorAnimator;
        if (valueAnimator2 != null) {
            valueAnimator2.cancel();
        }
        ValueAnimator valueAnimator3 = this.mPulseAnimator;
        if (valueAnimator3 != null) {
            valueAnimator3.cancel();
        }
    }
}
