package com.Team9.department.service;

import com.Team9.department.dto.DepartmentRequest;
import com.Team9.department.dto.DepartmentResponse;
import com.Team9.department.entity.AffiliatedWith;
import com.Team9.department.entity.AffiliatedWithId;
import com.Team9.department.entity.Department;
import com.Team9.department.entity.Physician;
import com.Team9.department.repository.AffiliatedWithRepository;
import com.Team9.department.repository.DepartmentRepository;
import com.Team9.department.repository.PhysicianRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * WRITE side of the Department module: add and update.
 * Each method runs in one transaction, so the data is saved completely or not at all.
 * (There is no delete option in this module.)
 *
 * The head physician of a department is always linked to it in the Affiliated_With table,
 * so the View screen never shows an empty "Affiliated Physicians" list for a new department.
 */
@Service
public class DepartmentManageService {

    private static final int MAX_NAME_LENGTH = 30;

    private final DepartmentRepository departmentRepository;
    private final PhysicianRepository physicianRepository;
    private final AffiliatedWithRepository affiliatedWithRepository;

    public DepartmentManageService(DepartmentRepository departmentRepository,
                                   PhysicianRepository physicianRepository,
                                   AffiliatedWithRepository affiliatedWithRepository) {
        this.departmentRepository = departmentRepository;
        this.physicianRepository = physicianRepository;
        this.affiliatedWithRepository = affiliatedWithRepository;
    }

    // Add a new department
    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        checkRequest(request);

        Physician head = findPhysicianById(request.headId());

        Department department = new Department();
        department.setDepartmentId(generateNextId());      // the user never types the DepartmentID
        department.setName(request.name().trim());
        department.setHead(head);
        Department saved = departmentRepository.save(department);

        affiliateHead(saved, head);                        // link the head to the new department
        return DepartmentResponse.from(saved);
    }

    // Change the name and head of an existing department
    @Transactional
    public DepartmentResponse updateDepartment(Integer id, DepartmentRequest request) {
        checkRequest(request);

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Department not found: " + id));
        Physician head = findPhysicianById(request.headId());
        department.setName(request.name().trim());
        department.setHead(head);
        Department saved = departmentRepository.save(department);

        affiliateHead(saved, head);                        // a new head must be linked too
        return DepartmentResponse.from(saved);
    }

    // ---------- helpers ----------

    // Makes sure the head physician has a row in Affiliated_With for this department.
    // If the link already exists nothing happens. The link is marked "primary" only when
    // the physician does not have a primary department yet.
    private void affiliateHead(Department department, Physician head) {
        AffiliatedWithId linkId = new AffiliatedWithId();
        linkId.setPhysicianId(head.getEmployeeId());
        linkId.setDepartmentId(department.getDepartmentId());

        if (affiliatedWithRepository.existsById(linkId)) {
            return;
        }

        boolean hasPrimaryDepartment =
                affiliatedWithRepository.existsByPhysician_EmployeeIdAndPrimaryAffiliationTrue(head.getEmployeeId());

        AffiliatedWith link = new AffiliatedWith();
        link.setId(linkId);
        link.setPhysician(head);
        link.setDepartment(department);
        link.setPrimaryAffiliation(!hasPrimaryDepartment);
        affiliatedWithRepository.save(link);
    }

    private Physician findPhysicianById(Integer id) {
        return physicianRepository.findById(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Physician not found: " + id));
    }

    // Last DepartmentID + 1 (or 1 when the table is empty)
    private int generateNextId() {
        return departmentRepository.findTopByOrderByDepartmentIdDesc()
                .map(lastDepartment -> lastDepartment.getDepartmentId() + 1)
                .orElse(1);
    }

    private void checkRequest(DepartmentRequest request) {
        boolean nameMissing = request == null || request.name() == null || request.name().isBlank();
        if (nameMissing || request.name().trim().length() > MAX_NAME_LENGTH) {
            throw error(HttpStatus.BAD_REQUEST, "name is required (max " + MAX_NAME_LENGTH + " characters)");
        }
        if (request.headId() == null) {
            throw error(HttpStatus.BAD_REQUEST, "head physician is required");
        }
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
