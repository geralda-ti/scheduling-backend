/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import io.jenetics.Chromosome;
import io.jenetics.Genotype;
import io.jenetics.util.ISeq;
import io.jenetics.util.MSeq;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author rumon
 */
public class ScheduleRepairer {
    private final List<TeachingAssignment> assignments;
    private final List<Timeslot> timeslots;
    private final List<Kelas> classRooms;

    public ScheduleRepairer(List<TeachingAssignment> assignments, List<Timeslot> timeslots, List<Kelas> classRooms) {
        this.assignments = assignments;
        this.timeslots = timeslots;
        this.classRooms = classRooms;
    }

    public Genotype<ScheduleGene> repairTeacherConflicts(Genotype<ScheduleGene> genotype) {
        List<ScheduleGene> genes = genotype.chromosome().stream().collect(Collectors.toList());

        Map<String, Map<Timeslot, List<Integer>>> teacherScheduleMap = new HashMap<>();

        for (int i = 0; i < genes.size(); i++) {
            ScheduleGene gene = genes.get(i);
            String teacherCode = gene.getTeachingAssignment().getTeacherSubject().getTeacher().getTeacherCode();
            Timeslot ts = gene.getTimeslot();

            teacherScheduleMap
                .computeIfAbsent(teacherCode, k -> new HashMap<>())
                .computeIfAbsent(ts, k -> new ArrayList<>())
                .add(i);
        }

        for (Map<Timeslot, List<Integer>> timeslotMap : teacherScheduleMap.values()) {
            for (Map.Entry<Timeslot, List<Integer>> entry : timeslotMap.entrySet()) {
                Timeslot ts = entry.getKey();
                List<Integer> geneIndices = entry.getValue();

                if (geneIndices.size() <= 1) continue;

                for (int i = 1; i < geneIndices.size(); i++) {
                    int conflictedIndex = geneIndices.get(i);
                    ScheduleGene conflictedGene = genes.get(conflictedIndex);
                    Kelas kelas = conflictedGene.getClassRoom();
                    String teacherCode = conflictedGene.getTeachingAssignment().getTeacherSubject().getTeacher().getTeacherCode();

                    // === 1. Cari slot kosong di kelas tersebut ===
                    Optional<Timeslot> emptySlot = timeslots.stream()
                        .filter(tsNew -> !tsNew.equals(ts) &&
                            genes.stream().noneMatch(g ->
                                g.getClassRoom().equals(kelas) && g.getTimeslot().equals(tsNew)))
                        .findFirst();

                    if (emptySlot.isPresent()) {
                        genes.set(conflictedIndex,
                            new ScheduleGene(new GeneData(conflictedGene.getTeachingAssignment(), emptySlot.get())));
                        continue;
                    }

                    // === 2. Kalau tidak ada slot kosong, coba swap dengan sesi lain di kelas ini ===
                    boolean swapped = false;
                    for (int j = 0; j < genes.size(); j++) {
                        if (j == conflictedIndex) continue;

                        ScheduleGene otherGene = genes.get(j);
                        if (!otherGene.getClassRoom().equals(kelas)) continue;

                        Timeslot otherTs = otherGene.getTimeslot();
                        String otherTeacher = otherGene.getTeachingAssignment().getTeacherSubject().getTeacher().getTeacherCode();

                        // Pastikan swap tidak menimbulkan konflik baru untuk guru yang lain
                        boolean teacherHasNoConflictAtOtherTs = teacherScheduleMap
                            .getOrDefault(teacherCode, new HashMap<>())
                            .getOrDefault(otherTs, List.of()).isEmpty();

                        boolean otherTeacherHasNoConflictAtCurrentTs = teacherScheduleMap
                            .getOrDefault(otherTeacher, new HashMap<>())
                            .getOrDefault(ts, List.of()).isEmpty();

                        if (teacherHasNoConflictAtOtherTs && otherTeacherHasNoConflictAtCurrentTs) {
                            // Lakukan swap
                            GeneData newA = new GeneData(conflictedGene.getTeachingAssignment(), otherTs);
                            GeneData newB = new GeneData(otherGene.getTeachingAssignment(), ts);

                            genes.set(conflictedIndex, new ScheduleGene(newA));
                            genes.set(j, new ScheduleGene(newB));
                            swapped = true;
                            break;
                        }
                    }

                    if (!swapped) {
                        System.out.println("Tidak bisa perbaiki konflik guru di kelas " + kelas.getClassName());
                    }
                }
            }
        }

        return Genotype.of(new ScheduleChromosome(ISeq.of(genes)));
    }
    
    public Genotype<ScheduleGene> repairClassConflicts(Genotype<ScheduleGene> genotype) {
        List<ScheduleGene> genes = genotype.chromosome().stream().collect(Collectors.toList());

        Map<String, Map<Timeslot, List<Integer>>> classScheduleMap = new HashMap<>();

        for (int i = 0; i < genes.size(); i++) {
            ScheduleGene gene = genes.get(i);
            String className = gene.getClassRoom().getClassName(); // Bisa juga pakai ID
            Timeslot ts = gene.getTimeslot();

            classScheduleMap
                .computeIfAbsent(className, k -> new HashMap<>())
                .computeIfAbsent(ts, k -> new ArrayList<>())
                .add(i);
        }

        for (Map<Timeslot, List<Integer>> timeslotMap : classScheduleMap.values()) {
            for (Map.Entry<Timeslot, List<Integer>> entry : timeslotMap.entrySet()) {
                Timeslot ts = entry.getKey();
                List<Integer> geneIndices = entry.getValue();

                if (geneIndices.size() <= 1) continue;

                for (int i = 1; i < geneIndices.size(); i++) {
                    int conflictedIndex = geneIndices.get(i);
                    ScheduleGene conflictedGene = genes.get(conflictedIndex);
                    Kelas kelas = conflictedGene.getClassRoom();

                    // === 1. Cari slot kosong di kelas tersebut ===
                    Optional<Timeslot> emptySlot = timeslots.stream()
                        .filter(tsNew -> !tsNew.equals(ts) &&
                            genes.stream().noneMatch(g ->
                                g.getClassRoom().equals(kelas) && g.getTimeslot().equals(tsNew)))
                        .findFirst();

                    if (emptySlot.isPresent()) {
                        genes.set(conflictedIndex,
                            new ScheduleGene(new GeneData(conflictedGene.getTeachingAssignment(), emptySlot.get())));
                        continue;
                    }

                    // === 2. Coba swap dengan sesi lain di kelas ini ===
                    boolean swapped = false;
                    for (int j = 0; j < genes.size(); j++) {
                        if (j == conflictedIndex) continue;

                        ScheduleGene otherGene = genes.get(j);
                        if (!otherGene.getClassRoom().equals(kelas)) continue;

                        Timeslot otherTs = otherGene.getTimeslot();

                        // Cek apakah slot tersebut kosong untuk kelas saat ini
                        boolean classHasNoConflictAtOtherTs = classScheduleMap
                            .getOrDefault(kelas.getClassName(), new HashMap<>())
                            .getOrDefault(otherTs, List.of()).isEmpty();

                        if (classHasNoConflictAtOtherTs) {
                            // Lakukan swap
                            GeneData newA = new GeneData(conflictedGene.getTeachingAssignment(), otherTs);
                            GeneData newB = new GeneData(otherGene.getTeachingAssignment(), ts);

                            genes.set(conflictedIndex, new ScheduleGene(newA));
                            genes.set(j, new ScheduleGene(newB));
                            swapped = true;
                            break;
                        }
                    }

                    if (!swapped) {
                        System.out.println("Tidak bisa perbaiki konflik kelas " + kelas.getClassName());
                    }
                }
            }
        }

        return Genotype.of(new ScheduleChromosome(ISeq.of(genes)));
    }
    
}