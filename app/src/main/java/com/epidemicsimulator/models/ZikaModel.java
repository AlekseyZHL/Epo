package com.epidemicsimulator.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Модель для вируса Зика
 * Двухпопуляционная модель с людьми и комарами-переносчиками
 */
public class ZikaModel {
    // Параметры для человеческой популяции
    private double alpha; // частота укусов комаров
    private double betaVH; // коэффициент передачи от комара к человеку
    private double betaHH; // коэффициент передачи от человека к человеку (половой путь)
    private double nuH; // скорость перехода от E к I у людей
    private double gammaH; // коэффициент выздоровления людей
    private double muH; // естественная смертность людей (мала)
    
    // Параметры для популяции комаров
    private double betaHV; // коэффициент передачи от человека к комару
    private double nuV; // скорость внешнего инкубационного периода в векторе
    private double muV; // естественная смертность комаров
    private double NV; // численность популяции комаров
    
    public ZikaModel(double alpha, double betaVH, double betaHH, double nuH, double gammaH,
                    double muH, double betaHV, double nuV, double muV, double NV) {
        this.alpha = alpha;
        this.betaVH = betaVH;
        this.betaHH = betaHH;
        this.nuH = nuH;
        this.gammaH = gammaH;
        this.muH = muH;
        this.betaHV = betaHV;
        this.nuV = nuV;
        this.muV = muV;
        this.NV = NV;
    }
    
    /**
     * Состояние системы для вируса Зика
     */
    public static class ZikaState {
        // Человеческая популяция
        public double Sh, Eh, Ih, Rh;
        // Популяция комаров
        public double Sv, Ev, Iv;
        
        public ZikaState(double Sh, double Eh, double Ih, double Rh, 
                        double Sv, double Ev, double Iv) {
            this.Sh = Sh;
            this.Eh = Eh;
            this.Ih = Ih;
            this.Rh = Rh;
            this.Sv = Sv;
            this.Ev = Ev;
            this.Iv = Iv;
        }
    }
    
    /**
     * Производные для системы уравнений вируса Зика
     */
    public ZikaState derivatives(ZikaState state, double Nh) {
        // Сила заражения от комаров к людям
        double lambdaVH = alpha * betaVH * state.Iv / Nh;
        // Сила заражения от людей к людям (половой путь)
        double lambdaHH = betaHH * state.Ih / Nh;
        // Сила заражения от людей к комарам
        double lambdaHV = alpha * betaHV * state.Ih / Nh;
        
        // Производные для человеческой популяции
        double dShdt = -lambdaVH * state.Sh - lambdaHH * state.Sh;
        double dEhdt = lambdaVH * state.Sh + lambdaHH * state.Sh - nuH * state.Eh;
        double dIhdt = nuH * state.Eh - gammaH * state.Ih;
        double dRhdt = gammaH * state.Ih;
        
        // Производные для популяции комаров
        double dSvdt = muV * NV - lambdaHV * state.Sv - muV * state.Sv;
        double dEvdt = lambdaHV * state.Sv - (nuV + muV) * state.Ev;
        double dIvdt = nuV * state.Ev - muV * state.Iv;
        
        return new ZikaState(dShdt, dEhdt, dIhdt, dRhdt, dSvdt, dEvdt, dIvdt);
    }
    
    /**
     * Расчет базового репродуктивного числа R0 для вируса Зика
     */
    public double calculateR0(double Nh) {
        // R0 = sqrt((alpha^2 * betaVH * betaHV * NV * T_h * T_v) / (gammaH * muV * Nh))
        // где T_h и T_v - продолжительность инфекционного периода у людей и комаров
        double Th = 1.0 / gammaH; // продолжительность инфекционного периода у людей
        double Tv = 1.0 / muV; // продолжительность жизни комара
        
        return Math.sqrt((alpha * alpha * betaVH * betaHV * NV * Th * Tv) / (gammaH * muV * Nh));
    }
    
    /**
     * Метод Рунге-Кутты 4-го порядка для модели Зика
     */
    public List<ZikaState> simulate(double initialSh, double initialEh, double initialIh, double initialRh,
                                  double initialSv, double initialEv, double initialIv,
                                  double Nh, double days, double dt) {
        List<ZikaState> results = new ArrayList<>();
        ZikaState current = new ZikaState(initialSh, initialEh, initialIh, initialRh,
                                        initialSv, initialEv, initialIv);
        results.add(new ZikaState(current.Sh, current.Eh, current.Ih, current.Rh,
                                current.Sv, current.Ev, current.Iv));
        
        int steps = (int) (days / dt);
        
        for (int i = 0; i < steps; i++) {
            // k1
            ZikaState k1 = derivatives(current, Nh);
            
            // k2
            ZikaState temp = new ZikaState(
                current.Sh + k1.Sh * dt / 2,
                current.Eh + k1.Eh * dt / 2,
                current.Ih + k1.Ih * dt / 2,
                current.Rh + k1.Rh * dt / 2,
                current.Sv + k1.Sv * dt / 2,
                current.Ev + k1.Ev * dt / 2,
                current.Iv + k1.Iv * dt / 2
            );
            ZikaState k2 = derivatives(temp, Nh);
            
            // k3
            temp = new ZikaState(
                current.Sh + k2.Sh * dt / 2,
                current.Eh + k2.Eh * dt / 2,
                current.Ih + k2.Ih * dt / 2,
                current.Rh + k2.Rh * dt / 2,
                current.Sv + k2.Sv * dt / 2,
                current.Ev + k2.Ev * dt / 2,
                current.Iv + k2.Iv * dt / 2
            );
            ZikaState k3 = derivatives(temp, Nh);
            
            // k4
            temp = new ZikaState(
                current.Sh + k3.Sh * dt,
                current.Eh + k3.Eh * dt,
                current.Ih + k3.Ih * dt,
                current.Rh + k3.Rh * dt,
                current.Sv + k3.Sv * dt,
                current.Ev + k3.Ev * dt,
                current.Iv + k3.Iv * dt
            );
            ZikaState k4 = derivatives(temp, Nh);
            
            // Обновление состояния
            current.Sh += dt * (k1.Sh + 2 * k2.Sh + 2 * k3.Sh + k4.Sh) / 6;
            current.Eh += dt * (k1.Eh + 2 * k2.Eh + 2 * k3.Eh + k4.Eh) / 6;
            current.Ih += dt * (k1.Ih + 2 * k2.Ih + 2 * k3.Ih + k4.Ih) / 6;
            current.Rh += dt * (k1.Rh + 2 * k2.Rh + 2 * k3.Rh + k4.Rh) / 6;
            current.Sv += dt * (k1.Sv + 2 * k2.Sv + 2 * k3.Sv + k4.Sv) / 6;
            current.Ev += dt * (k1.Ev + 2 * k2.Ev + 2 * k3.Ev + k4.Ev) / 6;
            current.Iv += dt * (k1.Iv + 2 * k2.Iv + 2 * k3.Iv + k4.Iv) / 6;
            
            results.add(new ZikaState(current.Sh, current.Eh, current.Ih, current.Rh,
                                    current.Sv, current.Ev, current.Iv));
        }
        
        return results;
    }
}