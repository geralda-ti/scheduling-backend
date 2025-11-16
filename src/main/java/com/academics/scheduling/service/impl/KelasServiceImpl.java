/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.service.impl;

import com.academics.scheduling.dto.KelasDto;
import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.exception.ResourceNotFoundException;
import com.academics.scheduling.mapper.KelasMapper;
import com.academics.scheduling.repository.KelasRepository;
import com.academics.scheduling.service.KelasService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class KelasServiceImpl implements KelasService {
    
    private KelasRepository kelasRepository;

    @Override
    public KelasDto createClass(KelasDto kelasDto) {
        
        Kelas kelas = KelasMapper.mapToKelas(kelasDto);
        Kelas savedClass = kelasRepository.save(kelas);
        return KelasMapper.mapToKelasDto(savedClass);
    }

    @Override
    public KelasDto getClassById(int classId) {
        Kelas kelas = kelasRepository.findById(classId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Subject is not exist with given id : " + classId));
        
        return KelasMapper.mapToKelasDto(kelas);
    }

    @Override
    public List<KelasDto> getAllClass() {
        List<Kelas> kelass = kelasRepository.findAll();
        return kelass.stream().map((kelas) -> KelasMapper.mapToKelasDto(kelas))
                .collect(Collectors.toList());
    }

    @Override
    public KelasDto updateClass(int classId, KelasDto updatedClass) {
        Kelas kelas = kelasRepository.findById(classId).orElseThrow(
                () -> new ResourceNotFoundException("Subject is not exists with given code : " + classId)
        );
        
        kelas.setClassName(updatedClass.getClassName());
        kelas.setStudents(updatedClass.getStudents());
        
        Kelas updatedKelasObj = kelasRepository.save(kelas);
        
        return KelasMapper.mapToKelasDto(updatedKelasObj);
    }

    @Override
    public void deleteClass(int classId) {
        Kelas kelas = kelasRepository.findById(classId).orElseThrow(
                () -> new ResourceNotFoundException("Subject is not exists with given code : " + classId)
        );
        
        kelasRepository.deleteById(classId);
    }

    @Override
    public List<Kelas> getClasses() {
        return kelasRepository.findAll();
    }
    
}
