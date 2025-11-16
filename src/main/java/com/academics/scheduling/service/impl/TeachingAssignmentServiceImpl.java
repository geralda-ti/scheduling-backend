/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.service.impl;

import com.academics.scheduling.dto.TeachingAssignmentDto;
import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.TeacherSubject;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.repository.KelasRepository;
import com.academics.scheduling.repository.TeacherSubjectRepository;
import com.academics.scheduling.repository.TeachingAssignmentRepository;
import com.academics.scheduling.service.TeachingAssignmentService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TeachingAssignmentServiceImpl implements TeachingAssignmentService {
    
    private TeachingAssignmentRepository teachingAssignmentRepository;
    private TeacherSubjectRepository teacherSubjectRepository;
    private KelasRepository kelasRepository;

    @Override
    public List<TeachingAssignmentDto> createTeachingAssignment(TeachingAssignmentDto teachmentDto) {
        List<TeachingAssignmentDto> createdAssignments = new ArrayList<>();

        // Ambil data TeacherSubject dari kode
        TeacherSubject teacherSubject = teacherSubjectRepository.findById(teachmentDto.getTeacherSubjectCode())
                .orElseThrow(() -> new RuntimeException("TeacherSubject dengan kode " 
                        + teachmentDto.getTeacherSubjectCode() + " tidak ditemukan!"));

        // Loop semua classId yang dipilih
        for (Integer classId : teachmentDto.getClassIds()) {
            // Ambil data kelas dari repository
            Kelas kelas = kelasRepository.findById(classId)
                    .orElseThrow(() -> new RuntimeException("Kelas dengan ID " + classId + " tidak ditemukan!"));

            // Buat TeachingAssignment baru
            TeachingAssignment assignment = new TeachingAssignment();
            assignment.setTeacherSubject(teacherSubject);
            assignment.setClassRoom(kelas);

            // Simpan ke database
            TeachingAssignment savedAssignment = teachingAssignmentRepository.save(assignment);

            // Konversi ke DTO untuk response
            TeachingAssignmentDto responseDto = new TeachingAssignmentDto();
            responseDto.setTeachmentId(savedAssignment.getTeachmentId());
            responseDto.setTeacherSubjectCode(teachmentDto.getTeacherSubjectCode());
            responseDto.setClassIds(Collections.singletonList(classId)); // Satu kelas per entry

            // Tambahkan ke hasil
            createdAssignments.add(responseDto);
        }

        return createdAssignments;
    }

    @Override
    public List<TeachingAssignmentDto> getAllTeachingAssignment() {
        // Ambil semua data TeachingAssignment dari database
        List<TeachingAssignment> assignments = teachingAssignmentRepository.findAll();

        // Map untuk mengelompokkan data berdasarkan teacherSubjectCode
        Map<String, TeachingAssignmentDto> assignmentMap = new HashMap<>();

        for (TeachingAssignment assignment : assignments) {
            String teacherSubjectCode = assignment.getTeacherSubject().getCode();
            int classId = assignment.getClassRoom().getClassId();

            // Jika sudah ada di map, tambahkan classId ke list yang sudah ada
            if (assignmentMap.containsKey(teacherSubjectCode)) {
                TeachingAssignmentDto existingDto = assignmentMap.get(teacherSubjectCode);
                existingDto.getClassIds().add(classId);
            } else {
                // Kalau belum ada, buat DTO baru dan tambahkan ke map
                TeachingAssignmentDto newDto = new TeachingAssignmentDto();
                newDto.setTeachmentId(assignment.getTeachmentId()); // Ambil teachmentId dari salah satu assignment
                newDto.setTeacherSubjectCode(teacherSubjectCode);
                newDto.setClassIds(new ArrayList<>(List.of(classId)));

                assignmentMap.put(teacherSubjectCode, newDto);
            }
        }

        // Return hasil sebagai list
        return new ArrayList<>(assignmentMap.values());
    }

    @Override
    public TeachingAssignmentDto getTeachingAssignmentById(int teachmentId) {
        TeachingAssignment mainAssignment = teachingAssignmentRepository.findById(teachmentId)
            .orElseThrow(() -> new RuntimeException("TeachingAssignment dengan ID " + teachmentId + " tidak ditemukan!"));

        String teacherSubjectCode = mainAssignment.getTeacherSubject().getCode();

        // Cari semua TeachingAssignment dengan teacherSubjectCode yang sama
        List<TeachingAssignment> allAssignments = teachingAssignmentRepository.findAllByTeacherSubjectCode(teacherSubjectCode);

        TeachingAssignmentDto dto = new TeachingAssignmentDto();
        dto.setTeachmentId(teachmentId); // tetap id-nya yang diminta
        dto.setTeacherSubjectCode(teacherSubjectCode);

        // Kumpulkan semua classId dari hasil query
        List<Integer> classIds = allAssignments.stream()
            .map(ta -> ta.getClassRoom().getClassId())
            .collect(Collectors.toList());

        dto.setClassIds(classIds);

        return dto;
    }

    @Override
    public TeachingAssignmentDto updateTeachingAssignment(int teachmentId, TeachingAssignmentDto teachmentDto) {
        TeachingAssignment existingAssignment = teachingAssignmentRepository.findById(teachmentId)
            .orElseThrow(() -> new RuntimeException("TeachingAssignment dengan ID " + teachmentId + " tidak ditemukan!"));

        String teacherSubjectCode = existingAssignment.getTeacherSubject().getCode();
        TeacherSubject teacherSubject = existingAssignment.getTeacherSubject();

        List<TeachingAssignment> existingAssignments = teachingAssignmentRepository.findAllByTeacherSubjectCode(teacherSubjectCode);

        Set<Integer> existingClassIds = existingAssignments.stream()
                .map(ta -> ta.getClassRoom().getClassId())
                .collect(Collectors.toSet());

        Set<Integer> newClassIds = new HashSet<>(teachmentDto.getClassIds());

        // Hapus kelas yang tidak ada di data baru
        for (TeachingAssignment existing : existingAssignments) {
            if (!newClassIds.contains(existing.getClassRoom().getClassId())) {
                teachingAssignmentRepository.delete(existing);
            }
        }

        // Tambah kelas baru
        for (Integer classId : newClassIds) {
            if (!existingClassIds.contains(classId)) {
                Kelas kelas = kelasRepository.findById(classId)
                        .orElseThrow(() -> new RuntimeException("Kelas dengan ID " + classId + " tidak ditemukan!"));

                TeachingAssignment newAssignment = new TeachingAssignment();
                newAssignment.setTeacherSubject(teacherSubject);
                newAssignment.setClassRoom(kelas);
                teachingAssignmentRepository.save(newAssignment);
            }
        }

        // Return DTO hasil update
        List<Integer> finalClassIds = teachingAssignmentRepository.findAllByTeacherSubjectCode(teacherSubjectCode)
                .stream().map(ta -> ta.getClassRoom().getClassId())
                .collect(Collectors.toList());

        TeachingAssignmentDto resultDto = new TeachingAssignmentDto();
        resultDto.setTeachmentId(teachmentId);  // Teachment ID pertama saja (bisa disesuaikan)
        resultDto.setTeacherSubjectCode(teacherSubjectCode);
        resultDto.setClassIds(finalClassIds);

        return resultDto;
    }

    @Override
    public void deleteTeachingAssignment(String teacherSubjectCode) {
        List<TeachingAssignment> assignments = teachingAssignmentRepository.findAllByTeacherSubjectCode(teacherSubjectCode);

        if (assignments.isEmpty()) {
            throw new RuntimeException("TeachingAssignment dengan kode " + teacherSubjectCode + " tidak ditemukan!");
        }

        teachingAssignmentRepository.deleteAll(assignments);
    }

    @Override
    public List<TeachingAssignment> getTeachingAssignments() {
        return teachingAssignmentRepository.findAll();
    }
    
}
