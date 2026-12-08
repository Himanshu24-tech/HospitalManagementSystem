package com.Team9.nurse.controller;

import com.Team9.nurse.service.NurseService;
import com.Team9.nurse.dto.NurseDtos.*;

import jakarta.validation.Valid;
import java.util.List;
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
    public List<NurseResponse> list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        return service.list(keyword, page, size).getContent();
    }

    // Get Particular Nurse
    @GetMapping("/{id}")
    public NurseResponse get(@PathVariable Integer id) {
        return service.get(id);
    }

    // Add Nurse
    @PostMapping
    public NurseResponse add(@Valid @RequestBody CreateRequest data) {
        return service.add(data);
    }

    // Update Nurse
    @PutMapping("/{id}")
    public NurseResponse update(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateRequest data) {

        return service.update(id, data);
    }

    // View Associated Appointment Records
    @GetMapping("/{id}/associations")
    public Associations view(@PathVariable Integer id) {
        return service.associations(id);
    }




}
