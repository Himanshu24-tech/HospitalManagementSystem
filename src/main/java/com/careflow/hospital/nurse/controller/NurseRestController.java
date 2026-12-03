package com.careflow.hospital.nurse.controller;

import com.careflow.hospital.nurse.service.NurseService;
import com.careflow.hospital.nurse.dto.NurseDtos.*;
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

    @GetMapping
    public PageResponse list(@RequestParam(name = "keyword", defaultValue = "") String keyword,
                             @RequestParam(name = "page", defaultValue = "0") int page,
                             @RequestParam(name = "size", defaultValue = "10") int size) {
        return service.list(keyword, page, size);
    }

    @GetMapping("/{id}")
    public NurseResponse get(@PathVariable("id") Integer id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NurseResponse add(@Valid @RequestBody CreateRequest data) {
        return service.add(data);
    }

    @PutMapping("/{id}")
    public NurseResponse update(@PathVariable("id") Integer id,
                                @Valid @RequestBody UpdateRequest data) {
        return service.update(id, data);
    }

    @GetMapping("/{id}/associations")
    public Associations view(@PathVariable("id") Integer id) {
        return service.associations(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Integer id) {
        service.softDelete(id);
    }

    @GetMapping("/deleted")
    public PageResponse deleted(@RequestParam(name = "page", defaultValue = "0") int page,
                                @RequestParam(name = "size", defaultValue = "10") int size) {
        return service.deleted(page, size);
    }

    @PatchMapping("/{id}/restore")
    public NurseResponse restore(@PathVariable("id") Integer id) {
        return service.restore(id);
    }
}
