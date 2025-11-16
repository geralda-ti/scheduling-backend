/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.controller;

import com.academics.scheduling.dto.TeacherDto;
import com.academics.scheduling.service.TeacherService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/teachers")
public class TeacherController {
    
    private TeacherService teacherService;
    
    // Build add teacher REST API
    @PostMapping
    public ResponseEntity<TeacherDto> createTeacher(@Valid @RequestBody TeacherDto teacherDto){
        System.out.println("Received subjectCodes: " + teacherDto.getSubjectCodes());
        TeacherDto savedTeacher = teacherService.createTeacher(teacherDto);
        return new ResponseEntity<>(savedTeacher, HttpStatus.CREATED);
    }
    
    // Build get teacher REST API
    @GetMapping("{teacherCode}")
    public ResponseEntity<TeacherDto> getTeacherById(@PathVariable("teacherCode") String teacherCode){
        TeacherDto teacherDto = teacherService.getTeacherByIdWithSubjects(teacherCode);
        return ResponseEntity.ok(teacherDto);
    }
    
    // Build get all teacher REST API
    @GetMapping
    public ResponseEntity<List<TeacherDto>> getAllTeachers(){
        List<TeacherDto> teachers = teacherService.getAllTeachersWithSubjects();
        return ResponseEntity.ok(teachers);
    }
    
    // Build update teacher REST API
    @PutMapping("{teacherCode}")
    public ResponseEntity<TeacherDto> updateTeacher(@PathVariable("teacherCode") String teacherCode, 
                                                    @Valid @RequestBody TeacherDto updatedTeacher){
        TeacherDto teacherDto = teacherService.updateTeacherWithSubjects(teacherCode, updatedTeacher);
        return ResponseEntity.ok(teacherDto);
    }
    
    // Build delete teacher REST API
    @DeleteMapping("{teacherCode}")
    public ResponseEntity<String> deleteTeacher(@PathVariable("teacherCode") String teacherCode){
        teacherService.deleteTeacher(teacherCode);
        return ResponseEntity.ok("Teacher deleted success!");
    }
    
}
