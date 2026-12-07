package com.Team9.patient.service;

import com.Team9.patient.dto.PatientPage;
import com.Team9.patient.dto.PatientSummary;
import java.util.List;
import com.Team9.patient.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {
    private static final int PAGE_SIZE = 5;
    private final PatientRepository patients;

    public PatientService(PatientRepository patients) {
        this.patients = patients;
    }

    @Transactional(readOnly = true)
    public List<PatientSummary> listAll() {
        return patients.listAll();
    }

    @Transactional(readOnly = true)
    public PatientPage list(int page) {
        long total = patients.count();
        long pages = (total + PAGE_SIZE - 1) / PAGE_SIZE;
        long offset = (long) (page - 1) * PAGE_SIZE;
        return new PatientPage(patients.list(PAGE_SIZE, offset), page, PAGE_SIZE,
                total, pages, page > 1, page < pages);
    }
}