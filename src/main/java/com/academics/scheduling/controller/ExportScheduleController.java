/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.controller;

import com.academics.scheduling.dto.ExportScheduleDto;
import com.academics.scheduling.service.ExportScheduleService;
import java.io.InputStream;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@CrossOrigin(origins = "http://localhost:5173")
@AllArgsConstructor
@RestController
@RequestMapping("/api/export")
public class ExportScheduleController {
    
    @Autowired
    private ExportScheduleService exportScheduleService;

    @PostMapping("/excel")
    public ResponseEntity<InputStreamResource> exportToExcel(@RequestBody List<ExportScheduleDto> scheduleList) {
        if (scheduleList.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        String semester = scheduleList.get(0).getSemester();
        String academicYear = scheduleList.get(0).getAcademicYear();
        String filename = "Jadwal_SMPN1_Tondano_" + semester + "_" + academicYear + ".xlsx";

        InputStream excelStream = exportScheduleService.exportToExcel(scheduleList);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new InputStreamResource(excelStream));
    }
}
