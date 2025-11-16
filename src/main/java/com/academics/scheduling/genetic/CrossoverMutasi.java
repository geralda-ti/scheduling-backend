/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author rumon
 */
public class CrossoverMutasi {
    public static List<ChromosomeData> twoPointCrossover(List<ChromosomeData> parents, List<Kelas> allClasses, 
                                                     List<Timeslot> allTimeslots, List<TeachingAssignment> allTeachingAssignments,
                                                     double crossoverRate, double mutationRate) {
        Random random = new Random();
        List<ChromosomeData> offspring = new ArrayList<>();

        for (int i = 0; i < parents.size(); i += 2) {
            ChromosomeData parent1 = parents.get(i);
            ChromosomeData parent2 = parents.get((i + 1) % parents.size());

            if (random.nextDouble() < crossoverRate) {
                GeneData[][] child1Matrix = cloneMatrix(parent1.getScheduleMatrix());
                GeneData[][] child2Matrix = cloneMatrix(parent2.getScheduleMatrix());

                int length = parent1.getScheduleMatrix().length;

                // Tentukan dua titik crossover berbeda
                int point1 = random.nextInt(length);
                int point2 = random.nextInt(length);
                while (point2 == point1) {
                    point2 = random.nextInt(length);
                }

                // Pastikan point1 < point2
                int start = Math.min(point1, point2);
                int end = Math.max(point1, point2);

                // Tukar bagian tengah antara start dan end
                for (int j = start; j < end; j++) {
                    child1Matrix[j] = Arrays.copyOf(parent2.getScheduleMatrix()[j], parent2.getScheduleMatrix()[j].length);
                    child2Matrix[j] = Arrays.copyOf(parent1.getScheduleMatrix()[j], parent1.getScheduleMatrix()[j].length);
                }

                ChromosomeData child1 = smartMutateChromosome(new ChromosomeData(child1Matrix, allClasses, allTimeslots),
                                                          allClasses, allTimeslots, allTeachingAssignments, mutationRate);
                ChromosomeData child2 = smartMutateChromosome(new ChromosomeData(child2Matrix, allClasses, allTimeslots),
                                                          allClasses, allTimeslots, allTeachingAssignments, mutationRate);
                
                child1 = repairChromosome(child1, allClasses, allTimeslots, allTeachingAssignments);
                child2 = repairChromosome(child2, allClasses, allTimeslots, allTeachingAssignments);
                
                offspring.add(child1);
                offspring.add(child2);
            } else {
                ChromosomeData child1 = smartMutateChromosome(parent1, allClasses, allTimeslots, allTeachingAssignments, mutationRate);
                ChromosomeData child2 = smartMutateChromosome(parent2, allClasses, allTimeslots, allTeachingAssignments, mutationRate);
                
                child1 = repairChromosome(child1, allClasses, allTimeslots, allTeachingAssignments);
                child2 = repairChromosome(child2, allClasses, allTimeslots, allTeachingAssignments);
                
                offspring.add(child1);
                offspring.add(child2);
            }
        }
        return offspring;
    }
    
    private static GeneData[][] cloneMatrix(GeneData[][] original) {
        GeneData[][] clone = new GeneData[original.length][];
        for (int i = 0; i < original.length; i++) {
            clone[i] = Arrays.copyOf(original[i], original[i].length);
        }
        return clone;
    }

    public static ChromosomeData smartMutateChromosome(ChromosomeData chromosome, List<Kelas> allClasses,
                                                   List<Timeslot> allTimeslots, List<TeachingAssignment> allTeachingAssignments,
                                                   double mutationRate) {
        Random random = new Random();
        GeneData[][] mutatedMatrix = Arrays.stream(chromosome.getScheduleMatrix())
                                       .map(GeneData[]::clone)
                                       .toArray(GeneData[][]::new);

        int numClasses = mutatedMatrix.length;
        int numSlots = mutatedMatrix[0].length;
        
        for (int classIdx = 0; classIdx < numClasses; classIdx++) {
            for (int slotIdx = 0; slotIdx < numSlots; slotIdx++) {
                if (random.nextDouble() < mutationRate) {
                    // Ambil salah satu TeachingAssignment yang cocok untuk kelas ini
                    int currentClassId = allClasses.get(classIdx).getClassId();

                    // Filter TeachingAssignment berdasarkan classId yang cocok
                    List<TeachingAssignment> validAssignments = allTeachingAssignments.stream()
                        .filter(ta -> ta.getClassId() == currentClassId)
                        .collect(Collectors.toList());

                    if (!validAssignments.isEmpty()) {
                        TeachingAssignment newAssignment = validAssignments.get(random.nextInt(validAssignments.size()));
                        Timeslot newTimeslot = allTimeslots.get(random.nextInt(allTimeslots.size()));

                        int creditHours = newAssignment.getTeacherSubject().getSubject().getCreditHours();

                        int maxAllowedDays = switch (creditHours) {
                            case 2, 3 -> 1;
                            case 4, 5 -> 2;
                            case 6 -> 3;
                            default -> Integer.MAX_VALUE;
                        };

                        // Hitung berapa hari yang sudah digunakan oleh TeacherSubject ini untuk kelas ini
                        Set<String> daysUsed = new HashSet<>();
                        for (int i = 0; i < numSlots; i++) {
                            GeneData gene = mutatedMatrix[classIdx][i];
                            if (gene != null &&
                                gene.getTeachingAssignment().getTeacherSubject().getCode()
                                    .equals(newAssignment.getTeacherSubject().getCode())) {
                                daysUsed.add(gene.getTimeslot().getDay());
                            }
                        }

                        // Tambahkan hari baru jika timeslot ini belum digunakan
                        boolean isNewDay = !daysUsed.contains(newTimeslot.getDay());

                        if (daysUsed.size() + (isNewDay ? 1 : 0) > maxAllowedDays) {
                            continue; // Melebihi batas hari yang diperbolehkan
                        }
                    
                        // Cek apakah guru ini sudah mengajar di timeslot yang sama di kelas lain
                        boolean conflict = false;
                        
                        // Cek semua kelas dan timeslot untuk konflik
                        for (int otherClassIdx = 0; otherClassIdx < numClasses; otherClassIdx++) {
                            if (otherClassIdx == classIdx) continue; // Tidak perlu cek kelas yang sama

                            // Cek apakah guru yang sama mengajar di slot yang sama
                            for (int otherSlotIdx = 0; otherSlotIdx < numSlots; otherSlotIdx++) {
                                GeneData otherGene = mutatedMatrix[otherClassIdx][otherSlotIdx];
                                if (otherGene != null && otherGene.getTimeslot().equals(newTimeslot)) {
                                    String otherTeacherId = otherGene.getTeachingAssignment().getTeacherSubject()
                                                                      .getTeacher().getTeacherCode();
                                    String teacherId = newAssignment.getTeacherSubject().getTeacher().getTeacherCode();

                                    if (teacherId.equals(otherTeacherId)) {
                                        conflict = true;
                                        break;
                                    }
                                }
                            }
                            if (conflict) break;
                        }

                        if (!conflict) {
                            mutatedMatrix[classIdx][slotIdx] = new GeneData(newAssignment, newTimeslot);
                        }
                    }
                }
            }
        }

        ChromosomeData mutatedChromosome = new ChromosomeData(mutatedMatrix, allClasses, allTimeslots);
        mutatedChromosome.recalculateFitness(); // Hitung ulang fitness setelah mutasi
        
        return mutatedChromosome;
    }
    
    public static ChromosomeData repairChromosome(ChromosomeData chromosome,
                                              List<Kelas> allClasses,
                                              List<Timeslot> allTimeslots,
                                              List<TeachingAssignment> allTeachingAssignments) {
        GeneData[][] matrix = chromosome.getScheduleMatrix();
        int numClasses = matrix.length;
        int numSlots = matrix[0].length;
        
//        Map<String, List<Integer>> daySlotMap = new HashMap<>();
//        for (int i = 0; i < allTimeslots.size(); i++) {
//            String day = allTimeslots.get(i).getDay();
//            daySlotMap.computeIfAbsent(day, k -> new ArrayList<>()).add(i);
//        }
//
//        for (int classIdx = 0; classIdx < numClasses; classIdx++) {
//            for (String day : daySlotMap.keySet()) {
//                List<Integer> slotIdxs = daySlotMap.get(day);
//                Map<String, List<Integer>> subjectToSlots = new HashMap<>();
//
//                // Step 1: Kumpulkan semua subject pada hari itu
//                for (int slotIdx : slotIdxs) {
//                    Gene g = matrix[classIdx][slotIdx];
//                    if (g != null) {
//                        String subjectCode = g.getTeachingAssignment().getTeacherSubject().getSubject().getSubjectCode();
//                        subjectToSlots.computeIfAbsent(subjectCode, k -> new ArrayList<>()).add(slotIdx);
//                    }
//                }
//
//                // Step 2: Jika lebih dari 4 subject, lakukan pemindahan
//                while (subjectToSlots.size() > 4) {
//                    // 2.1 Cari subject dengan sesi paling sedikit (misalnya MTK)
//                    String toMoveSubject = null;
//                    int minCount = Integer.MAX_VALUE;
//
//                    for (Map.Entry<String, List<Integer>> entry : subjectToSlots.entrySet()) {
//                        if (entry.getValue().size() < minCount) {
//                            minCount = entry.getValue().size();
//                            toMoveSubject = entry.getKey();
//                        }
//                    }
//
//                    if (toMoveSubject == null) break;
//
//                    // 2.2 Ambil satu sesi toMoveSubject di hari ini
//                    int slotToMove = subjectToSlots.get(toMoveSubject).get(0);
//                    Gene geneToMove = matrix[classIdx][slotToMove];
//
//                    boolean moved = false;
//
//                    // 2.3 Cari hari lain yang punya subject ini hanya 1 sesi
//                    for (String targetDay : daySlotMap.keySet()) {
//                        if (targetDay.equals(day)) continue;
//
//                        List<Integer> targetSlots = daySlotMap.get(targetDay);
//                        int count = 0;
//                        for (int idx : targetSlots) {
//                            Gene g = matrix[classIdx][idx];
//                            if (g != null && g.getTeachingAssignment().getTeacherSubject().getSubject().getSubjectCode().equals(toMoveSubject)) {
//                                count++;
//                            }
//                        }
//
//                        if (count == 1) {
//                            // Pindahkan ke slot kosong di targetDay
//                            for (int idx : targetSlots) {
//                                if (matrix[classIdx][idx] == null) {
//                                    matrix[classIdx][idx] = geneToMove;
//                                    matrix[classIdx][slotToMove] = null;
//                                    moved = true;
//                                    break;
//                                }
//                            }
//                        }
//
//                        if (moved) break;
//                    }
//
//                    if (!moved) break; // Gagal pindah, keluar loop
//
//                    // Update subjectToSlots
//                    subjectToSlots = new HashMap<>();
//                    for (int idx : slotIdxs) {
//                        Gene g = matrix[classIdx][idx];
//                        if (g != null) {
//                            String code = g.getTeachingAssignment().getTeacherSubject().getSubject().getSubjectCode();
//                            subjectToSlots.computeIfAbsent(code, k -> new ArrayList<>()).add(idx);
//                        }
//                    }
//
//                    // Step 3: Isi slot kosong yang baru dengan subject lain dari hari itu yang paling sedikit
//                    Set<String> remainingSubjects = subjectToSlots.keySet();
//                    String toFillSubject = null;
//                    int minFillCount = Integer.MAX_VALUE;
//
//                    for (String subject : remainingSubjects) {
//                        int count = subjectToSlots.get(subject).size();
//                        if (count < minFillCount) {
//                            minFillCount = count;
//                            toFillSubject = subject;
//                        }
//                    }
//
//                    if (toFillSubject != null) {
//                        // Cari hari lain yang punya subject ini hanya 1 sesi
//                        for (String sourceDay : daySlotMap.keySet()) {
//                            if (sourceDay.equals(day)) continue;
//
//                            List<Integer> sourceSlots = daySlotMap.get(sourceDay);
//                            int count = 0;
//                            for (int idx : sourceSlots) {
//                                Gene g = matrix[classIdx][idx];
//                                if (g != null && g.getTeachingAssignment().getTeacherSubject().getSubject().getSubjectCode().equals(toFillSubject)) {
//                                    count++;
//                                }
//                            }
//
//                            if (count == 1) {
//                                for (int idx : sourceSlots) {
//                                    Gene g = matrix[classIdx][idx];
//                                    if (g != null && g.getTeachingAssignment().getTeacherSubject().getSubject().getSubjectCode().equals(toFillSubject)) {
//                                        // Pindahkan ke slot kosong
//                                        for (int sIdx : slotIdxs) {
//                                            if (matrix[classIdx][sIdx] == null) {
//                                                matrix[classIdx][sIdx] = g;
//                                                matrix[classIdx][idx] = null;
//                                                break;
//                                            }
//                                        }
//                                        break;
//                                    }
//                                }
//                                break;
//                            }
//                        }
//                    }
//                }
//            }
//        }

        // STEP 1: Hapus konflik guru mengajar di lebih dari satu kelas di slot yang sama
        for (int slotIdx = 0; slotIdx < numSlots; slotIdx++) {
            Set<String> usedTeachersThisSlot = new HashSet<>();
            for (int classIdx = 0; classIdx < numClasses; classIdx++) {
                GeneData gene = matrix[classIdx][slotIdx];
                if (gene != null) {
                    String teacherId = gene.getTeachingAssignment().getTeacherSubject().getTeacher().getTeacherCode();
                    if (usedTeachersThisSlot.contains(teacherId)) {
                        matrix[classIdx][slotIdx] = null; // konflik
                    } else {
                        usedTeachersThisSlot.add(teacherId);
                    }
                }
            }
        }

        // STEP 2: Hitung posisi TeachingAssignment yang valid
        Map<TeachingAssignment, List<int[]>> assignmentPositions = new HashMap<>();
        for (int i = 0; i < numClasses; i++) {
            for (int j = 0; j < numSlots; j++) {
                GeneData gene = matrix[i][j];
                if (gene != null) {
                    TeachingAssignment ta = gene.getTeachingAssignment();
                    int classIdFromMatrix = allClasses.get(i).getClassId();
                    if (ta.getClassId() == classIdFromMatrix) {
                        assignmentPositions.computeIfAbsent(ta, k -> new ArrayList<>()).add(new int[]{i, j});
                    } else {
                        matrix[i][j] = null; // bukan assignment-nya
                    }
                }
            }
        }

        // STEP 3: Hapus sesi berlebih
        for (TeachingAssignment ta : assignmentPositions.keySet()) {
            int credit = ta.getTeacherSubject().getSubject().getCreditHours();
            List<int[]> positions = assignmentPositions.get(ta);
            if (positions.size() > credit) {
                // Hapus dari yang paling awal (bisa dioptimasi dengan sort berdasarkan hari)
                int excess = positions.size() - credit;
                for (int i = 0; i < excess; i++) {
                    int[] pos = positions.get(i);
                    matrix[pos[0]][pos[1]] = null;
                }
            }
        }

        // STEP 4: Tambah sesi kurang
        for (TeachingAssignment ta : allTeachingAssignments) {
            int credit = ta.getTeacherSubject().getSubject().getCreditHours();
            List<int[]> currentPositions = assignmentPositions.getOrDefault(ta, new ArrayList<>());
            int currentCount = currentPositions.size();
            if (currentCount >= credit) continue;

            int classIdx = -1;
            for (int i = 0; i < allClasses.size(); i++) {
                if (allClasses.get(i).getClassId() == ta.getClassId()) {
                    classIdx = i;
                    break;
                }
            }
            if (classIdx == -1) continue;

            // Batasan hari maksimal
            int maxAllowedDays = switch (credit) {
                case 2, 3 -> 1;
                case 4, 5 -> 2;
                case 6 -> 3;
                default -> Integer.MAX_VALUE;
            };

            // Distribusi jam
            int[][] distribusi;
            if (credit <= 3 ) distribusi = new int[][]{{credit}};
            else if (credit == 4) distribusi = new int[][]{{2, 2}};
            else if (credit == 5) distribusi = new int[][]{{3, 2}};
            else distribusi = new int[][]{{2, 2, 2}, {3, 3}};

            boolean assigned = false;
            outerDistribusi:
            for (int[] pattern : distribusi) {
                // Skip jika pattern melebihi batas hari
                if (pattern.length > maxAllowedDays) continue;

                // Pemetaan hari ke slot kosong
                Map<String, List<Integer>> slotByDay = new HashMap<>();
                for (int slotIdx = 0; slotIdx < numSlots; slotIdx++) {
                    Timeslot ts = allTimeslots.get(slotIdx);
                    if (matrix[classIdx][slotIdx] == null) {
                        slotByDay.computeIfAbsent(ts.getDay(), k -> new ArrayList<>()).add(slotIdx);
                    }
                }

                List<String> availableDays = new ArrayList<>(slotByDay.keySet());
                List<List<String>> dayCombinations = generateCombinations(availableDays, pattern.length);

                for (List<String> selectedDays : dayCombinations) {
                    if (selectedDays.size() > maxAllowedDays) continue; // Tambahan pengecekan

                    List<Integer> selectedSlots = new ArrayList<>();
                    boolean valid = true;

                    for (int i = 0; i < pattern.length; i++) {
                        String day = selectedDays.get(i);
                        List<Integer> slots = new ArrayList<>(slotByDay.getOrDefault(day, new ArrayList<>()));
                        slots.sort(Comparator.naturalOrder());

                        List<Integer> available = new ArrayList<>();
                        for (int idx : slots) {
                            String teacherId = ta.getTeacherSubject().getTeacher().getTeacherCode();
                            boolean conflict = false;
                            for (int c = 0; c < numClasses; c++) {
                                GeneData g = matrix[c][idx];
                                if (g != null && g.getTeachingAssignment().getTeacherSubject().getTeacher().getTeacherCode().equals(teacherId)) {
                                    conflict = true;
                                    break;
                                }
                            }
                            if (!conflict) available.add(idx);
                            if (available.size() == pattern[i]) break;
                        }

                        if (available.size() < pattern[i]) {
                            valid = false;
                            break;
                        }
                        selectedSlots.addAll(available.subList(0, pattern[i]));
                    }

                    if (valid && selectedSlots.size() == credit) {
                        for (int idx : selectedSlots) {
                            Timeslot ts = allTimeslots.get(idx);
                            matrix[classIdx][idx] = new GeneData(ta, ts);
                        }
                        assigned = true;
                        break outerDistribusi;
                    }
                }
            }

            // Fallback: isi secara bebas jika distribusi gagal
            if (!assigned) {
                int inserted = 0;
                for (int slotIdx = 0; slotIdx < numSlots && inserted < (credit - currentCount); slotIdx++) {
                    if (matrix[classIdx][slotIdx] == null) {
                        Timeslot ts = allTimeslots.get(slotIdx);
                        boolean conflict = false;
                        String teacherId = ta.getTeacherSubject().getTeacher().getTeacherCode();
                        for (int c = 0; c < numClasses; c++) {
                            GeneData g = matrix[c][slotIdx];
                            if (g != null && g.getTeachingAssignment().getTeacherSubject().getTeacher().getTeacherCode().equals(teacherId)) {
                                conflict = true;
                                break;
                            }
                        }
                        if (!conflict) {
                            matrix[classIdx][slotIdx] = new GeneData(ta, ts);
                            inserted++;
                        }
                    }
                }
                
                // Fallback 2: FORCE INSERT meskipun konflik
                List<int[]> updatedPositions = new ArrayList<>();
                for (int i = 0; i < matrix.length; i++) {
                    for (int j = 0; j < matrix[0].length; j++) {
                        GeneData g = matrix[i][j];
                        if (g != null && g.getTeachingAssignment().equals(ta)) {
                            updatedPositions.add(new int[]{i, j});
                        }
                    }
                }

                int finalCount = updatedPositions.size();
                int sisa = credit - finalCount;
                if (sisa > 0) {
                    System.out.println("⚠️ FORCE INSERT " + sisa + " sesi untuk " +
                        ta.getTeacherSubject().getTeacher().getTeacherName() + " - " +
                        ta.getTeacherSubject().getSubject().getSubjectName());

                    for (int slotIdx = 0; slotIdx < numSlots && sisa > 0; slotIdx++) {
                        if (matrix[classIdx][slotIdx] == null) {
                            Timeslot ts = allTimeslots.get(slotIdx);
                            matrix[classIdx][slotIdx] = new GeneData(ta, ts);
                            sisa--;
                        }
                    }
                }
            }
        }

        ChromosomeData repaired = new ChromosomeData(matrix, allClasses, allTimeslots);
        repaired.recalculateFitness();
        return repaired;
    }
    
    private static List<List<String>> generateCombinations(List<String> items, int k) {
        List<List<String>> result = new ArrayList<>();
        generateCombinationsHelper(items, 0, new ArrayList<>(), k, result);
        return result;
    }

    private static void generateCombinationsHelper(List<String> items, int start, List<String> current, int k, List<List<String>> result) {
        if (current.size() == k) {
            result.add(new ArrayList<>(current));
            return;
        }
        for (int i = start; i < items.size(); i++) {
            current.add(items.get(i));
            generateCombinationsHelper(items, i + 1, current, k, result);
            current.remove(current.size() - 1);
        }
    }
}
