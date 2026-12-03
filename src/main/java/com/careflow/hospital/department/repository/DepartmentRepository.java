package com.careflow.hospital.department.repository;

import com.careflow.hospital.department.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Integer> {
}