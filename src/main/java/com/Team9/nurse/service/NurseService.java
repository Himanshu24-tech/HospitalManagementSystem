package com.Team9.nurse.service;

import com.Team9.nurse.entity.Nurse;
import com.Team9.nurse.repository.*;
import com.Team9.nurse.dto.NurseDtos.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional
public class NurseService {

    private final NurseRepository repo;
    private final NurseAppointmentRepository appointments;
    private final NurseOnCallRepository onCall;
    private final NurseUndergoesRepository undergoes;

    public NurseService(NurseRepository repo,
                        NurseAppointmentRepository appointments,
                        NurseOnCallRepository onCall,
                        NurseUndergoesRepository undergoes) {
        this.repo = repo;
        this.appointments = appointments;
        this.onCall = onCall;
        this.undergoes = undergoes;
    }

    // Get All, Search and Pagination
    public Page<NurseResponse> list(String keyword,
                                    int page, int size) {

        if (page < 1 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page or size");
        }

        Pageable p = PageRequest.of(
                page - 1, size, Sort.by("employeeId"));

        if (keyword.isBlank()) {
            return repo.findByActiveTrue(p)
                    .map(NurseResponse::from);
        }

        return repo.findByActiveTrueAndNameContainingIgnoreCase(
                keyword.trim(), p).map(NurseResponse::from);
    }

    // Find Nurse
    private Nurse find(Integer id) {
        return repo.findByEmployeeIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Nurse not found"));
    }

    // Get Nurse
    public NurseResponse get(Integer id) {
        return NurseResponse.from(find(id));
    }

    // Add Nurse
    public NurseResponse add(CreateRequest data) {
        int id;

        do {
            id = ThreadLocalRandom.current()
                    .nextInt(100000, 1000000000);
        } while (repo.existsById(id));

        Nurse n = new Nurse(id, data.name(),
                data.position(), data.registered(), data.ssn());

        return NurseResponse.from(repo.save(n));
    }

    // Update Nurse
    public NurseResponse update(Integer id, UpdateRequest data) {
        Nurse n = find(id);

        n.setName(data.name());
        n.setPosition(data.position());
        n.setRegistered(data.registered());

        return NurseResponse.from(repo.save(n));
    }

    // View Associated Tables
    public Associations associations(Integer id) {
        find(id);

        return new Associations(

                appointments.findByPrepNurse(id).stream()
                        .map(a -> new AppointmentResponse(
                                a.getStarto(), a.getEndo(),
                                a.getExaminationRoom())).toList(),

                onCall.findByNurse(id).stream()
                        .map(o -> new OnCallResponse(
                                o.getBlockFloor(), o.getBlockCode(),
                                o.getOnCallStart(), o.getOnCallEnd())).toList(),

                undergoes.findByAssistingNurse(id).stream()
                        .map(u -> new UndergoesResponse(
                                u.getDateUndergoes())).toList()
        );
    }


}