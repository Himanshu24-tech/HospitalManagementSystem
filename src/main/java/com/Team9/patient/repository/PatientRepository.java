package com.Team9.patient.repository;

import com.Team9.patient.dto.PatientSummary;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PatientRepository {
    private final JdbcTemplate db;

    public PatientRepository(JdbcTemplate db) {
        this.db = db;
    }

    public long count() {
        return db.queryForObject("SELECT COUNT(*) FROM Patient", Long.class);
    }

    public List<PatientSummary> list(int limit, long offset) {
        return db.query("""
            SELECT Name, Address FROM Patient
            ORDER BY SSN LIMIT ? OFFSET ?
            """, (row, index) -> new PatientSummary(row.getString("Name"), row.getString("Address")),
                limit, offset);
    }
}