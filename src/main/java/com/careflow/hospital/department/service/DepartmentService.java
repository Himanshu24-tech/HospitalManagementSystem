package com.careflow.hospital.department.service;

import com.careflow.hospital.department.dto.DepartmentResponse;
import com.careflow.hospital.department.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository repo;

    public DepartmentService(DepartmentRepository repo) {
        this.repo = repo;
    }

    public List<DepartmentResponse> getAllDepartments() {
        return repo.findAll().stream()
                .map(d -> new DepartmentResponse(d.getName(), d.getHead().getName()))
                .toList();
    }
}