/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import io.jenetics.AbstractChromosome;
import io.jenetics.Chromosome;
import io.jenetics.util.ISeq;
import io.jenetics.util.MSeq;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author rumon
 */
public class ScheduleChromosome extends AbstractChromosome<ScheduleGene> {
    
    public ScheduleChromosome(ISeq<ScheduleGene> genes) {
        super(genes);
    }

    /**
     * Factory method untuk membuat ScheduleChromosome dari daftar TeachingAssignments.
     * Masing-masing TeachingAssignment akan dibuatkan ScheduleGene dengan timeslot acak.
     * @param assignments
     * @param availableTimeslots
     * @return 
     */
    public static ScheduleChromosome of(List<TeachingAssignment> assignments, List<Timeslot> availableTimeslots) {
        ScheduleGene.setAvailableTimeslots(availableTimeslots);
        MSeq<ScheduleGene> genes = MSeq.ofLength(assignments.size());

        for (int i = 0; i < assignments.size(); i++) {
            TeachingAssignment assignment = assignments.get(i);
            Timeslot randomTimeslot = availableTimeslots.get((int) (Math.random() * availableTimeslots.size()));
            GeneData geneData = new GeneData(assignment, randomTimeslot);
            genes.set(i, new ScheduleGene(geneData));
        }

        return new ScheduleChromosome(genes.toISeq());
    }

    @Override
    public Chromosome<ScheduleGene> newInstance() {
        MSeq<ScheduleGene> newGenes = MSeq.ofLength(length());
        for (int i = 0; i < length(); i++) {
            newGenes.set(i, _genes.get(i).newInstance());
        }
        return new ScheduleChromosome(newGenes.toISeq());
    }

    @Override
    public Chromosome<ScheduleGene> newInstance(ISeq<ScheduleGene> genes) {
        return new ScheduleChromosome(genes);
    }
    
    public ISeq<ScheduleGene> toSeq() {
        return _genes;
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj); // atau bisa override manual jika perlu
    }

    public ScheduleGene getGene(int index) {
        return _genes.get(index);
    }
    
    @Override
    public int hashCode() {
        return Objects.hashCode(_genes);
    }

    @Override
    public String toString() {
        return "ScheduleChromosome{" +
                "genes=" + _genes +
                '}';
    }
    
}
