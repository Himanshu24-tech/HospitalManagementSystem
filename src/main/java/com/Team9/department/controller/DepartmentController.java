package com.Team9.department.controller;

import com.Team9.department.dto.DepartmentRequest;
import com.Team9.department.dto.DepartmentResponse;
import com.Team9.department.service.DepartmentManageService;
import com.Team9.department.service.DepartmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService service;
    private final DepartmentManageService manageService;

    public DepartmentController(DepartmentService service, DepartmentManageService manageService) {
        this.service = service;
        this.manageService = manageService;
    }

    @GetMapping
    public List<DepartmentResponse> getAll() {
        return service.getAllDepartments();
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

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Integer id) {
        return "Delete API - not implemented yet";
    }

    @PatchMapping("/{id}/soft-delete")
    public String softDelete(@PathVariable Integer id) {
        return "Soft delete API - not implemented yet";
    }
}
