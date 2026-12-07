package com.Team9.physician.repository;

import com.Team9.physician.dto.PhysicianSummary;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class PhysicianRepository {
    private static final String LIST_SQL = "SELECT Name, Position FROM Physician ORDER BY EmployeeID";
    private static final RowMapper<PhysicianSummary> SUMMARY = (row, index) ->
            new PhysicianSummary(row.getString("Name"), row.getString("Position"));

    private final JdbcTemplate db;

    public PhysicianRepository(JdbcTemplate db) {
        this.db = db;
    }

    public long count() {
        return db.queryForObject("SELECT COUNT(*) FROM Physician", Long.class);
    }

    public List<PhysicianSummary> listAll() {
        return db.query(LIST_SQL, SUMMARY);
    }

    public List<PhysicianSummary> list(int limit, long offset) {
        return db.query(LIST_SQL + " LIMIT ? OFFSET ?", SUMMARY, limit, offset);
    }
}
