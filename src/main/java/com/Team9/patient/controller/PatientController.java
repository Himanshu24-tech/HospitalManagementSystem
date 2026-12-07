package com.Team9.patient.controller;

import com.Team9.patient.dto.PatientPage;
import com.Team9.patient.dto.PatientSummary;
import java.util.List;
import com.Team9.patient.service.PatientService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PatientController {
    private final PatientService patients;

    public PatientController(PatientService patients) {
        this.patients = patients;
    }

    // Harish's workspace displays all patient records in one JSON response.
    @GetMapping("/api/patients/master")
    public List<PatientSummary> masterTable() {
        return patients.listAll();
    }

    @GetMapping("/api/patients")
    public PatientPage list(@RequestParam(name = "page", defaultValue = "1") int page) {
        if (page < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page numbers start at 1.");
        }
        return patients.list(page);
    }
}