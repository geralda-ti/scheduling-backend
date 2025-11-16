/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.Schedule;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import com.academics.scheduling.service.KelasService;
import com.academics.scheduling.service.TeachingAssignmentService;
import com.academics.scheduling.service.TimeslotService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GeneticAlgorithm {
    private static final int POPULATION_SIZE = 100;
    private static final double CROSSOVER_RATE = 0.85;
    private static final double MUTATION_RATE = 0.005;
    private static final int TOURNAMENT_SIZE = 3;
    private static final double TARGET_FITNESS = 1.0;
    private static final int ELITISM_COUNT = 3; // Jumlah elit yang dipertahankan tiap generasi
    
    private final KelasService kelasService;
    private final TimeslotService timeslotService;
    private final TeachingAssignmentService teachingAssignmentService;
    
    private ChromosomeData bestChromosome;

    @Autowired
    public GeneticAlgorithm(KelasService kelasService, TimeslotService timeslotService, TeachingAssignmentService teachingAssignmentService) {
        this.kelasService = kelasService;
        this.timeslotService = timeslotService;
        this.teachingAssignmentService = teachingAssignmentService;
    }

    public List<Schedule> getSchedule() {
        List<Kelas> classes = kelasService.getClasses();
        List<Timeslot> timeslots = timeslotService.getTimeslots();
        List<TeachingAssignment> teachingAssignments = teachingAssignmentService.getTeachingAssignments();
    
        if (teachingAssignments.isEmpty() || classes.isEmpty() || timeslots.isEmpty()) {
            throw new RuntimeException("Error: Data tidak boleh kosong!");
        }
        
        // Inisialisasi populasi awal
        List<ChromosomeData> initialChromosomes = ScheduleInitializer2.generateInitialPopulation(
            teachingAssignments, timeslots, classes, POPULATION_SIZE
        );
        Population population = new Population(initialChromosomes);
        
        for (int generation = 0; generation < 1000; generation++) {
            List<ChromosomeData> selectedChromosomes = Selection.rouletteWheelSelection(population.getChromosomes());
            System.out.println("Kromosom terpilih setelah Roulette Wheel: " + selectedChromosomes.size());
            
            System.out.println("Memulai seleksi Tournament...");
//            List<Chromosome> nextGeneration = new ArrayList<>();

            List<ChromosomeData> sortedByFitness = new ArrayList<>(population.getChromosomes());
            sortedByFitness.sort(Comparator.comparingDouble(ChromosomeData::getFitness).reversed()); // asumsikan semakin tinggi fitness semakin baik

            List<ChromosomeData> nextGeneration = new ArrayList<>(sortedByFitness.subList(0, ELITISM_COUNT));
            
            while (nextGeneration.size() < POPULATION_SIZE) {
                ChromosomeData parent1 = Selection.tournamentSelection(selectedChromosomes, TOURNAMENT_SIZE);
                ChromosomeData parent2 = Selection.tournamentSelection(selectedChromosomes, TOURNAMENT_SIZE);
                
                System.out.println("Melakukan Crossover dan Mutasi");
                List<ChromosomeData> children = CrossoverMutasi.twoPointCrossover(
                    Arrays.asList(parent1, parent2), classes, timeslots, teachingAssignments, CROSSOVER_RATE, MUTATION_RATE
                );
                nextGeneration.addAll(children);
            }
            
            // Pastikan jumlah generasi tetap sesuai dengan ukuran populasi
            while (nextGeneration.size() > POPULATION_SIZE) {
                nextGeneration.remove(nextGeneration.size() - 1);
            }
            
            StoppingCriteria stoppingCriteria = new StoppingCriteria(1000, TARGET_FITNESS);
            if (stoppingCriteria.shouldStop(nextGeneration, generation)) {
                System.out.println("Kriteria berhenti terpenuhi pada generasi " + generation);
                break;
            }
            population = new Population(nextGeneration);
        }
        
        System.out.println("Evaluasi fitness...");
        bestChromosome = population.getFittest();
        
        System.out.println("Evaluasi konflik sebelum local repair...");
        int beforeRepair = ConflictEvaluator2.countConflicts(bestChromosome);
        System.out.println("Jumlah konflik: " + beforeRepair);

        ChromosomeData repairedSchedule = LocalRepair.repairSchedule(bestChromosome);
        
        System.out.println("Evaluasi konflik setelah local repair...");
        int afterRepair = ConflictEvaluator2.countConflicts(repairedSchedule);
        System.out.println("Jumlah konflik setelah repair: " + afterRepair);

        List<Schedule> schedules = convertChromosomeToSchedule(repairedSchedule);
        
        schedules.sort(Comparator.comparing((Schedule s) -> s.getClassName()) // Urutkan berdasarkan nama kelas
                        .thenComparing(s -> getDayOrder(s.getTimeslot().getDay())) // Urutkan berdasarkan hari
                        .thenComparing(s -> s.getTimeslot().getPeriod())); // Urutkan berdasarkan periode
        
        // Cetak hasil jadwal di console
        System.out.println("===== Jadwal Final =====");
        for (Schedule schedule : schedules) {
            System.out.println(schedule.getTeacherSubjectCode() + " - " 
                + schedule.getSubjectName() + " - " 
                + schedule.getTeacherName() + " - "
                + schedule.getClassName() + " - "
                + schedule.getTimeslot());
        }
        System.out.println("=========================");
        
        saveScheduleToJson(schedules);
        return schedules;
    }
    
    private List<Schedule> convertChromosomeToSchedule(ChromosomeData chrom) {
        List<Schedule> schedules = new ArrayList<>();
        GeneData[][] scheduleMatrix = chrom.getScheduleMatrix();
        List<Kelas> classList = chrom.getClassList();
        List<Timeslot> timeslotList = chrom.getTimeslotList();

        for (int classIdx = 0; classIdx < scheduleMatrix.length; classIdx++) {
            for (int timeslotIdx = 0; timeslotIdx < scheduleMatrix[classIdx].length; timeslotIdx++) {
                GeneData gene = scheduleMatrix[classIdx][timeslotIdx];
                if (gene != null) {
                    schedules.add(new Schedule(
                        gene.getTeacherSubject().getCode(),
                        gene.getTeacherSubject().getSubject().getSubjectName(),
                        gene.getTeacherSubject().getTeacher().getTeacherName(),
                        classList.get(classIdx).getClassName(),
                        timeslotList.get(timeslotIdx)
                    ));
                }
            }
        }
        return schedules;
    }
    
    public ChromosomeData getBestChromosome() {
        return this.bestChromosome;
    }
    
//    private Chromosome getBestChromosome(List<Chromosome> chromosomes) {
//        return chromosomes.stream()
//                .min(Comparator.comparingDouble(Chromosome::getFitness))
//                .orElse(null);
//    }
    
    private void saveScheduleToJson(List<Schedule> schedules) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.writeValue(new File("schedule_output.json"), schedules);
        } catch (IOException e) {
            System.out.println("Gagal menyimpan jadwal: " + e.getMessage());
        }
    }
    
    private static int getDayOrder(String day) {
        return switch (day.toLowerCase()) {
            case "senin" -> 1;
            case "selasa" -> 2;
            case "rabu" -> 3;
            case "kamis" -> 4;
            case "jumat" -> 5;
            default -> 6;
        };
    }
}
