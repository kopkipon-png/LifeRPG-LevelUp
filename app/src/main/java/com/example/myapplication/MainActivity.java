package com.example.myapplication;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.github.mikephil.charting.charts.RadarChart;
import com.github.mikephil.charting.data.RadarData;
import com.github.mikephil.charting.data.RadarDataSet;
import com.github.mikephil.charting.data.RadarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private MainViewModel viewModel;
    private TextView userName, userLevel;
    private ProgressBar hpBar, xpBar;
    private RadarChart statsChart;

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.checkQuests();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userName = findViewById(R.id.userName);
        userLevel = findViewById(R.id.userLevel);
        hpBar = findViewById(R.id.hpBar);
        xpBar = findViewById(R.id.xpBar);
        statsChart = findViewById(R.id.statsChart);

        setupChart();

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        viewModel.getUserStats().observe(this, stats -> {
            if (stats == null) {
                viewModel.insertDefaultData();
                android.widget.Toast.makeText(this, "GAME OVER: Прогресс сброшен!", android.widget.Toast.LENGTH_LONG).show();
            } else {
                userName.setText(stats.nickname);
                userLevel.setText("Уровень " + stats.level);
                hpBar.setProgress(stats.hp);
                xpBar.setProgress(stats.totalXp % 1000 / 10);
            }
        });

        viewModel.getAllSkills().observe(this, skills -> {
            if (skills == null || skills.isEmpty()) {
                viewModel.insertDefaultData();
            } else {
                // Force reset if old data structure
                boolean hasSocial = false;
                for (Skill s : skills) {
                    if ("Social".equalsIgnoreCase(s.branch)) {
                        hasSocial = true;
                        break;
                    }
                }
                if (!hasSocial) {
                    new Thread(() -> {
                        AppDatabase.getInstance(this).clearAllTables();
                        runOnUiThread(this::recreate);
                    }).start();
                } else {
                    updateChart(skills);
                }
            }
        });

        findViewById(R.id.btnSkillTree).setOnClickListener(v -> startActivity(new Intent(this, SkillTreeActivity.class)));
        findViewById(R.id.btnQuestBoard).setOnClickListener(v -> startActivity(new Intent(this, QuestBoardActivity.class)));
        findViewById(R.id.btnShop).setOnClickListener(v -> startActivity(new Intent(this, ShopActivity.class)));
        findViewById(R.id.btnInventory).setOnClickListener(v -> startActivity(new Intent(this, InventoryActivity.class)));

        userName.setOnClickListener(v -> showChangeNameDialog());
    }

    private void showChangeNameDialog() {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setText(userName.getText().toString());
        input.setSelection(input.getText().length());

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Смена имени")
                .setMessage("Введите имя вашего персонажа:")
                .setView(input)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        UserStats stats = viewModel.getUserStats().getValue();
                        if (stats != null) {
                            stats.nickname = newName;
                            viewModel.updateUserStats(stats);
                        }
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void setupChart() {
        statsChart.setBackgroundColor(Color.TRANSPARENT);
        statsChart.getDescription().setEnabled(false);
        statsChart.getLegend().setEnabled(false);
        statsChart.getXAxis().setTextColor(Color.WHITE);
        statsChart.getYAxis().setEnabled(false);
    }

    private void updateChart(List<Skill> skills) {
        UserStats stats = viewModel.getUserStats().getValue();
        if (stats == null) return;

        List<RadarEntry> entries = new ArrayList<>();
        // Using branch XP normalized for the chart
        entries.add(new RadarEntry(stats.intelXp / 10f));
        entries.add(new RadarEntry(stats.strengthXp / 10f));
        entries.add(new RadarEntry(stats.creativityXp / 10f));
        entries.add(new RadarEntry(stats.socialXp / 10f));
        entries.add(new RadarEntry(stats.disciplineXp / 10f));

        RadarDataSet dataSet = new RadarDataSet(entries, "Статистика");
        dataSet.setColor(Color.MAGENTA);
        dataSet.setFillColor(Color.MAGENTA);
        dataSet.setDrawFilled(true);
        dataSet.setFillAlpha(100);

        RadarData data = new RadarData(dataSet);
        statsChart.setData(data);
        statsChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(new String[]{"INT", "STR", "CRT", "SOC", "DIS"}));
        statsChart.invalidate();
    }
}
