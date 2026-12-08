package com.Team9.procedure.repository;

import com.Team9.procedure.entity.Procedure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    // An INSERT lets the primary key reject simultaneous requests for the same code.
    @Modifying
    @Query(value = """
            INSERT INTO Procedures (Code, Name, Cost, Active, is_deleted)
            VALUES (:code, :name, :cost, TRUE, FALSE)
            """, nativeQuery = true)
    void insert(@Param("code") Integer code, @Param("name") String name, @Param("cost") Float cost);
}
