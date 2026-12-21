package com.example.swagulator;   // <- свой package

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Random;

/** Рулетка из трёх вращающихся барабанов. Выигрыш - 777. */
public class SlotMachine {

    private static final String[] SYMBOLS = {"7", "★", "◆", "●", "▲", "♥"};   // 0 = семёрка
    private static final int[] COLORS = {
            0xFFF5FF3B, 0xFFFF5DE0, 0xFF19F0FF, 0xFFFFFFFF, 0xFF8CFF6B, 0xFFFF6B6B};

    // ---- НАСТРОЙКИ ----
    private static final float P_JACKPOT = 0.00390625f;
    private static final float P_NEAR = 0.1f;
    private static final long[] DURATION = {1600, 2200, 2800};
    private static final int[] LAPS = {2, 3, 4};
    private static final int REEL_HEIGHT_DP = 72;

    private final ReelView[] reels = new ReelView[3];
    private final TextView status;
    private final View target;
    private final Random rnd = new Random();
    private final int[] result = new int[3];

    private boolean spinning = false;
    private int pending = 0;

    public SlotMachine(Context ctx, LinearLayout reelContainer, TextView status, View target) {
        this.status = status;
        this.target = target;
        float density = ctx.getResources().getDisplayMetrics().density;
        for (int i = 0; i < 3; i++) {
            ReelView r = new ReelView(ctx, SYMBOLS, COLORS, i + 1);
            r.setBackgroundResource(R.drawable.bg_reel);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, (int) (REEL_HEIGHT_DP * density), 1f);
            lp.setMargins((int) (2 * density), 0, (int) (2 * density), 0);
            reelContainer.addView(r, lp);
            reels[i] = r;
        }
        target.setOnClickListener(v -> start());
    }

    private void start() {
        if (spinning) return;
        spinning = true;
        target.setEnabled(false);

        rollResult();
        status.setText("Крутим…");
        status.setTextColor(0xFFFFFFFF);

        pending = 3;
        for (int i = 0; i < 3; i++) {
            reels[i].spinTo(result[i], LAPS[i], DURATION[i], this::onReelStopped);
        }
    }

    private void rollResult() {
        float r = rnd.nextFloat();
        int n = SYMBOLS.length;
        if (r < P_JACKPOT) {
            result[0] = result[1] = result[2] = 0;
        } else if (r < P_JACKPOT + P_NEAR) {
            result[0] = 0;
            result[1] = 0;
            result[2] = 1 + rnd.nextInt(n - 1);
        } else {
            do {
                for (int i = 0; i < 3; i++) result[i] = rnd.nextInt(n);
            } while ((result[0] == result[1] && result[1] == result[2])
                    || (result[0] == 0 && result[1] == 0));
        }
    }

    private void onReelStopped() {
        pending--;
        if (pending == 0) finish();
    }

    private void finish() {
        spinning = false;
        target.setEnabled(true);
        if (result[0] == 0 && result[1] == 0 && result[2] == 0) {
            status.setText("ДЖЕКПОТ 777!");
            status.setTextColor(0xFFF5FF3B);
        } else if (result[0] == 0 && result[1] == 0) {
            status.setText("Почти! 7 7 " + SYMBOLS[result[2]]);
            status.setTextColor(0xFFFF5DE0);
        } else {
            status.setText("Мимо. Ещё раз?");
            status.setTextColor(0xFFFFFFFF);
        }
    }

    /** Вызвать из onDestroy активности. */
    public void stop() {
        for (ReelView r : reels) r.cancel();
    }
}