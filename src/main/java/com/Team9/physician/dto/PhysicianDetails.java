package com.Team9.physician.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PhysicianDetails(
        int employeeId,
        String name,
        String position,
        List<DepartmentAffiliation> departmentAffiliations,
        List<DepartmentSummary> headedDepartments,
        List<TrainedProcedure> trainedProcedures,
        List<AppointmentSummary> appointments,
        List<PatientSummary> primaryCarePatients,
        List<PrescriptionSummary> prescriptions,
        List<UndergoesSummary> proceduresPerformed) {

    public record DepartmentAffiliation(
            int departmentId, String departmentName, boolean primaryAffiliation) {
    }

    public record DepartmentSummary(int departmentId, String departmentName) {
    }

    public record TrainedProcedure(
            int procedureCode,
            String procedureName,
            LocalDateTime certificationDate,
            LocalDateTime certificationExpires) {
    }

    public record AppointmentSummary(
            int appointmentId,
            String patientName,
            String prepNurseName,
            LocalDateTime start,
            LocalDateTime end,
            String examinationRoom) {
    }

    public record PatientSummary(String patientName) {
    }

    public record PrescriptionSummary(
            String patientName,
            String medicationName,
            LocalDateTime prescribedAt,
            String dose,
            Integer appointmentId) {
    }

    public record UndergoesSummary(
            String patientName,
            String procedureName,
            int stayId,
            LocalDateTime dateUndergoes,
            String assistingNurseName) {
    }
}
