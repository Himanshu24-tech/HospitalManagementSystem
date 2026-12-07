package com.Team9.nurse.dto;

import com.Team9.nurse.entity.Nurse;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public class NurseDtos {

    // Add Nurse
    public record CreateRequest(
            @NotBlank @Size(max = 30) String name,
            @NotBlank @Size(max = 30) String position,
            @NotNull Boolean registered,
            @NotNull @Min(100000000)
            @Max(999999999) Integer ssn
    ) {}

    // Update Nurse
    public record UpdateRequest(
            @NotBlank @Size(max = 30) String name,
            @NotBlank @Size(max = 30) String position,
            @NotNull Boolean registered
    ) {}

    // Nurse Response
    public record NurseResponse(
            Integer employeeId,
            String name,
            String position,
            boolean registered
    ) {
        public static NurseResponse from(Nurse n) {
            return new NurseResponse(
                    n.getEmployeeId(),
                    n.getName(),
                    n.getPosition(),
                    n.isRegistered()
            );
        }
    }

    // Appointment
    public record AppointmentResponse(
            LocalDateTime starto,
            LocalDateTime endo,
            String examinationRoom
    ) {}

    // On Call
    public record OnCallResponse(
            Integer blockFloor,
            Integer blockCode,
            LocalDateTime onCallStart,
            LocalDateTime onCallEnd
    ) {}

    // Undergoes
    public record UndergoesResponse(
            LocalDateTime dateUndergoes
    ) {}

    // Associated Tables
    public record Associations(
            List<AppointmentResponse> appointments,
            List<OnCallResponse> onCall,
            List<UndergoesResponse> undergoes
    ) {}
}