package com.example.swagulator;   // <- свой package

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import java.util.Locale;

public class GraphView extends View {

    private float a = 0f;
    private float c = 0f;

    private float offX = 0f;
    private float offY = 0f;

    private float cells = 12f;
    private boolean showGrid = true;
    private boolean showLabels = true;

    private boolean hasMarker = false;
    private float markerX = 0f;

    private final float density;
    private final Paint grid = new Paint();
    private final Paint axis = new Paint();
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelBg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ticks = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTitle = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final GestureDetector detector;

    public GraphView(Context context) {
        this(context, null);
    }

    public GraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;

        grid.setColor(0xFF2A1A55);
        grid.setStrokeWidth(2f);
        axis.setColor(0xFF6D5BB0);
        axis.setStrokeWidth(4f);

        line.setColor(0xFFFF2BD6);
        line.setStrokeWidth(10f);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setShadowLayer(16f, 0f, 0f, 0xFFFF2BD6);   // неоновое свечение
        setLayerType(LAYER_TYPE_SOFTWARE, null);         // нужно для свечения

        dot.setColor(0xFFF5FF3B);
        dotRing.setColor(0xFF0A0612);
        dotRing.setStyle(Paint.Style.STROKE);
        dotRing.setStrokeWidth(3f * density);

        labelBg.setColor(0xFF0A0612);
        labelStroke.setColor(0xFFF5FF3B);
        labelStroke.setStyle(Paint.Style.STROKE);
        labelStroke.setStrokeWidth(1.5f * density);
        text.setColor(0xFFF5FF3B);
        text.setTextSize(14f * density);
        text.setFakeBoldText(true);

        ticks.setColor(0xFFC9B8FF);
        ticks.setTextSize(11f * density);
        axisTitle.setColor(0xFF19F0FF);
        axisTitle.setTextSize(18f * density);
        axisTitle.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD_ITALIC));

        detector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }


            @Override
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float dx, float dy) {
                offX -= dx;
                offY -= dy;
                invalidate();
                return true;
            }

            @Override
            public boolean onSingleTapUp(MotionEvent e) {
                float unit = getWidth() / cells;
                float ox = getWidth() / 2f + offX;
                markerX = (e.getX() - ox) / unit;
                hasMarker = true;
                performClick();
                invalidate();
                return true;
            }
        });
    }

    public void setLine(float a, float c) {
        this.a = a;
        this.c = c;
        invalidate();
    }

    public void setShowGrid(boolean show) {
        showGrid = show;
        invalidate();
    }

    public void setShowLabels(boolean show) {
        showLabels = show;
        invalidate();
    }

    public void setLineColor(int color) {
        line.setColor(color);
        line.setShadowLayer(16f, 0f, 0f, color);
        invalidate();
    }

    public void setCells(int count) {
        cells = count;
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN && getParent() != null) {
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        return detector.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float unit = w / cells;
        float ox = w / 2f + offX;
        float oy = h / 2f + offY;

        // сетка
        if (showGrid) for (float x = ((ox % unit) + unit) % unit; x <= w; x += unit) canvas.drawLine(x, 0f, x, h, grid);
        if (showGrid) for (float y = ((oy % unit) + unit) % unit; y <= h; y += unit) canvas.drawLine(0f, y, w, y, grid);

        // оси
        canvas.drawLine(0f, oy, w, oy, axis);
        canvas.drawLine(ox, 0f, ox, h, axis);

        float pad = 4f * density;
        if (showLabels) {
            float ts = ticks.getTextSize();
            float xLabelY = Math.max(ts + pad / 2, Math.min(oy + ts + pad, h - pad));
            int kxMin = (int) Math.floor((0f - ox) / unit);
            int kxMax = (int) Math.ceil((w - ox) / unit);
            for (int k = kxMin; k <= kxMax; k++) {
                if (k == 0) continue;
                String s = String.valueOf(k);
                canvas.drawText(s, ox + k * unit - ticks.measureText(s) / 2f, xLabelY, ticks);
            }
            float yLabelX = Math.max(pad / 2, Math.min(ox + pad, w - 9f * ts / 2f));
            int kyMin = (int) Math.floor((oy - h) / unit);
            int kyMax = (int) Math.ceil(oy / unit);
            for (int k = kyMin; k <= kyMax; k++) {
                if (k == 0) continue;
                canvas.drawText(String.valueOf(k), yLabelX, oy - k * unit + ts / 3f, ticks);
            }
            if (ox >= 0 && ox <= w && oy >= 0 && oy <= h) {
                canvas.drawText("0", ox + pad, oy + ts + pad, ticks);
            }

        }

        float tsz = axisTitle.getTextSize();
        float xTitleY = Math.max(tsz, Math.min(oy - pad, h - tsz));
        canvas.drawText("x", w - tsz, xTitleY, axisTitle);
        float yTitleX = Math.max(pad, Math.min(ox + 2 * pad, w - 2 * tsz));
        canvas.drawText("y", yTitleX, tsz + pad, axisTitle);

        float xmLeft = (0f - ox) / unit;
        float xmRight = (w - ox) / unit;
        canvas.drawLine(
                0f, oy - (a * xmLeft + c) * unit,
                w, oy - (a * xmRight + c) * unit,
                line);

        // точка и координаты над ней
        if (hasMarker) {
            float ym = a * markerX + c;
            float px = ox + markerX * unit;
            float py = oy - ym * unit;
            if (px >= 0 && px <= w && py >= 0 && py <= h) {
                canvas.drawCircle(px, py, 9f * density, dot);
                canvas.drawCircle(px, py, 9f * density, dotRing);

                String label = String.format(Locale.US, "(%.2f; %.2f)", markerX, ym);
                float padX = 8f * density;
                float padY = 5f * density;
                float boxW = text.measureText(label) + 2 * padX;
                float boxH = (text.descent() - text.ascent()) + 2 * padY;

                float left = px - boxW / 2f;
                float edge = 4f * density;
                left = Math.max(edge, Math.min(left, w - boxW - edge));
                float top = py - 16f * density - boxH;       // над точкой
                if (top < edge) top = py + 16f * density;    // не влезает - рисуем под ней

                rect.set(left, top, left + boxW, top + boxH);
                canvas.drawRoundRect(rect, 6f * density, 6f * density, labelBg);
                canvas.drawRoundRect(rect, 6f * density, 6f * density, labelStroke);
                canvas.drawText(label, left + padX, top + padY - text.ascent(), text);
            }
        }
    }
}