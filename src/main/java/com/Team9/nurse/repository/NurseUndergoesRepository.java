package com.Team9.nurse.repository;

import com.Team9.nurse.entity.NurseUndergoes;
import org.springframework.data.repository.Repository;
import java.util.List;

public interface NurseUndergoesRepository
        extends Repository<NurseUndergoes, NurseUndergoes.Key> {

    List<NurseUndergoes> findByAssistingNurse(Integer id);
}