/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *
 * @author rumon
 */
public class LocalRepair {

    public static ChromosomeData repairSchedule(ChromosomeData chromosome) {
        GeneData[][] schedule = chromosome.getScheduleMatrix();
        List<Timeslot> timeslots = chromosome.getTimeslotList();
        List<Kelas> classRooms = chromosome.getClassList();

        int totalClasses = classRooms.size();
        int totalSlots = timeslots.size();

        boolean conflictExists;
        int loopCounter = 0;

        do {
            conflictExists = false;
            loopCounter++;
            System.out.println("=== Local Repair Iteration: " + loopCounter + " ===");

            for (int timeIdx = 0; timeIdx < totalSlots; timeIdx++) {
                Map<String, List<Integer>> teacherConflictMap = new HashMap<>();

                // Cek guru yang mengajar lebih dari 1 kelas di slot yang sama
                for (int classIdx = 0; classIdx < totalClasses; classIdx++) {
                    GeneData gene = schedule[classIdx][timeIdx];
                    if (gene == null) continue;

                    String teacherCode = getTeacherCode(gene);
                    teacherConflictMap.computeIfAbsent(teacherCode, k -> new ArrayList<>()).add(classIdx);
                }

                for (Map.Entry<String, List<Integer>> entry : teacherConflictMap.entrySet()) {
                    List<Integer> conflictedClasses = entry.getValue();
                    if (conflictedClasses.size() > 1) {
                        System.out.println("[CONFLICT] Guru " + entry.getKey() + 
                            " mengajar di kelas " + conflictedClasses + " pada slot " + timeIdx);

                        // Sisakan satu, coba pindahkan lainnya
                        for (int i = 1; i < conflictedClasses.size(); i++) {
                            int classIdxToMove = conflictedClasses.get(i);

                            boolean swapped = trySwapInRow(schedule, classIdxToMove, timeIdx, timeslots);
                            if (swapped) {
                                System.out.println("[SWAP] Berhasil perbaiki konflik guru di kelas " + classIdxToMove + " slot " + timeIdx);
                                conflictExists = true;
                            } else {
                                System.out.println("[FAILED SWAP] Gagal perbaiki konflik guru di kelas " + classIdxToMove + " slot " + timeIdx);
                            }
                        }
                        break; // setelah atasi satu konflik guru, lanjut loop ulang
                    }
                }
            }

        } while (conflictExists);

        System.out.println("=== Local Repair Selesai setelah " + loopCounter + " iterasi ===");
        return chromosome;
    }

    private static String getTeacherCode(GeneData gene) {
        return gene.getTeachingAssignment().getTeacherSubject().getTeacher().getTeacherCode();
    }

    // === SWAP ANTAR SLOT DALAM SATU KELAS ===
    private static boolean trySwapInRow(GeneData[][] schedule, int classIdx, int conflictTimeIdx, List<Timeslot> timeslots) {
        GeneData[] row = schedule[classIdx];
        GeneData gene1 = row[conflictTimeIdx];
        if (gene1 == null) return false;

        for (int altTimeIdx = 0; altTimeIdx < timeslots.size(); altTimeIdx++) {
            if (altTimeIdx == conflictTimeIdx) continue;

            GeneData gene2 = row[altTimeIdx];
            if (gene2 == null) continue;

            // Swap
            row[conflictTimeIdx] = gene2;
            row[altTimeIdx] = gene1;

            if (!hasTeacherConflict(schedule, conflictTimeIdx) && !hasTeacherConflict(schedule, altTimeIdx)) {
                System.out.println("  [ROW SWAP] Kelas " + classIdx + ": slot " + conflictTimeIdx + " <-> slot " + altTimeIdx);
                return true;
            }

            // Undo
            row[conflictTimeIdx] = gene1;
            row[altTimeIdx] = gene2;
        }

        return false;
    }

    // === CEK KONFLIK GURU DALAM SATU SLOT (KOLOM) ===
    private static boolean hasTeacherConflict(GeneData[][] schedule, int timeIdx) {
        Set<String> teacherSet = new HashSet<>();
        for (GeneData[] row : schedule) {
            GeneData gene = row[timeIdx];
            if (gene == null) continue;
            String teacherCode = getTeacherCode(gene);
            if (!teacherSet.add(teacherCode)) return true;
        }
        return false;
    }
}