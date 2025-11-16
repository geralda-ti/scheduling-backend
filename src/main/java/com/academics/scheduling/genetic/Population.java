/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.TeacherDuty;
import com.academics.scheduling.entity.TeacherSubject;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 *
 * @author rumon
 */
public class Population {
    private List<ChromosomeData> chromosomes;
    private static final int POPULATION_SIZE = 10;

    public Population(List<TeachingAssignment> assignments, List<Timeslot> timeslots, List<Kelas> classRooms) {
        this.chromosomes = ScheduleInitializer2.generateInitialPopulation(assignments, timeslots, classRooms, POPULATION_SIZE);
    }
    
    // Konstruktor untuk pembaruan populasi (dengan hanya nextGeneration)
    public Population(List<ChromosomeData> nextGeneration) {
        this.chromosomes = nextGeneration;
    }

    public List<ChromosomeData> getChromosomes() {
        return chromosomes;
    }
    
    public ChromosomeData getFittest() {
        return Collections.max(chromosomes, Comparator.comparingDouble(ChromosomeData::getFitness));
    }
}
