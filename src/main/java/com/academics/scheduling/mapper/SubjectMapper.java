/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.mapper;

import com.academics.scheduling.dto.SubjectDto;
import com.academics.scheduling.entity.Subject;

/**
 *
 * @author rumon
 */
public class SubjectMapper {
    
    public static SubjectDto mapToSubjectDto(Subject subject){
        return new SubjectDto(
                subject.getSubjectCode(),
                subject.getSubjectName(),
                subject.getCreditHours()
        );
    }
    
    public static Subject mapToSubject(SubjectDto subjectDto){
        return new Subject(
                subjectDto.getSubjectCode(),
                subjectDto.getSubjectName(),
                subjectDto.getCreditHours()
        );
    }
}
