/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.academics.scheduling.service;

import com.academics.scheduling.dto.TeachingAssignmentDto;
import com.academics.scheduling.entity.TeachingAssignment;
import java.util.List;

/**
 *
 * @author rumon
 */
public interface TeachingAssignmentService {
    List<TeachingAssignment> getTeachingAssignments();
    
    List<TeachingAssignmentDto> createTeachingAssignment(TeachingAssignmentDto teachmentDto);
    
    List<TeachingAssignmentDto> getAllTeachingAssignment();
    
    TeachingAssignmentDto getTeachingAssignmentById(int teachmentId);
    
    TeachingAssignmentDto updateTeachingAssignment(int teachmentId, TeachingAssignmentDto teachmentDto);
    
    void deleteTeachingAssignment(String teacherSubjectCode);
}
