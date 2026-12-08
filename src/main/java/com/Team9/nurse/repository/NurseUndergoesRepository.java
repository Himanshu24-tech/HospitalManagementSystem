package com.Team9.nurse.repository;

import com.Team9.procedure.entity.Undergoes;
import org.springframework.data.repository.Repository;
import java.util.List;

public interface NurseUndergoesRepository
        extends Repository<Undergoes, Undergoes.Key> {

    List<Undergoes> findByAssistingNurse(Integer id);
}