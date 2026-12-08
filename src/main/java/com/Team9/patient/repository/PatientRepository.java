package com.Team9.patient.repository;

import com.Team9.patient.entity.Patient;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, Integer> {

    Optional<Patient> findBySsnAndActiveTrue(Integer ssn);

    // Active patients only; empty keyword returns everyone. Matches name or SSN.
    @Query("""
            select p from Patient p
            where p.active = true
              and (:keyword = ''
                   or lower(p.name) like lower(concat('%', :keyword, '%'))
                   or cast(p.ssn as string) like concat('%', :keyword, '%'))
            """)
    Page<Patient> search(@Param("keyword") String keyword, Pageable pageable);
}
