/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "schedule_archive")
public class ScheduleArchive {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "schedule_id", nullable = false)
    private Long ScheduleId;

    @Column(name = "teacher_subject_code", nullable = false)
    private String teacherSubjectCode;
    
    @Column(name = "subject_name", nullable = false)
    private String subjectName;
    
    @Column(name = "teacher_name", nullable = false)
    private String teacherName;
    
    @Column(name = "class_name", nullable = false)
    private String className;
    
    @Column(nullable = false)
    private String day;
    
    @Column(nullable = false)
    private int period;

    @Column(name = "academic_year", nullable = false)
    private String academicYear;
    
    @Column(nullable = false)
    private String semester;

    @Column(name = "archived_at", nullable = false)
    private LocalDateTime archivedAt = LocalDateTime.now();

}
