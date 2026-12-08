package com.Team9.procedure.repository;

import com.Team9.procedure.dto.TrainedPhysician;
import com.Team9.procedure.entity.TrainedIn;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface TrainedInRepository extends Repository<TrainedIn, TrainedIn.Key> {

    // Purva: Treatment references Procedures.Code in the hospital schema.
    @Query(value = """
            SELECT p.Name AS physicianName, t.CertificationDate AS certificationDate,
                   t.CertificationExpires AS certificationExpires
            FROM Trained_In t
            JOIN Physician p ON p.EmployeeID = t.Physician
            WHERE t.Treatment = :code
            ORDER BY p.EmployeeID
            """, nativeQuery = true)
    List<TrainedPhysician> findTrainedPhysicians(@Param("code") Integer code);
}
