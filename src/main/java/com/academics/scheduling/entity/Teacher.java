/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Pattern;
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
@Table(name = "teachers")
public class Teacher {
    
    @Id
    @Column(name = "teacher_code", nullable = false, unique = true)
    private String teacherCode;
    
    @Pattern(regexp = "\\d+", message = "NIP hanya boleh berisi angka")
    @Column(nullable = true, unique = true)
    private String nip;
    
    @Column(name = "teacher_name", nullable = false)
    private String teacherName;
    
    @Column(nullable = false)
    private String status;
    
    @OneToMany(mappedBy = "teacher", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TeacherSubject> teacherSubjects;
    
    public List<String> getSubjectCodes() {
        return teacherSubjects.stream()
                .map(ts -> ts.getSubject().getSubjectCode())
                .collect(Collectors.toList());
    }
    
}
