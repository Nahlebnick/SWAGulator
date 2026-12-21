package com.example.swagulator;   // <- свой package

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.PathInterpolator;

/** Один барабан: вертикальная лента символов, которая прокручивается и плавно тормозит. */
public class ReelView extends View {

    private static final float OVERSHOOT = 0.14f;   // на сколько барабан «проскакивает» и возвращается

    private final String[] symbols;
    private final int[] colors;
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shade = new Paint();
    private final float density;

    private float pos;        // положение ленты в символах (целое = символ ровно по центру)
    private float speed;      // скорость в символах за кадр, нужна для размытия
    private ValueAnimator anim;

    public ReelView(Context context, String[] symbols, int[] colors, int startIndex) {
        super(context);
        this.symbols = symbols;
        this.colors = colors;
        this.pos = startIndex;
        density = getResources().getDisplayMetrics().density;
        text.setTextAlign(Paint.Align.CENTER);
        text.setFakeBoldText(true);
    }

    private static int mod(int k, int n) {
        return ((k % n) + n) % n;
    }

    private void setPosition(float p) {
        speed = speed * 0.6f + Math.abs(p - pos) * 0.4f;
        pos = p;
        invalidate();
    }

    public void spinTo(int targetSymbol, int laps, long durationMs, Runnable onEnd) {
        cancel();
        int n = symbols.length;
        int base = Math.round(pos);
        int delta = laps * n + mod(targetSymbol - mod(base, n), n);
        final float end = base + delta;

        ValueAnimator main = ValueAnimator.ofFloat(pos, end + OVERSHOOT);
        main.setDuration(durationMs);
        main.setInterpolator(new PathInterpolator(0.3f, 0f, 0.1f, 1f));   // разгон, потом долгое торможение
        main.addUpdateListener(a -> setPosition((Float) a.getAnimatedValue()));
        main.addListener(new AnimatorListenerAdapter() {
            private boolean canceled = false;

            @Override
            public void onAnimationCancel(Animator a) {
                canceled = true;
            }

            @Override
            public void onAnimationEnd(Animator a) {
                if (canceled) return;
                // короткий «отскок» назад на ровную позицию
                ValueAnimator settle = ValueAnimator.ofFloat(end + OVERSHOOT, end);
                settle.setDuration(200);
                settle.addUpdateListener(v -> setPosition((Float) v.getAnimatedValue()));
                settle.addListener(new AnimatorListenerAdapter() {
                    private boolean canceled2 = false;

                    @Override
                    public void onAnimationCancel(Animator a2) {
                        canceled2 = true;
                    }

                    @Override
                    public void onAnimationEnd(Animator a2) {
                        if (canceled2) return;
                        speed = 0f;
                        pos = end;
                        invalidate();
                        if (onEnd != null) onEnd.run();
                    }
                });
                anim = settle;
                settle.start();
            }
        });
        anim = main;
        main.start();
    }

    public void cancel() {
        if (anim != null) anim.cancel();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float cell = h * 0.5f;                       // высота одной ячейки
        float cx = w / 2f;
        float cy = h / 2f;
        float baseSize = Math.min(cell * 0.78f, w * 0.7f);
        int n = symbols.length;
        float stretch = 1f + Math.min(0.9f, speed * 1.6f);   // на скорости символы вытягиваются
        float blurAlpha = 1f - Math.min(0.35f, speed * 0.8f);

        int kMin = (int) Math.floor(pos - 1.6f);
        int kMax = (int) Math.ceil(pos + 1.6f);
        for (int k = kMin; k <= kMax; k++) {
            float d = k - pos;
            float ad = Math.min(1f, Math.abs(d));
            float y = cy + d * cell;
            int idx = mod(k, n);

            text.setTextSize(baseSize * (1f - 0.3f * ad));          // дальние символы меньше
            text.setColor(colors[idx]);
            text.setAlpha((int) (255 * (1f - 0.55f * ad) * blurAlpha));
            Paint.FontMetrics fm = text.getFontMetrics();
            float baseline = y - (fm.ascent + fm.descent) / 2f;

            canvas.save();
            canvas.scale(1f, stretch, cx, y);
            canvas.drawText(symbols[idx], cx, baseline, text);
            canvas.restore();
        }

        // затемнение сверху и снизу - эффект цилиндра
        float inset = 1.5f * density;
        float band = h * 0.34f;
        shade.setShader(new LinearGradient(0, 0, 0, band, 0xFF0A0612, 0x000A0612, Shader.TileMode.CLAMP));
        canvas.drawRect(inset, inset, w - inset, band, shade);
        shade.setShader(new LinearGradient(0, h - band, 0, h, 0x000A0612, 0xFF0A0612, Shader.TileMode.CLAMP));
        canvas.drawRect(inset, h - band, w - inset, h - inset, shade);
    }
}