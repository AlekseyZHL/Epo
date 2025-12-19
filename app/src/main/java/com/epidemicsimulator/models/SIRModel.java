package com.epidemicsimulator.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Модель SIR (Susceptible-Infected-Recovered)
 * Базовая модель для инфекций, формирующих иммунитет
 */
public class SIRModel {
    private double beta; // коэффициент передачи
    private double gamma; // коэффициент выздоровления
    private double N; // общая численность популяции
    
    public SIRModel(double beta, double gamma, double N) {
        this.beta = beta;
        this.gamma = gamma;
        this.N = N;
    }
    
    /**
     * Расчет базового репродуктивного числа R0
     */
    public double calculateR0() {
        return beta / gamma;
    }
    
    /**
     * Модель SIR - система дифференциальных уравнений
     */
    public static class SIRState {
        public double S, I, R;
        
        public SIRState(double S, double I, double R) {
            this.S = S;
            this.I = I;
            this.R = R;
        }
    }
    
    /**
     * Производные для системы уравнений SIR
     */
    public SIRState derivatives(SIRState state) {
        double dSdt = -beta * state.S * state.I / N;
        double dIdt = beta * state.S * state.I / N - gamma * state.I;
        double dRdt = gamma * state.I;
        
        return new SIRState(dSdt, dIdt, dRdt);
    }
    
    /**
     * Метод Рунге-Кутты 4-го порядка для численного решения
     */
    public List<SIRState> simulate(double initialS, double initialI, double initialR, 
                                  double days, double dt) {
        List<SIRState> results = new ArrayList<>();
        SIRState current = new SIRState(initialS, initialI, initialR);
        results.add(new SIRState(current.S, current.I, current.R));
        
        int steps = (int) (days / dt);
        
        for (int i = 0; i < steps; i++) {
            // k1
            SIRState k1 = derivatives(current);
            
            // k2
            SIRState temp = new SIRState(
                current.S + k1.S * dt / 2,
                current.I + k1.I * dt / 2,
                current.R + k1.R * dt / 2
            );
            SIRState k2 = derivatives(temp);
            
            // k3
            temp = new SIRState(
                current.S + k2.S * dt / 2,
                current.I + k2.I * dt / 2,
                current.R + k2.R * dt / 2
            );
            SIRState k3 = derivatives(temp);
            
            // k4
            temp = new SIRState(
                current.S + k3.S * dt,
                current.I + k3.I * dt,
                current.R + k3.R * dt
            );
            SIRState k4 = derivatives(temp);
            
            // Обновление состояния
            current.S += dt * (k1.S + 2 * k2.S + 2 * k3.S + k4.S) / 6;
            current.I += dt * (k1.I + 2 * k2.I + 2 * k3.I + k4.I) / 6;
            current.R += dt * (k1.R + 2 * k2.R + 2 * k3.R + k4.R) / 6;
            
            results.add(new SIRState(current.S, current.I, current.R));
        }
        
        return results;
    }
}