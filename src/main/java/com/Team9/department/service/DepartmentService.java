package com.Team9.department.service;

import com.Team9.department.dto.DepartmentResponse;
import com.Team9.department.dto.DepartmentResponse.PhysicianInfo;
import com.Team9.department.dto.PageResponse;
import com.Team9.department.entity.AffiliatedWith;
import com.Team9.department.entity.Department;
import com.Team9.department.entity.Physician;
import com.Team9.department.repository.AffiliatedWithRepository;
import com.Team9.department.repository.DepartmentRepository;
import com.Team9.department.repository.PhysicianRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

/**
 * READ side of the Department module: list, search, view and dropdown data.
 * Nothing in this class changes the database (see DepartmentManageService for add / update).
 */
@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private static final int PAGE_SIZE = 4;       // the Master Table always shows 4 records per page

    private final DepartmentRepository departmentRepository;
    private final PhysicianRepository physicianRepository;
    private final AffiliatedWithRepository affiliatedWithRepository;

    public DepartmentService(DepartmentRepository departmentRepository,
                             PhysicianRepository physicianRepository,
                             AffiliatedWithRepository affiliatedWithRepository) {
        this.departmentRepository = departmentRepository;
        this.physicianRepository = physicianRepository;
        this.affiliatedWithRepository = affiliatedWithRepository;
    }

    // All departments, ordered by DepartmentID
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll(Sort.by("departmentId")).stream()
                .map(DepartmentResponse::from)
                .toList();
    }

    // One page of the Master Table. The keyword matches the department name OR the head physician name.
    public PageResponse<DepartmentResponse> searchDepartments(String keyword, int page) {
        if (page < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be 1 or more");
        }

        String text = (keyword == null) ? "" : keyword.trim();
        PageRequest pageRequest = PageRequest.of(page - 1, PAGE_SIZE, Sort.by("departmentId"));

        Page<Department> result = departmentRepository
                .findByNameContainingIgnoreCaseOrHeadNameContainingIgnoreCase(text, text, pageRequest);

        List<DepartmentResponse> rows = result.getContent().stream()
                .map(DepartmentResponse::from)
                .toList();
        return new PageResponse<>(rows, page, PAGE_SIZE, result.getTotalElements(), result.getTotalPages());
    }

    // One department (used to fill the Update screen)
    public DepartmentResponse getDepartment(Integer id) {
        return DepartmentResponse.from(findDepartmentById(id));
    }

    // View screen: the department, its head's position and all affiliated physicians
    public DepartmentResponse viewDepartment(Integer id) {
        Department department = findDepartmentById(id);
        Physician head = department.getHead();

        List<PhysicianInfo> affiliatedPhysicians = affiliatedWithRepository
                .findByDepartment_DepartmentIdOrderByPhysician_NameAsc(id).stream()
                .map(this::toPhysicianInfo)
                .toList();

        return new DepartmentResponse(
                department.getDepartmentId(),
                department.getName(),
                head == null ? null : head.getEmployeeId(),
                head == null ? "" : head.getName(),
                head == null ? null : head.getPosition(),
                affiliatedPhysicians);
    }

    // Items for the "Head physician" dropdown, ordered by name
    public List<PhysicianInfo> getHeadOptions() {
        return physicianRepository.findAll(Sort.by("name")).stream()
                .map(physician -> new PhysicianInfo(physician.getEmployeeId(), physician.getName(), null, null))
                .toList();
    }

    // ---------- helpers ----------

    private Department findDepartmentById(Integer id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found: " + id));
    }

    private PhysicianInfo toPhysicianInfo(AffiliatedWith link) {
        Physician physician = link.getPhysician();
        boolean isPrimary = Boolean.TRUE.equals(link.getPrimaryAffiliation());
        return new PhysicianInfo(physician.getEmployeeId(), physician.getName(), physician.getPosition(), isPrimary);
    }
}
