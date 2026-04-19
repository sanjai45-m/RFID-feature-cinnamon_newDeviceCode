package com.UHF.scanlable.utils;

import android.graphics.Canvas;
import android.graphics.Paint;

import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.renderer.XAxisRenderer;
import com.github.mikephil.charting.utils.MPPointF;
import com.github.mikephil.charting.utils.Transformer;
import com.github.mikephil.charting.utils.ViewPortHandler;

public class MultilineXAxisRenderer extends XAxisRenderer {
    private final Paint mLabelPaint;

    public MultilineXAxisRenderer(ViewPortHandler viewPortHandler, XAxis xAxis, Transformer trans) {
        super(viewPortHandler, xAxis, trans);
        mLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mLabelPaint.setTextAlign(Paint.Align.CENTER);
        mLabelPaint.setColor(xAxis.getTextColor());
        mLabelPaint.setTextSize(xAxis.getTextSize());
        mLabelPaint.setTypeface(xAxis.getTypeface());
    }

    @Override
    protected void drawLabels(Canvas c, float pos, MPPointF anchor) {
        final float labelRotationAngleDegrees = mXAxis.getLabelRotationAngle();
        final boolean centeringEnabled = mXAxis.isCenterAxisLabelsEnabled();
        final float[] positions = new float[mXAxis.mEntryCount * 2];

        for (int i = 0; i < positions.length; i += 2) {
            positions[i] = (centeringEnabled ? mXAxis.mCenteredEntries[i / 2] : mXAxis.mEntries[i / 2]);
        }

        mTrans.pointValuesToPixel(positions);

        Paint.FontMetrics fm = mLabelPaint.getFontMetrics();
        float lineHeight = Math.abs(fm.ascent - fm.descent);
        float lineSpacing = lineHeight * 0.2f; // optional spacing between lines
        float baseY = pos + (-fm.ascent); // move down so first line sits below axis

        for (int i = 0; i < positions.length; i += 2) {
            float x = positions[i];

            if (!mViewPortHandler.isInBoundsX(x)) continue;

            String label = mXAxis.getValueFormatter().getAxisLabel(mXAxis.mEntries[i / 2], mXAxis);
            String[] lines = label.split("\n");

            float y = pos;
            if (labelRotationAngleDegrees == 0f) {
                for (int li = 0; li < lines.length; li++) {
                    float yLine = baseY + li * (lineHeight + lineSpacing);
                    c.drawText(lines[li], x, yLine, mLabelPaint);
                }
            } else {
                c.save();
                c.translate(x, baseY);
                c.rotate(labelRotationAngleDegrees);
                for (int li = 0; li < lines.length; li++) {
                    float yLine = li * (lineHeight + lineSpacing);
                    c.drawText(lines[li], 0, yLine, mLabelPaint);
                }
                c.restore();
            }
        }
    }
}
