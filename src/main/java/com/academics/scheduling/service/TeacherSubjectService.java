/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.academics.scheduling.service;

import com.academics.scheduling.dto.TeacherSubjectDto;
import com.academics.scheduling.entity.TeacherSubject;
import java.util.List;

/**
 *
 * @author rumon
 */
public interface TeacherSubjectService {
    List<TeacherSubject> getTeacherSubjects();
    
    List<TeacherSubjectDto> getAllTeacherSubjects();
}
