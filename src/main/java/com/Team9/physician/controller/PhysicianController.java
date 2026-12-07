package com.Team9.physician.controller;

import com.Team9.physician.dto.PhysicianPage;
import com.Team9.physician.dto.PhysicianSummary;
import java.util.List;
import com.Team9.physician.service.PhysicianService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PhysicianController {
    private final PhysicianService physicians;

    public PhysicianController(PhysicianService physicians) {
        this.physicians = physicians;
    }

    // Himanshu's workspace displays all physician records in one JSON response.
    @GetMapping("/api/physicians/master")
    public List<PhysicianSummary> masterTable() {
        return physicians.listAll();
    }

    @GetMapping("/api/physicians")
    public PhysicianPage list(@RequestParam(name = "page", defaultValue = "1") int page) {
        if (page < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page numbers start at 1.");
        }
        return physicians.list(page);
    }
}
