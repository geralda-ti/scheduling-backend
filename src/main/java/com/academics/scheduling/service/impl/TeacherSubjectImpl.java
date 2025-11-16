/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.service.impl;

import com.academics.scheduling.dto.TeacherSubjectDto;
import com.academics.scheduling.entity.TeacherSubject;
import com.academics.scheduling.mapper.TeacherSubjectMapper;
import com.academics.scheduling.repository.TeacherSubjectRepository;
import com.academics.scheduling.service.TeacherSubjectService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TeacherSubjectImpl implements TeacherSubjectService {

    private TeacherSubjectRepository teacherSubjectRepository;
    
    @Override
    public List<TeacherSubject> getTeacherSubjects() {
        return teacherSubjectRepository.findAll();
    }

    @Override
    public List<TeacherSubjectDto> getAllTeacherSubjects() {
        List<TeacherSubject> teacherSubjects = teacherSubjectRepository.findAll();
        return teacherSubjects.stream().map((teacherSubject) -> TeacherSubjectMapper.mapToTeacherSubjectDto(teacherSubject))
                .collect(Collectors.toList());
    }
    
}
