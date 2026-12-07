package com.Team9.patient.repository;

import com.Team9.patient.dto.PatientSummary;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class PatientRepository {
    private static final String LIST_SQL = "SELECT Name, Address FROM Patient ORDER BY SSN";
    private static final RowMapper<PatientSummary> SUMMARY = (row, index) ->
            new PatientSummary(row.getString("Name"), row.getString("Address"));

    private final JdbcTemplate db;

    public PatientRepository(JdbcTemplate db) {
        this.db = db;
    }

    public long count() {
        return db.queryForObject("SELECT COUNT(*) FROM Patient", Long.class);
    }

    public List<PatientSummary> listAll() {
        return db.query(LIST_SQL, SUMMARY);
    }

    public List<PatientSummary> list(int limit, long offset) {
        return db.query(LIST_SQL + " LIMIT ? OFFSET ?", SUMMARY, limit, offset);
    }
}
