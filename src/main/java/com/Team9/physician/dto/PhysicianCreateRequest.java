package com.Team9.physician.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PhysicianCreateRequest(
        @NotNull @Positive Integer employeeId,
        @NotBlank @Size(max = 30) String name,
        @NotBlank @Size(max = 30) String position,
        @NotNull @Min(100_000_000) @Max(999_999_999) Integer ssn) {
}
