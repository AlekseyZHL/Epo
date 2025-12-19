package com.epidemicsimulator.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Модель SEIRHD для лихорадки Эбола
 * Учитывает госпитализацию и смертность с заразными умершими
 */
public class EbolaModel {
    private double betaI; // коэффициент передачи от инфицированных
    private double betaH; // коэффициент передачи от госпитализированных
    private double betaD; // коэффициент передачи от умерших
    private double sigma; // величина, обратная инкубационному периоду
    private double gammaH; // коэффициент госпитализации
    private double gammaR; // коэффициент выздоровления
    private double gammaRH; // коэффициент выздоровления в больнице
    private double deltaI; // коэффициент смертности вне больницы
    private double deltaH; // коэффициент смертности в больнице
    private double rho; // скорость безопасного захоронения
    private double N; // общая численность популяции
    
    public EbolaModel(double betaI, double betaH, double betaD, double sigma,
                     double gammaH, double gammaR, double gammaRH,
                     double deltaI, double deltaH, double rho, double N) {
        this.betaI = betaI;
        this.betaH = betaH;
        this.betaD = betaD;
        this.sigma = sigma;
        this.gammaH = gammaH;
        this.gammaR = gammaR;
        this.gammaRH = gammaRH;
        this.deltaI = deltaI;
        this.deltaH = deltaH;
        this.rho = rho;
        this.N = N;
    }
    
    /**
     * Расчет базового репродуктивного числа R0 для модели Эболы
     */
    public double calculateR0() {
        // R0 = (betaI + betaH * theta + betaD * delta) / (gamma + delta)
        // где theta - доля госпитализированных, delta - летальность
        double theta = gammaH / (gammaH + gammaR + deltaI); // доля госпитализированных
        double delta = (deltaI + deltaH * theta) / (gammaH + gammaR + deltaI); // общая летальность
        
        return (betaI + betaH * theta + betaD * delta) / (gammaH + gammaR + deltaI);
    }
    
    /**
     * Состояние системы SEIRHD для Эболы
     */
    public static class EbolaState {
        public double S, E, I, H, D, R;
        
        public EbolaState(double S, double E, double I, double H, double D, double R) {
            this.S = S;
            this.E = E;
            this.I = I;
            this.H = H;
            this.D = D;
            this.R = R;
        }
    }
    
    /**
     * Производные для системы уравнений Эболы
     */
    public EbolaState derivatives(EbolaState state) {
        // Скорость заражения от всех источников
        double infectionForce = (betaI * state.I + betaH * state.H + betaD * state.D) / N;
        
        double dSdt = -state.S * infectionForce;
        double dEdt = state.S * infectionForce - sigma * state.E;
        double dIdt = sigma * state.E - (gammaH + gammaR + deltaI) * state.I;
        double dHdt = gammaH * state.I - (gammaRH + deltaH) * state.H;
        double dDdt = deltaI * state.I + deltaH * state.H - rho * state.D;
        double dRdt = gammaR * state.I + gammaRH * state.H;
        
        return new EbolaState(dSdt, dEdt, dIdt, dHdt, dDdt, dRdt);
    }
    
    /**
     * Метод Рунге-Кутты 4-го порядка для модели Эболы
     */
    public List<EbolaState> simulate(double initialS, double initialE, double initialI,
                                   double initialH, double initialD, double initialR,
                                   double days, double dt) {
        List<EbolaState> results = new ArrayList<>();
        EbolaState current = new EbolaState(initialS, initialE, initialI, initialH, initialD, initialR);
        results.add(new EbolaState(current.S, current.E, current.I, current.H, current.D, current.R));
        
        int steps = (int) (days / dt);
        
        for (int i = 0; i < steps; i++) {
            // k1
            EbolaState k1 = derivatives(current);
            
            // k2
            EbolaState temp = new EbolaState(
                current.S + k1.S * dt / 2,
                current.E + k1.E * dt / 2,
                current.I + k1.I * dt / 2,
                current.H + k1.H * dt / 2,
                current.D + k1.D * dt / 2,
                current.R + k1.R * dt / 2
            );
            EbolaState k2 = derivatives(temp);
            
            // k3
            temp = new EbolaState(
                current.S + k2.S * dt / 2,
                current.E + k2.E * dt / 2,
                current.I + k2.I * dt / 2,
                current.H + k2.H * dt / 2,
                current.D + k2.D * dt / 2,
                current.R + k2.R * dt / 2
            );
            EbolaState k3 = derivatives(temp);
            
            // k4
            temp = new EbolaState(
                current.S + k3.S * dt,
                current.E + k3.E * dt,
                current.I + k3.I * dt,
                current.H + k3.H * dt,
                current.D + k3.D * dt,
                current.R + k3.R * dt
            );
            EbolaState k4 = derivatives(temp);
            
            // Обновление состояния
            current.S += dt * (k1.S + 2 * k2.S + 2 * k3.S + k4.S) / 6;
            current.E += dt * (k1.E + 2 * k2.E + 2 * k3.E + k4.E) / 6;
            current.I += dt * (k1.I + 2 * k2.I + 2 * k3.I + k4.I) / 6;
            current.H += dt * (k1.H + 2 * k2.H + 2 * k3.H + k4.H) / 6;
            current.D += dt * (k1.D + 2 * k2.D + 2 * k3.D + k4.D) / 6;
            current.R += dt * (k1.R + 2 * k2.R + 2 * k3.R + k4.R) / 6;
            
            results.add(new EbolaState(current.S, current.E, current.I, current.H, current.D, current.R));
        }
        
        return results;
    }
}