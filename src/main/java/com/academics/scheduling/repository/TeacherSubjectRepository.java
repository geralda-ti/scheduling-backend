/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.academics.scheduling.repository;

import com.academics.scheduling.entity.TeacherSubject;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 *
 * @author rumon
 */
public interface TeacherSubjectRepository extends JpaRepository<TeacherSubject, String> {
    
//    @Query(value = """
//        SELECT ts.code, ts.teacher_code, ts.subject_code, 
//               GROUP_CONCAT(c.class_id SEPARATOR '\n') AS classIds
//        FROM teacher_subjects ts
//        LEFT JOIN teaching_assignments ta ON ts.code = ta.code
//        LEFT JOIN classes c ON ta.class_id = c.class_id
//        GROUP BY ts.code
//        """, nativeQuery = true)
//    List<Object[]> getAllTeacherSubjectsWithClasses();
//    
//    @Query(value = """
//        SELECT ts.code, ts.teacher_code, ts.subject_code, 
//               GROUP_CONCAT(c.class_id SEPARATOR '\n') AS classIds
//        FROM teacher_subjects ts
//        LEFT JOIN teaching_assignments ta ON ts.code = ta.code
//        LEFT JOIN classes c ON ta.class_id = c.class_id
//        WHERE ts.code = :code
//        GROUP BY ts.code
//        """, nativeQuery = true)
//    List<Object[]> getTeacherSubjectsByIdWithClasses(@Param("code") String code);
}
