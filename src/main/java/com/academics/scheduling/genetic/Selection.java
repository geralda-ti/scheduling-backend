/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 *
 * @author rumon
 */
public class Selection {
    // Seleksi: Roulette Wheel Selection untuk memilih dua solusi dengan prioritas fitness tertinggi
    public static List<ChromosomeData> rouletteWheelSelection(List<ChromosomeData> population) {
        List<ChromosomeData> selected = new ArrayList<>();
        if (population.size() < 2) {
            throw new IllegalArgumentException("Populasi harus memiliki minimal dua individu!");
        }

        // Pastikan tidak ada fitness negatif
        double minFitness = population.stream().mapToDouble(ChromosomeData::getFitness).min().orElse(0);
        double offset = minFitness < 0 ? Math.abs(minFitness) + 1 : 0;

        double totalFitness = population.stream().mapToDouble(c -> c.getFitness() + offset).sum();
        if (totalFitness == 0) {
            System.out.println("WARNING: Semua fitness = 0. Memilih individu secara acak.");
            Collections.shuffle(population);
            return population.subList(0, 2); // Ambil dua solusi secara acak jika fitness nol
        }

        Random random = new Random();
        while (selected.size() < 2) {
            double rand = random.nextDouble() * totalFitness;
            double sum = 0;
            for (ChromosomeData chrom : population) {
                sum += chrom.getFitness() + offset;
                if (sum >= rand) {
                    if (!selected.contains(chrom)) {
                        selected.add(chrom);
                    }
                    break;
                }
            }
        }
        return selected;
    }

    // Tournament Selection: Memilih dua solusi dan mengambil yang memiliki fitness tertinggi
    public static ChromosomeData tournamentSelection(List<ChromosomeData> population, int tournamentSize) {
        if (population.size() < 2) {
            throw new IllegalArgumentException("Populasi harus memiliki minimal dua individu!");
        }

        Random random = new Random();
        List<ChromosomeData> tournament = new ArrayList<>();
        tournamentSize = Math.min(tournamentSize, population.size());

        // Pilih dua solusi secara acak
        while (tournament.size() < tournamentSize) {
            ChromosomeData candidate = population.get(random.nextInt(population.size()));
            if (!tournament.contains(candidate)) {
                tournament.add(candidate);
            }
        }

        // Ambil individu dengan fitness tertinggi sebagai parent
        return tournament.stream()
                .max(Comparator.comparingDouble(ChromosomeData::getFitness))
                .orElse(population.get(0));
    }
}
