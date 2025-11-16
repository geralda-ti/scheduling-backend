/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.academics.scheduling.service;

import com.academics.scheduling.dto.SubjectDto;
import java.util.List;

/**
 *
 * @author rumon
 */
public interface SubjectService {
    SubjectDto createSubject(SubjectDto subjectDto);
    
    SubjectDto getSubjectById(String subjectCode);
    
    List<SubjectDto> getAllSubjects();
    
    SubjectDto updateSubject(String subjectCode, SubjectDto updatedSubject);
    
    void deleteSubject(String subjectCode);
}
