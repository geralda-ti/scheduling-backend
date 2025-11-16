/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.controller;

import com.academics.scheduling.dto.TeacherDutyDto;
import com.academics.scheduling.service.TeacherDutyService;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@CrossOrigin(origins = "http://localhost:5173")
@AllArgsConstructor
@RestController
@RequestMapping("/api/teacherduty")
public class TeacherDutyController {
    
    private TeacherDutyService teacherDutyService;
    
    @PostMapping
    public ResponseEntity<TeacherDutyDto> createTeacherDuty(@RequestBody TeacherDutyDto teacherDutyDto){
        TeacherDutyDto savedTeacherDuty = teacherDutyService.createTeacherDuty(teacherDutyDto);
        return new ResponseEntity<>(savedTeacherDuty, HttpStatus.CREATED);
    }
    
    @GetMapping("{dutyId}")
    public ResponseEntity<TeacherDutyDto> getTeacherDutyById(@PathVariable("dutyId") int dutyId){
        TeacherDutyDto teacherDutyDto = teacherDutyService.getTeacherDutyById(dutyId);
        return ResponseEntity.ok(teacherDutyDto);
    }
    
    @GetMapping
    public ResponseEntity<List<TeacherDutyDto>> getTeacherDuties(){
        List<TeacherDutyDto> teacherDuties = teacherDutyService.getTeacherDuties();
        return ResponseEntity.ok(teacherDuties);
    }
    
    @PutMapping("{dutyId}")
    public ResponseEntity<TeacherDutyDto> updateTeacherDuty(@PathVariable("dutyId") int dutyId, 
                                                            @RequestBody TeacherDutyDto updatedTeacherDuty){
        TeacherDutyDto teacherDutyDto = teacherDutyService.updateTeacherDuty(dutyId, updatedTeacherDuty);
        return ResponseEntity.ok(teacherDutyDto);
    }
    
    @DeleteMapping("{dutyId}")
    public ResponseEntity<String> deleteTeacherDuty(@PathVariable("dutyId") int dutyId){
        teacherDutyService.deleteTeacherDuty(dutyId);
        return ResponseEntity.ok("Teacher Duty deleted success!");
    }
}
