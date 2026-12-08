package com.Team9;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class HospitalManagementSystemApplicationTests {
    private static final String API = "/api/physicians";

    @Autowired
    private MockMvc requests;

    @Test
    void returnsFivePerPageAndSearchesByNameOrPosition() throws Exception {
        requests.perform(get(API).param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.physicians.length()").value(5))
                .andExpect(jsonPath("$.physicians[0].employeeId").value(1))
                .andExpect(jsonPath("$.totalRecords").value(9))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.physicians[0].ssn").doesNotExist());

        requests.perform(get(API).param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.physicians.length()").value(4))
                .andExpect(jsonPath("$.physicians[0].name").value("Todd Quinlan"))
                .andExpect(jsonPath("$.hasNext").value(false));

        requests.perform(get(API).param("search", "turk"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.physicians.length()").value(1))
                .andExpect(jsonPath("$.physicians[0].name").value("Christopher Turk"));
        requests.perform(get(API).param("search", "psychiatrist"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.physicians[0].name").value("Molly Clock"));
        requests.perform(get(API).param("page", "0")).andExpect(status().isBadRequest());
    }

    @Test
    void physicianDetailsContainLinkedRecordsWithoutSensitiveIdentifiers() throws Exception {
        requests.perform(get(API + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Dorian"))
                .andExpect(jsonPath("$.departmentAffiliations[0].departmentName").value("General Medicine"))
                .andExpect(jsonPath("$.primaryCarePatients[0].patientName").value("John Smith"))
                .andExpect(jsonPath("$.appointments.length()").value(2))
                .andExpect(jsonPath("$.prescriptions[0].medicationName").value("Procrastin-X"))
                .andExpect(jsonPath("$.ssn").doesNotExist())
                .andExpect(jsonPath("$.primaryCarePatients[0].ssn").doesNotExist());

        requests.perform(get(API + "/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trainedProcedures.length()").value(5))
                .andExpect(jsonPath("$.proceduresPerformed.length()").value(3));
        requests.perform(get(API + "/999")).andExpect(status().isNotFound());
    }

    @Test
    @Sql(statements = "DELETE FROM Physician WHERE EmployeeID = 10", executionPhase = ExecutionPhase.AFTER_TEST_METHOD)
    void createsAndUpdatesPhysician() throws Exception {
        String create = """
                {"employeeId":10,"name":"Himanshu Pardhi","position":"Physician","ssn":101010101}
                """;
        requests.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(create))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/physicians/10"))
                .andExpect(jsonPath("$.employeeId").value(10));

        String update = """
                {"name":"Himanshu P.","position":"Senior Physician","ssn":101010101}
                """;
        requests.perform(put(API + "/10").contentType(MediaType.APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Himanshu P."))
                .andExpect(jsonPath("$.position").value("Senior Physician"));
        requests.perform(get(API).param("page", "2"))
                .andExpect(jsonPath("$.totalRecords").value(10))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.physicians[4].employeeId").value(10));
    }
}
