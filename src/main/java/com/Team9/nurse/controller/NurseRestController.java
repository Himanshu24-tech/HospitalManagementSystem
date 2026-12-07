package com.Team9.nurse.controller;

import com.Team9.nurse.service.NurseService;
import com.Team9.nurse.dto.NurseDtos.*;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/nurses")
public class NurseRestController {

    private final NurseService service;

    public NurseRestController(NurseService service) {
        this.service = service;
    }

    // Harshada's workspace displays the active Nurse master records.
    @GetMapping("/master")
    public List<NurseSummary> masterTable() {
        return service.listAll();
    }

    // Get Records, Search and Pagination
    @GetMapping
    public PageResponse list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size) {

        return service.list(keyword, page, size);
    }

    // Get Particular Nurse
    @GetMapping("/{id}")
    public NurseResponse get(@PathVariable Integer id) {

        return service.get(id);
    }

    // Add Nurse
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NurseResponse add(
            @Valid @RequestBody CreateRequest data) {

        return service.add(data);
    }

    // Update Nurse
    @PutMapping("/{id}")
    public NurseResponse update(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateRequest data) {

        return service.update(id, data);
    }

    // View Associated Records
    @GetMapping("/{id}/associations")
    public Associations view(@PathVariable Integer id) {

        return service.associations(id);
    }

    // Soft Delete
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {

        service.softDelete(id);
    }

    // Get Deleted Records
    @GetMapping("/deleted")
    public PageResponse deleted(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size) {

        return service.deleted(page, size);
    }

    // Restore Nurse
    @PatchMapping("/{id}/restore")
    public NurseResponse restore(@PathVariable Integer id) {

        return service.restore(id);
    }
}
