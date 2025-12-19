package com.epidemicsimulator.utils;

import java.util.Random;

/**
 * Утилита для оптимизации параметров эпидемиологических моделей
 * Реализует упрощенную версию дифференциальной эволюции из НИР
 */
public class ParameterOptimizer {
    
    private static final int DEFAULT_POPULATION_SIZE = 50;
    private static final double DEFAULT_MUTATION_FACTOR = 0.5;
    private static final double DEFAULT_CROSSOVER_PROBABILITY = 0.7;
    private static final int DEFAULT_MAX_GENERATIONS = 100;
    
    private final int populationSize;
    private final double mutationFactor;
    private final double crossoverProbability;
    private final int maxGenerations;
    private final Random random;
    
    public ParameterOptimizer() {
        this(DEFAULT_POPULATION_SIZE, DEFAULT_MUTATION_FACTOR, 
             DEFAULT_CROSSOVER_PROBABILITY, DEFAULT_MAX_GENERATIONS);
    }
    
    public ParameterOptimizer(int populationSize, double mutationFactor, 
                            double crossoverProbability, int maxGenerations) {
        this.populationSize = populationSize;
        this.mutationFactor = mutationFactor;
        this.crossoverProbability = crossoverProbability;
        this.maxGenerations = maxGenerations;
        this.random = new Random();
    }
    
    /**
     * Оптимизация параметров модели с использованием дифференциальной эволюции
     */
    public double[] optimize(double[] lowerBounds, double[] upperBounds, 
                           LossFunction lossFunction) {
        if (lowerBounds.length != upperBounds.length) {
            throw new IllegalArgumentException("Lower and upper bounds must have the same length");
        }
        
        int parameterCount = lowerBounds.length;
        
        // Инициализация популяции
        double[][] population = new double[populationSize][parameterCount];
        double[] fitness = new double[populationSize];
        
        for (int i = 0; i < populationSize; i++) {
            for (int j = 0; j < parameterCount; j++) {
                population[i][j] = lowerBounds[j] + random.nextDouble() * (upperBounds[j] - lowerBounds[j]);
            }
            fitness[i] = lossFunction.evaluate(population[i]);
        }
        
        // Эволюция
        double[] bestSolution = population[getBestIndex(fitness)].clone();
        double bestFitness = fitness[getBestIndex(fitness)];
        
        for (int generation = 0; generation < maxGenerations; generation++) {
            for (int i = 0; i < populationSize; i++) {
                // Выбор трех различных особей для мутации
                int[] indices = selectThreeDistinctIndices(i, populationSize);
                int a = indices[0], b = indices[1], c = indices[2];
                
                // Создание мутантного вектора
                double[] mutant = new double[parameterCount];
                for (int j = 0; j < parameterCount; j++) {
                    double value = population[a][j] + mutationFactor * (population[b][j] - population[c][j]);
                    mutant[j] = clamp(value, lowerBounds[j], upperBounds[j]);
                }
                
                // Кроссовер
                double[] trial = new double[parameterCount];
                int randomIndex = random.nextInt(parameterCount);
                for (int j = 0; j < parameterCount; j++) {
                    if (random.nextDouble() < crossoverProbability || j == randomIndex) {
                        trial[j] = mutant[j];
                    } else {
                        trial[j] = population[i][j];
                    }
                }
                
                // Отбор
                double trialFitness = lossFunction.evaluate(trial);
                if (trialFitness < fitness[i]) {
                    population[i] = trial;
                    fitness[i] = trialFitness;
                    
                    if (trialFitness < bestFitness) {
                        bestSolution = trial.clone();
                        bestFitness = trialFitness;
                    }
                }
            }
        }
        
        return bestSolution;
    }
    
    /**
     * Оптимизация с упрощенным градиентным спуском
     */
    public double[] optimizeGradient(double[] initialGuess, double[] lowerBounds, double[] upperBounds,
                                   LossFunction lossFunction, double learningRate, int iterations) {
        double[] current = initialGuess.clone();
        double currentLoss = lossFunction.evaluate(current);
        
        for (int iter = 0; iter < iterations; iter++) {
            double[] gradient = estimateGradient(current, lossFunction, 0.001);
            
            for (int i = 0; i < current.length; i++) {
                current[i] -= learningRate * gradient[i];
                current[i] = clamp(current[i], lowerBounds[i], upperBounds[i]);
            }
            
            double newLoss = lossFunction.evaluate(current);
            if (Math.abs(newLoss - currentLoss) < 1e-6) break;
            currentLoss = newLoss;
        }
        
        return current;
    }
    
    /**
     * Оценка градиента методом конечных разностей
     */
    private double[] estimateGradient(double[] point, LossFunction lossFunction, double epsilon) {
        double[] gradient = new double[point.length];
        double originalLoss = lossFunction.evaluate(point);
        
        for (int i = 0; i < point.length; i++) {
            double[] perturbed = point.clone();
            perturbed[i] += epsilon;
            double perturbedLoss = lossFunction.evaluate(perturbed);
            gradient[i] = (perturbedLoss - originalLoss) / epsilon;
        }
        
        return gradient;
    }
    
    private int[] selectThreeDistinctIndices(int exclude, int populationSize) {
        int[] indices = new int[3];
        int count = 0;
        
        while (count < 3) {
            int idx = random.nextInt(populationSize);
            if (idx != exclude && !contains(indices, idx, count)) {
                indices[count++] = idx;
            }
        }
        
        return indices;
    }
    
    private boolean contains(int[] array, int value, int length) {
        for (int i = 0; i < length; i++) {
            if (array[i] == value) return true;
        }
        return false;
    }
    
    private int getBestIndex(double[] fitness) {
        int bestIndex = 0;
        double bestFitness = fitness[0];
        
        for (int i = 1; i < fitness.length; i++) {
            if (fitness[i] < bestFitness) {
                bestFitness = fitness[i];
                bestIndex = i;
            }
        }
        
        return bestIndex;
    }
    
    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
    
    /**
     * Интерфейс для функции потерь
     */
    public interface LossFunction {
        double evaluate(double[] parameters);
    }
    
    /**
     * Утилита для расчета MSE (среднеквадратической ошибки)
     */
    public static class MSELoss implements LossFunction {
        private final double[] observedData;
        private final double[] timePoints;
        private final ModelPredictor predictor;
        
        public MSELoss(double[] observedData, double[] timePoints, ModelPredictor predictor) {
            this.observedData = observedData;
            this.timePoints = timePoints;
            this.predictor = predictor;
        }
        
        @Override
        public double evaluate(double[] parameters) {
            double mse = 0.0;
            double[] predicted = predictor.predict(parameters, timePoints);
            
            for (int i = 0; i < observedData.length && i < predicted.length; i++) {
                double error = predicted[i] - observedData[i];
                mse += error * error;
            }
            
            return mse / Math.min(observedData.length, predicted.length);
        }
    }
    
    /**
     * Интерфейс для предсказаний модели
     */
    public interface ModelPredictor {
        double[] predict(double[] parameters, double[] timePoints);
    }
}