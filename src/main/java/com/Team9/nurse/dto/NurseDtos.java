package com.Team9.nurse.dto;

import com.Team9.nurse.entity.Nurse;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public class NurseDtos {

    public record CreateRequest(
            @NotBlank @Size(max = 30) String name,
            @NotBlank @Size(max = 30) String position,
            @NotNull Boolean registered,
            @NotNull @Min(100000000)
            @Max(999999999) Integer ssn
    ) {}

    public record UpdateRequest(
            @NotBlank @Size(max = 30) String name,
            @NotBlank @Size(max = 30) String position,
            @NotNull Boolean registered
    ) {}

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

    public record AppointmentResponse(
            LocalDateTime starto,
            LocalDateTime endo,
            String examinationRoom
    ) {}

    public record Associations(
            NurseResponse nurse,
            List<AppointmentResponse> appointments
    ) {}
}