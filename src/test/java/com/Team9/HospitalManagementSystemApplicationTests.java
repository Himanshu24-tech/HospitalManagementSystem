package com.Team9;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class HospitalManagementSystemApplicationTests {
    private static final String URL = "/api/physicians";
    @Autowired MockMvc api;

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
