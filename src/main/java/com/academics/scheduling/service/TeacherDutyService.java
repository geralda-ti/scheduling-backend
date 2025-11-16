/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.academics.scheduling.service;

import com.academics.scheduling.dto.TeacherDutyDto;
import com.academics.scheduling.entity.TeacherDuty;
import java.util.List;

/**
 *
 * @author rumon
 */
public interface TeacherDutyService {
    List<TeacherDuty> getAllTeacherDuties();
    
    List<TeacherDutyDto> getTeacherDuties();
    
    TeacherDutyDto createTeacherDuty(TeacherDutyDto teacherDutyDto);
    
    TeacherDutyDto getTeacherDutyById(int dutyId);
    
    TeacherDutyDto updateTeacherDuty(int dutyId, TeacherDutyDto updatedTeacherDuty);
    
    void deleteTeacherDuty(int dutyId);
}
