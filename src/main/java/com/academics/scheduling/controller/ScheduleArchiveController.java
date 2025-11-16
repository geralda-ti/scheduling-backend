/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.controller;

import com.academics.scheduling.dto.ScheduleArchiveDto;
import com.academics.scheduling.dto.ScheduleArchiveDto.ScheduleDTO;
import com.academics.scheduling.entity.ScheduleArchive;
import com.academics.scheduling.service.ScheduleArchiveService;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

//@CrossOrigin(origins = "http://localhost:5173")
@AllArgsConstructor
@RestController
@RequestMapping("/api/archives")
public class ScheduleArchiveController {
    
    @Autowired
    private ScheduleArchiveService archiveService;

    @PostMapping
    public ResponseEntity<String> archiveSchedules(@RequestBody ScheduleArchiveDto scheduleArchiveDto) {
        
        for (ScheduleDTO schedule : scheduleArchiveDto.getSchedules()) {
            if (schedule.getDay() == null) {
                throw new IllegalArgumentException("Schedule day tidak boleh null");
            }
        }
        archiveService.archiveSchedules(scheduleArchiveDto);
        return ResponseEntity.ok("Jadwal berhasil diarsipkan");
    }
    
    @GetMapping
    public ResponseEntity<List<ScheduleArchiveDto>> getArchives(
        @RequestParam(name = "academicYear", required = false) String academicYear,
        @RequestParam(name = "semester", required = false) String semester
    ) {
        List<ScheduleArchiveDto> result;
        if (academicYear != null && semester != null) {
            result = archiveService.getArchives(academicYear, semester);
        } else {
            result = archiveService.getAllArchives();
        }
        return ResponseEntity.ok(result);
    }
    
    @DeleteMapping
    public ResponseEntity<String> deleteArchives(
        @RequestParam("academicYear") String academicYear,
        @RequestParam("semester") String semester
    ) {
        archiveService.deleteArchives(academicYear, semester);
        return ResponseEntity.ok("Arsip berhasil dihapus");
    }
    
    @GetMapping("/options")
    public ResponseEntity<List<Map<String, String>>> getAcademicYearSemesterOptions() {
        return ResponseEntity.ok(archiveService.getAllAcademicYearsAndSemesters());
    }
    
}
