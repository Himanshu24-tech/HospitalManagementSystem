package com.Team9.nurse.repository;

import com.Team9.nurse.entity.NurseOnCall;
import org.springframework.data.repository.Repository;
import java.util.List;

public interface NurseOnCallRepository
        extends Repository<NurseOnCall, NurseOnCall.Key> {

    List<NurseOnCall> findByNurse(Integer id);
}