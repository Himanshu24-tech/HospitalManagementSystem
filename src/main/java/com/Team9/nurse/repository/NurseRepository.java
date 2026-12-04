package com.Team9.nurse.repository;

import com.Team9.nurse.entity.Nurse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface NurseRepository
        extends JpaRepository<Nurse, Integer> {

    Page<Nurse> findByActiveTrue(Pageable pageable);

    Page<Nurse> findByActiveFalse(Pageable pageable);

    Optional<Nurse> findByEmployeeIdAndActiveTrue(Integer id);

    Optional<Nurse> findByEmployeeIdAndActiveFalse(Integer id);

    Page<Nurse>
    findByActiveTrueAndNameContainingIgnoreCaseOrActiveTrueAndPositionContainingIgnoreCase(
            String name, String position, Pageable pageable);
}