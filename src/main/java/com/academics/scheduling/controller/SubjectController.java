/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.controller;

import com.academics.scheduling.dto.SubjectDto;
import com.academics.scheduling.service.SubjectService;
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
@RequestMapping("/api/subjects")
public class SubjectController {
    
    private SubjectService subjectService;
    
    // Build add subject REST API
    @PostMapping
    public ResponseEntity<SubjectDto> createSubject(@RequestBody SubjectDto subjectDto){
        SubjectDto savedSubject = subjectService.createSubject(subjectDto);
        return new ResponseEntity<>(savedSubject, HttpStatus.CREATED);
    }
    
    // Build get subject REST API
    @GetMapping("{subjectCode}")
    public ResponseEntity<SubjectDto> getSubjectById(@PathVariable("subjectCode") String subjectCode){
        SubjectDto subjectDto = subjectService.getSubjectById(subjectCode);
        return ResponseEntity.ok(subjectDto);
    }
    
    // Build get all subject REST API
    @GetMapping
    public ResponseEntity<List<SubjectDto>> getAllSubjects(){
        List<SubjectDto> subjects = subjectService.getAllSubjects();
        return ResponseEntity.ok(subjects);
    }
    
    // Build update subject REST API
    @PutMapping("{subjectCode}")
    public ResponseEntity<SubjectDto> updateSubject(@PathVariable("subjectCode") String subjectCode, 
                                                    @RequestBody SubjectDto updatedSubject){
        SubjectDto subjectDto = subjectService.updateSubject(subjectCode, updatedSubject);
        return ResponseEntity.ok(subjectDto);
    }
    
    // Build delete subject REST API
    @DeleteMapping("{subjectCode}")
    public ResponseEntity<String> deleteSubject(@PathVariable("subjectCode") String subjectCode){
        subjectService.deleteSubject(subjectCode);
        return ResponseEntity.ok("Subject deleted success!");
    }
}
