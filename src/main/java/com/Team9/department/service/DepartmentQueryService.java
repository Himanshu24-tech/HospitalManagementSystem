package com.Team9.department.service;

import com.Team9.department.dto.AffiliatedPhysician;
import com.Team9.department.dto.DepartmentDetails;
import com.Team9.department.dto.DepartmentRow;
import com.Team9.department.dto.PageResponse;
import com.Team9.department.entity.Department;
import com.Team9.department.repository.DepartmentQueryRepository;
import com.Team9.department.repository.DepartmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class DepartmentQueryService {

    private static final int PAGE_SIZE = 4;   // only 4 records per page

    private final DepartmentRepository repo;
    private final DepartmentQueryRepository queryRepo;

    public DepartmentQueryService(DepartmentRepository repo, DepartmentQueryRepository queryRepo) {
        this.repo = repo;
        this.queryRepo = queryRepo;
    }

    public PageResponse<DepartmentRow> search(String keyword, int page) {
        if (page < 1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be 1 or more");
        String text = keyword == null ? "" : keyword.trim();

        Page<Department> result = queryRepo.search(text, PageRequest.of(page - 1, PAGE_SIZE));
        List<DepartmentRow> rows = result.getContent().stream()
                .map(d -> new DepartmentRow(
                        d.getName(),
                        d.getHead().getName(),
                        "/api/departments/" + d.getDepartmentId() + "/view",
                        "/api/departments/" + d.getDepartmentId()))
                .toList();
        return new PageResponse<>(rows, page, PAGE_SIZE, result.getTotalElements(), result.getTotalPages());
    }

    public DepartmentDetails view(Integer id) {
        Department d = repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found: " + id));

        List<AffiliatedPhysician> physicians = queryRepo.findAffiliated(id).stream()
                .map(r -> new AffiliatedPhysician((String) r[0], (String) r[1], ((Number) r[2]).intValue() != 0))
                .toList();
        return new DepartmentDetails(d.getName(), d.getHead().getName(),
                queryRepo.findHeadPosition(id), physicians);
    }
}
