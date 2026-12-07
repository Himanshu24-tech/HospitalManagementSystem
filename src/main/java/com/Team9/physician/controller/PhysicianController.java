package com.Team9.physician.controller;

import com.Team9.physician.dto.PhysicianCreateRequest;
import com.Team9.physician.dto.PhysicianDetails;
import com.Team9.physician.dto.PhysicianPage;
import com.Team9.physician.dto.PhysicianSummary;
import com.Team9.physician.dto.PhysicianUpdateRequest;
import com.Team9.physician.service.PhysicianService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PhysicianController {
    private final PhysicianService physicians;

    public PhysicianController(PhysicianService physicians) {
        this.physicians = physicians;
    }

    @GetMapping("/api/physicians")
    public PhysicianPage list(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "search", defaultValue = "") String search) {
        if (page < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Page numbers start at 1.");
        }
        return physicians.list(page, search);
    }

    @GetMapping("/api/physicians/{employeeId}")
    public PhysicianDetails details(@PathVariable int employeeId) {
        if (employeeId < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Employee ID must be positive.");
        }
        return physicians.details(employeeId);
    }

    @PostMapping("/api/physicians")
    public ResponseEntity<PhysicianSummary> create(
            @Valid @RequestBody PhysicianCreateRequest request) {
        PhysicianSummary created = physicians.create(request);
        return ResponseEntity.created(URI.create("/api/physicians/" + created.employeeId()))
                .body(created);
    }

    @PutMapping("/api/physicians/{employeeId}")
    public PhysicianSummary update(
            @PathVariable int employeeId,
            @Valid @RequestBody PhysicianUpdateRequest request) {
        if (employeeId < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Employee ID must be positive.");
        }
        return physicians.update(employeeId, request);
    }
}
