package com.Team9.procedure.controller;

import com.Team9.procedure.entity.Procedure;
import com.Team9.procedure.dto.TrainedPhysician;
import com.Team9.procedure.dto.ProcedureHistory;
import com.Team9.procedure.service.ProcedureService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/procedures")
public class ProcedureController {
    private final ProcedureService service;

    public ProcedureController(ProcedureService service) {
        this.service = service;
    }

    @GetMapping("/master")
    public List<ProcedureSummary> masterTable() {
        return service.listAll().stream()
                .map(procedure -> new ProcedureSummary(procedure.getName(), procedure.getCost()))
                .toList();
    }

    // Purva: page 2 lists procedures and searches by name.
    @GetMapping
    public ResponseEntity<Page<Procedure>> getAllProcedures(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String keyword) {
        return ResponseEntity.ok(service.getAllProcedures(page, keyword));
    }

    @GetMapping("/{code}")
    public ResponseEntity<Procedure> getProcedureByCode(@PathVariable Integer code) {
        return ResponseEntity.ok(service.getProcedureByCode(code));
    }

    // Purva: page 3 uses the selected procedure's code to show physician training.
    @GetMapping("/{code}/physicians")
    public List<TrainedPhysician> trainedPhysicians(@PathVariable Integer code) {
        return service.trainedPhysicians(code);
    }

    // Purva: who underwent this procedure and who provided care.
    @GetMapping("/{code}/undergoes")
    public List<ProcedureHistory> procedureHistory(@PathVariable Integer code) {
        return service.procedureHistory(code);
    }

    @PostMapping
    public ResponseEntity<Procedure> addProcedure(@Valid @RequestBody Procedure procedure) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addProcedure(procedure));
    }

    @PutMapping("/{code}")
    public ResponseEntity<Procedure> updateProcedure(
            @PathVariable Integer code,
            @Valid @RequestBody Procedure procedure) {
        if (!code.equals(procedure.getCode())) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(service.updateProcedure(code, procedure));
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteProcedure(@PathVariable Integer code) {
        service.deleteProcedure(code);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{code}/status")
    public ResponseEntity<Procedure> updateStatus(
            @PathVariable Integer code,
            @RequestParam boolean active) {
        return ResponseEntity.ok(service.updateStatus(code, active));
    }

    public record ProcedureSummary(String name, Float cost) {}
}
