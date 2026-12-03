package com.careflow.hospital.nurse.service;

import com.careflow.hospital.nurse.entity.Nurse;
import com.careflow.hospital.nurse.repository.*;
import com.careflow.hospital.nurse.dto.NurseDtos.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional
public class NurseService {
    private final NurseRepository repo;
    private final NurseAppointmentRepository appointments;
    private final NurseOnCallRepository duties;
    private final NurseUndergoesRepository procedures;

    public NurseService(NurseRepository repo, NurseAppointmentRepository appointments,
                        NurseOnCallRepository duties, NurseUndergoesRepository procedures) {
        this.repo = repo;
        this.appointments = appointments;
        this.duties = duties;
        this.procedures = procedures;
    }

    // Same pagination logic for active and deleted records.
    private Pageable pagination(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid page or size");
        }
        return PageRequest.of(page, size, Sort.by("employeeId"));
    }

    public PageResponse list(String keyword, int page, int size) {
        Pageable p = pagination(page, size);
        String text = keyword == null ? "" : keyword.trim();
        if (text.isEmpty()) {
            return PageResponse.from(repo.findByActiveTrue(p));
        }
        return PageResponse.from(repo
                .findByActiveTrueAndNameContainingIgnoreCaseOrActiveTrueAndPositionContainingIgnoreCase(
                        text, text, p));
    }

    private Nurse find(Integer id) {
        return repo.findByEmployeeIdAndActiveTrue(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Nurse not found"));
    }

    public NurseResponse get(Integer id) {
        return NurseResponse.from(find(id));
    }

    // IDs are assigned internally because the original table has no AUTO_INCREMENT.
    private int newId() {
        int id;
        do {
            id = ThreadLocalRandom.current().nextInt(100000, 1000000000);
        } while (repo.existsById(id));
        return id;
    }

    public NurseResponse add(CreateRequest data) {
        Nurse nurse = new Nurse(newId(), data.name().trim(), data.position().trim(),
                data.registered(), data.ssn());
        try {
            repo.saveAndFlush(nurse);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insert conflict. Check data and retry.");
        }
        return NurseResponse.from(nurse);
    }

    public NurseResponse update(Integer id, UpdateRequest data) {
        Nurse nurse = find(id);
        nurse.setName(data.name().trim());
        nurse.setPosition(data.position().trim());
        nurse.setRegistered(data.registered());
        return NurseResponse.from(repo.save(nurse));
    }

    // View: three simple repository calls, no Stream API or manual mapping.
    public Associations associations(Integer id) {
        return new Associations(get(id), appointments.findByPrepNurse(id),
                duties.findByNurse(id), procedures.findByAssistingNurse(id));
    }

    public void softDelete(Integer id) {
        Nurse nurse = find(id);
        nurse.setActive(false);
        repo.save(nurse);
    }

    public PageResponse deleted(int page, int size) {
        return PageResponse.from(repo.findByActiveFalse(pagination(page, size)));
    }

    public NurseResponse restore(Integer id) {
        Nurse nurse = repo.findByEmployeeIdAndActiveFalse(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Deleted nurse not found"));
        nurse.setActive(true);
        return NurseResponse.from(repo.save(nurse));
    }
}
