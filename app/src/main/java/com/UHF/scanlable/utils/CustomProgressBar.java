package com.UHF.scanlable.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class CustomProgressBar extends View {
    private Paint backgroundPaint;
    private Paint progressPaint;
    private Paint textPaint;
    private RectF rectF;
    private int progress;
    private int max = 100;
    private int value = 0;

    public CustomProgressBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        backgroundPaint = new Paint();
        backgroundPaint.setColor(0xFFE0E0E0);
        backgroundPaint.setStyle(Paint.Style.STROKE);
        backgroundPaint.setStrokeWidth(20);
        backgroundPaint.setAntiAlias(true);

        progressPaint = new Paint();
        progressPaint.setColor(0xFF76FF03);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(20);
        progressPaint.setAntiAlias(true);

        textPaint = new Paint();
        textPaint.setColor(0xFF000000);
        textPaint.setTextSize(50);
        textPaint.setAntiAlias(true);
        textPaint.setTextAlign(Paint.Align.CENTER);

        rectF = new RectF();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        int radius = Math.min(width, height) / 2;
        int cx = width / 2;
        int cy = height / 2;

        rectF.set(cx - radius + 20, cy - radius + 20, cx + radius - 20, cy + radius - 20);

        canvas.drawArc(rectF, -90, 360, false, backgroundPaint);
        canvas.drawArc(rectF, -90, 360 * progress / max, false, progressPaint);

        String valueText = String.valueOf(value);
        canvas.drawText(valueText, cx, cy + textPaint.getTextSize() / 3, textPaint);
    }

    public void setProgress(int progress) {
        this.progress = progress;
        invalidate();
    }

    public void setMax(int max) {
        this.max = max;
        invalidate();
    }

    public void setValue(int value) {
        this.value = value;
        invalidate();
    }
}
