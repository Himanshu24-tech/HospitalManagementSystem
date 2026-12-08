package com.Team9.patient.repository;

import com.Team9.patient.dto.PatientDtos.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Read-only queries on tables that reference Patient (and the Physician lookup for PCP). */
@Repository
public class PatientAssociationRepository {

    private final JdbcTemplate db;

    public PatientAssociationRepository(JdbcTemplate db) {
        this.db = db;
    }

    public boolean physicianExists(Integer employeeId) {
        Long n = db.queryForObject("SELECT COUNT(*) FROM Physician WHERE EmployeeID = ?",
                Long.class, employeeId);
        return n != null && n > 0;
    }

    public Optional<String> physicianName(Integer employeeId) {
        return db.queryForList("SELECT Name FROM Physician WHERE EmployeeID = ?",
                String.class, employeeId).stream().findFirst();
    }

    public List<AppointmentInfo> appointments(Integer ssn) {
        return db.query("""
                SELECT a.AppointmentID, a.Starto, a.Endo, a.ExaminationRoom,
                       ph.Name AS PhysicianName, n.Name AS NurseName
                FROM Appointment a
                JOIN Physician ph ON ph.EmployeeID = a.Physician
                LEFT JOIN Nurse n ON n.EmployeeID = a.PrepNurse
                WHERE a.Patient = ?
                ORDER BY a.Starto
                """, (r, i) -> new AppointmentInfo(
                r.getInt("AppointmentID"), time(r, "Starto"), time(r, "Endo"),
                r.getString("ExaminationRoom"), r.getString("PhysicianName"),
                r.getString("NurseName")), ssn);
    }

    public List<PrescriptionInfo> prescriptions(Integer ssn) {
        return db.query("""
                SELECT m.Name AS Medication, m.Brand, pr.Dose, pr.`Date` AS PrescribedOn,
                       ph.Name AS PhysicianName, pr.Appointment
                FROM Prescribes pr
                JOIN Medication m ON m.Code = pr.Medication
                JOIN Physician ph ON ph.EmployeeID = pr.Physician
                WHERE pr.Patient = ?
                ORDER BY pr.`Date`
                """, (r, i) -> new PrescriptionInfo(
                r.getString("Medication"), r.getString("Brand"), r.getString("Dose"),
                time(r, "PrescribedOn"), r.getString("PhysicianName"),
                (Integer) r.getObject("Appointment")), ssn);
    }

    public List<StayInfo> stays(Integer ssn) {
        return db.query("""
                SELECT s.StayID, s.Room, r.RoomType, r.BlockFloor, r.BlockCode,
                       s.StayStart, s.StayEnd
                FROM Stay s
                JOIN Room r ON r.RoomNumber = s.Room
                WHERE s.Patient = ?
                ORDER BY s.StayStart
                """, (r, i) -> new StayInfo(
                r.getInt("StayID"), r.getInt("Room"), r.getString("RoomType"),
                r.getInt("BlockFloor"), r.getInt("BlockCode"),
                time(r, "StayStart"), time(r, "StayEnd")), ssn);
    }

    public List<ProcedureInfo> procedures(Integer ssn) {
        return db.query("""
                SELECT p.Name AS ProcedureName, p.Cost, u.Stay, u.DateUndergoes,
                       ph.Name AS PhysicianName, n.Name AS NurseName
                FROM Undergoes u
                JOIN Procedures p ON p.Code = u.Procedures
                JOIN Physician ph ON ph.EmployeeID = u.Physician
                LEFT JOIN Nurse n ON n.EmployeeID = u.AssistingNurse
                WHERE u.Patient = ?
                ORDER BY u.DateUndergoes
                """, (r, i) -> new ProcedureInfo(
                r.getString("ProcedureName"), r.getBigDecimal("Cost"), r.getInt("Stay"),
                time(r, "DateUndergoes"), r.getString("PhysicianName"),
                r.getString("NurseName")), ssn);
    }

    private static LocalDateTime time(ResultSet r, String column) throws SQLException {
        Timestamp t = r.getTimestamp(column);
        return t == null ? null : t.toLocalDateTime();
    }
}