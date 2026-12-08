package com.Team9.department.service;

import com.Team9.department.dto.DepartmentResponse;
import com.Team9.department.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;
import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository repo;

    public DepartmentService(DepartmentRepository repo) {
        this.repo = repo;
    }

    public List<DepartmentResponse> getAllDepartments() {
        return repo.findAll(Sort.by("departmentId")).stream()
                .map(d -> new DepartmentResponse(d.getName(), d.getHead() == null ? null : d.getHead().getName()))
                .toList();
    }
}
