package com.epidemicsimulator;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity настроек приложения
 */
public class SettingsActivity extends AppCompatActivity {
    
    private Switch animationsSwitch;
    private Switch notificationsSwitch;
    private Switch darkModeSwitch;
    private SeekBar animationSpeedSeekBar;
    private SeekBar chartQualitySeekBar;
    private TextView animationSpeedValue;
    private TextView chartQualityValue;
    private Button resetButton;
    private Button exportSettingsButton;
    private Button importSettingsButton;
    
    private SharedPreferences prefs;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        
        initializeViews();
        loadSettings();
        setupListeners();
        setupAnimations();
    }
    
    private void initializeViews() {
        animationsSwitch = findViewById(R.id.animationsSwitch);
        notificationsSwitch = findViewById(R.id.notificationsSwitch);
        darkModeSwitch = findViewById(R.id.darkModeSwitch);
        animationSpeedSeekBar = findViewById(R.id.animationSpeedSeekBar);
        chartQualitySeekBar = findViewById(R.id.chartQualitySeekBar);
        animationSpeedValue = findViewById(R.id.animationSpeedValue);
        chartQualityValue = findViewById(R.id.chartQualityValue);
        resetButton = findViewById(R.id.resetButton);
        exportSettingsButton = findViewById(R.id.exportSettingsButton);
        importSettingsButton = findViewById(R.id.importSettingsButton);
    }
    
    private void loadSettings() {
        animationsSwitch.setChecked(prefs.getBoolean("animations_enabled", true));
        notificationsSwitch.setChecked(prefs.getBoolean("notifications_enabled", true));
        darkModeSwitch.setChecked(prefs.getBoolean("dark_mode", false));
        
        int animationSpeed = prefs.getInt("animation_speed", 100);
        int chartQuality = prefs.getInt("chart_quality", 100);
        
        animationSpeedSeekBar.setProgress(animationSpeed);
        chartQualitySeekBar.setProgress(chartQuality);
        
        updateAnimationSpeedValue(animationSpeed);
        updateChartQualityValue(chartQuality);
    }
    
    private void setupListeners() {
        animationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSetting("animations_enabled", isChecked);
        });
        
        notificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSetting("notifications_enabled", isChecked);
        });
        
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSetting("dark_mode", isChecked);
            Toast.makeText(this, "Изменение темы потребует перезапуск приложения", Toast.LENGTH_SHORT).show();
        });
        
        animationSpeedSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateAnimationSpeedValue(progress);
                if (fromUser) {
                    saveSetting("animation_speed", progress);
                }
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        chartQualitySeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateChartQualityValue(progress);
                if (fromUser) {
                    saveSetting("chart_quality", progress);
                }
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        resetButton.setOnClickListener(v -> resetSettings());
        exportSettingsButton.setOnClickListener(v -> exportSettings());
        importSettingsButton.setOnClickListener(v -> importSettings());
    }
    
    private void updateAnimationSpeedValue(int progress) {
        String speedText;
        if (progress <= 25) speedText = "Медленно";
        else if (progress <= 50) speedText = "Нормально";
        else if (progress <= 75) speedText = "Быстро";
        else speedText = "Очень быстро";
        
        animationSpeedValue.setText(String.format("%d%% - %s", progress, speedText));
    }
    
    private void updateChartQualityValue(int progress) {
        String qualityText;
        if (progress <= 25) qualityText = "Низкое";
        else if (progress <= 50) qualityText = "Среднее";
        else if (progress <= 75) qualityText = "Высокое";
        else qualityText = "Максимальное";
        
        chartQualityValue.setText(String.format("%d%% - %s", progress, qualityText));
    }
    
    private void saveSetting(String key, Object value) {
        SharedPreferences.Editor editor = prefs.edit();
        if (value instanceof Boolean) {
            editor.putBoolean(key, (Boolean) value);
        } else if (value instanceof Integer) {
            editor.putInt(key, (Integer) value);
        } else if (value instanceof String) {
            editor.putString(key, (String) value);
        }
        editor.apply();
    }
    
    private void resetSettings() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
        
        loadSettings();
        Toast.makeText(this, "Настройки сброшены", Toast.LENGTH_SHORT).show();
    }
    
    private void exportSettings() {
        Toast.makeText(this, "Экспорт настроек будет доступен в следующей версии", Toast.LENGTH_SHORT).show();
    }
    
    private void importSettings() {
        Toast.makeText(this, "Импорт настроек будет доступен в следующей версии", Toast.LENGTH_SHORT).show();
    }
    
    private void setupAnimations() {
        // Анимация появления элементов
        findViewById(R.id.settingsTitle).setAlpha(0f);
        findViewById(R.id.settingsTitle).setTranslationY(30f);
        
        findViewById(R.id.settingsTitle).animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(600)
            .setStartDelay(200)
            .start();
    }
    
    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}