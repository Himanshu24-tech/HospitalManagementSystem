package com.Team9.nurse.service;

import com.Team9.nurse.entity.Nurse;
import com.Team9.nurse.repository.*;
import com.Team9.nurse.dto.NurseDtos.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional
public class NurseService {

    private final NurseRepository repo;
    private final NurseAppointmentRepository appointments;
    private final NurseOnCallRepository duties;
    private final NurseUndergoesRepository procedures;

    public NurseService(
            NurseRepository repo,
            NurseAppointmentRepository appointments,
            NurseOnCallRepository duties,
            NurseUndergoesRepository procedures) {

        this.repo = repo;
        this.appointments = appointments;
        this.duties = duties;
        this.procedures = procedures;
    }

    // Pagination
    private Pageable pagination(int page, int size) {

        if (page < 1 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page or size");
        }

        return PageRequest.of(page - 1, size,
                Sort.by("employeeId"));
    }

    @Transactional(readOnly = true)
    public List<NurseSummary> listAll() {
        return repo.findByActiveTrueOrderByEmployeeIdAsc();
    }

    // Get Records and Search
    public PageResponse list(String keyword, int page, int size) {

        Pageable p = pagination(page, size);

        if (keyword == null || keyword.isBlank()) {
            return PageResponse.from(repo.findByActiveTrue(p));
        }

        keyword = keyword.trim();

        return PageResponse.from(repo
                .findByActiveTrueAndNameContainingIgnoreCaseOrActiveTrueAndPositionContainingIgnoreCase(
                        keyword, keyword, p));
    }

    // Find Nurse
    private Nurse find(Integer id) {

        return repo.findByEmployeeIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Nurse not found"));
    }

    // Get Particular Nurse
    public NurseResponse get(Integer id) {

        return NurseResponse.from(find(id));
    }

    // Generate EmployeeID
    private int newId() {

        int id;

        do {
            id = ThreadLocalRandom.current()
                    .nextInt(100000, 1000000000);
        } while (repo.existsById(id));

        return id;
    }

    // Add Nurse
    public NurseResponse add(CreateRequest data) {

        Nurse n = new Nurse(
                newId(),
                data.name().trim(),
                data.position().trim(),
                data.registered(),
                data.ssn()
        );

        try {
            repo.saveAndFlush(n);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Insert conflict. Check data and retry.");
        }

        return NurseResponse.from(n);
    }

    // Update Nurse
    public NurseResponse update(Integer id, UpdateRequest data) {

        Nurse n = find(id);

        n.setName(data.name().trim());
        n.setPosition(data.position().trim());
        n.setRegistered(data.registered());

        return NurseResponse.from(repo.save(n));
    }

    // View Associated Tables
    public Associations associations(Integer id) {

        return new Associations(
                get(id),
                appointments.findByPrepNurse(id),
                duties.findByNurse(id),
                procedures.findByAssistingNurse(id)
        );
    }

    // Soft Delete
    public void softDelete(Integer id) {

        Nurse n = find(id);

        n.setActive(false);

        repo.save(n);
    }

    // Get Deleted Records
    public PageResponse deleted(int page, int size) {

        return PageResponse.from(
                repo.findByActiveFalse(pagination(page, size)));
    }

    // Restore Nurse
    public NurseResponse restore(Integer id) {

        Nurse n = repo.findByEmployeeIdAndActiveFalse(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Deleted nurse not found"));

        n.setActive(true);

        return NurseResponse.from(repo.save(n));
    }
}