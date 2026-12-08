package com.Team9.nurse.repository;

import com.Team9.nurse.entity.Nurse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;
import java.util.Optional;

public interface NurseRepository
        extends JpaRepository<Nurse, Integer> {

    Page<Nurse> findByActiveTrue(Pageable pageable);

    Page<Nurse> findByActiveTrueAndNameContainingIgnoreCase(
            String name, Pageable pageable);

    Optional<Nurse> findByEmployeeIdAndActiveTrue(
            Integer id);
}