package com.Team9.patient.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Patient")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Patient {

    @Id
    @Column(name = "SSN", updatable = false)
    private Integer ssn;

    @Column(name = "Name", nullable = false, length = 30)
    private String name;

    @Column(name = "Address", nullable = false, length = 30)
    private String address;

    @Column(name = "Phone", nullable = false, length = 30)
    private String phone;

    @Column(name = "InsuranceID", nullable = false)
    private Integer insuranceId;

    // Primary care physician -> Physician.EmployeeID
    @Column(name = "PCP", nullable = false)
    private Integer pcp;

    // Soft-delete flag. DEFAULT true so existing rows stay active when the column is added.
    @Column(name = "Active", nullable = false, columnDefinition = "boolean not null default true")
    private boolean active = true;

    public Patient(Integer ssn, String name, String address, String phone,
                   Integer insuranceId, Integer pcp) {
        this.ssn = ssn;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.insuranceId = insuranceId;
        this.pcp = pcp;
    }

    public void update(String name, String address, String phone,
                       Integer insuranceId, Integer pcp) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.insuranceId = insuranceId;
        this.pcp = pcp;
    }

    public void deactivate() {
        this.active = false;
    }
}