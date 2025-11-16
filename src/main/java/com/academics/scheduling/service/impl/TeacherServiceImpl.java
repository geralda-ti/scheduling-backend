/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.service.impl;

import com.academics.scheduling.dto.TeacherDto;
import com.academics.scheduling.entity.Subject;
import com.academics.scheduling.entity.Teacher;
import com.academics.scheduling.entity.TeacherSubject;
import com.academics.scheduling.exception.ResourceNotFoundException;
import com.academics.scheduling.mapper.TeacherMapper;
import com.academics.scheduling.repository.SubjectRepository;
import com.academics.scheduling.repository.TeacherRepository;
import com.academics.scheduling.service.TeacherService;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@AllArgsConstructor
public class TeacherServiceImpl implements TeacherService {
    
    private TeacherRepository teacherRepository;
    private SubjectRepository subjectRepository;

    @Override
    public TeacherDto createTeacher(TeacherDto teacherDto) {
        
        if ("Honorer".equalsIgnoreCase(teacherDto.getStatus())) {
            teacherDto.setNip(null); // Pastikan NIP null untuk honorer
        } else if (teacherDto.getNip() == null || !teacherDto.getNip().matches("\\d+")) {
            throw new IllegalArgumentException("NIP hanya boleh berisi angka dan tidak boleh null untuk status non-honorer");
        }
        
        Teacher teacher = new Teacher();
        teacher.setTeacherCode(teacherDto.getTeacherCode());
        teacher.setNip(teacherDto.getNip());
        teacher.setTeacherName(teacherDto.getTeacherName());
        teacher.setStatus(teacherDto.getStatus());

        Set<TeacherSubject> teacherSubjects = teacherDto.getSubjectCodes().stream()
            .map(subjectCode -> {
                
                System.out.println("Processing subjectCode: " + subjectCode); // Debugging
                
                Subject subject = subjectRepository.findById(subjectCode)
                        .orElseThrow(() -> new ResourceNotFoundException("Subject not found with code: " + subjectCode));

                System.out.println("Subject found: " + subject.getSubjectName());
                
                TeacherSubject teacherSubject = new TeacherSubject();
                teacherSubject.setCode(teacher.getTeacherCode() + "-" + subjectCode);
                teacherSubject.setTeacher(teacher);
                teacherSubject.setSubject(subject);
                teacherSubject.setSubjectCode(subject.getSubjectCode());
                return teacherSubject;
            }).collect(Collectors.toSet());

        teacher.setTeacherSubjects(teacherSubjects);
        teacherRepository.save(teacher);
        return TeacherMapper.mapToTeacherDto(teacher);
    }

    @Override
    public TeacherDto getTeacherById(String teacherCode) {
        
        Teacher teacher = teacherRepository.findById(teacherCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Teacher is not exist with given id : " + teacherCode));
        
        return TeacherMapper.mapToTeacherDto(teacher);
    }

    @Override
    public List<TeacherDto> getAllTeachers() {
        List<Teacher> teachers = teacherRepository.findAll();
        return teachers.stream().map((teacher) -> TeacherMapper.mapToTeacherDto(teacher))
                .collect(Collectors.toList());
    }

    @Override
    public TeacherDto updateTeacher(String teacherCode, TeacherDto updatedTeacher) {
        // Ambil data teacher berdasarkan kode
        Teacher teacher = teacherRepository.findById(teacherCode)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with code: " + teacherCode));

        // Perbarui data utama teacher
        teacher.setNip(updatedTeacher.getNip());
        teacher.setTeacherName(updatedTeacher.getTeacherName());
        teacher.setStatus(updatedTeacher.getStatus());

        // Ambil daftar subject yang sudah ada
        Set<String> existingSubjectCodes = teacher.getTeacherSubjects().stream()
                .map(ts -> ts.getSubject().getSubjectCode())
                .collect(Collectors.toSet());

        // Ambil daftar subject baru dari DTO
        Set<String> newSubjectCodes = new HashSet<>(updatedTeacher.getSubjectCodes());

        // **1️⃣ Hapus subject yang tidak ada di daftar baru**
        teacher.getTeacherSubjects().removeIf(teacherSubject -> 
            !newSubjectCodes.contains(teacherSubject.getSubject().getSubjectCode()));

        // **2️⃣ Tambahkan subject baru yang belum ada**
        newSubjectCodes.forEach(subjectCode -> {
            if (!existingSubjectCodes.contains(subjectCode)) {
                Subject subject = subjectRepository.findById(subjectCode)
                        .orElseThrow(() -> new ResourceNotFoundException("Subject not found with code: " + subjectCode));

                TeacherSubject teacherSubject = new TeacherSubject();
                teacherSubject.setCode(teacher.getTeacherCode() + "-" + subjectCode);
                teacherSubject.setTeacher(teacher);
                teacherSubject.setSubject(subject);

                teacher.getTeacherSubjects().add(teacherSubject);
            }
        });

        // Simpan perubahan
        teacherRepository.save(teacher);
        return TeacherMapper.mapToTeacherDto(teacher);
    }

    @Override
    @Transactional
    public void deleteTeacher(String teacherCode) {
        // Hapus dulu semua relasi di tabel pivot
        teacherRepository.deleteTeacherSubjects(teacherCode);
        
        // Hapus data guru dari tabel utama
        teacherRepository.deleteTeacher(teacherCode);
        
//        Teacher teacher = teacherRepository.findById(teacherCode).orElseThrow(
//                () -> new ResourceNotFoundException("Teacher is not exists with given code : " + teacherCode)
//        );
//        
//        teacherRepository.deleteById(teacherCode);
    }

    @Override
    public List<TeacherDto> getAllTeachersWithSubjects() {
        List<Object[]> results = teacherRepository.getAllTeachersWithSubjects();
        List<TeacherDto> teachers = new ArrayList<>();

        for (Object[] row : results) {
            String teacherCode = (String) row[0];
            String nip = (String) row[1];
            String teacherName = (String) row[2];
            String status = (String) row[3];
            List<String> subjectCodes = row[4] != null ? Arrays.asList(((String) row[4]).split("\n")) : new ArrayList<>();

            teachers.add(new TeacherDto(teacherCode, nip, teacherName, status, subjectCodes));
        }
        return teachers;
    }

    @Override
    public TeacherDto getTeacherByIdWithSubjects(String teacherCode) {
        List<Object[]> rows = teacherRepository.getTeacherByIdWithSubjects(teacherCode);
        
//        System.out.println("Query result for teacherCode: " + teacherCode);
//        System.out.println("Result: " + (rows == null ? "null" : Arrays.toString(rows)));

        // Pastikan ada data yang dikembalikan
        if (rows == null || rows.isEmpty()) {
            System.out.println("Data tidak ditemukan untuk teacherCode: " + teacherCode);
            return null; // Bisa juga lempar exception
        }
        
        Object[] row = rows.get(0);
        
        System.out.println("Query result: " + Arrays.toString(row)); // Debugging
        
        // Pastikan jumlah kolom sesuai harapan
        if (row.length < 4) {
            System.out.println("Data kurang dari 4 kolom!");
            return null;
        }

        // Ambil data dari hasil query
        String nip = row[1] != null ? row[1].toString() : "";
        String teacherName = row[2] != null ? row[2].toString() : "";
        String status = row[3] != null ? row[3].toString() : "";

        // Pastikan subjectCodes tidak null
        List<String> subjectCodes = (row.length > 4 && row[4] != null) 
            ? Arrays.asList(row[4].toString().split(",")) 
            : new ArrayList<>();

        return new TeacherDto(teacherCode, nip, teacherName, status, subjectCodes);
//        Object[] row = teacherRepository.getTeacherByIdWithSubjects(teacherCode);
//        
//        if (row == null) {
//            return null; // Atau bisa lempar exception jika guru tidak ditemukan
//        }
//
//        String nip = (String) row[1];
//        String teacherName = (String) row[2];
//        String status = (String) row[3];
//        List<String> subjectCodes = row[4] != null ? Arrays.asList(((String) row[4]).split(",")) : new ArrayList<>();
//
//        return new TeacherDto(teacherCode, nip, teacherName, status, subjectCodes);
////        return teacherRepository.getTeacherByIdWithSubjects(teacherCode);
    }

    @Override
    @Transactional // Untuk memastikan semua operasi berhasil atau rollback
    public TeacherDto updateTeacherWithSubjects(String teacherCode, TeacherDto updatedTeacher) {
        
        // Ambil data teacher yang ada di database sebelum update
        List<Object[]> existingTeacherData = teacherRepository.getTeacherByIdWithSubjects(teacherCode);

        if (existingTeacherData == null || existingTeacherData.isEmpty()) {
            throw new ResourceNotFoundException("Teacher not found for code: " + teacherCode);
        }

        Object[] existingRow = existingTeacherData.get(0); // Ambil data pertama karena teacherCode unik
        String existingNip = (String) existingRow[1];
        String existingStatus = (String) existingRow[3];

        // Validasi NIP sebelum update
        if ("Honorer".equalsIgnoreCase(updatedTeacher.getStatus())) {
            // Jika status honorer, NIP bisa null atau tetap seperti sebelumnya
            updatedTeacher.setNip(null);
        } else {
            // Jika status bukan honorer, NIP wajib diisi dan hanya boleh berisi angka
            if (updatedTeacher.getNip() == null || !updatedTeacher.getNip().matches("\\d+")) {
                throw new IllegalArgumentException("NIP hanya boleh berisi angka dan tidak boleh null untuk status non-honorer");
            }
        }
        
        // 1️⃣ Update data teacher
        teacherRepository.updateTeacherWithSubjects(
            teacherCode,
            updatedTeacher.getNip(),
            updatedTeacher.getTeacherName(),
            updatedTeacher.getStatus()
        );

        // 2️⃣ Hapus semua mata pelajaran lama
        teacherRepository.deleteTeacherSubjects(teacherCode);

        // 3️⃣ Tambahkan mata pelajaran baru (jika ada)
        if (updatedTeacher.getSubjectCodes() != null && !updatedTeacher.getSubjectCodes().isEmpty()) {
            for (String subjectCode : updatedTeacher.getSubjectCodes()) {
                teacherRepository.insertTeacherSubject(teacherCode, subjectCode);
            }
        }
        
        // 4️⃣ Ambil ulang data yang sudah diperbarui dari database
        List<Object[]> updatedTeacherData = teacherRepository.getTeacherByIdWithSubjects(teacherCode);
        
        if (updatedTeacherData == null || updatedTeacherData.isEmpty()) {
            throw new ResourceNotFoundException("Updated teacher data not found for code: " + teacherCode);
        }

        Object[] row = updatedTeacherData.get(0); // Ambil data pertama karena teacherCode unik

        if (row.length < 5) {
            throw new IllegalArgumentException("Data format error: expected at least 5 columns but got " + row.length);
        }

        // Mapping ke variabel
        String nip = (String) row[1];
        String teacherName = (String) row[2];
        String status = (String) row[3];

        // Pecah subjectCodes menjadi list
        List<String> subjectCodes = row[4] != null ? 
            Arrays.asList(((String) row[4]).split(",")) : 
            new ArrayList<>();

        // 6️⃣ Return TeacherDto hasil mapping manual
        return new TeacherDto(teacherCode, nip, teacherName, status, subjectCodes);
    }
}
