package com.example.swagulator;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS = "graph_settings";
    public static final String KEY_GRID = "grid";
    public static final String KEY_LABELS = "labels";
    public static final String KEY_COLOR = "color";
    public static final String KEY_CELLS = "cells";

    private static final int PINK = 0xFFFF2BD6;
    private static final int CYAN = 0xFF19F0FF;
    private static final int YELLOW = 0xFFF5FF3B;

    private static final int[] CELLS = {16, 12, 8};
    private static final String[] CELL_NAMES = {"Мелко (16 клеток)", "Обычно (12 клеток)", "Крупно (8 клеток)"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        // CheckBox: сетка и подписи делений
        CheckBox cbGrid = findViewById(R.id.cbGrid);
        cbGrid.setChecked(prefs.getBoolean(KEY_GRID, true));
        cbGrid.setOnCheckedChangeListener((button, checked) ->
                prefs.edit().putBoolean(KEY_GRID, checked).apply());

        CheckBox cbLabels = findViewById(R.id.cbLabels);
        cbLabels.setChecked(prefs.getBoolean(KEY_LABELS, true));
        cbLabels.setOnCheckedChangeListener((button, checked) ->
                prefs.edit().putBoolean(KEY_LABELS, checked).apply());

        // RadioButton: цвет прямой
        RadioGroup rgColor = findViewById(R.id.rgColor);
        int color = prefs.getInt(KEY_COLOR, PINK);
        rgColor.check(color == CYAN ? R.id.rbCyan : color == YELLOW ? R.id.rbYellow : R.id.rbPink);
        rgColor.setOnCheckedChangeListener((group, id) -> {
            int c = id == R.id.rbCyan ? CYAN : id == R.id.rbYellow ? YELLOW : PINK;
            prefs.edit().putInt(KEY_COLOR, c).apply();
        });

        // Spinner (выпадающий список): масштаб клетки
        Spinner spScale = findViewById(R.id.spScale);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, CELL_NAMES);
        adapter.setDropDownViewResource(R.layout.spinner_item);
        spScale.setAdapter(adapter);
        int cells = prefs.getInt(KEY_CELLS, 12);
        spScale.setSelection(cells == 16 ? 0 : cells == 8 ? 2 : 1);
        spScale.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                prefs.edit().putInt(KEY_CELLS, CELLS[position]).apply();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }
}
