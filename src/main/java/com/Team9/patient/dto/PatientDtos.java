package com.Team9.patient.dto;

import com.Team9.patient.entity.Patient;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class PatientDtos {

    private PatientDtos() {}

    // ---------- Requests ----------

    public record CreateRequest(
            @NotNull(message = "SSN is required")
            @Min(value = 100000000, message = "SSN must be 9 digits")
            @Max(value = 999999999, message = "SSN must be 9 digits")
            Integer ssn,

            @NotBlank(message = "Name is required")
            @Size(max = 30, message = "Name must be at most 30 characters")
            String name,

            @NotBlank(message = "Address is required")
            @Size(max = 30, message = "Address must be at most 30 characters")
            String address,

            @NotBlank(message = "Phone is required")
            @Size(max = 30, message = "Phone must be at most 30 characters")
            @Pattern(regexp = "^[0-9+\\-() ]{7,30}$", message = "Phone number format is invalid")
            String phone,

            @NotNull(message = "Insurance ID is required")
            @Positive(message = "Insurance ID must be positive")
            Integer insuranceId,

            @NotNull(message = "Primary care physician is required")
            @Positive(message = "Primary care physician ID must be positive")
            Integer pcp) {}

    // SSN is the primary key and cannot be changed, so it is not part of the update body.
    public record UpdateRequest(
            @NotBlank(message = "Name is required")
            @Size(max = 30, message = "Name must be at most 30 characters")
            String name,

            @NotBlank(message = "Address is required")
            @Size(max = 30, message = "Address must be at most 30 characters")
            String address,

            @NotBlank(message = "Phone is required")
            @Size(max = 30, message = "Phone must be at most 30 characters")
            @Pattern(regexp = "^[0-9+\\-() ]{7,30}$", message = "Phone number format is invalid")
            String phone,

            @NotNull(message = "Insurance ID is required")
            @Positive(message = "Insurance ID must be positive")
            Integer insuranceId,

            @NotNull(message = "Primary care physician is required")
            @Positive(message = "Primary care physician ID must be positive")
            Integer pcp) {}

    // ---------- Responses ----------

    public record PatientResponse(Integer ssn, String name, String address, String phone,
                                  Integer insuranceId, Integer pcp, String pcpName) {

        public static PatientResponse from(Patient p, String pcpName) {
            return new PatientResponse(p.getSsn(), p.getName(), p.getAddress(), p.getPhone(),
                    p.getInsuranceId(), p.getPcp(), pcpName);
        }
    }

    public record AppointmentInfo(Integer appointmentId, LocalDateTime start, LocalDateTime end,
                                  String examinationRoom, String physician, String prepNurse) {}

    public record PrescriptionInfo(String medication, String brand, String dose,
                                   LocalDateTime prescribedOn, String physician, Integer appointmentId) {}

    public record StayInfo(Integer stayId, Integer room, String roomType, Integer blockFloor,
                           Integer blockCode, LocalDateTime start, LocalDateTime end) {}

    public record ProcedureInfo(String procedure, BigDecimal cost, Integer stayId,
                                LocalDateTime date, String physician, String assistingNurse) {}

    public record Associations(Integer ssn, String name,
                               List<AppointmentInfo> appointments,
                               List<PrescriptionInfo> prescriptions,
                               List<StayInfo> stays,
                               List<ProcedureInfo> procedures) {}
}