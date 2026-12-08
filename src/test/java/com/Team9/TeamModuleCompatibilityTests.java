package com.Team9;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Transactional
class TeamModuleCompatibilityTests {
    @Autowired MockMvc api;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate db;

    @Test
    void nurseCreationUpdatePagingAndAllAssociationsKeepTheirResponseShape() throws Exception {
        api.perform(get("/api/nurses").param("page", "2").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].employeeId").value(103));
        String created = api.perform(post("/api/nurses").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Test Nurse","position":"Staff Nurse","registered":true,"ssn":900001990}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Nurse"))
                .andReturn().getResponse().getContentAsString();
        int id = json.readTree(created).get("employeeId").asInt();
        api.perform(put("/api/nurses/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Updated Nurse","position":"Head Nurse","registered":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value("Head Nurse"));
        api.perform(get("/api/nurses").param("keyword", "Updated"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].employeeId").value(id));
        db.update("""
                INSERT INTO On_Call VALUES
                (102, 1, 1, '2008-05-01 08:00:00', '2008-05-01 20:00:00')
                """);
        api.perform(get("/api/nurses/102/associations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appointments.length()").value(2))
                .andExpect(jsonPath("$.onCall.length()").value(1))
                .andExpect(jsonPath("$.undergoes.length()").value(1))
                .andExpect(jsonPath("$.undergoes[0].dateUndergoes").value("2008-05-07T00:00:00"))
                .andExpect(jsonPath("$.undergoes[0].patient").doesNotExist());
        api.perform(get("/api/nurses/999/associations")).andExpect(status().isNotFound());
    }

    @Test
    void departmentsCanStillBeCreatedUpdatedAndListedWithTheirHeadNames() throws Exception {
        api.perform(post("/api/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Cardiology","headName":"John Dorian"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.headName").value("John Dorian"));
        api.perform(put("/api/departments/4").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Pediatrics","headName":"Elliot Reid"}
                                """))
                .andExpect(status().isOk());
        api.perform(get("/api/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[3].name").value("Pediatrics"))
                .andExpect(jsonPath("$[3].headName").value("Elliot Reid"));
    }

    @Test
    void patientsKeepTheirMasterAndPaginationResponses() throws Exception {
        api.perform(get("/api/patients/master"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].name").value("John Smith"))
                .andExpect(jsonPath("$[0].address").value("42 Foobar Lane"));
        api.perform(get("/api/patients").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patients.length()").value(4))
                .andExpect(jsonPath("$.totalRecords").value(4));
        api.perform(get("/api/patients").param("page", "2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.patients").isEmpty());
    }
}
