package com.Team9.patient.service;

import com.Team9.patient.dto.PatientDtos.*;
import com.Team9.patient.dto.PatientPage;
import com.Team9.patient.dto.PatientSummary;
import com.Team9.patient.entity.Patient;
import com.Team9.patient.repository.PatientAssociationRepository;
import com.Team9.patient.repository.PatientRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class PatientService {

    private static final int MAX_PAGE_SIZE = 50;

    private final PatientRepository patients;
    private final PatientAssociationRepository associations;

    public PatientService(PatientRepository patients, PatientAssociationRepository associations) {
        this.patients = patients;
        this.associations = associations;
    }

    // List + search + pagination
    @Transactional(readOnly = true)
    public PatientPage list(String keyword, int page, int size) {
        if (page < 1 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "page must be >= 1 and size must be between 1 and " + MAX_PAGE_SIZE);
        }
        String key = keyword == null ? "" : keyword.trim();
        Page<Patient> result = patients.search(key, PageRequest.of(page - 1, size, Sort.by("ssn")));
        long pages = result.getTotalPages();
        return new PatientPage(result.getContent().stream().map(PatientSummary::from).toList(),
                page, size, result.getTotalElements(), pages, page > 1, page < pages);
    }

    // Get one patient
    @Transactional(readOnly = true)
    public PatientResponse get(Integer ssn) {
        return toResponse(find(ssn));
    }

    // Create
    public PatientResponse create(CreateRequest data) {
        if (patients.existsById(data.ssn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A patient with this SSN already exists");
        }
        requirePhysician(data.pcp());
        Patient saved = patients.save(new Patient(data.ssn(), data.name().trim(),
                data.address().trim(), data.phone().trim(), data.insuranceId(), data.pcp()));
        return toResponse(saved);
    }

    // Update (SSN cannot change)
    public PatientResponse update(Integer ssn, UpdateRequest data) {
        Patient p = find(ssn);
        requirePhysician(data.pcp());
        p.update(data.name().trim(), data.address().trim(), data.phone().trim(),
                data.insuranceId(), data.pcp());
        return toResponse(patients.save(p));
    }

    // Soft delete: other tables (Appointment, Stay, ...) reference Patient, so rows are kept.
    public void softDelete(Integer ssn) {
        Patient p = find(ssn);
        p.deactivate();
        patients.save(p);
    }

    // Appointments, prescriptions, stays and procedures linked to the patient
    @Transactional(readOnly = true)
    public Associations associations(Integer ssn) {
        Patient p = find(ssn);
        return new Associations(p.getSsn(), p.getName(),
                associations.appointments(ssn), associations.prescriptions(ssn),
                associations.stays(ssn), associations.procedures(ssn));
    }

    private Patient find(Integer ssn) {
        return patients.findBySsnAndActiveTrue(ssn).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
    }

    private void requirePhysician(Integer pcp) {
        if (!associations.physicianExists(pcp)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Primary care physician " + pcp + " does not exist");
        }
    }

    private PatientResponse toResponse(Patient p) {
        return PatientResponse.from(p, associations.physicianName(p.getPcp()).orElse(null));
    }
}