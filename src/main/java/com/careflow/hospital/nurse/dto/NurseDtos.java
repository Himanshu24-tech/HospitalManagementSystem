package com.careflow.hospital.nurse.dto;

import com.careflow.hospital.nurse.entity.*;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import java.util.ArrayList;
import java.util.List;

public class NurseDtos {

    // Data accepted while adding a new nurse.
    public record CreateRequest(
            @NotBlank @Size(max = 30) String name,
            @NotBlank @Size(max = 30) String position,
            @NotNull Boolean registered,
            @NotNull @Min(100000000) @Max(999999999) Integer ssn) {}

    // ID and SSN are not editable.
    public record UpdateRequest(
            @NotBlank @Size(max = 30) String name,
            @NotBlank @Size(max = 30) String position,
            @NotNull Boolean registered) {}

    // ID is internal API data. No SSN in the master response.
    public record NurseResponse(Integer employeeId, String name,
                                String position, boolean registered) {
        public static NurseResponse from(Nurse nurse) {
            return new NurseResponse(nurse.getEmployeeId(), nurse.getName(),
                    nurse.getPosition(), nurse.isRegistered());
        }
    }

    public record PageResponse(List<NurseResponse> content, int page, int size,
                               long totalElements, int totalPages,
                               boolean hasPrevious, boolean hasNext) {
        public static PageResponse from(Page<Nurse> result) {
            List<NurseResponse> rows = new ArrayList<>();
            for (Nurse nurse : result.getContent()) {
                rows.add(NurseResponse.from(nurse));
            }
            return new PageResponse(rows, result.getNumber(), result.getSize(),
                    result.getTotalElements(), result.getTotalPages(),
                    result.hasPrevious(), result.hasNext());
        }
    }

    // Read-only related rows. Their keys are backend data, not display columns.
    public record Associations(NurseResponse nurse,
                               List<NurseAppointment> appointments,
                               List<NurseOnCall> onCallDuties,
                               List<NurseUndergoes> assistedProcedures) {}
}
