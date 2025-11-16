/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import io.jenetics.Genotype;
import io.jenetics.util.ISeq;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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
public class ScheduleCodec {
    private final List<TeachingAssignment> assignments;
    private final List<Timeslot> timeslots;
    private final List<Kelas> classRooms;

    private static final int MAX_SUBJECTS_PER_DAY = 4; // max mapel per kelas per hari
    private static final int MAX_SESSIONS_PER_DAY = 3; // max sesi per subject per hari
    private static final int MAX_SINGLE_SESSION_SUBJECTS_PER_DAY = 2;

    private final Random random = new Random(42);

    public ScheduleCodec(List<TeachingAssignment> assignments,
                         List<Timeslot> timeslots,
                         List<Kelas> classRooms) {
        this.assignments = assignments;
        this.timeslots = timeslots;
        this.classRooms = classRooms;
    }

    // --- helper inner class untuk chunk ---
    private static class Chunk {
        final TeachingAssignment assignment;
        final Kelas kelas;
        final String teacherId;
        final String subjectCode;
        int size; // 1,2 atau 3 (bisa berubah ketika di-split)
        boolean placed = false;

        Chunk(TeachingAssignment a, Kelas k, String teacherId, String subjectCode, int size) {
            this.assignment = a;
            this.kelas = k;
            this.teacherId = teacherId;
            this.subjectCode = subjectCode;
            this.size = size;
        }
    }

    public Genotype<ScheduleGene> encoding() {
        ScheduleGene.setAvailableTimeslots(timeslots);

        GeneData[][] scheduleMatrix = new GeneData[classRooms.size()][timeslots.size()];
        Map<String, Set<Timeslot>> teacherSchedule = new HashMap<>();
        Map<Kelas, Set<Timeslot>> classSchedule = new HashMap<>();
        Map<String, Map<String, Integer>> classDaySubjectCount = new HashMap<>();
        Map<String, Set<String>> classDaySubjects = new HashMap<>();

        List<ScheduleGene> geneList = new ArrayList<>();

        int totalNeed = assignments.stream()
                .mapToInt(a -> a.getTeacherSubject().getSubject().getCreditHours())
                .sum();
        int totalSlots = classRooms.size() * timeslots.size();
        System.out.println("Total kebutuhan sesi: " + totalNeed);
        System.out.println("Total slot tersedia: " + totalSlots);

        // sort assignments by credit hours desc
        List<TeachingAssignment> sortedAssignments = assignments.stream()
                .sorted(Comparator.comparingInt(
                        (TeachingAssignment a) -> a.getTeacherSubject().getSubject().getCreditHours()
                ).reversed())
                .toList();
        
        List<TeachingAssignment> semiRandom = new ArrayList<>(sortedAssignments);
        int portion = (int) (semiRandom.size() * 0.3);
        Collections.shuffle(semiRandom.subList(0, portion), random);
        
//        List<TeachingAssignment> shuffledAssignments = new ArrayList<>(sortedAssignments);
//        Collections.shuffle(shuffledAssignments, random);

        // unique days ordered (assume timeslot days already in natural order)
        List<String> uniqueDays = timeslots.stream()
                .map(Timeslot::getDay)
                .distinct()
                .sorted()
                .toList();

        // packing block preferences per day
        Map<String, List<int[]>> packingBlocks = createPackingBlocks(timeslots);

        // --- 1) buat chunk pool dari semua assignment (per kelas) ---
        List<Chunk> chunkPool = new ArrayList<>();
        for (TeachingAssignment a : semiRandom) {
            // asumsi a.getClassRoom() mengembalikan satu kelas; kalau TA bisa banyak kelas, ubah di sini.
            Kelas kelas = a.getClassRoom();
            int creditHours = a.getTeacherSubject().getSubject().getCreditHours();
            String teacherId = a.getTeacherSubject().getTeacher().getTeacherCode();
            String subjectCode = a.getTeacherSubject().getSubject().getSubjectCode();

            List<Integer> initialChunks = splitIntoChunks(creditHours);
            for (int c : initialChunks) {
                chunkPool.add(new Chunk(a, kelas, teacherId, subjectCode, c));
            }
        }

        // --- 2) pass: isi per-hari berdasarkan packing block (prefer exact fit) ---
        for (String day : uniqueDays) {
            List<Timeslot> dailySlots = timeslots.stream()
                    .filter(ts -> ts.getDay().equals(day))
                    .sorted(Comparator.comparingInt(Timeslot::getPeriod))
                    .toList();

            List<int[]> options = packingBlocks.getOrDefault(day, List.of());
            if (options.isEmpty()) continue;

            int[] chosenConfig = pickBestBlockConfigForDay(options, chunkPool);

            int startIndex = 0;
            for (int blockSize : chosenConfig) {
                if (startIndex + blockSize > dailySlots.size()) break;
                List<Timeslot> candidateSlots = dailySlots.subList(startIndex, startIndex + blockSize);

                Chunk chosenChunk = null;
                for (Chunk ch : chunkPool) {
                    if (ch.placed) continue;
                    if (ch.size != blockSize) continue;

                    String classDayKey = ch.kelas.getClassId() + "-" + day;
                    Set<String> daySubjects = classDaySubjects.computeIfAbsent(classDayKey, k -> new HashSet<>());
                    if (!daySubjects.contains(ch.subjectCode) && daySubjects.size() >= MAX_SUBJECTS_PER_DAY) {
                        continue;
                    }

                    int currentCount = classDaySubjectCount
                            .computeIfAbsent(classDayKey, k -> new HashMap<>())
                            .getOrDefault(ch.subjectCode, 0);
                    if (currentCount + ch.size > MAX_SESSIONS_PER_DAY) continue;

                    boolean available = candidateSlots.stream().allMatch(ts ->
                            scheduleMatrix[classRooms.indexOf(ch.kelas)][timeslots.indexOf(ts)] == null &&
                                    !teacherSchedule.getOrDefault(ch.teacherId, Set.of()).contains(ts) &&
                                    !classSchedule.getOrDefault(ch.kelas, Set.of()).contains(ts)
                    );
                    if (!available) continue;

                    if (!isValidSingleSessionRule(classDayKey, ch.subjectCode,
                            currentCount + ch.size, classDaySubjectCount)) {
                        continue;
                    }

                    chosenChunk = ch;
                    break;
                }

                if (chosenChunk != null) {
                    placeChunk(chosenChunk, candidateSlots, scheduleMatrix, teacherSchedule, classSchedule,
                            classDaySubjectCount, classDaySubjects, geneList, day);
                }

                startIndex += blockSize;
            }
        }

        // --- 3) aggressive fallback: sliding window (coba semua posisi dan hari) ---
        boolean progress;
        int loopGuard = 0;
        do {
            progress = false;
            loopGuard++;
            // iterate copy to allow adding smaller chunks while iterating
            List<Chunk> copy = new ArrayList<>(chunkPool);
            for (Chunk ch : copy) {
                if (ch.placed) continue;

                boolean placed = tryPlaceChunkAnywhere(ch, uniqueDays, chunkPool, scheduleMatrix,
                        teacherSchedule, classSchedule, classDaySubjectCount, classDaySubjects, geneList);

                if (placed) {
                    progress = true;
                } else {
                    // jika gagal dan chunk.size > 1, pecah jadi lebih kecil (misal 3 -> 2 + 1)
                    if (ch.size > 1) {
                        List<Integer> parts = splitIntoSmallerChunks(ch.size);
                        // mark original chunk removed (akan tetap ada object ch; kita tandai placed untuk menghindari double)
                        ch.placed = true; // prevent retrying the original large chunk
                        for (int p : parts) {
                            Chunk newChunk = new Chunk(ch.assignment, ch.kelas, ch.teacherId, ch.subjectCode, p);
                            chunkPool.add(newChunk);
                        }
                        progress = true; // karena kita memodifikasi pool, lanjutkan loop
                    }
                }
            }
            // safety: hentikan setelah banyak iterasi untuk mencegah loop tak berujung
        } while (progress && loopGuard < 10);

        // --- laporan akhir: jumlah chunk yang belum terpasang ---
        long remaining = chunkPool.stream().filter(c -> !c.placed).count();
        if (remaining > 0) {
            System.out.println("⚠ Masih ada chunk yang belum terpasang (akan dipaksa isi slot kosong): " + remaining);

            for (Chunk ch : chunkPool) {
                if (ch.placed) continue;

                int classIndex = classRooms.indexOf(ch.kelas);
                boolean placed = false;

                // cari slot kosong berurutan sesuai ukuran chunk
                outer:
                for (int t = 0; t <= timeslots.size() - ch.size; t++) {
                    List<Timeslot> candidate = timeslots.subList(t, t + ch.size);

                    // hanya cek kosong, abaikan guru/kelas
                    boolean empty = candidate.stream().allMatch(ts ->
                        scheduleMatrix[classIndex][timeslots.indexOf(ts)] == null
                    );

                    if (empty) {
                        placeChunkForced(ch, candidate, scheduleMatrix, geneList);
                        placed = true;
                        break outer;
                    }
                }

                // kalau tidak ada blok kosong yang pas, coba taruh di satu slot kosong saja
                if (!placed) {
                    for (Timeslot ts : timeslots) {
                        int tsIndex = timeslots.indexOf(ts);
                        if (scheduleMatrix[classIndex][tsIndex] == null) {
                            GeneData gd = new GeneData(ch.assignment, ts);
                            scheduleMatrix[classIndex][tsIndex] = gd;
                            geneList.add(new ScheduleGene(gd));
                            ch.placed = true;
                            break;
                        }
                    }
                }
            }
        }

        return Genotype.of(new ScheduleChromosome(ISeq.of(geneList)));
    }

    // --- fungsi bantu: tempatkan chunk ke candidate slots dan update struktur ---
    private void placeChunk(Chunk ch,
                            List<Timeslot> candidateSlots,
                            GeneData[][] scheduleMatrix,
                            Map<String, Set<Timeslot>> teacherSchedule,
                            Map<Kelas, Set<Timeslot>> classSchedule,
                            Map<String, Map<String, Integer>> classDaySubjectCount,
                            Map<String, Set<String>> classDaySubjects,
                            List<ScheduleGene> geneList,
                            String day) {
        int classIndex = classRooms.indexOf(ch.kelas);
        for (Timeslot ts : candidateSlots) {
            GeneData gd = new GeneData(ch.assignment, ts);
            scheduleMatrix[classIndex][timeslots.indexOf(ts)] = gd;
            geneList.add(new ScheduleGene(gd));

            teacherSchedule.computeIfAbsent(ch.teacherId, k -> new HashSet<>()).add(ts);
            classSchedule.computeIfAbsent(ch.kelas, k -> new HashSet<>()).add(ts);
        }

        String classDayKey = ch.kelas.getClassId() + "-" + day;
        int prev = classDaySubjectCount
                .computeIfAbsent(classDayKey, k -> new HashMap<>())
                .getOrDefault(ch.subjectCode, 0);
        classDaySubjectCount.get(classDayKey).put(ch.subjectCode, prev + ch.size);
        classDaySubjects.computeIfAbsent(classDayKey, k -> new HashSet<>()).add(ch.subjectCode);

        ch.placed = true;
    }

    // --- coba tempatkan chunk di mana saja (sliding window) ---
    private boolean tryPlaceChunkAnywhere(Chunk ch,
                                          List<String> uniqueDays,
                                          List<Chunk> chunkPool,
                                          GeneData[][] scheduleMatrix,
                                          Map<String, Set<Timeslot>> teacherSchedule,
                                          Map<Kelas, Set<Timeslot>> classSchedule,
                                          Map<String, Map<String, Integer>> classDaySubjectCount,
                                          Map<String, Set<String>> classDaySubjects,
                                          List<ScheduleGene> geneList) {
        for (String day : uniqueDays) {
            List<Timeslot> dailySlots = timeslots.stream()
                    .filter(ts -> ts.getDay().equals(day))
                    .sorted(Comparator.comparingInt(Timeslot::getPeriod))
                    .toList();

            if (dailySlots.size() < ch.size) continue;

            String classDayKey = ch.kelas.getClassId() + "-" + day;
            Set<String> daySubjects = classDaySubjects.computeIfAbsent(classDayKey, k -> new HashSet<>());
            if (!daySubjects.contains(ch.subjectCode) && daySubjects.size() >= MAX_SUBJECTS_PER_DAY) {
                continue;
            }
            int currentCount = classDaySubjectCount
                    .computeIfAbsent(classDayKey, k -> new HashMap<>())
                    .getOrDefault(ch.subjectCode, 0);
            if (currentCount + ch.size > MAX_SESSIONS_PER_DAY) continue;

            for (int start = 0; start <= dailySlots.size() - ch.size; start++) {
                List<Timeslot> candidate = dailySlots.subList(start, start + ch.size);

                boolean available = candidate.stream().allMatch(ts ->
                        scheduleMatrix[classRooms.indexOf(ch.kelas)][timeslots.indexOf(ts)] == null &&
                                !teacherSchedule.getOrDefault(ch.teacherId, Set.of()).contains(ts) &&
                                !classSchedule.getOrDefault(ch.kelas, Set.of()).contains(ts)
                );
                if (!available) continue;

                if (!isValidSingleSessionRule(classDayKey, ch.subjectCode,
                        currentCount + ch.size, classDaySubjectCount)) {
                    continue;
                }

                // place it
                placeChunk(ch, candidate, scheduleMatrix, teacherSchedule, classSchedule,
                        classDaySubjectCount, classDaySubjects, geneList, day);
                return true;
            }
        }
        return false;
    }

    // --- pembuat packing block per-hari (preference, bukan hard rule) ---
    private Map<String, List<int[]>> createPackingBlocks(List<Timeslot> timeslots) {
        Map<String, List<int[]>> blocksPerDay = new HashMap<>();

        Map<String, List<Timeslot>> grouped = timeslots.stream()
                .collect(Collectors.groupingBy(Timeslot::getDay));

        for (Map.Entry<String, List<Timeslot>> entry : grouped.entrySet()) {
            String day = entry.getKey();
            int slotCount = entry.getValue().size();

            List<int[]> blocks = new ArrayList<>();
            switch (slotCount) {
                case 8 -> {
                    blocks.add(new int[]{2, 3, 3});
                    blocks.add(new int[]{2, 2, 2, 2});
                }
                case 9 -> {
                    blocks.add(new int[]{3, 3, 3});
                    blocks.add(new int[]{4, 3, 2});
                }
                case 6 -> {
                    blocks.add(new int[]{2, 2, 2});
                }
                default -> {
                    int blockSize = 2;
                    int full = slotCount / blockSize;
                    int remain = slotCount % blockSize;
                    int[] arr = new int[full + (remain > 0 ? 1 : 0)];
                    Arrays.fill(arr, blockSize);
                    if (remain > 0) arr[arr.length - 1] = remain;
                    blocks.add(arr);
                }
            }
            blocksPerDay.put(day, blocks);
        }

        return blocksPerDay;
    }

    // --- pilih konfigurasi block terbaik untuk hari berdasarkan chunkPool yang belum ditempatkan ---
    private int[] pickBestBlockConfigForDay(List<int[]> options, List<Chunk> chunkPool) {
        Map<Integer, Integer> chunkCounts = new HashMap<>();
        for (Chunk ch : chunkPool) {
            if (ch.placed) continue;
            chunkCounts.put(ch.size, chunkCounts.getOrDefault(ch.size, 0) + 1);
        }

        int bestScore = Integer.MIN_VALUE;
        int[] best = options.get(0);

        for (int[] opt : options) {
            Map<Integer, Integer> need = new HashMap<>();
            for (int b : opt) need.put(b, need.getOrDefault(b, 0) + 1);

            int score = 0;
            for (Map.Entry<Integer, Integer> e : need.entrySet()) {
                score += Math.min(chunkCounts.getOrDefault(e.getKey(), 0), e.getValue());
            }

            if (score > bestScore) {
                bestScore = score;
                best = opt;
            }
        }

        return best;
    }

    // --- split creditHours menjadi chunk awal (pref 3/2) ---
    private List<Integer> splitIntoChunks(int creditHours) {
        List<Integer> chunks = new ArrayList<>();
        int rem = creditHours;
        while (rem > 0) {
            if (rem <= 4) {
                chunks.add(rem);
                break;
//            } else if (rem == 4) {
//                chunks.add(2);
//                chunks.add(2);
//                break;
            } else { // rem >=5
                chunks.add(3);
                rem -= 3;
            }
        }
        return chunks;
    }

    // --- jika chunk gagal, pecah jadi potongan lebih kecil (mis 3 -> [2,1], 2-> [1,1]) ---
    private List<Integer> splitIntoSmallerChunks(int size) {
        List<Integer> res = new ArrayList<>();
        if (size <= 1) {
            res.add(size);
            return res;
        }
        if (size == 2) {
            res.add(1);
            res.add(1);
            return res;
        }
        // size >= 3
        res.add(2);
        int rem = size - 2;
        while (rem > 0) {
            res.add(Math.min(2, rem));
            rem -= Math.min(2, rem);
        }
        return res;
    }

    private boolean isValidSingleSessionRule(String classDayKey,
                                             String subjectCode,
                                             int newCount,
                                             Map<String, Map<String, Integer>> classDaySubjectCount) {
        Map<String, Integer> counts = new HashMap<>(classDaySubjectCount.getOrDefault(classDayKey, new HashMap<>()));
        counts.put(subjectCode, newCount);

        long singleSubjects = counts.values().stream()
                .filter(c -> c == 1)
                .count();

        return singleSubjects <= MAX_SINGLE_SESSION_SUBJECTS_PER_DAY;
    }
    
    private void placeChunkForced(Chunk ch,
                                    List<Timeslot> candidateSlots,
                                    GeneData[][] scheduleMatrix,
                                    List<ScheduleGene> geneList) {
        int classIndex = classRooms.indexOf(ch.kelas);
        for (Timeslot ts : candidateSlots) {
            GeneData gd = new GeneData(ch.assignment, ts);
            scheduleMatrix[classIndex][timeslots.indexOf(ts)] = gd;
            geneList.add(new ScheduleGene(gd));
        }
        ch.placed = true;
    }
}