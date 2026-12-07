package com.Team9.nurse.repository;

import com.Team9.nurse.entity.NurseAppointment;
import org.springframework.data.repository.Repository;
import java.util.List;

public interface NurseAppointmentRepository
        extends Repository<NurseAppointment, Integer> {

    List<NurseAppointment> findByPrepNurse(Integer id);
}