/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.Timeslot;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *
 * @author rumon
 */
public class ConflictEvaluator2 {

    public static int countConflicts(ChromosomeData chrom) {
        int conflictCount = 0;

        GeneData[][] scheduleMatrix = chrom.getScheduleMatrix();
        List<Kelas> classList = chrom.getClassList();
        List<Timeslot> timeslotList = chrom.getTimeslotList();

        int classCount = classList.size();
        int timeslotCount = timeslotList.size();

        for (int t = 0; t < timeslotCount; t++) {
            // Map untuk mengecek konflik guru mapel dan kelas per timeslot
            Map<String, Set<Integer>> teacherSubjectToClasses = new HashMap<>();
            Map<Integer, Set<String>> classToTeacherSubjects = new HashMap<>();

            for (int c = 0; c < classCount; c++) {
                GeneData gene = scheduleMatrix[c][t];
                if (gene != null) {
                    String teacherSubjectCode = gene.getTeacherSubject().getCode(); // unik untuk kombinasi guru+mapel

                    // Cek konflik guru mapel mengajar lebih dari satu kelas di waktu yang sama
                    teacherSubjectToClasses
                        .computeIfAbsent(teacherSubjectCode, k -> new HashSet<>())
                        .add(c);

                    // Cek konflik kelas diajar oleh lebih dari satu guru mapel di waktu yang sama
                    classToTeacherSubjects
                        .computeIfAbsent(c, k -> new HashSet<>())
                        .add(teacherSubjectCode);
                }
            }

            // Hitung konflik guru mapel yang mengajar lebih dari satu kelas
            for (Set<Integer> classSet : teacherSubjectToClasses.values()) {
                if (classSet.size() > 1) {
                    conflictCount += classSet.size() - 1;
                }
            }

            // Hitung konflik kelas yang diajar oleh lebih dari satu guru mapel
            for (Set<String> teacherSubjectSet : classToTeacherSubjects.values()) {
                if (teacherSubjectSet.size() > 1) {
                    conflictCount += teacherSubjectSet.size() - 1;
                }
            }
        }

        return conflictCount;
    }
}