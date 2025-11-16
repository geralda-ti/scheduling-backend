/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.controller;

import com.academics.scheduling.dto.TeacherSubjectDto;
import com.academics.scheduling.service.TeacherSubjectService;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@CrossOrigin(origins = "http://localhost:5173")
@AllArgsConstructor
@RestController
@RequestMapping("/api/teachersubjects")
public class TeacherSubjectController {
    
    private TeacherSubjectService teacherSubjectService;
    
    @GetMapping
    public ResponseEntity<List<TeacherSubjectDto>> getAllTeacherSubjects(){
        List<TeacherSubjectDto> teacherSubjects = teacherSubjectService.getAllTeacherSubjects();
        return ResponseEntity.ok(teacherSubjects);
    }
    
}
