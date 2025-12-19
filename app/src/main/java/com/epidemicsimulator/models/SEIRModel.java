package com.epidemicsimulator.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Модель SEIR (Susceptible-Exposed-Infected-Recovered)
 * Для инфекций с латентным периодом
 */
public class SEIRModel {
    private double beta; // коэффициент передачи
    private double sigma; // величина, обратная среднему инкубационному периоду
    private double gamma; // коэффициент выздоровления
    private double N; // общая численность популяции
    
    public SEIRModel(double beta, double sigma, double gamma, double N) {
        this.beta = beta;
        this.sigma = sigma;
        this.gamma = gamma;
        this.N = N;
    }
    
    /**
     * Расчет базового репродуктивного числа R0 для SEIR модели
     */
    public double calculateR0() {
        return beta / gamma;
    }
    
    /**
     * Состояние системы SEIR
     */
    public static class SEIRState {
        public double S, E, I, R;
        
        public SEIRState(double S, double E, double I, double R) {
            this.S = S;
            this.E = E;
            this.I = I;
            this.R = R;
        }
    }
    
    /**
     * Производные для системы уравнений SEIR
     */
    public SEIRState derivatives(SEIRState state) {
        double dSdt = -beta * state.S * state.I / N;
        double dEdt = beta * state.S * state.I / N - sigma * state.E;
        double dIdt = sigma * state.E - gamma * state.I;
        double dRdt = gamma * state.I;
        
        return new SEIRState(dSdt, dEdt, dIdt, dRdt);
    }
    
    /**
     * Метод Рунге-Кутты 4-го порядка для SEIR модели
     */
    public List<SEIRState> simulate(double initialS, double initialE, double initialI, double initialR,
                                  double days, double dt) {
        List<SEIRState> results = new ArrayList<>();
        SEIRState current = new SEIRState(initialS, initialE, initialI, initialR);
        results.add(new SEIRState(current.S, current.E, current.I, current.R));
        
        int steps = (int) (days / dt);
        
        for (int i = 0; i < steps; i++) {
            // k1
            SEIRState k1 = derivatives(current);
            
            // k2
            SEIRState temp = new SEIRState(
                current.S + k1.S * dt / 2,
                current.E + k1.E * dt / 2,
                current.I + k1.I * dt / 2,
                current.R + k1.R * dt / 2
            );
            SEIRState k2 = derivatives(temp);
            
            // k3
            temp = new SEIRState(
                current.S + k2.S * dt / 2,
                current.E + k2.E * dt / 2,
                current.I + k2.I * dt / 2,
                current.R + k2.R * dt / 2
            );
            SEIRState k3 = derivatives(temp);
            
            // k4
            temp = new SEIRState(
                current.S + k3.S * dt,
                current.E + k3.E * dt,
                current.I + k3.I * dt,
                current.R + k3.R * dt
            );
            SEIRState k4 = derivatives(temp);
            
            // Обновление состояния
            current.S += dt * (k1.S + 2 * k2.S + 2 * k3.S + k4.S) / 6;
            current.E += dt * (k1.E + 2 * k2.E + 2 * k3.E + k4.E) / 6;
            current.I += dt * (k1.I + 2 * k2.I + 2 * k3.I + k4.I) / 6;
            current.R += dt * (k1.R + 2 * k2.R + 2 * k3.R + k4.R) / 6;
            
            results.add(new SEIRState(current.S, current.E, current.I, current.R));
        }
        
        return results;
    }
}