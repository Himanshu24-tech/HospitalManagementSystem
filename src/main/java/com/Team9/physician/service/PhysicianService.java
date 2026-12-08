package com.Team9.physician.service;

import com.Team9.physician.dto.PhysicianCreateRequest;
import com.Team9.physician.dto.PhysicianDetails;
import com.Team9.physician.dto.PhysicianPage;
import com.Team9.physician.dto.PhysicianSummary;
import com.Team9.physician.dto.PhysicianUpdateRequest;
import com.Team9.physician.repository.PhysicianRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PhysicianService {
    private static final int PAGE_SIZE = 5;
    private final PhysicianRepository physicians;

    public PhysicianService(PhysicianRepository physicians) {
        this.physicians = physicians;
    }

    @Transactional(readOnly = true)
    public PhysicianPage list(int page, String search) {
        String term = search == null ? "" : search.trim();
        long total = physicians.count(term);
        long totalPages = (total + PAGE_SIZE - 1) / PAGE_SIZE;
        long offset = (long) (page - 1) * PAGE_SIZE;
        return new PhysicianPage(physicians.list(term, PAGE_SIZE, offset), page, PAGE_SIZE,
                total, totalPages, page > 1, page < totalPages, term);
    }

    @Transactional(readOnly = true)
    public PhysicianDetails details(int employeeId) {
        PhysicianSummary physician = physicians.findSummary(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Physician was not found."));
        return new PhysicianDetails(
                physician.employeeId(), physician.name(), physician.position(),
                physicians.findDepartmentAffiliations(employeeId),
                physicians.findHeadedDepartments(employeeId),
                physicians.findTrainedProcedures(employeeId),
                physicians.findAppointments(employeeId),
                physicians.findPrimaryCarePatients(employeeId),
                physicians.findPrescriptions(employeeId),
                physicians.findProceduresPerformed(employeeId));
    }

    @Transactional
    public PhysicianSummary create(PhysicianCreateRequest request) {
        String name = request.name().trim();
        String position = request.position().trim();
        try {
            physicians.insert(request.employeeId(), name, position, request.ssn());
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "That Employee ID already exists.");
        }
        return new PhysicianSummary(request.employeeId(), name, position);
    }

    @Transactional
    public PhysicianSummary update(int employeeId, PhysicianUpdateRequest request) {
        String name = request.name().trim();
        String position = request.position().trim();
        int changed = physicians.update(employeeId, name, position, request.ssn());
        if (changed == 0 && !physicians.exists(employeeId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Physician was not found.");
        }
        return new PhysicianSummary(employeeId, name, position);
    }
}
