package com.example.swagulator;

import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;

import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private String aText = "0.5";
    private String cText = "1";
    private boolean editingA = true;   // какое число сейчас набираем: a или c

    private GraphView graph;
    private TextView tvA, tvC, tvSign;


    private static final String URL_AD = "https://ru.wikipedia.org/wiki/Лудомания";
    private static final String URL_VK = "https://vk.com/";
    private static final String URL_TWITCH = "https://www.twitch.tv/";
    private static final String URL_TG = "https://t.me/";

    private final List<MediaPlayer> players = new ArrayList<>();
    private SlotMachine slot;

    private final String[][] rows = {
            {"7", "8", "9", "÷", "⌫"},
            {"4", "5", "6", "×", "−"},
            {"1", "2", "3", "+", "ГО"},
            {"0", ".", "x"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        graph = findViewById(R.id.graph);
        tvA = findViewById(R.id.tvA);
        tvC = findViewById(R.id.tvC);
        tvSign = findViewById(R.id.tvSign);
        // тап по полю выбирает, что вводим
        tvA.setOnClickListener(v -> { editingA = true; refresh(); });
        tvC.setOnClickListener(v -> { editingA = false; refresh(); });

        openOnClick(R.id.btnAd, URL_AD);
        openOnClick(R.id.chipVk, URL_VK);
        openOnClick(R.id.chipTwitch, URL_TWITCH);
        openOnClick(R.id.chipTg, URL_TG);
        openOnClick(R.id.tvSticker, URL_TG);

        // вторая страница: настройки графика
        findViewById(R.id.chipSettings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));


        //SlotMachine
        TextView slotStatus = findViewById(R.id.tvSlotStatus);
        LinearLayout reelContainer = findViewById(R.id.reelContainer);
        slot = new SlotMachine(this, reelContainer, slotStatus, findViewById(R.id.slotMatch3));

        //Videos
        setupVideo(R.id.slotCarpet, R.id.videoCarpet, "carpet");
        setupVideo(R.id.slotSubway, R.id.videoSubway, "subway");

        buildKeyboard((LinearLayout) findViewById(R.id.keyboard));
        refresh();
    }

    private void openOnClick(int viewId, String url) {
        findViewById(viewId).setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))));
    }



    // Зацикленное видео
    private void setupVideo(int frameId, int textureViewId, String rawName) {
        View frame = findViewById(frameId);
        frame.setClipToOutline(true);

        int resId = getResources().getIdentifier(rawName, "raw", getPackageName());
        if (resId == 0) return;

        TextureView tv = findViewById(textureViewId);
        tv.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            private MediaPlayer mp;

            @Override
            public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
                mp = MediaPlayer.create(MainActivity.this, resId);
                if (mp == null) return;
                mp.setSurface(new Surface(surface));
                mp.setLooping(true);
                mp.setVolume(0f, 0f);
                mp.start();
                players.add(mp);
            }

            @Override
            public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
                if (mp != null) {
                    players.remove(mp);
                    mp.release();
                    mp = null;
                }
                return true;
            }

            @Override
            public void onSurfaceTextureSizeChanged(SurfaceTexture s, int w, int h) {}

            @Override
            public void onSurfaceTextureUpdated(SurfaceTexture s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        applySettings();   // применяем настройки после возврата с экрана настроек
        for (MediaPlayer mp : players) {
            if (!mp.isPlaying()) mp.start();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        for (MediaPlayer mp : players) {
            if (mp.isPlaying()) mp.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (slot != null) slot.stop();
    }

    private void applySettings() {
        SharedPreferences p = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE);
        graph.setShowGrid(p.getBoolean(SettingsActivity.KEY_GRID, true));
        graph.setShowLabels(p.getBoolean(SettingsActivity.KEY_LABELS, true));
        graph.setLineColor(p.getInt(SettingsActivity.KEY_COLOR, 0xFFFF2BD6));
        graph.setCells(p.getInt(SettingsActivity.KEY_CELLS, 12));
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private void buildKeyboard(LinearLayout container) {
        for (String[] row : rows) {
            LinearLayout rowView = new LinearLayout(this);
            rowView.setOrientation(LinearLayout.HORIZONTAL);
            rowView.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

            for (String key : row) {
                Button btn = new Button(this);
                btn.setText(key);
                btn.setTextSize(20f);
                btn.setTypeface(Typeface.DEFAULT_BOLD);
                btn.setAllCaps(false);
                btn.setMinWidth(0);
                btn.setMinHeight(0);
                btn.setPadding(0, 0, 0, 0);
                btn.setStateListAnimator(null);

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.MATCH_PARENT,
                        (key.equals("0") || key.equals("x")) ? 2f : 1f);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                btn.setLayoutParams(lp);

                switch (key) {
                    case "ГО":
                        btn.setBackgroundResource(R.drawable.bg_key_go);
                        btn.setTextColor(ContextCompat.getColor(this, R.color.bg));
                        break;
                    case "x":
                        btn.setBackgroundResource(R.drawable.bg_key);
                        btn.setTextColor(ContextCompat.getColor(this, R.color.pink_soft));
                        btn.setTypeface(Typeface.DEFAULT, Typeface.BOLD_ITALIC);
                        break;
                    case "÷":
                    case "×":
                    case "−":
                    case "+":
                    case "⌫":
                        btn.setBackgroundResource(R.drawable.bg_key);
                        btn.setTextColor(ContextCompat.getColor(this, R.color.cyan));
                        break;
                    default:
                        btn.setBackgroundResource(R.drawable.bg_key);
                        btn.setTextColor(0xFFFFFFFF);
                }

                btn.setOnClickListener(v -> onKey(key));
                rowView.addView(btn);
            }
            container.addView(rowView);
        }
    }

    private void onKey(String key) {
        if (key.equals("⌫")) {
            String t = current();
            t = t.substring(0, t.length() - 1);
            if (t.isEmpty() || t.equals("-")) t = "0";
            setCurrent(t);
        } else if (key.equals("−")) {
            String t = current();
            if (!t.startsWith("-")) setCurrent("-" + t);
        } else if (key.equals("+")) {
            String t = current();
            if (t.startsWith("-")) setCurrent(t.substring(1));
        } else if (key.equals(".")) {
            if (!current().contains(".")) setCurrent(current() + ".");
        } else if (Character.isDigit(key.charAt(0))) {
            String t = current();
            if (t.length() < 7) {
                if (t.equals("0")) t = key;
                else if (t.equals("-0")) t = "-" + key;
                else t = t + key;
                setCurrent(t);
            }
        }
        refresh();
    }

    private String current() {
        return editingA ? aText : cText;
    }

    private void setCurrent(String t) {
        if (editingA) aText = t;
        else cText = t;
    }

    private float parse(String s) {
        try {
            return Float.parseFloat(s);
        } catch (NumberFormatException e) {
            return 0f;
        }
    }

    private void refresh() {
        graph.setLine(parse(aText), parse(cText));

        boolean cNegative = cText.startsWith("-");
        tvA.setText(aText);
        tvSign.setText(cNegative ? "−" : "+");
        tvC.setText(cNegative ? cText.substring(1) : cText);
        tvA.setBackgroundResource(editingA ? R.drawable.bg_field_active : R.drawable.bg_field);
        tvC.setBackgroundResource(editingA ? R.drawable.bg_field : R.drawable.bg_field_active);
    }
}