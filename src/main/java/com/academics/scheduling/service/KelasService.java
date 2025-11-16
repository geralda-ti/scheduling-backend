/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.academics.scheduling.service;

import com.academics.scheduling.dto.KelasDto;
import com.academics.scheduling.entity.Kelas;
import java.util.List;

/**
 *
 * @author rumon
 */
public interface KelasService {
    KelasDto createClass(KelasDto kelasDto);
    
    KelasDto getClassById(int classId);
    
    List<KelasDto> getAllClass();
    
    KelasDto updateClass(int classId, KelasDto updatedClass);
    
    void deleteClass(int classId);
    
    List<Kelas> getClasses();
}
