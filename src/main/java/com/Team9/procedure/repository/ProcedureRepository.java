package com.Team9.procedure.repository;

import com.Team9.procedure.entity.Procedure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProcedureRepository
        extends JpaRepository<Procedure, Integer> {

    Page<Procedure> findByDeletedFalse(Pageable pageable);

    List<Procedure> findByDeletedFalseOrderByCodeAsc();

    // Search procedures by name
    Page<Procedure> findByNameContainingIgnoreCaseAndDeletedFalse(
            String name, Pageable pageable);

    // View a non-deleted procedure by code
    Optional<Procedure> findByCodeAndDeletedFalse(Integer code);

}
