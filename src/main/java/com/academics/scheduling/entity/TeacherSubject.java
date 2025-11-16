/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "teacher_subjects")
public class TeacherSubject {
    
    @Id
    @Column(name = "code", nullable = false, unique = true)
    private String code; // Akan otomatis di-generate
    
    @ManyToOne
    @JoinColumn(name = "teacher_code", nullable = false)
    private Teacher teacher;

    @ManyToOne
    @JoinColumn(name = "subject_code", nullable = false)
    private Subject subject;
    
    @Column(name = "subject_code", insertable = false, updatable = false)
    private String subjectCode;
     
    public TeacherSubject(String code, String teacherCode, String teacherName, String subjectCode, String subjectName) {
        this.code = code;

        Teacher teacher = new Teacher();
        teacher.setTeacherCode(teacherCode);
        teacher.setTeacherName(teacherName);
        this.teacher = teacher;

        Subject subject = new Subject();
        subject.setSubjectCode(subjectCode);
        subject.setSubjectName(subjectName);
        this.subject = subject;
    }
}
