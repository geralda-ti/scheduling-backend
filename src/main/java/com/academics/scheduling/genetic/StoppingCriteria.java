/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import java.util.List;

/**
 *
 * @author rumon
 */
public class StoppingCriteria {
    private final int maxGenerations;
    private final double targetFitness;

    public StoppingCriteria(int maxGenerations, double targetFitness) {
        this.maxGenerations = maxGenerations;
        this.targetFitness = targetFitness;
    }

    public boolean shouldStop(List<ChromosomeData> population, int currentGeneration) {
        // Cek apakah telah mencapai generasi maksimum
        if (currentGeneration >= maxGenerations) {
            return true;
        }
        
        // Cek apakah ada individu dengan fitness yang memenuhi target
        for (ChromosomeData chromosome : population) {
            if (chromosome.getFitness() >= targetFitness) {
                return true;
            }
        }
        
        return false;
    }
}
