package com.Team9.nurse.dto;

import com.Team9.nurse.entity.*;
import com.Team9.procedure.entity.Undergoes;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import java.util.ArrayList;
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

    // Harshada's workspace fields.
    public record NurseSummary(String name, String position, boolean registered) {}

    // Display Nurse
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

    // Pagination Response
    public record PageResponse(
            List<NurseResponse> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean hasPrevious,
            boolean hasNext
    ) {
        public static PageResponse from(Page<Nurse> result) {

            List<NurseResponse> rows = new ArrayList<>();

            for (Nurse n : result.getContent()) {
                rows.add(NurseResponse.from(n));
            }

            return new PageResponse(
                    rows,
                    result.getNumber() + 1,
                    result.getSize(),
                    result.getTotalElements(),
                    result.getTotalPages(),
                    result.hasPrevious(),
                    result.hasNext()
            );
        }
    }

    // View Associated Records
    public record Associations(
            NurseResponse nurse,
            List<NurseAppointment> appointments,
            List<NurseOnCall> onCallDuties,
            List<Undergoes> assistedProcedures
    ) {}
}