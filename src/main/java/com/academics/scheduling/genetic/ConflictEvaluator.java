/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import io.jenetics.Genotype;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author rumon
 */
public class ConflictEvaluator {
    public int evaluate(Genotype<ScheduleGene> genotype) {
        ScheduleChromosome chromosome = (ScheduleChromosome) genotype.chromosome();
        List<ScheduleGene> geneList = new ArrayList<>();
        for (int i = 0; i < chromosome.length(); i++) {
            geneList.add(chromosome.getGene(i));
        }

        // Map guru dan kelas ke timeslot
        Map<String, Map<Timeslot, Integer>> teacherTimeslotMap = new HashMap<>();
        Map<Kelas, Map<Timeslot, Integer>> classTimeslotMap = new HashMap<>();

        int conflictCount = 0;

        for (ScheduleGene gene : geneList) {
            GeneData gd = gene.allele();
            TeachingAssignment assignment = gd.getTeachingAssignment();
            Timeslot ts = gd.getTimeslot();
            Kelas kelas = assignment.getClassRoom();
            String teacherId = assignment.getTeacherSubject().getTeacher().getTeacherCode();

            // Hitung konflik guru
            teacherTimeslotMap
                .computeIfAbsent(teacherId, k -> new HashMap<>())
                .merge(ts, 1, Integer::sum);

            // Hitung konflik kelas
            classTimeslotMap
                .computeIfAbsent(kelas, k -> new HashMap<>())
                .merge(ts, 1, Integer::sum);
        }

        // Hitung total konflik guru
        for (Map<Timeslot, Integer> tsMap : teacherTimeslotMap.values()) {
            for (int count : tsMap.values()) {
                if (count > 1) {
                    conflictCount += (count - 1); // setiap kelebihan dianggap 1 konflik
                }
            }
        }

        // Hitung total konflik kelas
        for (Map<Timeslot, Integer> tsMap : classTimeslotMap.values()) {
            for (int count : tsMap.values()) {
                if (count > 1) {
                    conflictCount += (count - 1);
                }
            }
        }

        return conflictCount;
    }
}
