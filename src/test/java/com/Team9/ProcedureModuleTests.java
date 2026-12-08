package com.Team9;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class ProcedureModuleTests {
    @Autowired MockMvc api;

    @Test
    void proceduresRemainSearchableAndPaginated() throws Exception {
        api.perform(get("/api/procedures"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.totalElements").value(7))
                .andExpect(jsonPath("$.totalPages").value(2));
        api.perform(get("/api/procedures").param("page", "1"))
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].code").value(6));
        api.perform(get("/api/procedures").param("keyword", "  RHINO  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Reverse Rhinopodoplasty"));
    }

    @Test
    void returnsOnlyTrainingForTheSelectedProcedure() throws Exception {
        api.perform(get("/api/procedures/1/physicians"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].physicianName").value("Christopher Turk"))
                .andExpect(jsonPath("$[1].physicianName").value("John Wen"))
                .andExpect(jsonPath("$[0].certificationDate").value("2008-01-01T00:00:00"))
                .andExpect(jsonPath("$[0].certificationExpires").value("2008-12-31T00:00:00"));
        api.perform(get("/api/procedures/999/physicians")).andExpect(status().isNotFound());
    }

    @Test
    void showsTheSelectedProcedureHistoryAndKeepsOptionalNurses() throws Exception {
        api.perform(get("/api/procedures/1/undergoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].patientName").value("Dennis Doe"))
                .andExpect(jsonPath("$[0].physicianName").value("Christopher Turk"))
                .andExpect(jsonPath("$[0].assistingNurseName").value("Laverne Roberts"))
                .andExpect(jsonPath("$[0].roomNumber").value(112))
                .andExpect(jsonPath("$[0].dateUndergoes").value("2008-05-07T00:00:00"))
                .andExpect(jsonPath("$[0].patient").doesNotExist());
        api.perform(get("/api/procedures/5/undergoes"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].assistingNurseName").isEmpty());
        api.perform(get("/api/procedures/7/undergoes"))
                .andExpect(jsonPath("$[0].patientName").value("John Smith"))
                .andExpect(jsonPath("$[0].roomNumber").isEmpty());
        api.perform(get("/api/procedures/3/undergoes"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        api.perform(get("/api/procedures/999/undergoes")).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void createsAndUpdatesAProcedure() throws Exception {
        api.perform(post("/api/procedures").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":8,"name":"ECG","cost":450,"active":false,"deleted":true}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(8))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.deleted").value(false))
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.new").doesNotExist());
        api.perform(get("/api/procedures/8/physicians"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        api.perform(put("/api/procedures/8").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":8,"name":"Resting ECG","cost":500}
                                """))
                .andExpect(status().isOk());
        api.perform(get("/api/procedures/8"))
                .andExpect(jsonPath("$.name").value("Resting ECG"))
                .andExpect(jsonPath("$.cost").value(500.0));
    }

    @Test
    void rejectsDuplicateProcedureCodesAndInvalidCosts() throws Exception {
        api.perform(post("/api/procedures").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":1,"name":"Duplicate","cost":200}
                                """))
                .andExpect(status().isConflict());
        api.perform(put("/api/procedures/1").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":1,"name":"Invalid","cost":-5}
                                """))
                .andExpect(status().isBadRequest());
        api.perform(get("/api/procedures/1"))
                .andExpect(jsonPath("$.name").value("Reverse Rhinopodoplasty"));
    }

}
