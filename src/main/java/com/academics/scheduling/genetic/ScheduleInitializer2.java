/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.Teacher;
import com.academics.scheduling.entity.TeacherDuty;
import com.academics.scheduling.entity.TeacherSubject;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author rumon
 */
public class ScheduleInitializer2 {
    
    public static List<ChromosomeData> generateInitialPopulation(List<TeachingAssignment> teachingAssignments,
                                                             List<Timeslot> timeslots,
                                                             List<Kelas> classRooms,
                                                             int populationSize) {

        List<ChromosomeData> population = new ArrayList<>();

        for (int i = 0; i < populationSize; i++) {
            GeneData[][] scheduleMatrix = new GeneData[classRooms.size()][timeslots.size()];
            Map<String, Set<Timeslot>> teacherSchedule = new HashMap<>();
            Map<Kelas, Set<Timeslot>> classSchedule = new HashMap<>();
            Map<Integer, Map<String, Integer>> dailyClassAssignmentCount = new HashMap<>();
            Map<TeachingAssignment, Set<String>> assignmentUsedDays = new HashMap<>();
            Map<Integer, Map<String, Map<String, Integer>>> classDailySubjectSessions = new HashMap<>();

            List<GenePlan> sessionPlans = new ArrayList<>();

            // Bagi credit hours jadi sesi per hari (2-3 jam per hari)
            for (TeachingAssignment assignment : teachingAssignments) {
                List<Integer> dailySplits = splitCreditHours(assignment.getTeacherSubject().getSubject().getCreditHours());
                for (int dailyHour : dailySplits) {
                    for (int j = 0; j < dailyHour; j++) {
                        sessionPlans.add(new GenePlan(assignment));
                    }
                }
            }

            // Acak urutan sesi
            Collections.shuffle(sessionPlans);

            for (GenePlan plan : sessionPlans) {
                TeachingAssignment assignment = plan.assignment;
                Kelas kelas = assignment.getClassRoom();
                String teacherId = assignment.getTeacherSubject().getTeacher().getTeacherCode();
                int classIndex = classRooms.indexOf(kelas);

                List<Timeslot> shuffledSlots = new ArrayList<>(timeslots);
                Collections.shuffle(shuffledSlots);

                boolean assigned = false;
                for (Timeslot timeslot : shuffledSlots) {
                    int timeslotIndex = timeslots.indexOf(timeslot);
                    String day = timeslot.getDay();
                    int classId = kelas.getClassId();
                    String subjectKey = assignment.getTeacherSubject().getCode();
                    String subjectCode = assignment.getTeacherSubject().getSubject().getSubjectCode();
                    String dailyKey = day + "_" + subjectKey;
                    
                    // Cek jumlah mapel unik dalam satu hari
                    Map<String, Integer> subjectSessionCount = classDailySubjectSessions
                        .computeIfAbsent(classId, k -> new HashMap<>())
                        .computeIfAbsent(day, d -> new HashMap<>());

                    subjectSessionCount.put(subjectCode, subjectSessionCount.getOrDefault(subjectCode, 0) + 1);

                    // validasi distribusi
                    if (!isDailyDistributionValid(day, subjectSessionCount.values())) {
                        // Undo sementara
                        subjectSessionCount.put(subjectCode, subjectSessionCount.get(subjectCode) - 1);
                        continue;
                    }

                    int currentCount = dailyClassAssignmentCount
                            .computeIfAbsent(classId, k -> new HashMap<>())
                            .getOrDefault(dailyKey, 0);

                    int maxDailyCount = getMaxDailySlot(assignment);
                    if (currentCount >= maxDailyCount) continue;

                    // Jangan sebar lebih dari 3 hari
                    Set<String> usedDays = assignmentUsedDays.computeIfAbsent(assignment, k -> new HashSet<>());
                    if (!usedDays.contains(day) && usedDays.size() >= getMaxSpreadDays(assignment)) continue;

                    if (scheduleMatrix[classIndex][timeslotIndex] == null &&
                        !teacherSchedule.getOrDefault(teacherId, Set.of()).contains(timeslot) &&
                        !classSchedule.getOrDefault(kelas, Set.of()).contains(timeslot)) {

                        scheduleMatrix[classIndex][timeslotIndex] = new GeneData(assignment, timeslot);
                        teacherSchedule.computeIfAbsent(teacherId, k -> new HashSet<>()).add(timeslot);
                        classSchedule.computeIfAbsent(kelas, k -> new HashSet<>()).add(timeslot);
                        dailyClassAssignmentCount.get(classId).put(dailyKey, currentCount + 1);
                        usedDays.add(day);
                        assigned = true;
                        break;
                    }
                }

                if (!assigned) {
                    // Paksa di kelas yang benar jika masih tidak tertampung
                    int classIdx = classIndex;
                    for (int timeslotIdx = 0; timeslotIdx < scheduleMatrix[classIdx].length; timeslotIdx++) {
                        if (scheduleMatrix[classIdx][timeslotIdx] == null) {
                            Timeslot t = timeslots.get(timeslotIdx);
                            scheduleMatrix[classIdx][timeslotIdx] = new GeneData(assignment, t);
                            assignmentUsedDays.computeIfAbsent(assignment, k -> new HashSet<>()).add(t.getDay());
                            break;
                        }
                    }
                }
            }

            population.add(new ChromosomeData(scheduleMatrix, classRooms, timeslots));
        }

        return population;
    }

    // Mengelompokkan jam per hari (contoh: 6 jam → 2-2-2)
    private static List<Integer> splitCreditHours(int creditHours) {
        Random rand = new Random();

        return switch (creditHours) {
            case 2 -> List.of(2);
            case 3 -> List.of(3);
            case 4 -> List.of(2, 2);
            case 5 -> List.of(3, 2);
            case 6 -> rand.nextBoolean() ? List.of(2, 2, 2) : List.of(3, 3); // 2 atau 3 hari
            default -> List.of();
        };
    }

    // Mendapatkan batas maksimal sesi per hari untuk satu kelas
    private static int getMaxDailySlot(TeachingAssignment assignment) {
        int ch = assignment.getTeacherSubject().getSubject().getCreditHours();
        return Math.min(3, ch);
    }

    // Mendapatkan berapa banyak hari sesi harus disebar
    private static int getMaxSpreadDays(TeachingAssignment assignment) {
        int ch = assignment.getTeacherSubject().getSubject().getCreditHours();
        return switch (ch) {
            case 2, 3 -> 1;
            case 4, 5 -> 2;
            case 6 -> 2 + new Random().nextInt(2); // 2 atau 3
            default -> 1;
        };
    }

    // Struktur pembungkus agar sesi bisa dikendalikan per daily slot
    private static class GenePlan {
        TeachingAssignment assignment;
        GenePlan(TeachingAssignment a) { this.assignment = a; }
    }
    
    private static boolean isDailyDistributionValid(String day, Collection<Integer> sessionCounts) {
        int subjectCount = sessionCounts.size();
        return subjectCount >= 3 && subjectCount <= 4;
    }
}
