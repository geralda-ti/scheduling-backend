/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.mapper;

import com.academics.scheduling.dto.TeacherSubjectDto;
import com.academics.scheduling.entity.TeacherSubject;

/**
 *
 * @author rumon
 */
public class TeacherSubjectMapper {
    
    public static TeacherSubjectDto mapToTeacherSubjectDto(TeacherSubject teacherSubject){
        TeacherSubjectDto dto = new TeacherSubjectDto();
        dto.setCode(teacherSubject.getCode());
        dto.setTeacherCode(teacherSubject.getTeacher().getTeacherCode());
        dto.setTeacherName(teacherSubject.getTeacher().getTeacherName());
        dto.setSubjectCode(teacherSubject.getSubject().getSubjectCode());
        dto.setSubjectName(teacherSubject.getSubject().getSubjectName());
        return dto;
    }
    
    public static TeacherSubject mapToTeacherSubject(TeacherSubjectDto teacherSubjectDto){
        return new TeacherSubject(
                teacherSubjectDto.getCode(),
                teacherSubjectDto.getTeacherCode(),
                teacherSubjectDto.getTeacherName(),
                teacherSubjectDto.getSubjectCode(),
                teacherSubjectDto.getSubjectName()
        );
    }
    
}
