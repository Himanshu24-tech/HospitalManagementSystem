package com.careflow.hospital.department.controller;

import com.careflow.hospital.department.dto.DepartmentResponse;
import com.careflow.hospital.department.service.DepartmentService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService service;

    public DepartmentController(DepartmentService service) {
        this.service = service;
    }

    @GetMapping
    public List<DepartmentResponse> getAll() {
        return service.getAllDepartments();
    }

    @PutMapping("/{id}")
    public String update(@PathVariable Integer id) {
        return "Update API - not implemented yet";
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