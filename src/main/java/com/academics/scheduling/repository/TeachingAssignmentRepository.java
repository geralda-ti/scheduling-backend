/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.academics.scheduling.repository;

import com.academics.scheduling.entity.TeachingAssignment;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 *
 * @author rumon
 */
public interface TeachingAssignmentRepository extends JpaRepository<TeachingAssignment, Integer> {
    @Query("SELECT ta FROM TeachingAssignment ta WHERE ta.teacherSubject.code = :teacherSubjectCode")
    List<TeachingAssignment> findAllByTeacherSubjectCode(@Param("teacherSubjectCode") String teacherSubjectCode);
    
//    @Modifying
//    @Query("DELETE FROM TeachingAssignment ta WHERE ta.teacherSubject.code = :teacherSubjectCode AND ta.classRoom.classId IN :classIds")
//    void deleteAllByTeacherSubjectCodeAndClassIds(@Param("teacherSubjectCode") String teacherSubjectCode, @Param("classIds") Set<Integer> classIds);
}
