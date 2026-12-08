package com.Team9.procedure.repository;

import com.Team9.procedure.dto.ProcedureHistory;
import com.Team9.procedure.entity.Undergoes;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface UndergoesRepository extends Repository<Undergoes, Undergoes.Key> {

    // Purva: include procedures without an assisting nurse. Only show the patient's own room.
    @Query(value = """
            SELECT pt.Name AS patientName, u.DateUndergoes AS dateUndergoes,
                   ph.Name AS physicianName, n.Name AS assistingNurseName, s.Room AS roomNumber
            FROM Undergoes u
            JOIN Patient pt ON pt.SSN = u.Patient
            JOIN Physician ph ON ph.EmployeeID = u.Physician
            LEFT JOIN Nurse n ON n.EmployeeID = u.AssistingNurse
            LEFT JOIN Stay s ON s.StayID = u.Stay AND s.Patient = u.Patient
            WHERE u.Procedures = :code
            ORDER BY u.DateUndergoes DESC, u.Stay, u.Patient
            """, nativeQuery = true)
    List<ProcedureHistory> findHistory(@Param("code") Integer code);
}
