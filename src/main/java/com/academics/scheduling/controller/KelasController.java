/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.controller;

import com.academics.scheduling.dto.KelasDto;
import com.academics.scheduling.service.KelasService;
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
@RequestMapping("/api/classes")
public class KelasController {
    
    private KelasService kelasService;
    
    // Build add subject REST API
    @PostMapping
    public ResponseEntity<KelasDto> createClass(@RequestBody KelasDto kelasDto){
        KelasDto savedClass = kelasService.createClass(kelasDto);
        return new ResponseEntity<>(savedClass, HttpStatus.CREATED);
    }
    
    // Build get subject REST API
    @GetMapping("{classId}")
    public ResponseEntity<KelasDto> getClassById(@PathVariable("classId") int classId){
        KelasDto kelasDto = kelasService.getClassById(classId);
        return ResponseEntity.ok(kelasDto);
    }
    
    // Build get all subject REST API
    @GetMapping
    public ResponseEntity<List<KelasDto>> getAllClass(){
        List<KelasDto> kelass = kelasService.getAllClass();
        return ResponseEntity.ok(kelass);
    }
    
    // Build update subject REST API
    @PutMapping("{classId}")
    public ResponseEntity<KelasDto> updateClass(@PathVariable("classId") int classId, 
                                                @RequestBody KelasDto updatedClass){
        KelasDto kelasDto = kelasService.updateClass(classId, updatedClass);
        return ResponseEntity.ok(kelasDto);
    }
    
    // Build delete subject REST API
    @DeleteMapping("{classId}")
    public ResponseEntity<String> deleteClass(@PathVariable("classId") int classId){
        kelasService.deleteClass(classId);
        return ResponseEntity.ok("Class deleted success!");
    }
}
