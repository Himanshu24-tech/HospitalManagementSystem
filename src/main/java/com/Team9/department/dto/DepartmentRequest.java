package com.Team9.department.dto;

/**
 * Data the client SENDS when adding or updating a department.
 *
 * @param name   department name (required, max 30 characters)
 * @param headId EmployeeID of the head physician, chosen from the dropdown
 */
public record DepartmentRequest(String name, Integer headId) {}
