package com.Team9.patient.dto;

import com.Team9.patient.entity.Patient;

public record PatientSummary(Integer ssn, String name, String address, String phone) {

    public static PatientSummary from(Patient p) {
        return new PatientSummary(p.getSsn(), p.getName(), p.getAddress(), p.getPhone());
    }
}
