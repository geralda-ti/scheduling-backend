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
public class ChromosomeData {
    private GeneData[][] scheduleMatrix; // Matriks kelas × timeslot
    private List<Kelas> classList; // Daftar kelas untuk indeks
    private List<Timeslot> timeslotList; // Daftar timeslot untuk indeks
    private double fitness;
    private int numClasses;  // Jumlah kelas
    private int numTimeslots; // Jumlah timeslot
    
    public ChromosomeData(GeneData[][] scheduleMatrix, List<Kelas> classList, List<Timeslot> timeslotList) {
        this.scheduleMatrix = scheduleMatrix;
        this.classList = classList;
        this.timeslotList = timeslotList;
        this.numClasses = classList.size();
        this.numTimeslots = timeslotList.size();
        this.fitness = calculateFitness();
    }
    
    public GeneData[][] getScheduleMatrix() {
        return scheduleMatrix;
    }

    public List<GeneData> getFlattenedGenes() {
        List<GeneData> genes = new ArrayList<>();
        for (int i = 0; i < numClasses; i++) {
            for (int j = 0; j < numTimeslots; j++) {
                if (scheduleMatrix[i][j] != null) {
                    genes.add(scheduleMatrix[i][j]);
                }
            }
        }
        return genes;
    }
    
    private double calculateFitness() {
        int penalty = 0;
        Map<String, Set<Integer>> teacherSchedule = new HashMap<>();
        Map<Integer, Integer> teachingAssignmentCounter = new HashMap<>();
        Map<Integer, Set<String>> teachmentDays = new HashMap<>();
        Map<Integer, Map<String, Set<String>>> classDailySubjects = new HashMap<>();
        
        System.out.println("Menghitung fitness...");
        
        int totalGenes = 0;
        for (int i = 0; i < numClasses; i++) {
            for (int j = 0; j < numTimeslots; j++) {
                if (scheduleMatrix[i][j] != null) {
                    totalGenes++;
                }
            }
        }
        System.out.println("Total gen dalam kromosom: " + totalGenes);
        
        for (int classIdx = 0; classIdx < numClasses; classIdx++) {
            for (int slotIdx = 0; slotIdx < numTimeslots; slotIdx++) {
                GeneData gene = scheduleMatrix[classIdx][slotIdx];
                if (gene == null) {
                    System.out.println("Peringatan: Ada gene null pada classIdx: " + classIdx + ", slotIdx: " + slotIdx);
                    continue;
                }
                
                TeachingAssignment assignment = gene.getTeachingAssignment();
                String teacherId = assignment.getTeacherSubject().getTeacher().getTeacherCode();
                int timeslotId = gene.getTimeslot().getTimeslotId();
                int teachmentId = assignment.getTeachmentId();
                String day = gene.getTimeslot().getDay();
                String subjectCode = assignment.getTeacherSubject().getSubject().getSubjectCode();

                // Cek bentrok jadwal guru
                teacherSchedule.putIfAbsent(teacherId, new HashSet<>());
                if (teacherSchedule.get(teacherId).contains(timeslotId)) {
                    penalty += 10;
                }
                teacherSchedule.get(teacherId).add(timeslotId);
                
                // Hitung jumlah assignment per TeachingAssignment
                teachingAssignmentCounter.put(teachmentId, teachingAssignmentCounter.getOrDefault(teachmentId, 0) + 1);
                
                // Catat hari-hari mengajar untuk assignment ini
                teachmentDays.putIfAbsent(teachmentId, new HashSet<>());
                teachmentDays.get(teachmentId).add(day);
                
                // Catat subject per hari untuk masing-masing kelas
                classDailySubjects.putIfAbsent(classIdx, new HashMap<>());
                classDailySubjects.get(classIdx).putIfAbsent(day, new HashSet<>());
                classDailySubjects.get(classIdx).get(day).add(subjectCode);
            }
        }
        
        for (Map.Entry<Integer, Map<String, Set<String>>> classEntry : classDailySubjects.entrySet()) {
            int classIdx = classEntry.getKey();
            Map<String, Set<String>> dailySubjects = classEntry.getValue();

            for (Map.Entry<String, Set<String>> dayEntry : dailySubjects.entrySet()) {
                String day = dayEntry.getKey();
                Set<String> subjects = dayEntry.getValue();

                if (subjects.size() > 4) {
                    int excessSubjects = subjects.size() - 4;
                    penalty += excessSubjects * 1; // Penalti 3 per kelebihan mata pelajaran
                }
            }
        }
        
        for (Map.Entry<Integer, Integer> entry : teachingAssignmentCounter.entrySet()) {
            int teachmentId = entry.getKey();
            int assignedCount = entry.getValue();

            // Ambil credit hours
            TeachingAssignment refAssignment = null;
            outerLoop:
            for (int i = 0; i < numClasses; i++) {
                for (int j = 0; j < numTimeslots; j++) {
                    GeneData g = scheduleMatrix[i][j];
                    if (g != null && g.getTeachingAssignment().getTeachmentId() == teachmentId) {
                        refAssignment = g.getTeachingAssignment();
                        break outerLoop;
                    }
                }
            }

            if (refAssignment == null) continue;

            int creditHours = refAssignment.getTeacherSubject().getSubject().getCreditHours();

            // Penalti jika jumlah sesi melebihi credit hours
            if (assignedCount > creditHours) {
                penalty += (assignedCount - creditHours);
            }

            // Hitung jumlah hari unik penempatan
            int actualDays = teachmentDays.get(teachmentId).size();

            int maxAllowedDays = switch (creditHours) {
                case 2, 3 -> 1;           // hanya boleh dalam 1 hari
                case 4, 5 -> 2;           // hanya boleh tersebar dalam 2 hari
                case 6 -> 3;              // maksimal 3 hari (karena bisa 2+2+2 atau 3+3)
                default -> Integer.MAX_VALUE; // tidak dibatasi untuk credit hours lain
            };

            if (actualDays > maxAllowedDays) {
                penalty += (actualDays - maxAllowedDays) * 1; // penalti per kelebihan hari
            }
        }

        System.out.println("Total Penalti: " + penalty);
        
        double fitness = 1.0 / (1 + penalty);
        System.out.println("Fitness akhir: " + fitness);
        return fitness;
    }
    
    public void recalculateFitness() {
        this.fitness = calculateFitness();
    }
    
    public double getFitness() {
        return fitness;
    }
    
    public List<Kelas> getClassList() {
        return classList;
    }

    public List<Timeslot> getTimeslotList() {
        return timeslotList;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int classIdx = 0; classIdx < numClasses; classIdx++) {
            sb.append("Kelas ").append(classIdx + 1).append(": ");
            for (int slotIdx = 0; slotIdx < numTimeslots; slotIdx++) {
                GeneData gene = scheduleMatrix[classIdx][slotIdx];
                sb.append(gene != null ? gene.toString() : " - ").append(" | ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
