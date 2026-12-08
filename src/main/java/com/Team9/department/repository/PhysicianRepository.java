package com.Team9.department.repository;

import com.Team9.department.entity.Physician;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PhysicianRepository extends JpaRepository<Physician, Integer> {
    List<Physician> findByName(String name);
}
