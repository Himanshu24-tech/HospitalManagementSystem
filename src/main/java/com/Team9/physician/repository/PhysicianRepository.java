package com.Team9.physician.repository;

import com.Team9.physician.dto.PhysicianDetails;
import com.Team9.physician.dto.PhysicianSummary;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository("physicianModuleRepository")
public class PhysicianRepository {
    private static final String SUMMARY_COLUMNS = """
            SELECT EmployeeID AS employee_id, Name AS physician_name, Position AS physician_position
            FROM Physician
            """;

    private final JdbcTemplate db;

    public PhysicianRepository(JdbcTemplate db) {
        this.db = db;
    }

    public long count(String search) {
        if (search.isBlank()) {
            Long count = db.queryForObject("SELECT COUNT(*) FROM Physician", Long.class);
            return count == null ? 0 : count;
        }
        Long count = db.queryForObject("""
                SELECT COUNT(*) FROM Physician
                WHERE LOWER(Name) LIKE ? OR LOWER(Position) LIKE ?
                """, Long.class, pattern(search), pattern(search));
        return count == null ? 0 : count;
    }

    public List<PhysicianSummary> list(String search, int limit, long offset) {
        String query = SUMMARY_COLUMNS;
        if (!search.isBlank()) {
            query += " WHERE LOWER(Name) LIKE ? OR LOWER(Position) LIKE ?";
        }
        query += " ORDER BY EmployeeID LIMIT ? OFFSET ?";

        if (search.isBlank()) {
            return db.query(query, this::mapSummary, limit, offset);
        }
        return db.query(query, this::mapSummary, pattern(search), pattern(search), limit, offset);
    }

    public Optional<PhysicianSummary> findSummary(int employeeId) {
        List<PhysicianSummary> matches = db.query(
                SUMMARY_COLUMNS + " WHERE EmployeeID = ?", this::mapSummary, employeeId);
        return matches.stream().findFirst();
    }

    public List<PhysicianDetails.DepartmentAffiliation> findDepartmentAffiliations(int employeeId) {
        return db.query("""
                SELECT d.DepartmentID AS department_id, d.Name AS department_name,
                       a.PrimaryAffiliation AS primary_affiliation
                FROM Affiliated_With a
                JOIN Department d ON d.DepartmentID = a.Department
                WHERE a.Physician = ?
                ORDER BY d.DepartmentID
                """, (row, index) -> new PhysicianDetails.DepartmentAffiliation(
                        row.getInt("department_id"), row.getString("department_name"),
                        row.getBoolean("primary_affiliation")), employeeId);
    }

    public List<PhysicianDetails.DepartmentSummary> findHeadedDepartments(int employeeId) {
        return db.query("""
                SELECT DepartmentID AS department_id, Name AS department_name
                FROM Department
                WHERE Head = ?
                ORDER BY DepartmentID
                """, (row, index) -> new PhysicianDetails.DepartmentSummary(
                        row.getInt("department_id"), row.getString("department_name")), employeeId);
    }

    public List<PhysicianDetails.TrainedProcedure> findTrainedProcedures(int employeeId) {
        return db.query("""
                SELECT p.Code AS procedure_code, p.Name AS procedure_name,
                       t.CertificationDate AS certification_date,
                       t.CertificationExpires AS certification_expires
                FROM Trained_In t
                JOIN Procedures p ON p.Code = t.Treatment
                WHERE t.Physician = ?
                ORDER BY p.Code
                """, (row, index) -> new PhysicianDetails.TrainedProcedure(
                        row.getInt("procedure_code"), row.getString("procedure_name"),
                        row.getTimestamp("certification_date").toLocalDateTime(),
                        row.getTimestamp("certification_expires").toLocalDateTime()), employeeId);
    }

    public List<PhysicianDetails.AppointmentSummary> findAppointments(int employeeId) {
        return db.query("""
                SELECT a.AppointmentID AS appointment_id, p.Name AS patient_name,
                       n.Name AS prep_nurse_name, a.Starto AS start_at, a.Endo AS end_at,
                       a.ExaminationRoom AS examination_room
                FROM Appointment a
                JOIN Patient p ON p.SSN = a.Patient
                LEFT JOIN Nurse n ON n.EmployeeID = a.PrepNurse
                WHERE a.Physician = ?
                ORDER BY a.Starto, a.AppointmentID
                """, (row, index) -> new PhysicianDetails.AppointmentSummary(
                        row.getInt("appointment_id"), row.getString("patient_name"),
                        row.getString("prep_nurse_name"), row.getTimestamp("start_at").toLocalDateTime(),
                        row.getTimestamp("end_at").toLocalDateTime(), row.getString("examination_room")),
                employeeId);
    }

    public List<PhysicianDetails.PatientSummary> findPrimaryCarePatients(int employeeId) {
        return db.query("""
                SELECT Name AS patient_name
                FROM Patient
                WHERE PCP = ?
                ORDER BY Name
                """, (row, index) -> new PhysicianDetails.PatientSummary(row.getString("patient_name")),
                employeeId);
    }

    public List<PhysicianDetails.PrescriptionSummary> findPrescriptions(int employeeId) {
        return db.query("""
                SELECT p.Name AS patient_name, m.Name AS medication_name,
                       pr.`Date` AS prescribed_at, pr.Dose AS dose,
                       pr.`Appointment` AS appointment_id
                FROM Prescribes pr
                JOIN Patient p ON p.SSN = pr.Patient
                JOIN Medication m ON m.Code = pr.Medication
                WHERE pr.Physician = ?
                ORDER BY pr.`Date`, p.Name
                """, (row, index) -> new PhysicianDetails.PrescriptionSummary(
                        row.getString("patient_name"), row.getString("medication_name"),
                        row.getTimestamp("prescribed_at").toLocalDateTime(), row.getString("dose"),
                        (Integer) row.getObject("appointment_id")), employeeId);
    }

    public List<PhysicianDetails.UndergoesSummary> findProceduresPerformed(int employeeId) {
        return db.query("""
                SELECT p.Name AS patient_name, pr.Name AS procedure_name,
                       u.Stay AS stay_id, u.DateUndergoes AS date_undergoes,
                       n.Name AS assisting_nurse_name
                FROM Undergoes u
                JOIN Patient p ON p.SSN = u.Patient
                JOIN Procedures pr ON pr.Code = u.Procedures
                LEFT JOIN Nurse n ON n.EmployeeID = u.AssistingNurse
                WHERE u.Physician = ?
                ORDER BY u.DateUndergoes, pr.Code
                """, (row, index) -> new PhysicianDetails.UndergoesSummary(
                        row.getString("patient_name"), row.getString("procedure_name"),
                        row.getInt("stay_id"), row.getTimestamp("date_undergoes").toLocalDateTime(),
                        row.getString("assisting_nurse_name")), employeeId);
    }
public int insert(int employeeId, String name, String position, int ssn) {
    return db.update("""
            INSERT INTO Physician (EmployeeID, Name, Position, SSN, is_deleted)
            VALUES (?, ?, ?, ?, 0)
            """, employeeId, name, position, ssn);
}
    public int update(int employeeId, String name, String position, int ssn) {
        return db.update("""
                UPDATE Physician
                SET Name = ?, Position = ?, SSN = ?
                WHERE EmployeeID = ?
                """, name, position, ssn, employeeId);
    }

    public boolean exists(int employeeId) {
        Integer count = db.queryForObject(
                "SELECT COUNT(*) FROM Physician WHERE EmployeeID = ?", Integer.class, employeeId);
        return count != null && count > 0;
    }

    private PhysicianSummary mapSummary(java.sql.ResultSet row, int index) throws java.sql.SQLException {
        return new PhysicianSummary(row.getInt("employee_id"), row.getString("physician_name"),
                row.getString("physician_position"));
    }

    private String pattern(String search) {
        return "%" + search.trim().toLowerCase(java.util.Locale.ROOT) + "%";
    }
}
