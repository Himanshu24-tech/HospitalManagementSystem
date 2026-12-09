package com.Team9.patient.controller;

import com.Team9.patient.dto.PatientDtos.*;
import com.Team9.patient.dto.PatientPage;
import com.Team9.patient.service.PatientService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.client.RestClientResponseException;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patients;

    public PatientController(PatientService patients) {
        this.patients = patients;
    }

    // GET /api/patients?keyword=&page=1&size=5   (search + pagination)
    @GetMapping
    public PatientPage list(@RequestParam(defaultValue = "") String keyword,
                            @RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "5") int size) {
        return patients.list(keyword, page, size);
    }

    @GetMapping("/{ssn}")
    public PatientResponse get(@PathVariable Integer ssn) {
        return patients.get(ssn);
    }

    // Add
    @PostMapping
    public ResponseEntity<PatientResponse> create(@Valid @RequestBody CreateRequest data) {
        PatientResponse created = patients.create(data);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{ssn}").buildAndExpand(created.ssn()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // Update
    @PutMapping("/{ssn}")
    public PatientResponse update(@PathVariable Integer ssn,
                                  @Valid @RequestBody UpdateRequest data) {
        return patients.update(ssn, data);
    }

    // Delete (soft)
    @DeleteMapping("/{ssn}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer ssn) {
        patients.softDelete(ssn);
    }

    // Associations view
    @GetMapping("/{ssn}/associations")
    public Associations associations(@PathVariable Integer ssn) {
        return patients.associations(ssn);
    }
}