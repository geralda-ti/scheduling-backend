/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.TeacherSubject;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import io.jenetics.Gene;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 *
 * @author rumon
 */
public final class ScheduleGene implements Gene<GeneData, ScheduleGene> {
    private final GeneData data;
    private final boolean isValid;
    private static final Random random = new Random();
    private static List<Timeslot> availableTimeslots;

    public ScheduleGene(GeneData data) {
        this.data = data;
        this.isValid = true; // asumsi default valid
    }

    public ScheduleGene(GeneData data, boolean isValid) {
        this.data = data;
        this.isValid = isValid;
    }
    
    public static void setAvailableTimeslots(List<Timeslot> timeslots) {
        availableTimeslots = timeslots;
    }

    @Override
    public GeneData allele() {
        return data;
    }

    @Override
    public ScheduleGene newInstance() {
        // Implementasi newInstance() bisa men-generate Timeslot baru secara acak
        // sementara TeachingAssignment tetap (jika diasumsikan tetap per gen)
        Timeslot randomTimeslot = availableTimeslots.get(random.nextInt(availableTimeslots.size()));
        GeneData newData = new GeneData(data.getTeachingAssignment(), randomTimeslot);
        return new ScheduleGene(newData);
    }

    @Override
    public ScheduleGene newInstance(GeneData value) {
        return new ScheduleGene(value);
    }

    @Override
    public boolean isValid() {
        return isValid;
    }

    public TeachingAssignment getTeachingAssignment() {
        return data.getTeachingAssignment();
    }

    public Timeslot getTimeslot() {
        return data.getTimeslot();
    }

    public TeacherSubject getTeacherSubject() {
        return data.getTeacherSubject();
    }

    public Kelas getClassRoom() {
        return data.getClassRoom();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ScheduleGene)) return false;
        ScheduleGene that = (ScheduleGene) o;
        return Objects.equals(data, that.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    @Override
    public String toString() {
        return "ScheduleGene{" +
                "teachingAssignment=" + getTeachingAssignment().getTeachmentId() +
                ", timeslot=" + getTimeslot() +
                '}';
    }
}
