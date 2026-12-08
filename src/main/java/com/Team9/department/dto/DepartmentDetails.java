package com.Team9.department.dto;

import java.util.List;

public record DepartmentDetails(String name, String headName, String headPosition,
                                List<AffiliatedPhysician> affiliatedPhysicians) {}
