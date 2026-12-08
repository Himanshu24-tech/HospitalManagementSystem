package com.Team9.department.repository;

import com.Team9.department.entity.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DepartmentQueryRepository extends Repository<Department, Integer> {

    // one keyword searches both the department name and the head physician name
    @Query(value = "SELECT d FROM Department d JOIN d.head h "
            + "WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(h.name) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "ORDER BY d.departmentId",
           countQuery = "SELECT COUNT(d) FROM Department d JOIN d.head h "
            + "WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(h.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Department> search(@Param("keyword") String keyword, Pageable pageable);

    // View option: head physician's position
    @Query(value = "SELECT p.Position FROM Department d JOIN Physician p ON p.EmployeeID = d.Head "
            + "WHERE d.DepartmentID = :id", nativeQuery = true)
    String findHeadPosition(@Param("id") Integer id);

    // View option: physicians linked to the department through Affiliated_With
    @Query(value = "SELECT p.Name, p.Position, aw.PrimaryAffiliation + 0 "
            + "FROM Affiliated_With aw JOIN Physician p ON p.EmployeeID = aw.Physician "
            + "WHERE aw.Department = :id ORDER BY p.Name", nativeQuery = true)
    List<Object[]> findAffiliated(@Param("id") Integer id);
}
