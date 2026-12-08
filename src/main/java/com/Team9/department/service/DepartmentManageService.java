package com.Team9.department.service;

import com.Team9.department.dto.DepartmentRequest;
import com.Team9.department.dto.DepartmentResponse;
import com.Team9.department.entity.Physician;
import com.Team9.department.repository.DepartmentRepository;
import com.Team9.department.repository.DepartmentWriteRepository;
import com.Team9.department.repository.PhysicianRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class DepartmentManageService {

    private final DepartmentRepository repo;
    private final DepartmentWriteRepository writeRepo;
    private final PhysicianRepository physicianRepo;

    public DepartmentManageService(DepartmentRepository repo,
                                   DepartmentWriteRepository writeRepo,
                                   PhysicianRepository physicianRepo) {
        this.repo = repo;
        this.writeRepo = writeRepo;
        this.physicianRepo = physicianRepo;
    }

    public DepartmentResponse create(DepartmentRequest req) {
        checkInput(req);
        Physician head = findHead(req.headName());
        int newId = writeRepo.maxId() + 1;          // DepartmentID is generated here, user never types it
        writeRepo.insert(newId, req.name().trim(), head.getEmployeeId());
        return new DepartmentResponse(req.name().trim(), head.getName());
    }

    public DepartmentResponse update(Integer id, DepartmentRequest req) {
        checkInput(req);
        if (!repo.existsById(id)) throw error(HttpStatus.NOT_FOUND, "Department not found: " + id);
        Physician head = findHead(req.headName());
        writeRepo.update(id, req.name().trim(), head.getEmployeeId());
        return new DepartmentResponse(req.name().trim(), head.getName());
    }

    // ---------- helper methods ----------

    private void checkInput(DepartmentRequest req) {
        if (req.name() == null || req.name().isBlank() || req.name().trim().length() > 30)
            throw error(HttpStatus.BAD_REQUEST, "name is required (max 30 characters)");
        if (req.headName() == null || req.headName().isBlank())
            throw error(HttpStatus.BAD_REQUEST, "headName is required");
    }

    // finds the physician by name, so the user never needs an ID
    private Physician findHead(String headName) {
        List<Physician> found = physicianRepo.findByName(headName.trim());
        if (found.isEmpty()) throw error(HttpStatus.NOT_FOUND, "Physician not found: " + headName);
        if (found.size() > 1) throw error(HttpStatus.CONFLICT, "More than one physician has this name: " + headName);
        return found.get(0);
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
