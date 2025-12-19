package com.epidemicsimulator.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Модель SEIRD (Susceptible-Exposed-Infected-Recovered-Deceased)
 * Для инфекций с латентным периодом и летальностью
 */
public class SEIRDModel {
    private double beta; // коэффициент передачи
    private double sigma; // величина, обратная среднему инкубационному периоду
    private double gamma; // коэффициент выздоровления
    private double mu; // коэффициент смертности, индуцированной заболеванием
    private double N; // общая численность популяции
    
    public SEIRDModel(double beta, double sigma, double gamma, double mu, double N) {
        this.beta = beta;
        this.sigma = sigma;
        this.gamma = gamma;
        this.mu = mu;
        this.N = N;
    }
    
    /**
     * Расчет базового репродуктивного числа R0 для SEIRD модели
     */
    public double calculateR0() {
        return beta / (gamma + mu);
    }
    
    /**
     * Состояние системы SEIRD
     */
    public static class SEIRDState {
        public double S, E, I, R, D;
        
        public SEIRDState(double S, double E, double I, double R, double D) {
            this.S = S;
            this.E = E;
            this.I = I;
            this.R = R;
            this.D = D;
        }
    }
    
    /**
     * Производные для системы уравнений SEIRD
     */
    public SEIRDState derivatives(SEIRDState state) {
        double dSdt = -beta * state.S * state.I / N;
        double dEdt = beta * state.S * state.I / N - sigma * state.E;
        double dIdt = sigma * state.E - gamma * state.I - mu * state.I;
        double dRdt = gamma * state.I;
        double dDdt = mu * state.I;
        
        return new SEIRDState(dSdt, dEdt, dIdt, dRdt, dDdt);
    }
    
    /**
     * Метод Рунге-Кутты 4-го порядка для SEIRD модели
     */
    public List<SEIRDState> simulate(double initialS, double initialE, double initialI, 
                                   double initialR, double initialD, double days, double dt) {
        List<SEIRDState> results = new ArrayList<>();
        SEIRDState current = new SEIRDState(initialS, initialE, initialI, initialR, initialD);
        results.add(new SEIRDState(current.S, current.E, current.I, current.R, current.D));
        
        int steps = (int) (days / dt);
        
        for (int i = 0; i < steps; i++) {
            // k1
            SEIRDState k1 = derivatives(current);
            
            // k2
            SEIRDState temp = new SEIRDState(
                current.S + k1.S * dt / 2,
                current.E + k1.E * dt / 2,
                current.I + k1.I * dt / 2,
                current.R + k1.R * dt / 2,
                current.D + k1.D * dt / 2
            );
            SEIRDState k2 = derivatives(temp);
            
            // k3
            temp = new SEIRDState(
                current.S + k2.S * dt / 2,
                current.E + k2.E * dt / 2,
                current.I + k2.I * dt / 2,
                current.R + k2.R * dt / 2,
                current.D + k2.D * dt / 2
            );
            SEIRDState k3 = derivatives(temp);
            
            // k4
            temp = new SEIRDState(
                current.S + k3.S * dt,
                current.E + k3.E * dt,
                current.I + k3.I * dt,
                current.R + k3.R * dt,
                current.D + k3.D * dt
            );
            SEIRDState k4 = derivatives(temp);
            
            // Обновление состояния
            current.S += dt * (k1.S + 2 * k2.S + 2 * k3.S + k4.S) / 6;
            current.E += dt * (k1.E + 2 * k2.E + 2 * k3.E + k4.E) / 6;
            current.I += dt * (k1.I + 2 * k2.I + 2 * k3.I + k4.I) / 6;
            current.R += dt * (k1.R + 2 * k2.R + 2 * k3.R + k4.R) / 6;
            current.D += dt * (k1.D + 2 * k2.D + 2 * k3.D + k4.D) / 6;
            
            results.add(new SEIRDState(current.S, current.E, current.I, current.R, current.D));
        }
        
        return results;
    }
}