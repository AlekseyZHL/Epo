package com.epidemicsimulator;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Activity для отображения истории симуляций
 */
public class HistoryActivity extends AppCompatActivity {
    
    private LinearLayout historyContainer;
    private Button clearHistoryButton;
    private Button exportHistoryButton;
    
    private SharedPreferences prefs;
    private List<SimulationRecord> simulationHistory = new ArrayList<>();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        
        prefs = getSharedPreferences("SimulationResults", MODE_PRIVATE);
        
        initializeViews();
        loadSimulationHistory();
        displayHistory();
        setupListeners();
        setupAnimations();
    }
    
    private void initializeViews() {
        historyContainer = findViewById(R.id.historyContainer);
        clearHistoryButton = findViewById(R.id.clearHistoryButton);
        exportHistoryButton = findViewById(R.id.exportHistoryButton);
    }
    
    private void loadSimulationHistory() {
        simulationHistory.clear();
        
        Map<String, ?> allEntries = prefs.getAll();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        
        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            if (entry.getKey().startsWith("result_") && entry.getKey().endsWith("_modelType")) {
                String baseKey = entry.getKey().substring(0, entry.getKey().lastIndexOf("_"));
                String modelType = (String) entry.getValue();
                String r0 = prefs.getString(baseKey + "_r0", "0.00");
                String stats = prefs.getString(baseKey + "_stats", "");
                long timestamp = prefs.getLong(baseKey + "_timestamp", 0);
                
                SimulationRecord record = new SimulationRecord(
                    baseKey, modelType, r0, stats, timestamp
                );
                simulationHistory.add(record);
            }
        }
        
        // Сортируем по времени (новые сверху)
        simulationHistory.sort((r1, r2) -> Long.compare(r2.timestamp, r1.timestamp));
    }
    
    private void displayHistory() {
        historyContainer.removeAllViews();
        
        if (simulationHistory.isEmpty()) {
            // Показываем пустое состояние
            TextView emptyText = new TextView(this);
            emptyText.setText("История симуляций пуста");
            emptyText.setTextSize(16);
            emptyText.setTextColor(getResources().getColor(R.color.text_secondary));
            emptyText.setGravity(android.view.Gravity.CENTER);
            emptyText.setPadding(32, 64, 32, 32);
            historyContainer.addView(emptyText);
            return;
        }
        
        for (SimulationRecord record : simulationHistory) {
            CardView historyCard = createHistoryCard(record);
            historyContainer.addView(historyCard);
        }
    }
    
    private CardView createHistoryCard(SimulationRecord record) {
        CardView card = new CardView(this);
        card.setCardElevation(4f);
        card.setRadius(12f);
        card.setCardBackgroundColor(getResources().getColor(R.color.card_background));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 12);
        card.setLayoutParams(params);
        
        LinearLayout cardLayout = new LinearLayout(this);
        cardLayout.setOrientation(LinearLayout.VERTICAL);
        cardLayout.setPadding(16, 16, 16, 16);
        
        // Заголовок карточки
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        headerLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
        
        TextView modelIcon = new TextView(this);
        modelIcon.setText(getModelIcon(record.modelType));
        modelIcon.setTextSize(24);
        modelIcon.setPadding(0, 0, 12, 0);
        
        LinearLayout titleLayout = new LinearLayout(this);
        titleLayout.setOrientation(LinearLayout.VERTICAL);
        titleLayout.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        
        TextView modelTitle = new TextView(this);
        modelTitle.setText(getModelDisplayName(record.modelType));
        modelTitle.setTextSize(16);
        modelTitle.setTextColor(getResources().getColor(R.color.text_primary));
        modelTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        
        TextView r0Text = new TextView(this);
        r0Text.setText("R₀ = " + record.r0);
        r0Text.setTextSize(14);
        r0Text.setTextColor(getResources().getColor(R.color.accent));
        
        titleLayout.addView(modelTitle);
        titleLayout.addView(r0Text);
        
        TextView dateText = new TextView(this);
        dateText.setText(formatDate(record.timestamp));
        dateText.setTextSize(12);
        dateText.setTextColor(getResources().getColor(R.color.text_secondary));
        
        headerLayout.addView(modelIcon);
        headerLayout.addView(titleLayout);
        headerLayout.addView(dateText);
        
        // Краткая статистика
        TextView statsText = new TextView(this);
        statsText.setText(getShortStats(record.stats));
        statsText.setTextSize(12);
        statsText.setTextColor(getResources().getColor(R.color.text_secondary));
        statsText.setMaxLines(2);
        statsText.setPadding(0, 8, 0, 0);
        
        // Кнопки действий
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setGravity(android.view.Gravity.END);
        buttonLayout.setPadding(0, 8, 0, 0);
        
        Button viewButton = new Button(this);
        viewButton.setText("👁️ Просмотр");
        viewButton.setTextSize(12);
        viewButton.setBackgroundColor(getResources().getColor(R.color.primary));
        viewButton.setTextColor(getResources().getColor(R.color.white));
        viewButton.setPadding(16, 8, 16, 8);
        viewButton.setOnClickListener(v -> viewSimulation(record));
        
        Button deleteButton = new Button(this);
        deleteButton.setText("🗑️ Удалить");
        deleteButton.setTextSize(12);
        deleteButton.setBackgroundColor(getResources().getColor(R.color.error));
        deleteButton.setTextColor(getResources().getColor(R.color.white));
        deleteButton.setPadding(16, 8, 16, 8);
        deleteButton.setOnClickListener(v -> deleteSimulation(record));
        
        buttonLayout.addView(viewButton);
        buttonLayout.addView(deleteButton);
        
        cardLayout.addView(headerLayout);
        cardLayout.addView(statsText);
        cardLayout.addView(buttonLayout);
        
        card.addView(cardLayout);
        
        return card;
    }
    
    private String getModelIcon(String modelType) {
        switch (modelType) {
            case "SIR": return "🟢";
            case "SEIR": return "🟡";
            case "SEIRD": return "🔴";
            case "Ebola": return "🟣";
            case "Zika": return "🔵";
            default: return "🦠";
        }
    }
    
    private String getModelDisplayName(String modelType) {
        switch (modelType) {
            case "SIR": return "SIR модель";
            case "SEIR": return "SEIR модель";
            case "SEIRD": return "SEIRD модель";
            case "Ebola": return "Модель Эболы";
            case "Zika": return "Модель Зики";
            default: return modelType;
        }
    }
    
    private String formatDate(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy\nHH:mm", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
    
    private String getShortStats(String fullStats) {
        if (fullStats == null || fullStats.isEmpty()) return "Статистика недоступна";
        
        // Извлекаем первые 2 строки
        String[] lines = fullStats.split("\n");
        if (lines.length >= 2) {
            return lines[0] + "\n" + lines[1];
        } else if (lines.length == 1) {
            return lines[0];
        }
        return "Статистика недоступна";
    }
    
    private void viewSimulation(SimulationRecord record) {
        Toast.makeText(this, "Просмотр симуляции: " + getModelDisplayName(record.modelType), Toast.LENGTH_SHORT).show();
        // В реальном приложении здесь был бы переход к детальному просмотру
    }
    
    private void deleteSimulation(SimulationRecord record) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(record.key + "_modelType");
        editor.remove(record.key + "_r0");
        editor.remove(record.key + "_stats");
        editor.remove(record.key + "_timestamp");
        editor.apply();
        
        loadSimulationHistory();
        displayHistory();
        
        Toast.makeText(this, "Симуляция удалена", Toast.LENGTH_SHORT).show();
    }
    
    private void setupListeners() {
        clearHistoryButton.setOnClickListener(v -> clearAllHistory());
        exportHistoryButton.setOnClickListener(v -> exportHistory());
    }
    
    private void clearAllHistory() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
        
        simulationHistory.clear();
        displayHistory();
        
        Toast.makeText(this, "История очищена", Toast.LENGTH_SHORT).show();
    }
    
    private void exportHistory() {
        Toast.makeText(this, "Экспорт истории будет доступен в следующей версии", Toast.LENGTH_SHORT).show();
    }
    
    private void setupAnimations() {
        // Анимация появления заголовка
        TextView titleText = findViewById(R.id.historyTitle);
        titleText.setAlpha(0f);
        titleText.setTranslationY(30f);
        
        titleText.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(600)
            .setStartDelay(200)
            .start();
        
        // Анимация появления карточек
        for (int i = 0; i < historyContainer.getChildCount(); i++) {
            View child = historyContainer.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(20f);
            
            child.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .setStartDelay(400 + i * 100)
                .start();
        }
    }
    
    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
    
    private static class SimulationRecord {
        String key;
        String modelType;
        String r0;
        String stats;
        long timestamp;
        
        SimulationRecord(String key, String modelType, String r0, String stats, long timestamp) {
            this.key = key;
            this.modelType = modelType;
            this.r0 = r0;
            this.stats = stats;
            this.timestamp = timestamp;
        }
    }
}