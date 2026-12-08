package com.Team9.department.repository;

import com.Team9.department.entity.Department;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface DepartmentWriteRepository extends Repository<Department, Integer> {

    @Query("SELECT COALESCE(MAX(d.departmentId), 0) FROM Department d")
    Integer maxId();

    @Transactional
    @Modifying
    @Query(value = "INSERT INTO Department (DepartmentID, Name, Head, is_deleted) VALUES (:id, :name, :head, 0)",
            nativeQuery = true)
    void insert(@Param("id") Integer id, @Param("name") String name, @Param("head") Integer head);

    @Transactional
    @Modifying
    @Query(value = "UPDATE Department SET Name = :name, Head = :head WHERE DepartmentID = :id",
            nativeQuery = true)
    void update(@Param("id") Integer id, @Param("name") String name, @Param("head") Integer head);
}
