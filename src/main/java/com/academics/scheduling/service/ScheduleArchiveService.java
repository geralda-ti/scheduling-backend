/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.academics.scheduling.service;

import com.academics.scheduling.dto.ScheduleArchiveDto;
import com.academics.scheduling.entity.ScheduleArchive;
import java.util.List;
import java.util.Map;

/**
 *
 * @author rumon
 */
public interface ScheduleArchiveService {
    
    void archiveSchedules(ScheduleArchiveDto scheduleArchiveDto);
    
    List<ScheduleArchiveDto> getArchives(String academicYear, String semester);
    
    void deleteArchives(String academicYear, String semester);
    
    List<ScheduleArchiveDto> getAllArchives();
    
    List<Map<String, String>> getAllAcademicYearsAndSemesters();
    
}
