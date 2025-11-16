/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.academics.scheduling.repository;

import com.academics.scheduling.dto.TeacherDto;
import com.academics.scheduling.entity.Teacher;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface TeacherRepository extends JpaRepository<Teacher, String> {
    
    // Ambil semua guru dengan daftar mata pelajarannya
    @Query(value = """
        SELECT t.teacher_code, t.nip, t.teacher_name, t.status, 
               GROUP_CONCAT(s.subject_code SEPARATOR '\n') AS subjectCodes
        FROM teachers t
        LEFT JOIN teacher_subjects ts ON t.teacher_code = ts.teacher_code
        LEFT JOIN subjects s ON ts.subject_code = s.subject_code
        GROUP BY t.teacher_code
        """, nativeQuery = true)
    List<Object[]> getAllTeachersWithSubjects();
    
    // Ambil guru berdasarkan teacherCode
    @Query(value = """
        SELECT t.teacher_code, t.nip, t.teacher_name, t.status, 
               GROUP_CONCAT(s.subject_code SEPARATOR ',') AS subjectCodes
        FROM teachers t
        LEFT JOIN teacher_subjects ts ON t.teacher_code = ts.teacher_code
        LEFT JOIN subjects s ON ts.subject_code = s.subject_code
        WHERE t.teacher_code = :teacherCode
        GROUP BY t.teacher_code
        """, nativeQuery = true)
    List<Object[]> getTeacherByIdWithSubjects(@Param("teacherCode") String teacherCode);
    
    @Modifying
    @Query(value = """
        UPDATE teachers 
        SET nip = :nip, teacher_name = :teacherName, status = :status
        WHERE teacher_code = :teacherCode
        """, nativeQuery = true)
    void updateTeacherWithSubjects(@Param("teacherCode") String teacherCode,
                                   @Param("nip") String nip,
                                   @Param("teacherName") String teacherName,
                                   @Param("status") String status);
    
    @Modifying
    @Query(value = "DELETE FROM teacher_subjects WHERE teacher_code = :teacherCode", nativeQuery = true)
    void deleteTeacherSubjects(@Param("teacherCode") String teacherCode);
    
    @Modifying
    @Query(value = """
        INSERT INTO teacher_subjects (code, teacher_code, subject_code)
        VALUES (CONCAT(:teacherCode, '-', :subjectCode), :teacherCode, :subjectCode)
        """, nativeQuery = true)
    void insertTeacherSubject(@Param("teacherCode") String teacherCode, 
                              @Param("subjectCode") String subjectCode);
    
    @Modifying
    @Query(value = "DELETE FROM teachers WHERE teacher_code = :teacherCode", nativeQuery = true)
    void deleteTeacher(@Param("teacherCode") String teacherCode);

}
