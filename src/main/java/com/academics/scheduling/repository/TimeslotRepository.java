/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.academics.scheduling.repository;

import com.academics.scheduling.entity.Timeslot;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author rumon
 */
public interface TimeslotRepository extends JpaRepository<Timeslot, Integer> {
    
}
