package com.Team9.procedure.service;

import com.Team9.procedure.entity.Procedure;
import com.Team9.procedure.repository.ProcedureRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProcedureService {

    private final ProcedureRepository repository;

    // Constructor Injection
    public ProcedureService(ProcedureRepository repository) {
        this.repository = repository;
    }

    public List<Procedure> listAll() {
        return repository.findByDeletedFalseOrderByCodeAsc();
    }

    // 1. Display and search procedures with pagination
    public Page<Procedure> getAllProcedures(
            int page, String keyword) {

        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                5,
                Sort.by("code").ascending()
        );

        if (keyword != null && !keyword.isBlank()) {
            return repository
                    .findByNameContainingIgnoreCaseAndDeletedFalse(
                            keyword.trim(), pageable);
        }

        return repository.findByDeletedFalse(pageable);
    }

    // 2. View procedure by code
    public Procedure getProcedureByCode(Integer code) {

        return repository.findByCodeAndDeletedFalse(code)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Procedure not found with code: " + code
                ));
    }

    // 3. Add new procedure
    @Transactional
    public Procedure addProcedure(Procedure procedure) {

        if (repository.existsById(procedure.getCode())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Procedure code already exists"
            );
        }

        procedure.setDeleted(false);
        procedure.setActive(true);

        return repository.save(procedure);
    }

    // 4. Update existing procedure
    @Transactional
    public Procedure updateProcedure(
            Integer code, Procedure updatedProcedure) {

        Procedure existing = getProcedureByCode(code);

        existing.setName(updatedProcedure.getName());
        existing.setCost(updatedProcedure.getCost());

        return repository.save(existing);
    }

    // 5. Soft delete procedure
    @Transactional
    public void deleteProcedure(Integer code) {

        Procedure procedure = getProcedureByCode(code);

        procedure.setDeleted(true);
        procedure.setActive(false);

        repository.save(procedure);
    }

    // 6. Change active/inactive status
    @Transactional
    public Procedure updateStatus(
            Integer code, boolean active) {

        Procedure procedure = getProcedureByCode(code);

        procedure.setActive(active);

        return repository.save(procedure);
    }
}