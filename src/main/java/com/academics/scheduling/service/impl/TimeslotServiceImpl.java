/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.service.impl;

import com.academics.scheduling.entity.Timeslot;
import com.academics.scheduling.repository.TimeslotRepository;
import com.academics.scheduling.service.TimeslotService;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TimeslotServiceImpl implements TimeslotService {
    
    private TimeslotRepository timeslotRepository;

    @Override
    public List<Timeslot> getTimeslots() {
        return timeslotRepository.findAll();
    }
    
}
