/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.mapper;

import com.academics.scheduling.dto.TeacherDutyDto;
import com.academics.scheduling.entity.Teacher;
import com.academics.scheduling.entity.TeacherDuty;

/**
 *
 * @author rumon
 */
public class TeacherDutyMapper {
    
    public static TeacherDutyDto mapToTeacherDutyDto(TeacherDuty teacherDuty){        
        return new TeacherDutyDto(
                teacherDuty.getDutyId(),
                teacherDuty.getTeacher().getTeacherCode(),
                teacherDuty.getDutyName(),
                teacherDuty.getDutyHours()
        );
    }
    
    public static TeacherDuty mapToTeacherDuty(TeacherDutyDto teacherDutyDto, Teacher teacher){
        TeacherDuty teacherDuty = new TeacherDuty();
        teacherDuty.setTeacher(teacher);
        teacherDuty.setDutyName(teacherDutyDto.getDutyName());
        teacherDuty.setDutyHours(teacherDutyDto.getDutyHours());
        return teacherDuty;
    }
    
}
