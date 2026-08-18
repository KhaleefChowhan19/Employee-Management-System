package com.khaleef.employeeems;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.khaleef.employeeems.model.Employee;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end tests hitting the real REST endpoints through MockMvc,
 * backed by an in-memory H2 database (see application-test.properties).
 * Covers the main CRUD paths and the key error cases.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createEmployee_returnsCreatedEmployee() throws Exception {
        Employee employee = new Employee("Asha", "Rao", "asha.rao@example.com", "Engineering", 65000.0);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Asha"))
                .andExpect(jsonPath("$.email").value("asha.rao@example.com"));
    }

    @Test
    void createEmployee_withInvalidEmail_returnsBadRequest() throws Exception {
        Employee employee = new Employee("Bad", "Email", "not-an-email", "Sales", 40000.0);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    void createEmployee_withDuplicateEmail_returnsConflict() throws Exception {
        Employee employee = new Employee("Dup", "User", "dup@example.com", "HR", 50000.0);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isConflict());
    }

    @Test
    void getEmployeeById_whenNotFound_returns404() throws Exception {
        mockMvc.perform(get("/api/employees/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void fullCrudFlow_worksEndToEnd() throws Exception {
        Employee employee = new Employee("Ravi", "Kumar", "ravi.kumar@example.com", "Finance", 55000.0);

        String response = mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        // Read
        mockMvc.perform(get("/api/employees/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Kumar"));

        // Update
        Employee updated = new Employee("Ravi", "Kumar", "ravi.kumar@example.com", "Finance", 60000.0);
        mockMvc.perform(put("/api/employees/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salary").value(60000.0));

        // Delete
        mockMvc.perform(delete("/api/employees/" + id))
                .andExpect(status().isNoContent());

        // Confirm gone
        mockMvc.perform(get("/api/employees/" + id))
                .andExpect(status().isNotFound());
    }
}
