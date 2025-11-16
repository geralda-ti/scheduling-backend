/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.service.impl;

import com.academics.scheduling.dto.ScheduleArchiveDto;
import com.academics.scheduling.entity.ScheduleArchive;
import com.academics.scheduling.repository.ScheduleArchiveRepository;
import com.academics.scheduling.service.ScheduleArchiveService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class ScheduleArchiveServiceImpl implements ScheduleArchiveService {
    
    private ScheduleArchiveRepository scheduleArchiveRepository;

    @Override
    @Transactional
    public void archiveSchedules(ScheduleArchiveDto scheduleArchiveDto) {
        scheduleArchiveRepository.deleteByAcademicYearAndSemester(
                scheduleArchiveDto.getAcademicYear(),
                scheduleArchiveDto.getSemester()
        );
        
        List<ScheduleArchive> archives = scheduleArchiveDto.getSchedules().stream().map(s -> {
            ScheduleArchive archive = new ScheduleArchive();
            archive.setTeacherSubjectCode(s.getTeacherSubjectCode());
            archive.setSubjectName(s.getSubjectName());
            archive.setTeacherName(s.getTeacherName());
            archive.setClassName(s.getClassName());
            archive.setDay(s.getDay());
            archive.setPeriod(s.getPeriod());
            archive.setAcademicYear(scheduleArchiveDto.getAcademicYear());
            archive.setSemester(scheduleArchiveDto.getSemester());
            return archive;
        }).collect(Collectors.toList());

        scheduleArchiveRepository.saveAll(archives);
    }

    @Override
    public List<ScheduleArchiveDto> getArchives(String academicYear, String semester) {
        List<ScheduleArchive> entries = scheduleArchiveRepository.findByAcademicYearAndSemester(academicYear, semester);

        if (entries.isEmpty()) {
            return Collections.emptyList();
        }

        ScheduleArchiveDto dto = new ScheduleArchiveDto();
        dto.setAcademicYear(academicYear);
        dto.setSemester(semester);

        List<ScheduleArchiveDto.ScheduleDTO> scheduleDTOs = entries.stream().map(sa -> {
            ScheduleArchiveDto.ScheduleDTO s = new ScheduleArchiveDto.ScheduleDTO();
            s.setTeacherSubjectCode(sa.getTeacherSubjectCode());
            s.setSubjectName(sa.getSubjectName());
            s.setTeacherName(sa.getTeacherName());
            s.setClassName(sa.getClassName());
            s.setDay(sa.getDay());
            s.setPeriod(sa.getPeriod());
            return s;
        }).collect(Collectors.toList());

        dto.setSchedules(scheduleDTOs);

        return List.of(dto);
    }

    @Override
    public void deleteArchives(String academicYear, String semester) {
        List<ScheduleArchive> archives = scheduleArchiveRepository.findByAcademicYearAndSemester(academicYear, semester);
        scheduleArchiveRepository.deleteAll(archives);
    }

    @Override
    public List<ScheduleArchiveDto> getAllArchives() {
        List<ScheduleArchive> allArchives = scheduleArchiveRepository.findAll();

        // Group by academicYear + semester
        Map<String, List<ScheduleArchive>> grouped = allArchives.stream()
            .collect(Collectors.groupingBy(a -> a.getAcademicYear() + "#" + a.getSemester()));

        List<ScheduleArchiveDto> groupedDtos = new ArrayList<>();

        for (Map.Entry<String, List<ScheduleArchive>> entry : grouped.entrySet()) {
            String[] parts = entry.getKey().split("#");
            String academicYear = parts[0];
            String semester = parts[1];

            List<ScheduleArchiveDto.ScheduleDTO> schedules = entry.getValue().stream().map(a -> {
                ScheduleArchiveDto.ScheduleDTO dto = new ScheduleArchiveDto.ScheduleDTO();
                dto.setTeacherSubjectCode(a.getTeacherSubjectCode());
                dto.setSubjectName(a.getSubjectName());
                dto.setTeacherName(a.getTeacherName());
                dto.setClassName(a.getClassName());
                dto.setDay(a.getDay());
                dto.setPeriod(a.getPeriod());
                return dto;
            }).collect(Collectors.toList());

            ScheduleArchiveDto archiveDto = new ScheduleArchiveDto();
            archiveDto.setAcademicYear(academicYear);
            archiveDto.setSemester(semester);
            archiveDto.setSchedules(schedules);

            groupedDtos.add(archiveDto);
        }

        return groupedDtos;
    }

    @Override
    public List<Map<String, String>> getAllAcademicYearsAndSemesters() {
        return scheduleArchiveRepository.findDistinctAcademicYearAndSemester();
    }
    
}
