package com.Team9.department.controller;

import com.Team9.department.dto.DepartmentDetails;
import com.Team9.department.dto.DepartmentRequest;
import com.Team9.department.dto.DepartmentResponse;
import com.Team9.department.dto.DepartmentRow;
import com.Team9.department.dto.PageResponse;
import com.Team9.department.service.DepartmentManageService;
import com.Team9.department.service.DepartmentQueryService;
import com.Team9.department.service.DepartmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService service;
    private final DepartmentManageService manageService;
    private final DepartmentQueryService queryService;

    public DepartmentController(DepartmentService service,
                                DepartmentManageService manageService,
                                DepartmentQueryService queryService) {
        this.service = service;
        this.manageService = manageService;
        this.queryService = queryService;
    }

    @GetMapping
    public List<DepartmentResponse> getAll() {
        return service.getAllDepartments();
    }

    @GetMapping("/search")
    public PageResponse<DepartmentRow> search(@RequestParam(defaultValue = "") String keyword,
                                              @RequestParam(defaultValue = "1") int page) {
        return queryService.search(keyword, page);
    }

    @GetMapping("/{id}/view")
    public DepartmentDetails view(@PathVariable Integer id) {
        return queryService.view(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse create(@RequestBody DepartmentRequest request) {
        return manageService.create(request);
    }

    @PutMapping("/{id}")
    public DepartmentResponse update(@PathVariable Integer id, @RequestBody DepartmentRequest request) {
        return manageService.update(id, request);
    }
}
