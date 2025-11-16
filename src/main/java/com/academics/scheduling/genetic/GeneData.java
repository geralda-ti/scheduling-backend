/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.academics.scheduling.genetic;

import com.academics.scheduling.entity.Kelas;
import com.academics.scheduling.entity.TeacherSubject;
import com.academics.scheduling.entity.TeachingAssignment;
import com.academics.scheduling.entity.Timeslot;


public class GeneData {
    private TeachingAssignment teachingAssignment;
    private Timeslot timeslot;

    public GeneData(TeachingAssignment teachingAssignment, Timeslot timeslot) {
        this.teachingAssignment = teachingAssignment;
        this.timeslot = timeslot;
    }

    public TeachingAssignment getTeachingAssignment() {
        return teachingAssignment;
    }

    public Timeslot getTimeslot() {
        return timeslot;
    }

    public TeacherSubject getTeacherSubject() {
        return teachingAssignment.getTeacherSubject();
    }

    public Kelas getClassRoom() {
        return teachingAssignment.getClassRoom();
    }
}
