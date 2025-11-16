/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.academics.scheduling.repository;

import com.academics.scheduling.entity.ScheduleArchive;
import java.util.List;
import java.util.Map;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 *
 * @author rumon
 */
public interface ScheduleArchiveRepository extends JpaRepository<ScheduleArchive, Long> {
    List<ScheduleArchive> findByAcademicYearAndSemester(String academicYear, String semester);
    
    void deleteByAcademicYearAndSemester(String academicYear, String semester);
    
    @Query("SELECT DISTINCT new map(sa.academicYear as academicYear, sa.semester as semester) FROM ScheduleArchive sa")
    List<Map<String, String>> findDistinctAcademicYearAndSemester();
}
