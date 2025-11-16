/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.mapper;

import com.academics.scheduling.dto.TeacherDto;
import com.academics.scheduling.entity.Teacher;
import com.academics.scheduling.entity.TeacherSubject;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author rumon
 */
public class TeacherMapper {
    
    public static TeacherDto mapToTeacherDto(Teacher teacher){        
        return new TeacherDto(
                teacher.getTeacherCode(),
                teacher.getNip(),
                teacher.getTeacherName(),
                teacher.getStatus(),
                teacher.getSubjectCodes()
        );
    }
    
    public static Teacher mapToTeacher(TeacherDto teacherDto, Set<TeacherSubject> teacherSubjects){
        return new Teacher(
                teacherDto.getTeacherCode(),
                teacherDto.getNip(),
                teacherDto.getTeacherName(),
                teacherDto.getStatus(),
                teacherSubjects
        );
    }
    
}
