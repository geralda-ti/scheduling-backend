/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.academics.scheduling.service;

import com.academics.scheduling.dto.TeacherDto;
import java.util.List;

/**
 *
 * @author rumon
 */
public interface TeacherService {
    TeacherDto createTeacher(TeacherDto teacherDto);
    
    TeacherDto getTeacherById(String teacherCode);
    
    List<TeacherDto> getAllTeachers();
    
    TeacherDto updateTeacher(String teacherCode, TeacherDto updatedTeacher);
    
    void deleteTeacher(String teacherCode); 
    
    // Tambahkan method untuk mendapatkan semua teacher dengan subject yang digabung
    List<TeacherDto> getAllTeachersWithSubjects();
    
    TeacherDto getTeacherByIdWithSubjects(String teacherCode);
    
    TeacherDto updateTeacherWithSubjects(String teacherCode, TeacherDto updatedTeacher);
}
