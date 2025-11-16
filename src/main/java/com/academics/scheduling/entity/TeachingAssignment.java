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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "teaching_assignments")
public class TeachingAssignment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "teaching_assignment_id")
    private int teachmentId; // Akan otomatis di-generate
    
    @ManyToOne
    @JoinColumn(name = "code", nullable = false)
    private TeacherSubject teacherSubject;

    @ManyToOne
    @JoinColumn(name = "class_id", nullable = false)
    private Kelas classRoom;
    
    @Column(name = "class_id", insertable = false, updatable = false)
    private int classId;
    
}
