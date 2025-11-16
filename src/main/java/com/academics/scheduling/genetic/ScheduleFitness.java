/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import io.jenetics.Genotype;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 *
 * @author rumon
 */
public class ScheduleFitness implements Function<Genotype<ScheduleGene>, Double> {
    
    @Override
    public Double apply(Genotype<ScheduleGene> genotype) {
        // Ambil semua gen dari kromosom
        List<ScheduleGene> genes = genotype.chromosome().stream()
                .collect(Collectors.toList());

        int penalty = 0;

        Map<Timeslot, Set<String>> teacherAtTime = new HashMap<>();
        Map<Timeslot, Set<Integer>> classAtTime = new HashMap<>();
        Map<String, Set<String>> classSubjectsPerDay = new HashMap<>();
        Map<String, Set<String>> sessionDistribution = new HashMap<>();
        Map<String, Integer> subjectSessionCountPerDay = new HashMap<>();

        for (ScheduleGene gene : genes) {
            Timeslot t = gene.getTimeslot();
            TeachingAssignment assignment = gene.getTeachingAssignment();
            Kelas kelas = assignment.getClassRoom();
            String teacherCode = assignment.getTeacherSubject().getTeacher().getTeacherCode();
            String subjectCode = assignment.getTeacherSubject().getSubject().getSubjectCode();
            int classId = kelas.getClassId();
            String day = t.getDay();
            String classDayKey = classId + "-" + t.getDay();
            String classSubjectKey = classId + "-" + subjectCode;
            String sessionKey = classId + "-" + subjectCode + "-" + day;

            // 1. Konflik guru
            teacherAtTime.putIfAbsent(t, new HashSet<>());
            if (!teacherAtTime.get(t).add(teacherCode)) {
                penalty += 10;
            }

            // 2. Konflik kelas
            classAtTime.putIfAbsent(t, new HashSet<>());
            if (!classAtTime.get(t).add(classId)) {
                penalty += 10;
            }

            // 3. Batas 4 mapel per kelas per hari
            classSubjectsPerDay.putIfAbsent(classDayKey, new HashSet<>());
            classSubjectsPerDay.get(classDayKey).add(subjectCode);
            if (classSubjectsPerDay.get(classDayKey).size() >= 4) {
                penalty += 1;
            }

            // 4. Distribusi sesi per subject per kelas
            sessionDistribution.putIfAbsent(classSubjectKey, new HashSet<>());
            sessionDistribution.get(classSubjectKey).add(t.getDay());
            
            // 5. Jumlah sesi per subject per hari per kelas
            subjectSessionCountPerDay.put(sessionKey, subjectSessionCountPerDay.getOrDefault(sessionKey, 0) + 1);
        }

        // 6. Evaluasi distribusi sesi berdasarkan credit hours
//        for (String key : sessionDistribution.keySet()) {
//            Set<String> days = sessionDistribution.get(key);
//
//            String[] parts = key.split("-");
//            int classId = Integer.parseInt(parts[0]);
//            String subjectCode = parts[1];
//
//            ScheduleGene sampleGene = genes.stream()
//                    .filter(g -> g.getClassRoom().getClassId() == classId &&
//                                 g.getTeacherSubject().getSubject().getSubjectCode().equals(subjectCode))
//                    .findFirst()
//                    .orElse(null);
//
//            if (sampleGene != null) {
//                int credit = sampleGene.getTeachingAssignment().getTeacherSubject().getSubject().getCreditHours();
//                int dayCount = days.size();
//
//                if (credit == 6 && dayCount > 3) {
//                    penalty += 5 * (dayCount - 3);
//                } else if ((credit == 4 || credit == 5) && dayCount > 2) {
//                    penalty += 5 * (dayCount - 2);
//                } else if ((credit == 2 || credit == 3) && dayCount > 1) {
//                    penalty += 5 * (dayCount - 1);
//                }
//            }
//        }
        
//        for (Map.Entry<String, Set<String>> entry : classSubjectsPerDay.entrySet()) {
//            if (entry.getValue().size() < 3) {
//                penalty += 10; // atau bobot penalti sesuai kebijakan
//            }
//        }
        
        // 7. Penalti jika lebih dari 3 sesi per subject per hari per kelas
        for (Map.Entry<String, Integer> entry : subjectSessionCountPerDay.entrySet()) {
            int sessionCount = entry.getValue();
            if (sessionCount > 3) {
                penalty += (sessionCount - 3) * 1; // misal 5 sesi -> penalti +2
            }
        }

        return 1.0 / (1.0 + penalty); // Nilai fitness lebih tinggi jika penalti lebih kecil
    }
}
