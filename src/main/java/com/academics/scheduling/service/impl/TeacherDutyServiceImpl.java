/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.service.impl;

import com.academics.scheduling.dto.TeacherDutyDto;
import com.academics.scheduling.entity.Teacher;
import com.academics.scheduling.entity.TeacherDuty;
import com.academics.scheduling.exception.ResourceNotFoundException;
import com.academics.scheduling.mapper.TeacherDutyMapper;
import com.academics.scheduling.repository.TeacherDutyRepository;
import com.academics.scheduling.repository.TeacherRepository;
import com.academics.scheduling.service.TeacherDutyService;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TeacherDutyServiceImpl implements TeacherDutyService {
    
    private TeacherDutyRepository teacherDutyRepository;
    private TeacherRepository teacherRepository;

    @Override
    public List<TeacherDutyDto> getTeacherDuties() {
        List<TeacherDuty> teacherDuties = teacherDutyRepository.findAll();
        return teacherDuties.stream().map((teacherDuty) -> TeacherDutyMapper.mapToTeacherDutyDto(teacherDuty))
                .collect(Collectors.toList());
    }

    @Override
    public TeacherDutyDto createTeacherDuty(TeacherDutyDto teacherDutyDto) {
        
        if (teacherDutyDto.getTeacherCode() == null) {
            throw new IllegalArgumentException("TeacherCode tidak boleh null!");
        }
        
        System.out.println("Teacher Code: " + teacherDutyDto.getTeacherCode());
        
        Teacher teacher = teacherRepository.findById(teacherDutyDto.getTeacherCode())
            .orElseThrow(() -> new RuntimeException("Teacher dengan kode " + teacherDutyDto.getTeacherCode() + " tidak ditemukan!"));

        TeacherDuty teacherDuty = TeacherDutyMapper.mapToTeacherDuty(teacherDutyDto, teacher);
        teacherDutyRepository.save(teacherDuty);
        return TeacherDutyMapper.mapToTeacherDutyDto(teacherDuty);
    }

    @Override
    public TeacherDutyDto getTeacherDutyById(int dutyId) {
        TeacherDuty teacherDuty = teacherDutyRepository.findById(dutyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Teacher is not exist with given id : " + dutyId));
        
        return TeacherDutyMapper.mapToTeacherDutyDto(teacherDuty);
    }

    @Override
    public TeacherDutyDto updateTeacherDuty(int dutyId, TeacherDutyDto updatedTeacherDuty) {
        TeacherDuty teacherDuty = teacherDutyRepository.findById(dutyId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with code: " + dutyId));
        
        if (!teacherDuty.getTeacher().getTeacherCode().equals(updatedTeacherDuty.getTeacherCode())) {
            Teacher newTeacher = teacherRepository.findById(updatedTeacherDuty.getTeacherCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher is not exist with given code : " 
                            + updatedTeacherDuty.getTeacherCode()));
            teacherDuty.setTeacher(newTeacher);
        }

        teacherDuty.setDutyName(updatedTeacherDuty.getDutyName());
        teacherDuty.setDutyHours(updatedTeacherDuty.getDutyHours());
        
        teacherDutyRepository.save(teacherDuty);
        return TeacherDutyMapper.mapToTeacherDutyDto(teacherDuty);
    }

    @Override
    public void deleteTeacherDuty(int dutyId) {
        TeacherDuty teacherDuty = teacherDutyRepository.findById(dutyId).orElseThrow(
                () -> new ResourceNotFoundException("Subject is not exists with given code : " + dutyId)
        );
        
        teacherDutyRepository.delete(teacherDuty);
    }

    @Override
    public List<TeacherDuty> getAllTeacherDuties() {
        return teacherDutyRepository.findAll();
    }
    
}
