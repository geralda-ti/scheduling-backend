/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.dto;

//import java.beans.ConstructorProperties;
//import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeacherDto {
    private String teacherCode;
    private String nip;
    private String teacherName;
    private String status;
    private List<String> subjectCodes; // Untuk memilih subject saat insert
//    private List<String> subjectNames; // Untuk tampilan aplikasi
    
    // Konstruktor tambahan untuk query yang mengembalikan satu subject dalam satu baris
//    @ConstructorProperties({"teacherCode", "nip", "teacherName", "status", "subjectCodes"})
//    public TeacherDto(String teacherCode, String nip, String teacherName, String status, List<String> subjectCodes) {
//        this.teacherCode = teacherCode;
//        this.nip = nip;
//        this.teacherName = teacherName;
//        this.status = status;
//        this.subjectCodes = subjectCodes;
////        this.subjectCodes = List.of(subjectCodes.split(","));
////        this.subjectNames = List.of(subjectNames.split(","));
//    }
}
