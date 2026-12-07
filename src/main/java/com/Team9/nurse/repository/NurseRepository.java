package com.Team9.nurse.repository;

import com.Team9.nurse.entity.Nurse;
import com.Team9.nurse.dto.NurseDtos.NurseSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.List;

public interface NurseRepository
        extends JpaRepository<Nurse, Integer> {

    List<NurseSummary> findByActiveTrueOrderByEmployeeIdAsc();

    Page<Nurse> findByActiveTrue(Pageable pageable);

    Page<Nurse> findByActiveFalse(Pageable pageable);

    Optional<Nurse> findByEmployeeIdAndActiveTrue(Integer id);

    Optional<Nurse> findByEmployeeIdAndActiveFalse(Integer id);

    Page<Nurse>
    findByActiveTrueAndNameContainingIgnoreCaseOrActiveTrueAndPositionContainingIgnoreCase(
            String name, String position, Pageable pageable);
}