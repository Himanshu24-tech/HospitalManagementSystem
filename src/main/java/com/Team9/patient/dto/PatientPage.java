package com.Team9.patient.dto;

import java.util.List;

public record PatientPage(List<PatientSummary> patients, int page, int pageSize,
                          long totalRecords, long totalPages, boolean hasPrevious, boolean hasNext) {}