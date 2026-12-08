package com.Team9;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class HospitalManagementSystemApplicationTests {
    private static final String URL = "/api/physicians";
    @Autowired MockMvc api;

    @ParameterizedTest
    @CsvSource({
            "/api/departments, 3, General Medicine, headName",
            "/api/physicians/master, 9, John Dorian, position",
            "/api/procedures/master, 7, Reverse Rhinopodoplasty, cost",
            "/api/nurses/master, 3, Carla Espinosa, registered",
            "/api/patients/master, 5, John Smith, address"
    })
    void workspaceReturnsItsMasterRows(String path, int count, String firstName, String field) throws Exception {
        api.perform(get(path)).andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(count))
                .andExpect(jsonPath("$[*].id").isEmpty())
                .andExpect(jsonPath("$[*].employeeId").isEmpty())
                .andExpect(jsonPath("$[*].code").isEmpty())
                .andExpect(jsonPath("$[0].name").value(firstName))
                .andExpect(jsonPath("$[0]." + field).exists());
    }

    @Test
    @Transactional
    void createsAndUpdatesADepartmentInTheMasterList() throws Exception {
        api.perform(post("/api/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Cardiology","headName":"John Dorian"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Cardiology"))
                .andExpect(jsonPath("$.headName").value("John Dorian"));

        // The demo starts with department IDs 1 through 3.
        api.perform(put("/api/departments/4").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Pediatrics","headName":"Elliot Reid"}
                                """))
                .andExpect(status().isOk());

        api.perform(get("/api/departments")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[3].name").value("Pediatrics"))
                .andExpect(jsonPath("$[3].headName").value("Elliot Reid"));
    }

    @Test
    void readsFiveThenFourFromTheSameEndpoint() throws Exception {
        api.perform(get(URL)).andExpect(status().isOk())
                .andExpect(jsonPath("$.physicians.length()").value(5))
                .andExpect(jsonPath("$.physicians[0].name").value("John Dorian"))
                .andExpect(jsonPath("$.physicians[0].employeeId").doesNotExist())
                .andExpect(jsonPath("$.physicians[0].ssn").doesNotExist())
                .andExpect(jsonPath("$.totalRecords").value(9))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.hasNext").value(true));
        api.perform(get(URL).param("page", "2")).andExpect(status().isOk())
                .andExpect(jsonPath("$.physicians.length()").value(4))
                .andExpect(jsonPath("$.physicians[0].name").value("Todd Quinlan"))
                .andExpect(jsonPath("$.hasNext").value(false));
    }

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
    void nurseAssociationsStillUseTheSharedUndergoesMapping() throws Exception {
        api.perform(get("/api/nurses/102/associations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assistedProcedures.length()").value(1))
                .andExpect(jsonPath("$.assistedProcedures[0].procedureCode").value(1));
    }

    @Test
    @Transactional
    void createsAndUpdatesAProcedure() throws Exception {
        api.perform(post("/api/procedures").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":8,"name":"ECG","cost":450}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true));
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

    @Test
    void enforcesPaginationAndReadOnlyRoute() throws Exception {
        api.perform(get(URL).param("page", "0")).andExpect(status().isBadRequest());
        api.perform(get(URL).param("page", "abc")).andExpect(status().isBadRequest());
        api.perform(get(URL).param("page", "3")).andExpect(jsonPath("$.physicians").isEmpty());
        api.perform(post(URL)).andExpect(status().isMethodNotAllowed());
        api.perform(put(URL)).andExpect(status().isMethodNotAllowed());
        api.perform(delete(URL)).andExpect(status().isMethodNotAllowed());
        api.perform(get(URL + "/1")).andExpect(status().isNotFound());
    }
}
