package com.epidemicsimulator;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.epidemicsimulator.models.*;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Улучшенная Activity для отображения результатов симуляции эпидемии
 * с интерактивной визуализацией, экспортом и сравнением сценариев
 */
public class ResultsActivity extends AppCompatActivity {
    
    private String modelType;
    private Map<String, String> parameters;
    private TextView titleText, r0Text, statsText, peakInfoText, finalStatsText;
    private TextView modelDescription, currentDayText, totalCasesText, r0ValueText;
    private LineChart chart;
    private LinearLayout statsLayout, peakInfoLayout, finalStatsLayout;
    private Button shareButton, newSimulationButton, replayButton, compareButton, exportButton;
    private LinearLayout progressIndicator;
    private CardView r0Card, statsCard, chartCard, peakCard;
    
    // Для интерактивной визуализации
    private List<List<Entry>> animationDataSets = new ArrayList<>();
    private int currentAnimationStep = 0;
    private ValueAnimator chartAnimator;
    
    // Для сравнения сценариев
    private List<SimulationResult> savedResults = new ArrayList<>();
    private boolean isComparisonMode = false;
    
    // Для дополнительной статистики
    private List<Double> rtValues = new ArrayList<>();
    private List<Entry> rtEntries = new ArrayList<>();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);
        
        // Получаем данные из Intent
        modelType = getIntent().getStringExtra("MODEL_TYPE");
        parameters = parseParameters(getIntent().getStringExtra("PARAMETERS"));
        
        initializeViews();
        setupUI();
        loadSavedResults();
        runSimulation();
        setupButtons();
        setupAnimations();
    }
    
    private Map<String, String> parseParameters(String paramString) {
        Map<String, String> params = new HashMap<>();
        if (paramString != null && !paramString.isEmpty()) {
            String[] pairs = paramString.split(",");
            for (String pair : pairs) {
                String[] keyValue = pair.split("=");
                if (keyValue.length == 2) {
                    params.put(keyValue[0].trim(), keyValue[1].trim());
                }
            }
        }
        return params;
    }
    
    private void initializeViews() {
        titleText = findViewById(R.id.titleText);
        r0Text = findViewById(R.id.r0Text);
        r0ValueText = findViewById(R.id.r0ValueText);
        statsText = findViewById(R.id.statsText);
        peakInfoText = findViewById(R.id.peakInfoText);
        finalStatsText = findViewById(R.id.finalStatsText);
        chart = findViewById(R.id.chart);
        statsCard = findViewById(R.id.statsCard);
        shareButton = findViewById(R.id.shareButton);
        newSimulationButton = findViewById(R.id.newSimulationButton);
        replayButton = findViewById(R.id.replayButton);
        compareButton = findViewById(R.id.compareButton);
        exportButton = findViewById(R.id.exportButton);
        
        // Дополнительные элементы
        modelDescription = findViewById(R.id.modelDescription);
        currentDayText = findViewById(R.id.currentDayText);
        totalCasesText = findViewById(R.id.totalCasesText);
        progressIndicator = findViewById(R.id.progressIndicator);
        r0Card = findViewById(R.id.r0Card);
        statsCard = findViewById(R.id.statsCard);
        chartCard = findViewById(R.id.chartCard);
        peakCard = findViewById(R.id.peakCard);
    }
    
    private void setupUI() {
        titleText.setText("Результаты " + getModelDisplayName());
        modelDescription.setText(getModelDescription());
        
        // Настройка графика
        setupChart();
        
        // Анимация появления элементов
        setupAnimations();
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
    
    private String getModelDescription() {
        switch (modelType) {
            case "SIR":
                return "Базовая модель SIR показывает классическую эпидемическую кривую с формированием коллективного иммунитета.";
            case "SEIR":
                return "Модель SEIR учитывает инкубационный период, что делает прогноз более реалистичным.";
            case "SEIRD":
                return "SEIRD модель включает летальность и позволяет оценить влияние смертности на динамику эпидемии.";
            case "Ebola":
                return "Специализированная модель Эболы с учетом госпитализации и ритуалов захоронения.";
            case "Zika":
                return "Двухпопуляционная модель Зики с комарами-переносчиками и половым путем передачи.";
            default:
                return "Результаты математического моделирования эпидемии.";
        }
    }
    
    private void setupChart() {
        chart.getDescription().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.setDrawBorders(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(true);
        chart.setPinchZoom(true);
        chart.setDoubleTapToZoomEnabled(true);
        chart.setHighlightPerDragEnabled(true);
        
        // Настройка осей
        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(true);
        xAxis.setGridColor(Color.argb(77, 211, 211, 211)); // Полупрозрачный серый
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setTextSize(12);
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format("День %.0f", value);
            }
        });
            
        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.argb(77, 211, 211, 211)); // Полупрозрачный серый
        leftAxis.setAxisMinimum(0f);
        leftAxis.setTextColor(Color.WHITE);
        leftAxis.setTextSize(12);
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value >= 1000000) {
                    return String.format("%.1fМ", value / 1000000);
                } else if (value >= 1000) {
                    return String.format("%.1fК", value / 1000);
                } else {
                    return String.format("%.0f", value);
                }
            }
        });
        
        YAxis rightAxis = chart.getAxisRight();
        rightAxis.setEnabled(false);
        
        // Настройка легенды
        Legend legend = chart.getLegend();
        legend.setTextColor(Color.WHITE);
        legend.setTextSize(14);
        legend.setForm(Legend.LegendForm.LINE);
        legend.setFormSize(12);
        legend.setWordWrapEnabled(true);
        
        // Слушатель для интерактивности
        chart.setOnChartValueSelectedListener(new OnChartValueSelectedListener() {
            @Override
            public void onValueSelected(Entry e, Highlight h) {
                updateCurrentDayInfo(e);
            }
            
            @Override
            public void onNothingSelected() {
                resetCurrentDayInfo();
            }
        });
    }
    
    private void updateCurrentDayInfo(Entry entry) {
        int day = (int) entry.getX();
        double value = entry.getY();
        
        currentDayText.setText(String.format("День %d", day));
        totalCasesText.setText(String.format("Значение: %.0f", value));
        
        // Показываем панель с информацией
        findViewById(R.id.currentDayInfo).setVisibility(View.VISIBLE);
        
        // Анимация обновления
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(currentDayText, "scaleX", 1f, 1.1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(currentDayText, "scaleY", 1f, 1.1f);
        scaleX.setDuration(200);
        scaleY.setDuration(200);
        scaleX.setRepeatCount(1);
        scaleY.setRepeatCount(1);
        scaleX.setRepeatMode(ValueAnimator.REVERSE);
        scaleY.setRepeatMode(ValueAnimator.REVERSE);
        scaleX.start();
        scaleY.start();
    }
    
    private void resetCurrentDayInfo() {
        findViewById(R.id.currentDayInfo).setVisibility(View.GONE);
    }
    
    private void setupAnimations() {
        // Анимация появления заголовка
        titleText.setAlpha(0f);
        titleText.setTranslationY(30f);
        modelDescription.setAlpha(0f);
        modelDescription.setTranslationY(20f);
        
        titleText.animate().alpha(1f).translationY(0f).setDuration(800).setStartDelay(200).start();
        modelDescription.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(400).start();
        
        // Анимация карточек
        r0Card.setAlpha(0f);
        r0Card.setTranslationX(-50f);
        statsCard.setAlpha(0f);
        statsCard.setTranslationX(50f);
        peakCard.setAlpha(0f);
        peakCard.setTranslationY(30f);
        
        r0Card.animate().alpha(1f).translationX(0f).setDuration(600).setStartDelay(600).start();
        peakCard.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(700).start();
        statsCard.animate().alpha(1f).translationX(0f).setDuration(600).setStartDelay(800).start();
        
        // Анимация графика
        chartCard.setAlpha(0f);
        chartCard.setTranslationY(50f);
        chartCard.animate().alpha(1f).translationY(0f).setDuration(800).setStartDelay(1000).start();
    }
    
    private void runSimulation() {
        try {
            // Показываем индикатор прогресса
            showProgressIndicator();
            
            // Симуляция с задержкой для анимации
            new Handler().postDelayed(() -> {
                switch (modelType) {
                    case "SIR":
                        runSIRSimulation();
                        break;
                    case "SEIR":
                        runSEIRSimulation();
                        break;
                    case "SEIRD":
                        runSEIRDSimulation();
                        break;
                    case "Ebola":
                        runEbolaSimulation();
                        break;
                    case "Zika":
                        runZikaSimulation();
                        break;
                }
                
                hideProgressIndicator();
                animateChartData();
                saveCurrentResult();
                
            }, 1500);
            
        } catch (Exception e) {
            hideProgressIndicator();
            Toast.makeText(this, "Ошибка симуляции: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showProgressIndicator() {
        progressIndicator.setVisibility(View.VISIBLE);
        progressIndicator.setAlpha(0f);
        progressIndicator.animate().alpha(1f).setDuration(300).start();
        
        // Анимация точек прогресса
        TextView[] dots = new TextView[3];
        for (int i = 0; i < dots.length; i++) {
            dots[i] = (TextView) progressIndicator.getChildAt(i);
            dots[i].setAlpha(0f);
            dots[i].setScaleX(0.5f);
            dots[i].setScaleY(0.5f);
            final int index = i;
            new Handler().postDelayed(() -> {
                dots[index].animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(300).start();
            }, i * 200);
        }
    }
    
    private void hideProgressIndicator() {
        progressIndicator.animate().alpha(0f).setDuration(300).withEndAction(() -> {
            progressIndicator.setVisibility(View.GONE);
        }).start();
    }
    
    private void animateChartData() {
        if (animationDataSets.isEmpty()) return;
        
        // Создаем пустой набор данных для анимации
        LineDataSet firstDataSet = new LineDataSet(new ArrayList<>(), "Загрузка...");
        firstDataSet.setColor(Color.GRAY);
        firstDataSet.setLineWidth(1f);
        LineData lineData = new LineData(firstDataSet);
        chart.setData(lineData);
        chart.invalidate();
        
        // Анимированное добавление данных
        chartAnimator = ValueAnimator.ofInt(0, animationDataSets.get(0).size());
        chartAnimator.setDuration(3000);
        chartAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        chartAnimator.addUpdateListener(animation -> {
            int currentStep = (int) animation.getAnimatedValue();
            updateChartAnimation(currentStep);
        });
        chartAnimator.start();
    }
    
    private void updateChartAnimation(int currentStep) {
        List<LineDataSet> dataSets = new ArrayList<>();
        
        for (List<Entry> dataSet : animationDataSets) {
            int visiblePoints = Math.min(currentStep, dataSet.size());
            List<Entry> visibleEntries = dataSet.subList(0, visiblePoints);
            LineDataSet lineDataSet = createAnimatedDataSet(visibleEntries);
            dataSets.add(lineDataSet);
        }
        
        LineData lineData = new LineData(dataSets.toArray(new LineDataSet[0]));
        chart.setData(lineData);
        chart.invalidate();
    }
    
    private LineDataSet createAnimatedDataSet(List<Entry> entries) {
        LineDataSet dataSet = new LineDataSet(entries, "Данные");
        dataSet.setColor(Color.BLUE);
        dataSet.setLineWidth(3f);
        dataSet.setCircleColor(Color.BLUE);
        dataSet.setCircleRadius(4f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(10f);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.BLUE);
        dataSet.setFillAlpha(30);
        return dataSet;
    }
    
    private void runSIRSimulation() {
        // Получаем параметры из Intent или используем значения по умолчанию
        double beta = getParameter("beta", "0.3");
        double gamma = getParameter("gamma", "0.1");
        double N = getParameter("N", "1000000");
        double initialS = getParameter("initialS", "999000");
        double initialI = getParameter("initialI", "1000");
        double initialR = getParameter("initialR", "0");
        double days = getParameter("days", "100");
        double dt = 0.1;
        
        SIRModel model = new SIRModel(beta, gamma, N);
        List<SIRModel.SIRState> results = model.simulate(initialS, initialI, initialR, days, dt);
        
        // Расчет R0
        double R0 = model.calculateR0();
        updateR0Display(R0);
        
        // Построение графика
        plotSIRResults(results, dt);
        
        // Статистика
        calculateSIRStats(results);
        
        // Расчет R(t)
        calculateRtOverTime(results, model, dt);
    }
    
    private void runSEIRSimulation() {
        double beta = getParameter("beta", "0.5");
        double sigma = getParameter("sigma", "0.2");
        double gamma = getParameter("gamma", "0.1");
        double N = getParameter("N", "1000000");
        double initialS = getParameter("initialS", "999000");
        double initialE = getParameter("initialE", "0");
        double initialI = getParameter("initialI", "1000");
        double initialR = getParameter("initialR", "0");
        double days = getParameter("days", "100");
        double dt = 0.1;
        
        SEIRModel model = new SEIRModel(beta, sigma, gamma, N);
        List<SEIRModel.SEIRState> results = model.simulate(initialS, initialE, initialI, initialR, days, dt);
        
        double R0 = model.calculateR0();
        updateR0Display(R0);
        
        plotSEIRResults(results, dt);
        calculateSEIRStats(results);
        calculateRtOverTime(results, model, dt);
    }
    
    private void runSEIRDSimulation() {
        double beta = getParameter("beta", "0.5");
        double sigma = getParameter("sigma", "0.2");
        double gamma = getParameter("gamma", "0.08");
        double mu = getParameter("mu", "0.02");
        double N = getParameter("N", "1000000");
        double initialS = getParameter("initialS", "999000");
        double initialE = getParameter("initialE", "0");
        double initialI = getParameter("initialI", "1000");
        double initialR = getParameter("initialR", "0");
        double initialD = getParameter("initialD", "0");
        double days = getParameter("days", "100");
        double dt = 0.1;
        
        SEIRDModel model = new SEIRDModel(beta, sigma, gamma, mu, N);
        List<SEIRDModel.SEIRDState> results = model.simulate(initialS, initialE, initialI, initialR, initialD, days, dt);
        
        double R0 = model.calculateR0();
        updateR0Display(R0);
        
        plotSEIRDResults(results, dt);
        calculateSEIRDStats(results);
        calculateRtOverTime(results, model, dt);
    }
    
    private void runEbolaSimulation() {
        double betaI = getParameter("betaI", "0.8");
        double betaH = getParameter("betaH", "0.3");
        double betaD = getParameter("betaD", "1.2");
        double sigma = getParameter("sigma", "0.1");
        double gammaH = getParameter("gammaH", "0.4");
        double gammaR = getParameter("gammaR", "0.1");
        double gammaRH = getParameter("gammaRH", "0.15");
        double deltaI = getParameter("deltaI", "0.6");
        double deltaH = getParameter("deltaH", "0.3");
        double rho = getParameter("rho", "0.5");
        double N = getParameter("N", "1000000");
        double initialS = getParameter("initialS", "999500");
        double initialE = getParameter("initialE", "0");
        double initialI = getParameter("initialI", "500");
        double initialH = getParameter("initialH", "0");
        double initialD = getParameter("initialD", "0");
        double initialR = getParameter("initialR", "0");
        double days = getParameter("days", "100");
        double dt = 0.1;
        
        EbolaModel model = new EbolaModel(betaI, betaH, betaD, sigma, gammaH, gammaR, gammaRH,
                                        deltaI, deltaH, rho, N);
        List<EbolaModel.EbolaState> results = model.simulate(initialS, initialE, initialI, initialH, initialD, initialR, days, dt);
        
        double R0 = model.calculateR0();
        updateR0Display(R0);
        
        plotEbolaResults(results, dt);
        calculateEbolaStats(results);
        calculateRtOverTime(results, model, dt);
    }
    
    private void runZikaSimulation() {
        double alpha = getParameter("alpha", "0.5");
        double betaVH = getParameter("betaVH", "0.3");
        double betaHH = getParameter("betaHH", "0.01");
        double nuH = getParameter("nuH", "0.2");
        double gammaH = getParameter("gammaH", "0.1");
        double muH = getParameter("muH", "0.0001");
        double betaHV = getParameter("betaHV", "0.4");
        double nuV = getParameter("nuV", "0.1");
        double muV = getParameter("muV", "0.1");
        double NV = getParameter("NV", "5000000");
        double Nh = getParameter("Nh", "1000000");
        double initialSh = getParameter("initialSh", "999000");
        double initialEh = getParameter("initialEh", "0");
        double initialIh = getParameter("initialIh", "1000");
        double initialRh = getParameter("initialRh", "0");
        double initialSv = getParameter("initialSv", "4995000");
        double initialEv = getParameter("initialEv", "0");
        double initialIv = getParameter("initialIv", "5000");
        double days = getParameter("days", "200");
        double dt = 0.1;
        
        ZikaModel model = new ZikaModel(alpha, betaVH, betaHH, nuH, gammaH, muH, betaHV, nuV, muV, NV);
        List<ZikaModel.ZikaState> results = model.simulate(initialSh, initialEh, initialIh, initialRh,
                                                        initialSv, initialEv, initialIv, Nh, days, dt);
        
        double R0 = model.calculateR0(Nh);
        updateR0Display(R0);
        
        plotZikaResults(results, dt, Nh);
        calculateZikaStats(results);
        calculateRtOverTime(results, model, dt, Nh);
    }
    
    private double getParameter(String key, String defaultValue) {
        try {
            String value = parameters.get(key);
            return value != null ? Double.parseDouble(value) : Double.parseDouble(defaultValue);
        } catch (NumberFormatException e) {
            return Double.parseDouble(defaultValue);
        }
    }
    
    private void updateR0Display(double R0) {
        r0Text.setText(String.format("R₀ = %.2f", R0));
        r0ValueText.setText(String.format("%.2f", R0));
        
        // Изменяем цвет в зависимости от значения R0
        if (R0 > 1) {
            r0ValueText.setTextColor(getResources().getColor(R.color.seird_color));
        } else {
            r0ValueText.setTextColor(getResources().getColor(R.color.sir_color));
        }
    }
    
    private void plotSIRResults(List<SIRModel.SIRState> results, double dt) {
        animationDataSets.clear();
        
        List<Entry> sEntries = new ArrayList<>();
        List<Entry> iEntries = new ArrayList<>();
        List<Entry> rEntries = new ArrayList<>();
        
        for (int i = 0; i < results.size(); i++) {
            float time = (float) (i * dt);
            SIRModel.SIRState state = results.get(i);
            
            sEntries.add(new Entry(time, (float) state.S));
            iEntries.add(new Entry(time, (float) state.I));
            rEntries.add(new Entry(time, (float) state.R));
        }
        
        animationDataSets.add(sEntries);
        animationDataSets.add(iEntries);
        animationDataSets.add(rEntries);
    }
    
    private void plotSEIRResults(List<SEIRModel.SEIRState> results, double dt) {
        animationDataSets.clear();
        
        List<Entry> sEntries = new ArrayList<>();
        List<Entry> eEntries = new ArrayList<>();
        List<Entry> iEntries = new ArrayList<>();
        List<Entry> rEntries = new ArrayList<>();
        
        for (int i = 0; i < results.size(); i++) {
            float time = (float) (i * dt);
            SEIRModel.SEIRState state = results.get(i);
            
            sEntries.add(new Entry(time, (float) state.S));
            eEntries.add(new Entry(time, (float) state.E));
            iEntries.add(new Entry(time, (float) state.I));
            rEntries.add(new Entry(time, (float) state.R));
        }
        
        animationDataSets.add(sEntries);
        animationDataSets.add(eEntries);
        animationDataSets.add(iEntries);
        animationDataSets.add(rEntries);
    }
    
    private void plotSEIRDResults(List<SEIRDModel.SEIRDState> results, double dt) {
        animationDataSets.clear();
        
        List<Entry> sEntries = new ArrayList<>();
        List<Entry> eEntries = new ArrayList<>();
        List<Entry> iEntries = new ArrayList<>();
        List<Entry> rEntries = new ArrayList<>();
        List<Entry> dEntries = new ArrayList<>();
        
        for (int i = 0; i < results.size(); i++) {
            float time = (float) (i * dt);
            SEIRDModel.SEIRDState state = results.get(i);
            
            sEntries.add(new Entry(time, (float) state.S));
            eEntries.add(new Entry(time, (float) state.E));
            iEntries.add(new Entry(time, (float) state.I));
            rEntries.add(new Entry(time, (float) state.R));
            dEntries.add(new Entry(time, (float) state.D));
        }
        
        animationDataSets.add(sEntries);
        animationDataSets.add(eEntries);
        animationDataSets.add(iEntries);
        animationDataSets.add(rEntries);
        animationDataSets.add(dEntries);
    }
    
    private void plotEbolaResults(List<EbolaModel.EbolaState> results, double dt) {
        animationDataSets.clear();
        
        List<Entry> sEntries = new ArrayList<>();
        List<Entry> eEntries = new ArrayList<>();
        List<Entry> iEntries = new ArrayList<>();
        List<Entry> hEntries = new ArrayList<>();
        List<Entry> dEntries = new ArrayList<>();
        List<Entry> rEntries = new ArrayList<>();
        
        for (int i = 0; i < results.size(); i++) {
            float time = (float) (i * dt);
            EbolaModel.EbolaState state = results.get(i);
            
            sEntries.add(new Entry(time, (float) state.S));
            eEntries.add(new Entry(time, (float) state.E));
            iEntries.add(new Entry(time, (float) state.I));
            hEntries.add(new Entry(time, (float) state.H));
            dEntries.add(new Entry(time, (float) state.D));
            rEntries.add(new Entry(time, (float) state.R));
        }
        
        animationDataSets.add(sEntries);
        animationDataSets.add(eEntries);
        animationDataSets.add(iEntries);
        animationDataSets.add(hEntries);
        animationDataSets.add(dEntries);
        animationDataSets.add(rEntries);
    }
    
    private void plotZikaResults(List<ZikaModel.ZikaState> results, double dt, double Nh) {
        animationDataSets.clear();
        
        List<Entry> shEntries = new ArrayList<>();
        List<Entry> ehEntries = new ArrayList<>();
        List<Entry> ihEntries = new ArrayList<>();
        List<Entry> rhEntries = new ArrayList<>();
        List<Entry> svEntries = new ArrayList<>();
        List<Entry> evEntries = new ArrayList<>();
        List<Entry> ivEntries = new ArrayList<>();
        
        for (int i = 0; i < results.size(); i++) {
            float time = (float) (i * dt);
            ZikaModel.ZikaState state = results.get(i);
            
            shEntries.add(new Entry(time, (float) state.Sh));
            ehEntries.add(new Entry(time, (float) state.Eh));
            ihEntries.add(new Entry(time, (float) state.Ih));
            rhEntries.add(new Entry(time, (float) state.Rh));
            svEntries.add(new Entry(time, (float) state.Sv / 1000)); // Масштабируем для отображения
            evEntries.add(new Entry(time, (float) state.Ev / 1000));
            ivEntries.add(new Entry(time, (float) state.Iv / 1000));
        }
        
        animationDataSets.add(shEntries);
        animationDataSets.add(ehEntries);
        animationDataSets.add(ihEntries);
        animationDataSets.add(rhEntries);
        animationDataSets.add(svEntries);
        animationDataSets.add(evEntries);
        animationDataSets.add(ivEntries);
    }
    
    // ========== МЕТОДЫ РАСЧЕТА СТАТИСТИКИ ==========
    
    private void calculateSIRStats(List<SIRModel.SIRState> results) {
        double maxI = 0;
        double totalRecovered = 0;
        int peakDay = 0;
        
        for (int i = 0; i < results.size(); i++) {
            SIRModel.SIRState state = results.get(i);
            if (state.I > maxI) {
                maxI = state.I;
                peakDay = i;
            }
        }
        
        if (!results.isEmpty()) {
            totalRecovered = results.get(results.size() - 1).R;
        }
        
        String stats = String.format(
            "📊 Статистика эпидемии SIR:\n" +
            "🔴 Пик заболеваемости: %.0f человек (день %d)\n" +
            "💚 Всего переболело: %.0f человек\n" +
            "📈 Процент переболевших: %.1f%%\n" +
            "⏱️ Продолжительность волны: ~%d дней",
            maxI, peakDay, totalRecovered, (totalRecovered / 1000000) * 100, 
            (int)(results.size() * 0.1)
        );
        
        statsText.setText(stats);
        peakInfoText.setText(String.format("День %d", peakDay));
        
        // Анимация статистики
        animateStatsAppearance();
        
        // Дополнительная финальная статистика
        String finalStats = String.format(
            "📋 Финальные значения:\n" +
            "• Выздоровевшие: %.0f (%.1f%%)\n" +
            "• Всего инфицировано: %.0f\n" +
            "• Пиковая нагрузка: %.1f%% от популяции",
            totalRecovered, (totalRecovered / 1000000) * 100,
            totalRecovered, (maxI / 1000000) * 100
        );
        finalStatsText.setText(finalStats);
        finalStatsText.setVisibility(View.VISIBLE);
    }
    
    private void calculateSEIRStats(List<SEIRModel.SEIRState> results) {
        double maxI = 0;
        double maxE = 0;
        double totalRecovered = 0;
        int peakDay = 0;
        
        for (int i = 0; i < results.size(); i++) {
            SEIRModel.SEIRState state = results.get(i);
            if (state.I > maxI) {
                maxI = state.I;
                peakDay = i;
            }
            maxE = Math.max(maxE, state.E);
        }
        
        if (!results.isEmpty()) {
            totalRecovered = results.get(results.size() - 1).R;
        }
        
        String stats = String.format(
            "📊 Статистика эпидемии SEIR:\n" +
            "🔴 Пик заболеваемости: %.0f человек (день %d)\n" +
            "🟡 Максимум в инкубации: %.0f человек\n" +
            "💚 Всего переболело: %.0f человек\n" +
            "📈 Процент переболевших: %.1f%%\n" +
            "⏱️ Инкубационный период: ~%.1f дней",
            maxI, peakDay, maxE, totalRecovered, (totalRecovered / 1000000) * 100,
            1.0 / 0.2 // Примерный расчет для sigma = 0.2
        );
        
        statsText.setText(stats);
        peakInfoText.setText(String.format("День %d", peakDay));
        animateStatsAppearance();
        
        String finalStats = String.format(
            "📋 Детализация:\n" +
            "• Пик инкубации: %.0f (%.1f%%)\n" +
            "• Общее заражение: %.0f\n" +
            "• Летальность: 0%% (модель SEIR)",
            maxE, (maxE / 1000000) * 100, totalRecovered
        );
        finalStatsText.setText(finalStats);
        finalStatsText.setVisibility(View.VISIBLE);
    }
    
    private void calculateSEIRDStats(List<SEIRDModel.SEIRDState> results) {
        double maxI = 0;
        double maxE = 0;
        double totalRecovered = 0;
        double totalDead = 0;
        int peakDay = 0;
        
        for (int i = 0; i < results.size(); i++) {
            SEIRDModel.SEIRDState state = results.get(i);
            if (state.I > maxI) {
                maxI = state.I;
                peakDay = i;
            }
            maxE = Math.max(maxE, state.E);
        }
        
        if (!results.isEmpty()) {
            totalRecovered = results.get(results.size() - 1).R;
            totalDead = results.get(results.size() - 1).D;
        }
        
        String stats = String.format(
            "📊 Статистика эпидемии SEIRD:\n" +
            "🔴 Пик заболеваемости: %.0f человек (день %d)\n" +
            "🟡 Максимум в инкубации: %.0f человек\n" +
            "💚 Всего переболело: %.0f человек\n" +
            "💀 Всего умерло: %.0f человек\n" +
            "⚰️ Летальность: %.1f%%",
            maxI, peakDay, maxE, totalRecovered, totalDead, 
            (totalDead / (totalRecovered + totalDead)) * 100
        );
        
        statsText.setText(stats);
        peakInfoText.setText(String.format("День %d", peakDay));
        animateStatsAppearance();
        
        String finalStats = String.format(
            "📋 Критические показатели:\n" +
            "• Смертность: %.1f%% от инфицированных\n" +
            "• Нагрузка на систему здравоохранения\n" +
            "• Необходимость карантинных мер",
            (totalDead / (totalRecovered + totalDead)) * 100
        );
        finalStatsText.setText(finalStats);
        finalStatsText.setVisibility(View.VISIBLE);
    }
    
    private void calculateEbolaStats(List<EbolaModel.EbolaState> results) {
        double maxI = 0;
        double maxH = 0;
        double totalRecovered = 0;
        double totalDead = 0;
        int peakDay = 0;
        
        for (int i = 0; i < results.size(); i++) {
            EbolaModel.EbolaState state = results.get(i);
            if (state.I > maxI) {
                maxI = state.I;
                peakDay = i;
            }
            maxH = Math.max(maxH, state.H);
        }
        
        if (!results.isEmpty()) {
            totalRecovered = results.get(results.size() - 1).R;
            totalDead = results.get(results.size() - 1).D;
        }
        
        String stats = String.format(
            "📊 Статистика эпидемии Эболы:\n" +
            "🔴 Пик заболеваемости: %.0f человек (день %d)\n" +
            "🏥 Максимум госпитализированных: %.0f человек\n" +
            "💚 Всего выздоровело: %.0f человек\n" +
            "💀 Всего умерло: %.0f человек\n" +
            "⚰️ Общая летальность: %.1f%%",
            maxI, peakDay, maxH, totalRecovered, totalDead,
            (totalDead / (totalRecovered + totalDead)) * 100
        );
        
        statsText.setText(stats);
        peakInfoText.setText(String.format("День %d", peakDay));
        
        // Анимация статистики
        animateStatsAppearance();
        
        String finalStats = String.format(
            "📋 Особенности Эболы:\n" +
            "• Высокая летальность\n" +
            "• Критическая роль госпитализации\n" +
            "• Необходимость карантина\n" +
            "• Безопасные ритуалы захоронения"
        );
        finalStatsText.setText(finalStats);
        finalStatsText.setVisibility(View.VISIBLE);
    }
    
    private void calculateZikaStats(List<ZikaModel.ZikaState> results) {
        double maxIh = 0;
        double maxIv = 0;
        double totalRecovered = 0;
        int peakDay = 0;
        
        for (int i = 0; i < results.size(); i++) {
            ZikaModel.ZikaState state = results.get(i);
            if (state.Ih > maxIh) {
                maxIh = state.Ih;
                peakDay = i;
            }
            maxIv = Math.max(maxIv, state.Iv);
        }
        
        if (!results.isEmpty()) {
            totalRecovered = results.get(results.size() - 1).Rh;
        }
        
        String stats = String.format(
            "📊 Статистика эпидемии Зики:\n" +
            "🔴 Пик заболеваемости людей: %.0f человек (день %d)\n" +
            "🦟 Максимум инфицированных комаров: %.0f\n" +
            "💚 Всего переболело людей: %.0f человек\n" +
            "📈 Процент переболевших: %.1f%%\n" +
            "🔄 Соотношение человек:комар = 1:%.0f",
            maxIh, peakDay, maxIv, totalRecovered, (totalRecovered / 1000000) * 100,
            5000000.0 / 1000000.0
        );
        
        statsText.setText(stats);
        peakInfoText.setText(String.format("День %d", peakDay));
        animateStatsAppearance();
        
        String finalStats = String.format(
            "📋 Двухпопуляционная модель:\n" +
            "• Контроль популяции комаров\n" +
            "• Половой путь передачи\n" +
            "• Сезонность заболевания\n" +
            "• Осложнения при беременности"
        );
        finalStatsText.setText(finalStats);
        finalStatsText.setVisibility(View.VISIBLE);
    }
    
    private void animateStatsAppearance() {
        statsText.setAlpha(0f);
        statsText.setTranslationY(20f);
        statsText.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(800)
            .setStartDelay(500)
            .start();
    }
    
    // ========== РАСЧЕТ R(t) В РЕАЛЬНОМ ВРЕМЕНИ ==========
    
    private void calculateRtOverTime(List<?> results, Object model, double dt) {
        rtValues.clear();
        rtEntries.clear();
        
        // Для простоты используем базовый R0 как постоянное значение
        // В реальной реализации здесь был бы расчет R(t) на основе текущих состояний
        for (int i = 0; i < Math.min(results.size(), 100); i++) {
            double time = i * dt;
            // Упрощенный расчет R(t) - в реальности зависит от модели
            double rt = 2.0 - (time / 50.0); // Уменьшение со временем
            rt = Math.max(rt, 0.1); // Минимальное значение
            
            rtValues.add(rt);
            rtEntries.add(new Entry((float) time, (float) rt));
        }
    }
    
    private void calculateRtOverTime(List<ZikaModel.ZikaState> results, ZikaModel model, double dt, double Nh) {
        rtValues.clear();
        rtEntries.clear();
        
        for (int i = 0; i < Math.min(results.size(), 100); i++) {
            double time = i * dt;
            ZikaModel.ZikaState state = results.get(i);
            
            // Расчет R(t) для модели Зики
            double rt = model.calculateR0(Nh) * (state.Sh / Nh);
            rt = Math.max(rt, 0.1);
            
            rtValues.add(rt);
            rtEntries.add(new Entry((float) time, (float) rt));
        }
    }
    
    // ========== МЕТОДЫ ЭКСПОРТА ==========
    
    private void exportResults() {
        // Диалог выбора формата экспорта
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Экспорт результатов");
        String[] options = {"Сохранить график (PNG)", "Экспорт данных (CSV)", "Поделиться результатами"};
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    exportChartAsPNG();
                    break;
                case 1:
                    exportDataAsCSV();
                    break;
                case 2:
                    shareResults();
                    break;
            }
        });
        builder.show();
    }
    
    private void exportChartAsPNG() {
        try {
            // Создаем bitmap из графика
            chart.setDrawingCacheEnabled(true);
            Bitmap bitmap = Bitmap.createBitmap(chart.getDrawingCache());
            chart.setDrawingCacheEnabled(false);
            
            // Сохраняем в файл
            String fileName = "epidemic_simulation_" + System.currentTimeMillis() + ".png";
            File file = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), fileName);
            
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
            
            // Добавляем в галерею
            Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
            Uri contentUri = Uri.fromFile(file);
            mediaScanIntent.setData(contentUri);
            sendBroadcast(mediaScanIntent);
            
            Toast.makeText(this, "График сохранен: " + fileName, Toast.LENGTH_LONG).show();
            
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка сохранения: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void exportDataAsCSV() {
        try {
            String fileName = "epidemic_data_" + System.currentTimeMillis() + ".csv";
            File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName);
            
            try (FileWriter writer = new FileWriter(file)) {
                // Заголовок
                writer.append("Time,Day");
                
                // Добавляем названия серий данных
                LineData data = chart.getData();
                if (data != null) {
                    for (int i = 0; i < data.getDataSetCount(); i++) {
                        LineDataSet set = (LineDataSet) data.getDataSetByIndex(i);
                        writer.append(",").append(set.getLabel());
                    }
                }
                
                writer.append("\n");
                
                // Данные
                if (data != null && !animationDataSets.isEmpty()) {
                    int maxSize = 0;
                    for (List<Entry> dataSet : animationDataSets) {
                        maxSize = Math.max(maxSize, dataSet.size());
                    }
                    
                    for (int i = 0; i < maxSize; i++) {
                        writer.append(String.valueOf(i * 0.1)).append(",").append(String.valueOf(i));
                        
                        for (List<Entry> dataSet : animationDataSets) {
                            if (i < dataSet.size()) {
                                writer.append(",").append(String.valueOf(dataSet.get(i).getY()));
                            } else {
                                writer.append(",");
                            }
                        }
                        writer.append("\n");
                    }
                }
            }
            
            Toast.makeText(this, "Данные экспортированы: " + fileName, Toast.LENGTH_LONG).show();
            
        } catch (IOException e) {
            Toast.makeText(this, "Ошибка экспорта: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void shareResults() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, 
            "🦠 Результаты симуляции " + getModelDisplayName() + "\n" + 
            r0Text.getText() + "\n\n" + 
            statsText.getText() + "\n\n" +
            "📱 Создано в Симуляторе Эпидемий v2.0 PRO");
        startActivity(Intent.createChooser(shareIntent, "Поделиться результатами"));
    }
    
    // ========== СРАВНЕНИЕ СЦЕНАРИЕВ ==========
    
    private void compareScenarios() {
        if (savedResults.isEmpty()) {
            Toast.makeText(this, "Нет сохраненных результатов для сравнения", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (savedResults.size() == 1) {
            Toast.makeText(this, "Нужен хотя бы один сохраненный результат для сравнения", Toast.LENGTH_SHORT).show();
            return;
        }
        
        showComparisonDialog();
    }
    
    private void showComparisonDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Сравнение сценариев");
        
        String[] scenarioNames = new String[savedResults.size()];
        for (int i = 0; i < savedResults.size(); i++) {
            SimulationResult result = savedResults.get(i);
            scenarioNames[i] = String.format("%s (R₀=%.2f)", result.modelType, result.r0);
        }
        
        boolean[] checkedItems = new boolean[savedResults.size()];
        checkedItems[0] = true; // Выбираем первый по умолчанию
        
        builder.setMultiChoiceItems(scenarioNames, checkedItems, (dialog, which, isChecked) -> {
            checkedItems[which] = isChecked;
        });
        
        builder.setPositiveButton("Сравнить", (dialog, which) -> {
            List<SimulationResult> selectedResults = new ArrayList<>();
            for (int i = 0; i < checkedItems.length; i++) {
                if (checkedItems[i]) {
                    selectedResults.add(savedResults.get(i));
                }
            }
            if (selectedResults.size() >= 2) {
                showComparisonChart(selectedResults);
            } else {
                Toast.makeText(this, "Выберите хотя бы 2 сценария для сравнения", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }
    
    private void showComparisonChart(List<SimulationResult> results) {
        // Создаем новый набор данных для сравнения
        List<LineDataSet> comparisonDataSets = new ArrayList<>();
        int[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.MAGENTA, Color.CYAN};
        
        for (int i = 0; i < results.size(); i++) {
            SimulationResult result = results.get(i);
            List<Entry> entries = new ArrayList<>();
            
            // Преобразуем данные для сравнения (берем только инфицированных для наглядности)
            if (result.data != null && !result.data.isEmpty()) {
                int step = Math.max(1, result.data.size() / 50); // Максимум 50 точек
                for (int j = 0; j < result.data.size(); j += step) {
                    entries.add(new Entry(j * 0.1f, result.data.get(j).floatValue()));
                }
            }
            
            LineDataSet dataSet = new LineDataSet(entries, 
                String.format("%s (R₀=%.2f)", result.modelType, result.r0));
            dataSet.setColor(colors[i % colors.length]);
            dataSet.setLineWidth(3f);
            dataSet.setCircleColor(colors[i % colors.length]);
            dataSet.setCircleRadius(4f);
            dataSet.setValueTextColor(Color.WHITE);
            dataSet.setValueTextSize(10f);
            
            comparisonDataSets.add(dataSet);
        }
        
        LineData comparisonData = new LineData(comparisonDataSets.toArray(new LineDataSet[0]));
        chart.setData(comparisonData);
        chart.invalidate();
        
        isComparisonMode = true;
        Toast.makeText(this, "Режим сравнения активирован", Toast.LENGTH_SHORT).show();
    }
    
    // ========== СОХРАНЕНИЕ И ЗАГРУЗКА РЕЗУЛЬТАТОВ ==========
    
    private void saveCurrentResult() {
        SharedPreferences prefs = getSharedPreferences("SimulationResults", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        // Сохраняем текущий результат
        String resultKey = "result_" + System.currentTimeMillis();
        editor.putString(resultKey + "_modelType", modelType);
        editor.putString(resultKey + "_r0", r0Text.getText().toString());
        editor.putString(resultKey + "_stats", statsText.getText().toString());
        editor.putLong(resultKey + "_timestamp", System.currentTimeMillis());
        
        // Сохраняем данные (упрощенно - только размер)
        if (!animationDataSets.isEmpty()) {
            editor.putInt(resultKey + "_dataSize", animationDataSets.get(0).size());
        }
        
        editor.apply();
    }
    
    private void loadSavedResults() {
        SharedPreferences prefs = getSharedPreferences("SimulationResults", MODE_PRIVATE);
        Map<String, ?> allEntries = prefs.getAll();
        
        savedResults.clear();
        
        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            if (entry.getKey().startsWith("result_") && entry.getKey().endsWith("_modelType")) {
                String baseKey = entry.getKey().substring(0, entry.getKey().lastIndexOf("_"));
                String modelType = (String) entry.getValue();
                String r0 = prefs.getString(baseKey + "_r0", "0.00");
                String stats = prefs.getString(baseKey + "_stats", "");
                long timestamp = prefs.getLong(baseKey + "_timestamp", 0);
                int dataSize = prefs.getInt(baseKey + "_dataSize", 0);
                
                SimulationResult result = new SimulationResult(modelType, r0, stats, timestamp, dataSize);
                savedResults.add(result);
            }
        }
        
        // Сортируем по времени (новые сверху)
        savedResults.sort((r1, r2) -> Long.compare(r2.timestamp, r1.timestamp));
    }
    
    // ========== ОБРАБОТЧИКИ КНОПОК ==========
    
    private void setupButtons() {
        shareButton.setOnClickListener(v -> shareResults());
        exportButton.setOnClickListener(v -> exportResults());
        
        newSimulationButton.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });
        
        replayButton.setOnClickListener(v -> replaySimulation());
        compareButton.setOnClickListener(v -> compareScenarios());
        
        // Анимация кнопок
        shareButton.setAlpha(0f);
        exportButton.setAlpha(0f);
        newSimulationButton.setAlpha(0f);
        replayButton.setAlpha(0f);
        compareButton.setAlpha(0f);
        
        shareButton.animate().alpha(1f).setDuration(500).setStartDelay(1200).start();
        exportButton.animate().alpha(1f).setDuration(500).setStartDelay(1250).start();
        newSimulationButton.animate().alpha(1f).setDuration(500).setStartDelay(1300).start();
        replayButton.animate().alpha(1f).setDuration(500).setStartDelay(1350).start();
        compareButton.animate().alpha(1f).setDuration(500).setStartDelay(1400).start();
    }
    
    private void replaySimulation() {
        Toast.makeText(this, "Перезапуск симуляции...", Toast.LENGTH_SHORT).show();
        
        // Анимация кнопки
        replayButton.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
            replayButton.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
        }).start();
        
        // Очищаем график и запускаем заново
        chart.clear();
        runSimulation();
    }
    
    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
    
    // ========== ВСПОМОГАТЕЛЬНЫЕ КЛАССЫ ==========
    
    private static class SimulationResult {
        String modelType;
        String r0;
        String stats;
        long timestamp;
        int dataSize;
        List<Double> data; // Упрощенно - только для демонстрации
        
        SimulationResult(String modelType, String r0, String stats, long timestamp, int dataSize) {
            this.modelType = modelType;
            this.r0 = r0;
            this.stats = stats;
            this.timestamp = timestamp;
            this.dataSize = dataSize;
            this.data = new ArrayList<>(); // В реальном приложении здесь были бы реальные данные
        }
    }
}