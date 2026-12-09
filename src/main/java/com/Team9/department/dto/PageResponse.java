package com.Team9.department.dto;

import java.util.List;

/**
 * One page of results (used by the Master Table search).
 *
 * @param content      the records of this page
 * @param page         current page number, starting from 1
 * @param size         records per page
 * @param totalRecords records found in total
 * @param totalPages   number of pages
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalRecords, int totalPages) {}
