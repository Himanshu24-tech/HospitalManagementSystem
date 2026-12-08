package com.Team9.nurse.repository;

import com.Team9.nurse.entity.NurseAppointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NurseAppointmentRepository
        extends JpaRepository<NurseAppointment, Integer> {

    List<NurseAppointment> findByPrepNurse(Integer id);
}