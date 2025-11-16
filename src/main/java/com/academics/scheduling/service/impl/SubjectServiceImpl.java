/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.service.impl;

import com.academics.scheduling.dto.SubjectDto;
import com.academics.scheduling.entity.Subject;
import com.academics.scheduling.exception.ResourceNotFoundException;
import com.academics.scheduling.mapper.SubjectMapper;
import com.academics.scheduling.repository.SubjectRepository;
import com.academics.scheduling.service.SubjectService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class SubjectServiceImpl implements SubjectService {

    private SubjectRepository subjectRepository;
    
    @Override
    public SubjectDto createSubject(SubjectDto subjectDto) {
        
        Subject subject = SubjectMapper.mapToSubject(subjectDto);
        Subject savedSubject = subjectRepository.save(subject);
        return SubjectMapper.mapToSubjectDto(savedSubject);
    }

    @Override
    public SubjectDto getSubjectById(String subjectCode) {
        Subject subject = subjectRepository.findById(subjectCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Subject is not exist with given id : " + subjectCode));
        
        return SubjectMapper.mapToSubjectDto(subject);
    }

    @Override
    public List<SubjectDto> getAllSubjects() {
        List<Subject> subjects = subjectRepository.findAll();
        return subjects.stream().map((subject) -> SubjectMapper.mapToSubjectDto(subject))
                .collect(Collectors.toList());
    }

    @Override
    public SubjectDto updateSubject(String subjectCode, SubjectDto updatedSubject) {    
        Subject subject = subjectRepository.findById(subjectCode).orElseThrow(
                () -> new ResourceNotFoundException("Subject is not exists with given code : " + subjectCode)
        );
        
        subject.setSubjectName(updatedSubject.getSubjectName());
        subject.setCreditHours(updatedSubject.getCreditHours());
        
        Subject updatedSubjectObj = subjectRepository.save(subject);
        
        return SubjectMapper.mapToSubjectDto(updatedSubjectObj);
    }

    @Override
    public void deleteSubject(String subjectCode) {
        Subject subject = subjectRepository.findById(subjectCode).orElseThrow(
                () -> new ResourceNotFoundException("Subject is not exists with given code : " + subjectCode)
        );
        
        subjectRepository.deleteById(subjectCode);
    }
    
}
