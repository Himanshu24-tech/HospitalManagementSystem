package com.careflow.hospital.procedure.controller;

import com.careflow.hospital.procedure.entity.Procedure;
import com.careflow.hospital.procedure.service.ProcedureService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/procedures")
public class ProcedureController {

    private final ProcedureService service;

    // Constructor Injection
    public ProcedureController(ProcedureService service) {
        this.service = service;
    }

    // 1. Display all procedures with search and pagination
    @GetMapping
    public ResponseEntity<Page<Procedure>> getAllProcedures(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String keyword) {

        return ResponseEntity.ok(
                service.getAllProcedures(page, keyword)
        );
    }

    // 2. View procedure by code
    @GetMapping("/{code}")
    public ResponseEntity<Procedure> getProcedureByCode(
            @PathVariable Integer code) {

        return ResponseEntity.ok(
                service.getProcedureByCode(code)
        );
    }

    // 3. Add new procedure
    @PostMapping
    public ResponseEntity<Procedure> addProcedure(
            @Valid @RequestBody Procedure procedure) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.addProcedure(procedure));
    }

    // 4. Update existing procedure
    @PutMapping("/{code}")
    public ResponseEntity<Procedure> updateProcedure(
            @PathVariable Integer code,
            @Valid @RequestBody Procedure procedure) {

        if (!code.equals(procedure.getCode())) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                service.updateProcedure(code, procedure)
        );
    }

    // 5. Soft delete procedure
    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteProcedure(
            @PathVariable Integer code) {

        service.deleteProcedure(code);

        return ResponseEntity.noContent().build();
    }

    // 6. Activate or deactivate procedure
    @PatchMapping("/{code}/status")
    public ResponseEntity<Procedure> updateStatus(
            @PathVariable Integer code,
            @RequestParam boolean active) {

        return ResponseEntity.ok(
                service.updateStatus(code, active)
        );
    }
}