package com.Team9.nurse.controller;

import com.Team9.nurse.service.NurseService;
import com.Team9.nurse.dto.NurseDtos.*;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/nurses")
public class NurseRestController {

    private final NurseService service;

    public NurseRestController(NurseService service) {
        this.service = service;
    }

    // Get, Search and Pagination
    @GetMapping
    public Page<NurseResponse> list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "2") int size) {

        return service.list(keyword, page, size);
    }

    // Get Particular Nurse
    @GetMapping("/{id}")
    public NurseResponse get(@PathVariable Integer id) {
        return service.get(id);
    }

    // Add
    @PostMapping
    public NurseResponse add(@Valid @RequestBody CreateRequest data) {
        return service.add(data);
    }

    // Update
    @PutMapping("/{id}")
    public NurseResponse update(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateRequest data) {

        return service.update(id, data);
    }

    // View
    @GetMapping("/{id}/associations")
    public Associations view(@PathVariable Integer id) {
        return service.associations(id);
    }

    // Soft Delete
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        service.softDelete(id);
    }
}