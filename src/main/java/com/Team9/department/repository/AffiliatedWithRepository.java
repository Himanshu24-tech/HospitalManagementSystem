package com.Team9.department.repository;

import com.Team9.department.entity.AffiliatedWith;
import com.Team9.department.entity.AffiliatedWithId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AffiliatedWithRepository extends JpaRepository<AffiliatedWith, AffiliatedWithId> {

    // physicians linked to a department (View option)
    List<AffiliatedWith> findByDepartment_DepartmentIdOrderByPhysician_NameAsc(Integer departmentId);

    // does this physician already have a primary department?
    boolean existsByPhysician_EmployeeIdAndPrimaryAffiliationTrue(Integer physicianId);
}
