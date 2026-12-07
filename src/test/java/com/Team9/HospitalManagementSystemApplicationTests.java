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
            "/api/procedures/master, 3, Ultrasound, cost",
            "/api/nurses/master, 3, Carla Espinosa, registered",
            "/api/patients/master, 3, Alex Morgan, address"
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
        api.perform(get("/api/procedures").param("keyword", "ECG"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("ECG"));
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
