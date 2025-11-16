/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.mapper;

import com.academics.scheduling.dto.KelasDto;
import com.academics.scheduling.entity.Kelas;

/**
 *
 * @author rumon
 */
public class KelasMapper {
    
    public static KelasDto mapToKelasDto(Kelas kelas){
        return new KelasDto(
                kelas.getClassId(),
                kelas.getClassName(),
                kelas.getStudents()
        );
    }
    
    public static Kelas mapToKelas(KelasDto kelasDto){
        return new Kelas(
                kelasDto.getClassId(),
                kelasDto.getClassName(),
                kelasDto.getStudents()
        );
    }
}
