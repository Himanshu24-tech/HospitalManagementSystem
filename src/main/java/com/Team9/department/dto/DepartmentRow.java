package com.Team9.department.dto;

// One table row: no DepartmentID field, only ready-made links for the View and Update options
public record DepartmentRow(String name, String headName, String view, String update) {}
