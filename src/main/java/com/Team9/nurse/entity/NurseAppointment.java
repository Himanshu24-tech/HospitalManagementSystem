package com.Team9.nurse.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import java.time.LocalDateTime;

@Entity
@Immutable
@Table(name = "Appointment")
public class NurseAppointment {

    @Id
    @Column(name = "AppointmentID")
    private Integer appointmentId;

    @Column(name = "Patient")
    private Integer patient;

    @Column(name = "PrepNurse")
    private Integer prepNurse;

    @Column(name = "Physician")
    private Integer physician;

    @Column(name = "Starto")
    private LocalDateTime starto;

    @Column(name = "Endo")
    private LocalDateTime endo;

    @Column(name = "ExaminationRoom")
    private String examinationRoom;

    public Integer getAppointmentId() {
        return appointmentId;
    }

    public Integer getPatient() {
        return patient;
    }

    public Integer getPrepNurse() {
        return prepNurse;
    }

    public Integer getPhysician() {
        return physician;
    }

    public LocalDateTime getStarto() {
        return starto;
    }

    public LocalDateTime getEndo() {
        return endo;
    }

    public String getExaminationRoom() {
        return examinationRoom;
    }
}