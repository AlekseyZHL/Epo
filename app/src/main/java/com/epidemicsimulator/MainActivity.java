package com.epidemicsimulator;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.card.MaterialCardView;

/**
 * Главное Activity приложения для выбора модели эпидемии
 */
public class MainActivity extends AppCompatActivity {
    
    private TextView titleText, subtitleText, infoTitle, infoText;
    private MaterialCardView sirCard, seirCard, seirdCard, ebolaCard, zikaCard;
    private LinearLayout infoLayout;
    private ImageView virusIcon;
    private View ringAnimation;
    private Button historyButton, settingsButton;
    
    // Анимация для вируса
    private ValueAnimator rotationAnimator;
    private ValueAnimator pulseAnimator;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        setupAnimations();
        setupTitle();
        setupModelCards();
        setupInfoSection();
        setupNavigationButtons();
        startContinuousAnimations();
    }
    
    private void initializeViews() {
        titleText = findViewById(R.id.titleText);
        subtitleText = findViewById(R.id.subtitleText);
        sirCard = findViewById(R.id.sirCard);
        seirCard = findViewById(R.id.seirCard);
        seirdCard = findViewById(R.id.seirdCard);
        ebolaCard = findViewById(R.id.ebolaCard);
        zikaCard = findViewById(R.id.zikaCard);
        infoLayout = findViewById(R.id.infoLayout);
        virusIcon = findViewById(R.id.virusIcon);
        ringAnimation = findViewById(R.id.ringAnimation);
        infoTitle = findViewById(R.id.infoTitle);
        infoText = findViewById(R.id.infoText);
        historyButton = findViewById(R.id.historyButton);
        settingsButton = findViewById(R.id.settingsButton);
    }
    
    private void setupAnimations() {
        // Анимация появления заголовка
        titleText.setAlpha(0f);
        titleText.setTranslationY(50f);
        subtitleText.setAlpha(0f);
        subtitleText.setTranslationY(30f);
        
        // Анимация вируса
        virusIcon.setRotation(0f);
        
        // Настройка анимации карточек
        sirCard.setAlpha(0f);
        sirCard.setTranslationY(100f);
        seirCard.setAlpha(0f);
        seirCard.setTranslationY(100f);
        seirdCard.setAlpha(0f);
        seirdCard.setTranslationY(100f);
        ebolaCard.setAlpha(0f);
        ebolaCard.setTranslationY(100f);
        zikaCard.setAlpha(0f);
        zikaCard.setTranslationY(100f);
        
        infoLayout.setAlpha(0f);
        infoLayout.setTranslationY(50f);
    }
    
    private void setupTitle() {
        // Анимация появления заголовка
        titleText.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(1200)
            .setStartDelay(300)
            .start();
        
        subtitleText.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(1000)
            .setStartDelay(600)
            .start();
        
        // Анимация вируса
        ObjectAnimator rotation = ObjectAnimator.ofFloat(virusIcon, "rotation", 0f, 360f);
        rotation.setDuration(4000);
        rotation.setRepeatCount(ValueAnimator.INFINITE);
        rotation.setInterpolator(new android.view.animation.LinearInterpolator());
        
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(virusIcon, "scaleX", 1f, 1.1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(virusIcon, "scaleY", 1f, 1.1f);
        
        scaleX.setDuration(2000);
        scaleY.setDuration(2000);
        scaleX.setRepeatCount(ValueAnimator.INFINITE);
        scaleY.setRepeatCount(ValueAnimator.INFINITE);
        scaleX.setRepeatMode(ValueAnimator.REVERSE);
        scaleY.setRepeatMode(ValueAnimator.REVERSE);
        
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(rotation, scaleX, scaleY);
        animatorSet.start();
    }
    
    private void setupModelCards() {
        // SIR модель
        sirCard.setOnClickListener(v -> launchModel("SIR"));
        sirCard.setOnTouchListener(new android.view.View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                switch (event.getAction()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        sirCard.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start();
                        break;
                    case android.view.MotionEvent.ACTION_UP:
                    case android.view.MotionEvent.ACTION_CANCEL:
                        sirCard.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        break;
                }
                return false;
            }
        });
        setupCardAnimation(sirCard, 0);
        
        // SEIR модель
        seirCard.setOnClickListener(v -> launchModel("SEIR"));
        seirCard.setOnTouchListener(new android.view.View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                switch (event.getAction()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        seirCard.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start();
                        break;
                    case android.view.MotionEvent.ACTION_UP:
                    case android.view.MotionEvent.ACTION_CANCEL:
                        seirCard.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        break;
                }
                return false;
            }
        });
        setupCardAnimation(seirCard, 200);
        
        // SEIRD модель
        seirdCard.setOnClickListener(v -> launchModel("SEIRD"));
        seirdCard.setOnTouchListener(new android.view.View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                switch (event.getAction()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        seirdCard.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start();
                        break;
                    case android.view.MotionEvent.ACTION_UP:
                    case android.view.MotionEvent.ACTION_CANCEL:
                        seirdCard.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        break;
                }
                return false;
            }
        });
        setupCardAnimation(seirdCard, 400);
        
        // Модель Эболы
        ebolaCard.setOnClickListener(v -> launchModel("Ebola"));
        ebolaCard.setOnTouchListener(new android.view.View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                switch (event.getAction()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        ebolaCard.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start();
                        break;
                    case android.view.MotionEvent.ACTION_UP:
                    case android.view.MotionEvent.ACTION_CANCEL:
                        ebolaCard.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        break;
                }
                return false;
            }
        });
        setupCardAnimation(ebolaCard, 600);
        
        // Модель Зики
        zikaCard.setOnClickListener(v -> launchModel("Zika"));
        zikaCard.setOnTouchListener(new android.view.View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                switch (event.getAction()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        zikaCard.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start();
                        break;
                    case android.view.MotionEvent.ACTION_UP:
                    case android.view.MotionEvent.ACTION_CANCEL:
                        zikaCard.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        break;
                }
                return false;
            }
        });
        setupCardAnimation(zikaCard, 800);
    }
    
    private void setupCardAnimation(MaterialCardView card, int delay) {
        card.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(800)
            .setStartDelay(delay)
            .start();
            
        // Добавляем пульсацию при касании
        new Handler().postDelayed(() -> {
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(card, "scaleX", 1f, 1.02f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(card, "scaleY", 1f, 1.02f);
            scaleX.setDuration(3000);
            scaleY.setDuration(3000);
            scaleX.setRepeatCount(ValueAnimator.INFINITE);
            scaleY.setRepeatCount(ValueAnimator.INFINITE);
            scaleX.setRepeatMode(ValueAnimator.REVERSE);
            scaleY.setRepeatMode(ValueAnimator.REVERSE);
            
            AnimatorSet pulseSet = new AnimatorSet();
            pulseSet.playTogether(scaleX, scaleY);
            pulseSet.start();
        }, delay + 1000);
    }
    
    private void setupInfoSection() {
        infoTitle.setText("О приложении");
        infoText.setText("Современное приложение для математического моделирования эпидемий с интерактивной визуализацией результатов в реальном времени. Основано на научных исследованиях и включает все основные эпидемиологические модели.");
        
        infoLayout.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(1000)
            .setStartDelay(1200)
            .start();
    }
    
    private void setupNavigationButtons() {
        historyButton.setOnClickListener(v -> {
            // Анимация нажатия
            historyButton.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                historyButton.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
            }).start();
            
            // Переход к истории
            Intent intent = new Intent(this, HistoryActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        
        settingsButton.setOnClickListener(v -> {
            // Анимация нажатия
            settingsButton.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                settingsButton.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
            }).start();
            
            // Переход к настройкам
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        
        // Анимация появления кнопок
        historyButton.setAlpha(0f);
        historyButton.setTranslationY(30f);
        settingsButton.setAlpha(0f);
        settingsButton.setTranslationY(30f);
        
        historyButton.animate().alpha(1f).translationY(0f).setDuration(500).setStartDelay(1400).start();
        settingsButton.animate().alpha(1f).translationY(0f).setDuration(500).setStartDelay(1500).start();
    }
    
    private void startContinuousAnimations() {
        // Анимация кольца вокруг вируса
        ObjectAnimator ringRotation = ObjectAnimator.ofFloat(ringAnimation, "rotation", 0f, 360f);
        ringRotation.setDuration(6000);
        ringRotation.setRepeatCount(ValueAnimator.INFINITE);
        ringRotation.setInterpolator(new android.view.animation.LinearInterpolator());
        ringRotation.start();
    }
        
    private void launchModel(String modelType) {
        // Анимация нажатия на карточку
        Intent intent = new Intent(this, ModelActivity.class);
        intent.putExtra("MODEL_TYPE", modelType);
        
        // Анимация перехода
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        
        // Показать toast с информацией о модели
        String modelInfo = getModelInfo(modelType);
        Toast.makeText(this, modelInfo, Toast.LENGTH_LONG).show();
    }
    
    private String getModelInfo(String modelType) {
        switch (modelType) {
            case "SIR":
                return "Запуск SIR модели...\n" +
                       "• Модель: S → I → R\n" +
                       "• Параметры: β, γ, N\n" +
                       "• Применение: Корь, грипп, ОРВИ";
            case "SEIR":
                return "Запуск SEIR модели...\n" +
                       "• Модель: S → E → I → R\n" +
                       "• Параметры: β, σ, γ, N\n" +
                       "• Применение: COVID-19, туберкулез";
            case "SEIRD":
                return "Запуск SEIRD модели...\n" +
                       "• Модель: S → E → I → R + D\n" +
                       "• Параметры: β, σ, γ, μ, N\n" +
                       "• Применение: Тяжелые инфекции";
            case "Ebola":
                return "Запуск модели Эболы...\n" +
                       "• Модель: S → E → I → H/D + R\n" +
                       "• Параметры: 17 коэффициентов\n" +
                       "• Особенности: Госпитализация, заразные умершие";
            case "Zika":
                return "Запуск модели Зики...\n" +
                       "• Модель: Люди + Комары\n" +
                       "• Параметры: 18 коэффициентов\n" +
                       "• Особенности: Двухпопуляционная, половой путь";
            default:
                return "Запуск модели...";
        }
    }
    
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Возобновляем анимации при возврате на экран
        startContinuousAnimations();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Останавливаем анимации для экономии батареи
    }
}