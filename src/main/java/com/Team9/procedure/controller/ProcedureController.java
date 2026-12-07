package com.Team9.procedure.controller;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProcedureController {
    private final JdbcTemplate db;

    public ProcedureController(JdbcTemplate db) {
        this.db = db;
    }

    // Purva's workspace reads Name and Cost from the Procedures master.
    @GetMapping("/api/procedures")
    public List<ProcedureSummary> masterTable() {
        return db.query("SELECT Name, Cost FROM Procedures ORDER BY Code",
                (row, index) -> new ProcedureSummary(row.getString("Name"),
                        row.getBigDecimal("Cost")));
    }

    public record ProcedureSummary(String name, BigDecimal cost) {}
}
