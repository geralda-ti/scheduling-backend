/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.controller;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.Schedule;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;
import com.academics.scheduling.genetic.GeneticAlgorithm;
import com.academics.scheduling.genetic.ScheduleService;
import com.academics.scheduling.service.KelasService;
import com.academics.scheduling.service.TeachingAssignmentService;
import com.academics.scheduling.service.TimeslotService;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@CrossOrigin(origins = "http://localhost:5173")
@AllArgsConstructor
@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {
    private GeneticAlgorithm geneticAlgorithm;
    private final ScheduleService scheduleService;
    private final TimeslotService timeslotService;
    private final TeachingAssignmentService teachingAssignmentService;
    private final KelasService kelasService;
    
//    @Autowired
//    private GeneticAlgorithmTester geneticAlgorithmTester;

    @Autowired
    public ScheduleController(ScheduleService scheduleService, TimeslotService timeslotService, TeachingAssignmentService teachingAssignmentService, KelasService kelasService) {
        this.scheduleService = scheduleService;
        this.timeslotService = timeslotService;
        this.teachingAssignmentService = teachingAssignmentService;
        this.kelasService = kelasService;
    }
    
    @GetMapping
    public ResponseEntity<List<Schedule>> getSchedule() {
        // Panggil metode printSchedule untuk menghasilkan jadwal
        List<Schedule> schedules = geneticAlgorithm.getSchedule();
        
        // Kembalikan hasil sebagai response
        return ResponseEntity.ok(schedules);
    }
    
    @GetMapping("/run")
    public ResponseEntity<List<Schedule>> runSchedule() {
        List<Timeslot> timeslots = timeslotService.getTimeslots();
        List<TeachingAssignment> assignments = teachingAssignmentService.getTeachingAssignments();
        List<Kelas> classRoom = kelasService.getClasses();

        List<Schedule> result = scheduleService.runGeneticAlgorithm(assignments, timeslots, classRoom);
        return ResponseEntity.ok(result);
    }
}
