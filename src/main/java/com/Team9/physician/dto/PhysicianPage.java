package com.Team9.physician.dto;

import java.util.List;

public record PhysicianPage(
        List<PhysicianSummary> physicians,
        int page,
        int pageSize,
        long totalRecords,
        long totalPages,
        boolean hasPrevious,
        boolean hasNext,
        String search) {
}
