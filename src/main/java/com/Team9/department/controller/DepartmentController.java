package com.Team9.department.controller;

import com.Team9.department.dto.DepartmentResponse;
import com.Team9.department.service.DepartmentService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService service;

    public DepartmentController(DepartmentService service) {
        this.service = service;
    }

    // Kalyan's workspace displays the Department master.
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
