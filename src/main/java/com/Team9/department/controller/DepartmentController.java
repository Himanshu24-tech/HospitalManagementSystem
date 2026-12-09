package com.Team9.department.controller;

import com.Team9.department.dto.DepartmentRequest;
import com.Team9.department.dto.DepartmentResponse;
import com.Team9.department.dto.DepartmentResponse.PhysicianInfo;
import com.Team9.department.dto.PageResponse;
import com.Team9.department.service.DepartmentManageService;
import com.Team9.department.service.DepartmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;

/**
 * REST API for the Department module.
 * The controller only receives the request and returns a ResponseEntity.
 * The real work is done in the services:
 *  - DepartmentService        : reading (list, search, view, dropdown)
 *  - DepartmentManageService  : writing (add, update)
 */
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final DepartmentManageService departmentManageService;

    public DepartmentController(DepartmentService departmentService,
                                DepartmentManageService departmentManageService) {
        this.departmentService = departmentService;
        this.departmentManageService = departmentManageService;
    }

    // GET /api/departments  -> every department
    @GetMapping
    public ResponseEntity<List<DepartmentResponse>> getAllDepartments() {
        return ResponseEntity.ok(departmentService.getAllDepartments());
    }

    // GET /api/departments/search?keyword=surg&page=1  -> one page (4 records) of the Master Table
    @GetMapping("/search")
    public ResponseEntity<PageResponse<DepartmentResponse>> searchDepartments(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page) {
        return ResponseEntity.ok(departmentService.searchDepartments(keyword, page));
    }

    // GET /api/departments/heads  -> items for the "Head physician" dropdown
    @GetMapping("/heads")
    public ResponseEntity<List<PhysicianInfo>> getHeadOptions() {
        return ResponseEntity.ok(departmentService.getHeadOptions());
    }

    // GET /api/departments/1  -> one department (used by the Update screen)
    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponse> getDepartment(@PathVariable Integer id) {
        return ResponseEntity.ok(departmentService.getDepartment(id));
    }

    // GET /api/departments/1/view  -> department with its affiliated physicians (View screen)
    @GetMapping("/{id}/view")
    public ResponseEntity<DepartmentResponse> viewDepartment(@PathVariable Integer id) {
        return ResponseEntity.ok(departmentService.viewDepartment(id));
    }

    // POST /api/departments  -> 201 Created, with a Location header pointing to the new department
    @PostMapping
    public ResponseEntity<DepartmentResponse> createDepartment(@RequestBody DepartmentRequest request) {
        DepartmentResponse created = departmentManageService.createDepartment(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.departmentId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/departments/1  -> 200 OK with the updated department
    @PutMapping("/{id}")
    public ResponseEntity<DepartmentResponse> updateDepartment(@PathVariable Integer id,
                                                               @RequestBody DepartmentRequest request) {
        return ResponseEntity.ok(departmentManageService.updateDepartment(id, request));
    }
}
