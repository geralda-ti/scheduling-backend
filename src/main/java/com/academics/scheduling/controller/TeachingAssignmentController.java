/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.controller;

import com.academics.scheduling.dto.TeachingAssignmentDto;
import com.academics.scheduling.service.TeachingAssignmentService;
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
@RequestMapping("/api/teachment")
public class TeachingAssignmentController {
    
    private TeachingAssignmentService teachingAssignmentService;
    
    @GetMapping
    public ResponseEntity<List<TeachingAssignmentDto>> getAllTeachingAssignment(){
        List<TeachingAssignmentDto> teachingAssignmentDto = teachingAssignmentService.getAllTeachingAssignment();
        return ResponseEntity.ok(teachingAssignmentDto);
    }
    
    @PostMapping
    public ResponseEntity<List<TeachingAssignmentDto>> createTeachingAssignment(@RequestBody TeachingAssignmentDto teachmentDto){
        List<TeachingAssignmentDto> savedTeachingAssignments = teachingAssignmentService.createTeachingAssignment(teachmentDto);
        return new ResponseEntity<>(savedTeachingAssignments, HttpStatus.CREATED);
    }
    
    @GetMapping("{teachmentId}")
    public ResponseEntity<TeachingAssignmentDto> getTeachingAssignmentById(@PathVariable("teachmentId") int teachmentId) {
        TeachingAssignmentDto dto = teachingAssignmentService.getTeachingAssignmentById(teachmentId);
        return ResponseEntity.ok(dto);
    }
    
    @PutMapping("{teachmentId}")
    public ResponseEntity<TeachingAssignmentDto> updateTeachingAssignment(
            @PathVariable("teachmentId") int teachmentId,
            @RequestBody TeachingAssignmentDto teachmentDto) {
        TeachingAssignmentDto updatedDto = teachingAssignmentService.updateTeachingAssignment(teachmentId, teachmentDto);
        return ResponseEntity.ok(updatedDto);
    }
    
    @DeleteMapping("{teacherSubjectCode}")
    public ResponseEntity<Void> deleteTeachingAssignment(@PathVariable("teacherSubjectCode") String teacherSubjectCode) {
        teachingAssignmentService.deleteTeachingAssignment(teacherSubjectCode);
        return ResponseEntity.noContent().build();
    }
    
}
