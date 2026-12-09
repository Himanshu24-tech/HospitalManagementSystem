package com.Team9.department.repository;

import com.Team9.department.entity.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    // one keyword searches the department name OR the head physician name (no @Query needed)
    Page<Department> findByNameContainingIgnoreCaseOrHeadNameContainingIgnoreCase(
            String name, String headName, Pageable pageable);

    // used to generate the next DepartmentID
    Optional<Department> findTopByOrderByDepartmentIdDesc();
}
