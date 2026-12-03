package com.Team9.physician.repository;

import com.Team9.physician.dto.PhysicianSummary;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PhysicianRepository {
    private final JdbcTemplate db;

    public PhysicianRepository(JdbcTemplate db) {
        this.db = db;
    }

    public long count() {
        return db.queryForObject("SELECT COUNT(*) FROM Physician", Long.class);
    }

    public List<PhysicianSummary> list(int limit, long offset) {
        return db.query("""
                SELECT Name, Position FROM Physician
                ORDER BY EmployeeID LIMIT ? OFFSET ?
                """, (row, index) -> new PhysicianSummary(row.getString("Name"), row.getString("Position")),
                limit, offset);
    }
}
