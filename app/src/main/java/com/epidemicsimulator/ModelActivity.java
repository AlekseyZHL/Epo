package com.epidemicsimulator;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.epidemicsimulator.models.*;
import com.google.android.material.card.MaterialCardView;

/**
 * Activity для настройки параметров модели и запуска симуляции
 */
public class ModelActivity extends AppCompatActivity {
    
    private String modelType;
    private TextView titleText, r0Text, descriptionText;
    private LinearLayout parametersLayout, buttonLayout;
    private Button simulateButton, optimizeButton, presetButton, resetButton, infoButton;
    
    // Параметры для SIR модели
    private EditText sirBeta, sirGamma, sirN, sirInitialS, sirInitialI, sirInitialR, sirDays;
    
    // Параметры для SEIR модели
    private EditText seirBeta, seirSigma, seirGamma, seirN, seirInitialS, seirInitialE, seirInitialI, seirInitialR, seirDays;
    
    // Параметры для SEIRD модели
    private EditText seirdBeta, seirdSigma, seirdGamma, seirdMu, seirdN, seirdInitialS, seirdInitialE, seirdInitialI, seirdInitialR, seirdInitialD, seirdDays;
    
    // Параметры для модели Эболы
    private EditText ebolaBetaI, ebolaBetaH, ebolaBetaD, ebolaSigma, ebolaGammaH, ebolaGammaR, ebolaGammaRH,
                     ebolaDeltaI, ebolaDeltaH, ebolaRho, ebolaN, ebolaInitialS, ebolaInitialE, ebolaInitialI,
                     ebolaInitialH, ebolaInitialD, ebolaInitialR, ebolaDays;
    
    // Параметры для модели Зики
    private EditText zikaAlpha, zikaBetaVH, zikaBetaHH, zikaNuH, zikaGammaH, zikaMuH,
                     zikaBetaHV, zikaNuV, zikaMuV, zikaNV, zikaNh, zikaInitialSh, zikaInitialEh,
                     zikaInitialIh, zikaInitialRh, zikaInitialSv, zikaInitialEv, zikaInitialIv, zikaDays;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_model);
        
        modelType = getIntent().getStringExtra("MODEL_TYPE");
        
        initializeViews();
        setupUI();
        setupParameters();
        setupButtons();
        animateViews();
    }
    
    private void initializeViews() {
        titleText = findViewById(R.id.titleText);
        r0Text = findViewById(R.id.r0Text);
        descriptionText = findViewById(R.id.descriptionText);
        parametersLayout = findViewById(R.id.parametersLayout);
        buttonLayout = findViewById(R.id.buttonLayout);
        simulateButton = findViewById(R.id.simulateButton);
        optimizeButton = findViewById(R.id.optimizeButton);
        presetButton = findViewById(R.id.presetButton);
        resetButton = findViewById(R.id.resetButton);
        infoButton = findViewById(R.id.infoButton);
    }
    
    private void setupUI() {
        switch (modelType) {
            case "SIR":
                titleText.setText("SIR Модель");
                descriptionText.setText("Базовая модель SIR (Susceptible-Infected-Recovered) для инфемий, формирующих иммунитет. Идеально подходит для моделирования кори, гриппа и других инфекций с пожизненным иммунитетом.");
                r0Text.setText("R₀ = β / γ");
                break;
            case "SEIR":
                titleText.setText("SEIR Модель");
                descriptionText.setText("Модель SEIR (Susceptible-Exposed-Infected-Recovered) с учетом инкубационного периода. Используется для COVID-19, туберкулеза и других инфекций с латентным периодом.");
                r0Text.setText("R₀ = β / γ");
                break;
            case "SEIRD":
                titleText.setText("SEIRD Модель");
                descriptionText.setText("Модель SEIRD с учетом летальности заболевания. Применяется для моделирования тяжелых инфекций с высокой смертностью.");
                r0Text.setText("R₀ = β / (γ + μ)");
                break;
            case "Ebola":
                titleText.setText("Модель Эболы");
                descriptionText.setText("Специализированная модель для лихорадки Эбола с госпитализацией и заразными умершими. Учитывает особенности передачи в условиях эпидемии.");
                r0Text.setText("R₀ = (βᵢ + βₕ·θ + βd·δ) / (γ + δ)");
                break;
            case "Zika":
                titleText.setText("Модель Зики");
                descriptionText.setText("Двухпопуляционная модель с людьми и комарами-переносчиками. Единственная модель, учитывающая половой путь передачи.");
                r0Text.setText("R₀ = √((α²·βvh·βhv·Nv·Th·Tv) / (γh·μv·Nh))");
                break;
        }
    }
    
    private void animateViews() {
        // Анимация появления заголовка
        titleText.setAlpha(0f);
        titleText.setTranslationY(30f);
        r0Text.setAlpha(0f);
        r0Text.setTranslationY(20f);
        descriptionText.setAlpha(0f);
        descriptionText.setTranslationY(20f);
        
        titleText.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(200).start();
        r0Text.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(400).start();
        descriptionText.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(600).start();
        
        // Анимация кнопок
        simulateButton.setAlpha(0f);
        simulateButton.setTranslationY(30f);
        optimizeButton.setAlpha(0f);
        optimizeButton.setTranslationY(30f);
        presetButton.setAlpha(0f);
        presetButton.setTranslationY(30f);
        resetButton.setAlpha(0f);
        resetButton.setTranslationY(30f);
        infoButton.setAlpha(0f);
        infoButton.setTranslationY(30f);
        
        simulateButton.animate().alpha(1f).translationY(0f).setDuration(500).setStartDelay(800).start();
        optimizeButton.animate().alpha(1f).translationY(0f).setDuration(500).setStartDelay(900).start();
        presetButton.animate().alpha(1f).translationY(0f).setDuration(500).setStartDelay(1000).start();
        resetButton.animate().alpha(1f).translationY(0f).setDuration(500).setStartDelay(1100).start();
        infoButton.animate().alpha(1f).translationY(0f).setDuration(500).setStartDelay(1200).start();
    }
    
    private void setupParameters() {
        parametersLayout.removeAllViews();
        
        // Добавляем заголовок параметров
        TextView paramsTitle = new TextView(this);
        paramsTitle.setText("Параметры модели");
        paramsTitle.setTextSize(18);
        paramsTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        paramsTitle.setTextColor(getResources().getColor(R.color.white));
        paramsTitle.setPadding(16, 16, 16, 8);
        parametersLayout.addView(paramsTitle);
        
        switch (modelType) {
            case "SIR":
                setupSIRParameters();
                break;
            case "SEIR":
                setupSEIRParameters();
                break;
            case "SEIRD":
                setupSEIRDParameters();
                break;
            case "Ebola":
                setupEbolaParameters();
                break;
            case "Zika":
                setupZikaParameters();
                break;
        }
    }
    
    private void setupSIRParameters() {
        sirBeta = addParameterField("β (коэффициент передачи)", "0.3", "Скорость заражения");
        sirGamma = addParameterField("γ (коэффициент выздоровления)", "0.1", "Скорость выздоровления");
        sirN = addParameterField("N (размер популяции)", "1000000", "Общая численность населения");
        sirInitialS = addParameterField("S₀ (начальные восприимчивые)", "999000", "Начальное количество здоровых");
        sirInitialI = addParameterField("I₀ (начальные инфицированные)", "1000", "Начальное количество больных");
        sirInitialR = addParameterField("R₀ (начальные выздоровевшие)", "0", "Начальное количество иммунных");
        sirDays = addParameterField("Дни симуляции", "100", "Период моделирования");
        
        // Автоматический расчет R0 при изменении параметров
        sirBeta.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateR0Calculation();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        sirGamma.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateR0Calculation();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void setupSEIRParameters() {
        seirBeta = addParameterField("β (коэффициент передачи)", "0.5", "Скорость заражения");
        seirSigma = addParameterField("σ (1/инкубационный период)", "0.2", "Скорость перехода E→I");
        seirGamma = addParameterField("γ (коэффициент выздоровления)", "0.1", "Скорость выздоровления");
        seirN = addParameterField("N (размер популяции)", "1000000", "Общая численность населения");
        seirInitialS = addParameterField("S₀ (начальные восприимчивые)", "999000", "Начальное количество здоровых");
        seirInitialE = addParameterField("E₀ (начальные в инкубации)", "0", "Начальное количество в инкубации");
        seirInitialI = addParameterField("I₀ (начальные инфицированные)", "1000", "Начальное количество больных");
        seirInitialR = addParameterField("R₀ (начальные выздоровевшие)", "0", "Начальное количество иммунных");
        seirDays = addParameterField("Дни симуляции", "100", "Период моделирования");
    }
    
    private void setupSEIRDParameters() {
        seirdBeta = addParameterField("β (коэффициент передачи)", "0.5", "Скорость заражения");
        seirdSigma = addParameterField("σ (1/инкубационный период)", "0.2", "Скорость перехода E→I");
        seirdGamma = addParameterField("γ (коэффициент выздоровления)", "0.08", "Скорость выздоровления");
        seirdMu = addParameterField("μ (коэффициент смертности)", "0.02", "Коэффициент летальности");
        seirdN = addParameterField("N (размер популяции)", "1000000", "Общая численность населения");
        seirdInitialS = addParameterField("S₀ (начальные восприимчивые)", "999000", "Начальное количество здоровых");
        seirdInitialE = addParameterField("E₀ (начальные в инкубации)", "0", "Начальное количество в инкубации");
        seirdInitialI = addParameterField("I₀ (начальные инфицированные)", "1000", "Начальное количество больных");
        seirdInitialR = addParameterField("R₀ (начальные выздоровевшие)", "0", "Начальное количество иммунных");
        seirdInitialD = addParameterField("D₀ (начальные умершие)", "0", "Начальное количество умерших");
        seirdDays = addParameterField("Дни симуляции", "100", "Период моделирования");
    }
    
    private void setupEbolaParameters() {
        ebolaBetaI = addParameterField("βᵢ (передача от инфицированных)", "0.8", "Коэффициент заражения от больных");
        ebolaBetaH = addParameterField("βₕ (передача от госпитализированных)", "0.3", "Коэффициент заражения в больнице");
        ebolaBetaD = addParameterField("βd (передача от умерших)", "1.2", "Коэффициент заражения от умерших");
        ebolaSigma = addParameterField("σ (1/инкубационный период)", "0.1", "Скорость перехода E→I");
        ebolaGammaH = addParameterField("γₕ (коэффициент госпитализации)", "0.4", "Скорость госпитализации");
        ebolaGammaR = addParameterField("γᵣ (коэффициент выздоровления)", "0.1", "Скорость выздоровления");
        ebolaGammaRH = addParameterField("γᵣₕ (выздоровление в больнице)", "0.15", "Скорость выздоровления в больнице");
        ebolaDeltaI = addParameterField("δᵢ (смертность вне больницы)", "0.6", "Летальность вне больницы");
        ebolaDeltaH = addParameterField("δₕ (смертность в больнице)", "0.3", "Летальность в больнице");
        ebolaRho = addParameterField("ρ (скорость захоронения)", "0.5", "Скорость безопасного захоронения");
        ebolaN = addParameterField("N (размер популяции)", "1000000", "Общая численность населения");
        ebolaInitialS = addParameterField("S₀ (начальные восприимчивые)", "999500", "Начальное количество здоровых");
        ebolaInitialE = addParameterField("E₀ (начальные в инкубации)", "0", "Начальное количество в инкубации");
        ebolaInitialI = addParameterField("I₀ (начальные инфицированные)", "500", "Начальное количество больных");
        ebolaInitialH = addParameterField("H₀ (начальные госпитализированные)", "0", "Начальное количество госпитализированных");
        ebolaInitialD = addParameterField("D₀ (начальные умершие)", "0", "Начальное количество умерших");
        ebolaInitialR = addParameterField("R₀ (начальные выздоровевшие)", "0", "Начальное количество выздоровевших");
        ebolaDays = addParameterField("Дни симуляции", "100", "Период моделирования");
    }
    
    private void setupZikaParameters() {
        zikaAlpha = addParameterField("α (частота укусов)", "0.5", "Частота укусов комаров");
        zikaBetaVH = addParameterField("βvh (передача комар→человек)", "0.3", "Передача от комара к человеку");
        zikaBetaHH = addParameterField("βhh (передача человек→человек)", "0.01", "Половой путь передачи");
        zikaNuH = addParameterField("νh (1/инкубационный период у людей)", "0.2", "Инкубационный период у людей");
        zikaGammaH = addParameterField("γh (выздоровление людей)", "0.1", "Скорость выздоровления людей");
        zikaMuH = addParameterField("μh (смертность людей)", "0.0001", "Естественная смертность людей");
        zikaBetaHV = addParameterField("βhv (передача человек→комар)", "0.4", "Передача от человека к комару");
        zikaNuV = addParameterField("νv (1/инкубационный период в комарах)", "0.1", "Инкубационный период в комарах");
        zikaMuV = addParameterField("μv (смертность комаров)", "0.1", "Смертность комаров");
        zikaNV = addParameterField("Nv (число комаров)", "5000000", "Общее количество комаров");
        zikaNh = addParameterField("Nh (число людей)", "1000000", "Общее количество людей");
        zikaInitialSh = addParameterField("Sh₀ (восприимчивые люди)", "999000", "Начальное количество восприимчивых людей");
        zikaInitialEh = addParameterField("Eh₀ (люди в инкубации)", "0", "Начальное количество людей в инкубации");
        zikaInitialIh = addParameterField("Ih₀ (инфицированные люди)", "1000", "Начальное количество инфицированных людей");
        zikaInitialRh = addParameterField("Rh₀ (выздоровевшие люди)", "0", "Начальное количество выздоровевших людей");
        zikaInitialSv = addParameterField("Sv₀ (восприимчивые комары)", "4995000", "Начальное количество восприимчивых комаров");
        zikaInitialEv = addParameterField("Ev₀ (комары в инкубации)", "0", "Начальное количество комаров в инкубации");
        zikaInitialIv = addParameterField("Iv₀ (инфицированные комары)", "5000", "Начальное количество инфицированных комаров");
        zikaDays = addParameterField("Дни симуляции", "200", "Период моделирования");
    }
    
    private EditText addParameterField(String label, String defaultValue, String description) {
        // Создаем CardView для параметра
        MaterialCardView cardView = new MaterialCardView(this);
        cardView.setCardBackgroundColor(getResources().getColor(R.color.card_background));
        cardView.setCardElevation(8f);
        cardView.setRadius(12f);
        cardView.setUseCompatPadding(true);
        cardView.setStrokeColor(getResources().getColor(R.color.primary));
        cardView.setStrokeWidth(1);
        
        // Основной layout
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 16, 20, 16);
        
        // Заголовок параметра
        TextView labelText = new TextView(this);
        labelText.setText(label);
        labelText.setTextColor(getResources().getColor(R.color.text_primary));
        labelText.setTextSize(16);
        labelText.setTypeface(null, android.graphics.Typeface.BOLD);
        labelText.setPadding(0, 0, 0, 4);
        
        // Описание параметра
        TextView descText = new TextView(this);
        descText.setText(description);
        descText.setTextColor(getResources().getColor(R.color.text_secondary));
        descText.setTextSize(12);
        descText.setPadding(0, 0, 0, 8);
        
        // Поле ввода
        EditText editText = new EditText(this);
        editText.setText(defaultValue);
        editText.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        editText.setBackgroundResource(android.R.drawable.edit_text);
        editText.setPadding(16, 12, 16, 12);
        editText.setTextSize(14);
        
        // Анимация появления
        cardView.setAlpha(0f);
        cardView.setTranslationY(30f);
        
        layout.addView(labelText);
        layout.addView(descText);
        layout.addView(editText);
        cardView.addView(layout);
        
        parametersLayout.addView(cardView);
        
        // Анимация появления
        new Handler().postDelayed(() -> {
            cardView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .start();
        }, 200 + parametersLayout.getChildCount() * 100);
        
        return editText;
    }
    
    private void updateR0Calculation() {
        try {
            double beta = sirBeta != null ? Double.parseDouble(sirBeta.getText().toString()) : 0;
            double gamma = sirGamma != null ? Double.parseDouble(sirGamma.getText().toString()) : 0;
            if (gamma > 0) {
                double r0 = beta / gamma;
                r0Text.setText(String.format("R₀ = %.2f", r0));
                
                // Изменяем цвет в зависимости от значения R0
                if (r0 > 1) {
                    r0Text.setTextColor(getResources().getColor(R.color.seird_color));
                } else {
                    r0Text.setTextColor(getResources().getColor(R.color.sir_color));
                }
            }
        } catch (NumberFormatException e) {
            // Игнорируем ошибки парсинга
        }
    }
    
    private void setupButtons() {
        simulateButton.setOnClickListener(v -> runSimulation());
        optimizeButton.setOnClickListener(v -> optimizeParameters());
        presetButton.setOnClickListener(v -> loadPreset());
        resetButton.setOnClickListener(v -> resetParameters());
        infoButton.setOnClickListener(v -> showInfoDialog());
        
        // Настройка видимости кнопок в зависимости от модели
        switch (modelType) {
            case "SIR":
            case "SEIR":
            case "SEIRD":
                optimizeButton.setVisibility(View.VISIBLE);
                break;
            case "Ebola":
            case "Zika":
                optimizeButton.setVisibility(View.GONE);
                break;
        }
    }
    
    private void runSimulation() {
        try {
            // Проверяем валидность параметров
            if (!validateParameters()) {
                Toast.makeText(this, "Пожалуйста, заполните все параметры корректными значениями", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Анимация нажатия на кнопку
            simulateButton.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                simulateButton.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                
                // Показываем прогресс
                showProgressDialog();
                
                // Запускаем симуляцию с задержкой для анимации
                new Handler().postDelayed(() -> {
                    Intent intent = new Intent(this, ResultsActivity.class);
                    intent.putExtra("MODEL_TYPE", modelType);
                    intent.putExtra("PARAMETERS", getParameters());
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }, 500);
            }).start();
            
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка в параметрах: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showProgressDialog() {
        // Создаем простой прогресс через Toast
        Toast.makeText(this, "Запуск симуляции " + modelType + " модели...", Toast.LENGTH_LONG).show();
    }
    
    private boolean validateParameters() {
        try {
            switch (modelType) {
                case "SIR":
                    return isValidParameter(sirBeta) && isValidParameter(sirGamma) && 
                           isValidParameter(sirN) && isValidParameter(sirInitialS) &&
                           isValidParameter(sirInitialI) && isValidParameter(sirInitialR);
                case "SEIR":
                    return isValidParameter(seirBeta) && isValidParameter(seirSigma) && 
                           isValidParameter(seirGamma) && isValidParameter(seirN) &&
                           isValidParameter(seirInitialS) && isValidParameter(seirInitialE) &&
                           isValidParameter(seirInitialI) && isValidParameter(seirInitialR);
                case "SEIRD":
                    return isValidParameter(seirdBeta) && isValidParameter(seirdSigma) && 
                           isValidParameter(seirdGamma) && isValidParameter(seirdMu) &&
                           isValidParameter(seirdN) && isValidParameter(seirdInitialS) &&
                           isValidParameter(seirdInitialE) && isValidParameter(seirdInitialI) &&
                           isValidParameter(seirdInitialR) && isValidParameter(seirdInitialD);
                // Добавить валидацию для других моделей...
                default:
                    return true;
            }
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean isValidParameter(EditText editText) {
        if (editText == null) return false;
        try {
            double value = Double.parseDouble(editText.getText().toString());
            return value >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private void optimizeParameters() {
        Toast.makeText(this, "Оптимизация параметров запущена... (будет реализовано в следующей версии)", Toast.LENGTH_SHORT).show();
    }
    
    private void loadPreset() {
        switch (modelType) {
            case "SIR":
                loadSIRPreset();
                break;
            case "SEIR":
                loadSEIRPreset();
                break;
            case "SEIRD":
                loadSEIRDPreset();
                break;
            case "Ebola":
                loadEbolaPreset();
                break;
            case "Zika":
                loadZikaPreset();
                break;
        }
    }
    
    private void loadSIRPreset() {
        sirBeta.setText("0.3");
        sirGamma.setText("0.1");
        sirN.setText("1000000");
        sirInitialS.setText("999000");
        sirInitialI.setText("1000");
        sirInitialR.setText("0");
        sirDays.setText("100");
        updateR0Calculation();
    }
    
    private void loadSEIRPreset() {
        seirBeta.setText("0.5");
        seirSigma.setText("0.2");
        seirGamma.setText("0.1");
        seirN.setText("1000000");
        seirInitialS.setText("999000");
        seirInitialE.setText("0");
        seirInitialI.setText("1000");
        seirInitialR.setText("0");
        seirDays.setText("100");
        updateR0Calculation();
    }
    
    private void loadSEIRDPreset() {
        seirdBeta.setText("0.5");
        seirdSigma.setText("0.2");
        seirdGamma.setText("0.08");
        seirdMu.setText("0.02");
        seirdN.setText("1000000");
        seirdInitialS.setText("999000");
        seirdInitialE.setText("0");
        seirdInitialI.setText("1000");
        seirdInitialR.setText("0");
        seirdInitialD.setText("0");
        seirdDays.setText("100");
        updateR0Calculation();
    }
    
    private void loadEbolaPreset() {
        ebolaBetaI.setText("0.8");
        ebolaBetaH.setText("0.3");
        ebolaBetaD.setText("1.2");
        ebolaSigma.setText("0.1");
        ebolaGammaH.setText("0.4");
        ebolaGammaR.setText("0.1");
        ebolaGammaRH.setText("0.15");
        ebolaDeltaI.setText("0.6");
        ebolaDeltaH.setText("0.3");
        ebolaRho.setText("0.5");
        ebolaN.setText("1000000");
        ebolaInitialS.setText("999500");
        ebolaInitialE.setText("0");
        ebolaInitialI.setText("500");
        ebolaInitialH.setText("0");
        ebolaInitialD.setText("0");
        ebolaInitialR.setText("0");
        ebolaDays.setText("100");
        updateR0Calculation();
    }
    
    private void loadZikaPreset() {
        zikaAlpha.setText("0.5");
        zikaBetaVH.setText("0.3");
        zikaBetaHH.setText("0.01");
        zikaNuH.setText("0.2");
        zikaGammaH.setText("0.1");
        zikaMuH.setText("0.0001");
        zikaBetaHV.setText("0.4");
        zikaNuV.setText("0.1");
        zikaMuV.setText("0.1");
        zikaNV.setText("5000000");
        zikaNh.setText("1000000");
        zikaInitialSh.setText("999000");
        zikaInitialEh.setText("0");
        zikaInitialIh.setText("1000");
        zikaInitialRh.setText("0");
        zikaInitialSv.setText("4995000");
        zikaInitialEv.setText("0");
        zikaInitialIv.setText("5000");
        zikaDays.setText("200");
        updateR0Calculation();
        
        Toast.makeText(this, "Загружены предустановленные параметры для " + modelType + " модели", Toast.LENGTH_SHORT).show();
    }
    
    private void resetParameters() {
        switch (modelType) {
            case "SIR":
                sirBeta.setText("0.3");
                sirGamma.setText("0.1");
                sirN.setText("1000000");
                sirInitialS.setText("999000");
                sirInitialI.setText("1000");
                sirInitialR.setText("0");
                sirDays.setText("100");
                updateR0Calculation();
                break;
            case "SEIR":
                seirBeta.setText("0.3");
                seirSigma.setText("0.2");
                seirGamma.setText("0.1");
                seirN.setText("1000000");
                seirInitialS.setText("999000");
                seirInitialE.setText("0");
                seirInitialI.setText("1000");
                seirInitialR.setText("0");
                seirDays.setText("100");
                break;
            case "SEIRD":
                seirdBeta.setText("0.3");
                seirdSigma.setText("0.2");
                seirdGamma.setText("0.08");
                seirdMu.setText("0.02");
                seirdN.setText("1000000");
                seirdInitialS.setText("999000");
                seirdInitialE.setText("0");
                seirdInitialI.setText("1000");
                seirdInitialR.setText("0");
                seirdInitialD.setText("0");
                seirdDays.setText("100");
                break;
            case "Ebola":
                ebolaBetaI.setText("0.8");
                ebolaBetaH.setText("0.3");
                ebolaBetaD.setText("1.2");
                ebolaSigma.setText("0.1");
                ebolaGammaH.setText("0.4");
                ebolaGammaR.setText("0.1");
                ebolaGammaRH.setText("0.15");
                ebolaDeltaI.setText("0.6");
                ebolaDeltaH.setText("0.3");
                ebolaRho.setText("0.5");
                ebolaN.setText("1000000");
                ebolaInitialS.setText("999500");
                ebolaInitialE.setText("0");
                ebolaInitialI.setText("500");
                ebolaInitialH.setText("0");
                ebolaInitialD.setText("0");
                ebolaInitialR.setText("0");
                ebolaDays.setText("100");
                break;
            case "Zika":
                zikaAlpha.setText("0.5");
                zikaBetaVH.setText("0.3");
                zikaBetaHH.setText("0.01");
                zikaNuH.setText("0.2");
                zikaGammaH.setText("0.1");
                zikaMuH.setText("0.0001");
                zikaBetaHV.setText("0.4");
                zikaNuV.setText("0.1");
                zikaMuV.setText("0.1");
                zikaNV.setText("5000000");
                zikaNh.setText("1000000");
                zikaInitialSh.setText("999000");
                zikaInitialEh.setText("0");
                zikaInitialIh.setText("1000");
                zikaInitialRh.setText("0");
                zikaInitialSv.setText("4995000");
                zikaInitialEv.setText("0");
                zikaInitialIv.setText("5000");
                zikaDays.setText("200");
                break;
        }
        
        Toast.makeText(this, "Параметры сброшены к значениям по умолчанию", Toast.LENGTH_SHORT).show();
    }
    
    private void showInfoDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("📋 Справка по " + getModelDisplayName());
        
        String message = getModelInfo();
        builder.setMessage(message);
        
        builder.setPositiveButton("Понятно", null);
        builder.show();
    }
    
    private String getModelDisplayName() {
        switch (modelType) {
            case "SIR": return "SIR модели";
            case "SEIR": return "SEIR модели";
            case "SEIRD": return "SEIRD модели";
            case "Ebola": return "модели Эболы";
            case "Zika": return "модели Зики";
            default: return "модели";
        }
    }
    
    private String getModelInfo() {
        switch (modelType) {
            case "SIR":
                return "🔬 SIR Модель\n\n" +
                       "• S (Susceptible) - Восприимчивые\n" +
                       "• I (Infected) - Инфицированные\n" +
                       "• R (Recovered) - Выздоровевшие\n\n" +
                       "Параметры:\n" +
                       "• β - коэффициент передачи\n" +
                       "• γ - коэффициент выздоровления\n\n" +
                       "R₀ = β / γ\n\n" +
                       "Применение: корь, грипп, ОРВИ";
            case "SEIR":
                return "🔬 SEIR Модель\n\n" +
                       "• S (Susceptible) - Восприимчивые\n" +
                       "• E (Exposed) - В инкубации\n" +
                       "• I (Infected) - Инфицированные\n" +
                       "• R (Recovered) - Выздоровевшие\n\n" +
                       "Параметры:\n" +
                       "• β - коэффициент передачи\n" +
                       "• σ - 1/инкубационный период\n" +
                       "• γ - коэффициент выздоровления\n\n" +
                       "R₀ = β / γ\n\n" +
                       "Применение: COVID-19, туберкулез";
            case "SEIRD":
                return "🔬 SEIRD Модель\n\n" +
                       "• S (Susceptible) - Восприимчивые\n" +
                       "• E (Exposed) - В инкубации\n" +
                       "• I (Infected) - Инфицированные\n" +
                       "• R (Recovered) - Выздоровевшие\n" +
                       "• D (Deceased) - Умершие\n\n" +
                       "Параметры:\n" +
                       "• β - коэффициент передачи\n" +
                       "• σ - 1/инкубационный период\n" +
                       "• γ - коэффициент выздоровления\n" +
                       "• μ - коэффициент смертности\n\n" +
                       "R₀ = β / (γ + μ)\n\n" +
                       "Применение: тяжелые инфекции с летальностью";
            case "Ebola":
                return "🔬 Модель Эболы\n\n" +
                       "• S (Susceptible) - Восприимчивые\n" +
                       "• E (Exposed) - В инкубации\n" +
                       "• I (Infected) - Инфицированные\n" +
                       "• H (Hospitalized) - Госпитализированные\n" +
                       "• D (Deceased) - Умершие\n" +
                       "• R (Recovered) - Выздоровевшие\n\n" +
                       "Особенности:\n" +
                       "• Госпитализация больных\n" +
                       "• Заразные умершие\n" +
                       "• Безопасные ритуалы захоронения";
            case "Zika":
                return "🔬 Модель Зики\n\n" +
                       "Человеческая популяция:\n" +
                       "• Sh (Susceptible) - Восприимчивые\n" +
                       "• Eh (Exposed) - В инкубации\n" +
                       "• Ih (Infected) - Инфицированные\n" +
                       "• Rh (Recovered) - Выздоровевшие\n\n" +
                       "Популяция комаров:\n" +
                       "• Sv (Susceptible) - Восприимчивые\n" +
                       "• Ev (Exposed) - В инкубации\n" +
                       "• Iv (Infected) - Инфицированные\n\n" +
                       "Особенности:\n" +
                       "• Двухпопуляционная модель\n" +
                       "• Половой путь передачи\n" +
                       "• Комары-переносчики";
            default:
                return "Информация о модели недоступна";
        }
    }
    
    private String getParameters() {
        StringBuilder params = new StringBuilder();
        
        switch (modelType) {
            case "SIR":
                params.append("beta=").append(sirBeta.getText().toString()).append(",");
                params.append("gamma=").append(sirGamma.getText().toString()).append(",");
                params.append("N=").append(sirN.getText().toString()).append(",");
                params.append("initialS=").append(sirInitialS.getText().toString()).append(",");
                params.append("initialI=").append(sirInitialI.getText().toString()).append(",");
                params.append("initialR=").append(sirInitialR.getText().toString()).append(",");
                params.append("days=").append(sirDays.getText().toString());
                break;
            case "SEIR":
                params.append("beta=").append(seirBeta.getText().toString()).append(",");
                params.append("sigma=").append(seirSigma.getText().toString()).append(",");
                params.append("gamma=").append(seirGamma.getText().toString()).append(",");
                params.append("N=").append(seirN.getText().toString()).append(",");
                params.append("initialS=").append(seirInitialS.getText().toString()).append(",");
                params.append("initialE=").append(seirInitialE.getText().toString()).append(",");
                params.append("initialI=").append(seirInitialI.getText().toString()).append(",");
                params.append("initialR=").append(seirInitialR.getText().toString()).append(",");
                params.append("days=").append(seirDays.getText().toString());
                break;
            case "SEIRD":
                params.append("beta=").append(seirdBeta.getText().toString()).append(",");
                params.append("sigma=").append(seirdSigma.getText().toString()).append(",");
                params.append("gamma=").append(seirdGamma.getText().toString()).append(",");
                params.append("mu=").append(seirdMu.getText().toString()).append(",");
                params.append("N=").append(seirdN.getText().toString()).append(",");
                params.append("initialS=").append(seirdInitialS.getText().toString()).append(",");
                params.append("initialE=").append(seirdInitialE.getText().toString()).append(",");
                params.append("initialI=").append(seirdInitialI.getText().toString()).append(",");
                params.append("initialR=").append(seirdInitialR.getText().toString()).append(",");
                params.append("initialD=").append(seirdInitialD.getText().toString()).append(",");
                params.append("days=").append(seirdDays.getText().toString());
                break;
            case "Ebola":
                params.append("betaI=").append(ebolaBetaI.getText().toString()).append(",");
                params.append("betaH=").append(ebolaBetaH.getText().toString()).append(",");
                params.append("betaD=").append(ebolaBetaD.getText().toString()).append(",");
                params.append("sigma=").append(ebolaSigma.getText().toString()).append(",");
                params.append("gammaH=").append(ebolaGammaH.getText().toString()).append(",");
                params.append("gammaR=").append(ebolaGammaR.getText().toString()).append(",");
                params.append("gammaRH=").append(ebolaGammaRH.getText().toString()).append(",");
                params.append("deltaI=").append(ebolaDeltaI.getText().toString()).append(",");
                params.append("deltaH=").append(ebolaDeltaH.getText().toString()).append(",");
                params.append("rho=").append(ebolaRho.getText().toString()).append(",");
                params.append("N=").append(ebolaN.getText().toString()).append(",");
                params.append("initialS=").append(ebolaInitialS.getText().toString()).append(",");
                params.append("initialE=").append(ebolaInitialE.getText().toString()).append(",");
                params.append("initialI=").append(ebolaInitialI.getText().toString()).append(",");
                params.append("initialH=").append(ebolaInitialH.getText().toString()).append(",");
                params.append("initialD=").append(ebolaInitialD.getText().toString()).append(",");
                params.append("initialR=").append(ebolaInitialR.getText().toString()).append(",");
                params.append("days=").append(ebolaDays.getText().toString());
                break;
            case "Zika":
                params.append("alpha=").append(zikaAlpha.getText().toString()).append(",");
                params.append("betaVH=").append(zikaBetaVH.getText().toString()).append(",");
                params.append("betaHH=").append(zikaBetaHH.getText().toString()).append(",");
                params.append("nuH=").append(zikaNuH.getText().toString()).append(",");
                params.append("gammaH=").append(zikaGammaH.getText().toString()).append(",");
                params.append("muH=").append(zikaMuH.getText().toString()).append(",");
                params.append("betaHV=").append(zikaBetaHV.getText().toString()).append(",");
                params.append("nuV=").append(zikaNuV.getText().toString()).append(",");
                params.append("muV=").append(zikaMuV.getText().toString()).append(",");
                params.append("NV=").append(zikaNV.getText().toString()).append(",");
                params.append("Nh=").append(zikaNh.getText().toString()).append(",");
                params.append("initialSh=").append(zikaInitialSh.getText().toString()).append(",");
                params.append("initialEh=").append(zikaInitialEh.getText().toString()).append(",");
                params.append("initialIh=").append(zikaInitialIh.getText().toString()).append(",");
                params.append("initialRh=").append(zikaInitialRh.getText().toString()).append(",");
                params.append("initialSv=").append(zikaInitialSv.getText().toString()).append(",");
                params.append("initialEv=").append(zikaInitialEv.getText().toString()).append(",");
                params.append("initialIv=").append(zikaInitialIv.getText().toString()).append(",");
                params.append("days=").append(zikaDays.getText().toString());
                break;
        }
        
        return params.toString();
    }
    
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}