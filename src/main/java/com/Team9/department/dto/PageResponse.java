package com.Team9.department.dto;

import java.util.List;

public record PageResponse<T>(List<T> content, int page, int size, long totalRecords, int totalPages) {}
