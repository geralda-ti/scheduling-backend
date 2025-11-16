/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.dto;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.TeacherSubject;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeachingAssignmentDto {
    private int teachmentId;
    private String teacherSubjectCode;  // Hanya menyimpan kode, bukan objek
    private List<Integer> classIds;  // Multi-select untuk kelas
}
