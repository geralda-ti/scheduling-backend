/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.dto;

import com.academics.scheduling.entity.Subject;
import com.academics.scheduling.entity.Teacher;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeacherSubjectDto {
    private String code;
    private String teacherCode;
    private String teacherName;
    private String subjectCode;
    private String subjectName;
}
