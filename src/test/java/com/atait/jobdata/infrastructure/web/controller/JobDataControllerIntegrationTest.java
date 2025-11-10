package com.atait.jobdata.infrastructure.web.controller;

import com.atait.jobdata.JobDataApiApplication;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest(classes = JobDataApiApplication.class)
@AutoConfigureMockMvc
@DisplayName("JobDataController Integration Tests")
class JobDataControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Should return all job data")
    void shouldReturnAllJobData() throws Exception {
        mockMvc.perform(get("/api/v1/job_data"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$", isA(java.util.List.class)));
    }

    @Test
    @DisplayName("Should filter by salary greater than or equal")
    void shouldFilterBySalaryGte() throws Exception {
        mockMvc.perform(get("/api/v1/job_data")
                        .param("salary_gte", "120000"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$", isA(java.util.List.class)))
                .andExpect(jsonPath("$[0]").exists()) // At least one result
                .andExpect(jsonPath("$[0].salary").isNumber()); // Salary exists and is a number
    }

    @Test
    @DisplayName("Should return only specified fields")
    void shouldReturnOnlySpecifiedFields() throws Exception {
        mockMvc.perform(get("/api/v1/job_data")
                        .param("fields", "job_title,salary,gender"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$[0].job_title").exists())
                .andExpect(jsonPath("$[0].salary").exists())
                .andExpect(jsonPath("$[0].gender").exists());
    }

    @Test
    @DisplayName("Should sort by job title descending")
    void shouldSortByJobTitleDescending() throws Exception {
        mockMvc.perform(get("/api/v1/job_data")
                        .param("sort", "job_title")
                        .param("sort_type", "DESC"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));
    }

    @Test
    @DisplayName("Should filter by job title")
    void shouldFilterByJobTitle() throws Exception {
        mockMvc.perform(get("/api/v1/job_data")
                        .param("job_title", "Developer"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$", isA(java.util.List.class)));
    }

    @Test
    @DisplayName("Should filter by gender")
    void shouldFilterByGender() throws Exception {
        mockMvc.perform(get("/api/v1/job_data")
                        .param("gender", "Male"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$", isA(java.util.List.class)));
    }

    @Test
    @DisplayName("Should handle multiple filters")
    void shouldHandleMultipleFilters() throws Exception {
        mockMvc.perform(get("/api/v1/job_data")
                        .param("job_title", "Engineer")
                        .param("salary_gte", "100000")
                        .param("sort", "salary")
                        .param("sort_type", "DESC"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));
    }

    @Test
    @DisplayName("Should filter by employer")
    void shouldFilterByEmployer() throws Exception {
        mockMvc.perform(get("/api/v1/job_data")
                        .param("employer", "Tech"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));
    }

    @Test
    @DisplayName("Should filter by location")
    void shouldFilterByLocation() throws Exception {
        mockMvc.perform(get("/api/v1/job_data")
                        .param("location", "CA"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));
    }
}