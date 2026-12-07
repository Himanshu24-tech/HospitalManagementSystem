package com.Team9.department.repository;

import com.Team9.department.entity.Physician;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository("departmentPhysicianRepository")
public interface PhysicianRepository extends JpaRepository<Physician, Integer> {
    List<Physician> findByName(String name);
}
