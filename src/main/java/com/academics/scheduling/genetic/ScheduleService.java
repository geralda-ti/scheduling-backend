/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.Schedule;
import com.academics.scheduling.entity.TeacherSubject;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import io.jenetics.Chromosome;
import io.jenetics.Genotype;
import io.jenetics.MultiPointCrossover;
import io.jenetics.Mutator;
import io.jenetics.Optimize;
import io.jenetics.Phenotype;
import io.jenetics.RouletteWheelSelector;
import io.jenetics.TournamentSelector;
import io.jenetics.engine.Engine;
import io.jenetics.engine.EvolutionResult;
import io.jenetics.util.Factory;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ScheduleService {
    
    public List<Schedule> runGeneticAlgorithm(
            List<TeachingAssignment> assignments,
            List<Timeslot> timeslots,
            List<Kelas> classRooms) {
        
        int POPULATION_SIZE = 100;
        int MAX_GENERATIONS = 1000;
        double CROSSOVER_RATE = 0.75;
        double MUTATION_RATE = 0.3;

        System.out.println("Jumlah assignments: " + assignments.size());
        System.out.println("Jumlah timeslots: " + timeslots.size());
        System.out.println("Jumlah classRooms: " + classRooms.size());
        
        long startTime = System.currentTimeMillis();

        Factory<Genotype<ScheduleGene>> genotypeFactory = () -> {
            ScheduleCodec codec = new ScheduleCodec(assignments, timeslots, classRooms);
            return codec.encoding();
        };

        Engine<ScheduleGene, Double> engine = Engine
            .builder(new ScheduleFitness(), genotypeFactory)
            .populationSize(POPULATION_SIZE)
            .selector(new TournamentSelector<>(3))
            .offspringSelector(new RouletteWheelSelector<>())
            .offspringFraction(0.2)
            .alterers(new MultiPointCrossover<>(CROSSOVER_RATE), new Mutator<>(MUTATION_RATE))
            .optimize(Optimize.MAXIMUM)
            .build();

        Phenotype<ScheduleGene, Double> result = engine.stream()
            .limit(MAX_GENERATIONS)
            .collect(EvolutionResult.toBestPhenotype());
        
        ConflictEvaluator evaluator = new ConflictEvaluator();
        int conflictBefore = evaluator.evaluate(result.genotype());
        System.out.println("Jumlah konflik sebelum repair: " + conflictBefore);
        
        ScheduleRepairer repairer = new ScheduleRepairer(assignments, timeslots, classRooms);
//        Genotype<ScheduleGene> repairedGenotype = repairer.repair(result.genotype(), timeslots);

//        Genotype<ScheduleGene> repairedGenotype = repairer.repairTeacherConflicts(result.genotype());
        Genotype<ScheduleGene> repairedGenotype = result.genotype();
        
        int iter = 0;
        int MAX_ITER = 5;

        while (conflictBefore > 0 && iter < MAX_ITER) {
            repairedGenotype = repairer.repairTeacherConflicts(repairedGenotype);
            repairedGenotype = repairer.repairClassConflicts(repairedGenotype);
            conflictBefore = evaluator.evaluate(repairedGenotype);
            System.out.println("Iterasi repair ke-" + (iter + 1) + ", konflik tersisa: " + conflictBefore);
            iter++;
        }
        
        int conflictAfter = evaluator.evaluate(repairedGenotype);
        System.out.println("Jumlah konflik setelah repair: " + conflictAfter);
        
        // urutan hari untuk sorting
        Map<String, Integer> dayOrder = Map.of(
            "Senin", 1,
            "Selasa", 2,
            "Rabu", 3,
            "Kamis", 4,
            "Jumat", 5
        );

        System.out.println("===== PARAMETER ALGORITMA GENETIKA =====");
        System.out.println("Ukuran populasi        : " + POPULATION_SIZE);
        System.out.println("Jumlah generasi maks.  : " + MAX_GENERATIONS);
        System.out.println("Probabilitas crossover : " + CROSSOVER_RATE);
        System.out.println("Probabilitas mutasi    : " + MUTATION_RATE);
        
        // Ambil kromosom terbaik
        Chromosome<ScheduleGene> chromosome = repairedGenotype.chromosome(); 
        List<Schedule> schedules = chromosome.stream()
            .map(gene -> {
                TeachingAssignment assignment = gene.getTeachingAssignment();
                TeacherSubject ts = gene.getTeacherSubject();
                Kelas kelas = gene.getClassRoom();
                Timeslot timeslot = gene.getTimeslot();

                return new Schedule(
                    ts.getCode(),
                    ts.getSubject().getSubjectName(),
                    ts.getTeacher().getTeacherName(),
                    kelas.getClassName(),
                    timeslot
                );
            })
            // urutkan berdasarkan day dan period
            .sorted(Comparator
                .comparing((Schedule s) -> dayOrder.getOrDefault(s.getTimeslot().getDay(), 99))
                .thenComparing(s -> s.getTimeslot().getPeriod()))
            .collect(Collectors.toList());
        
        long endTime = System.currentTimeMillis(); // waktu selesai
        long duration = endTime - startTime;
        
        double bestFitness = result.fitness();
        System.out.println("Fitness terbaik: " + bestFitness);
        
        System.out.println("Jumlah jadwal yang berhasil dibangkitkan: " + schedules.size());
        System.out.println("===== Proses Selesai dalam " + duration + " ms =====");

        return schedules;
    }
    
}
