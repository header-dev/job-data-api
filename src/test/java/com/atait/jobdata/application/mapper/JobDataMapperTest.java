package com.atait.jobdata.application.mapper;

import com.atait.jobdata.application.dto.JobDataResponse;
import com.atait.jobdata.domain.entity.JobData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JobDataMapper Tests")
class JobDataMapperTest {

    private JobDataMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new JobDataMapper();
    }

    @Test
    @DisplayName("Should map JobData to JobDataResponse with all fields")
    void shouldMapJobDataToJobDataResponseWithAllFields() {
        // Given
        JobData jobData = JobData.builder()
                .timestamp("3/21/2016 12:54:49")
                .employer("Tech Corp")
                .location("San Francisco, CA")
                .jobTitle("Software Developer")
                .yearsAtEmployer("5")
                .yearsOfExperience("10")
                .salary(new BigDecimal("120000"))
                .signingBonus("5000")
                .annualBonus("10000")
                .annualStockValueBonus("5000 shares")
                .gender("Male")
                .additionalComments("Great company")
                .build();

        // When
        JobDataResponse response = mapper.toResponse(jobData);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getTimestamp()).isEqualTo("3/21/2016 12:54:49");
        assertThat(response.getEmployer()).isEqualTo("Tech Corp");
        assertThat(response.getLocation()).isEqualTo("San Francisco, CA");
        assertThat(response.getJobTitle()).isEqualTo("Software Developer");
        assertThat(response.getYearsAtEmployer()).isEqualTo("5");
        assertThat(response.getYearsOfExperience()).isEqualTo("10");
        assertThat(response.getSalary()).isEqualTo(new BigDecimal("120000"));
        assertThat(response.getSigningBonus()).isEqualTo("5000");
        assertThat(response.getAnnualBonus()).isEqualTo("10000");
        assertThat(response.getAnnualStockValueBonus()).isEqualTo("5000 shares");
        assertThat(response.getGender()).isEqualTo("Male");
        assertThat(response.getAdditionalComments()).isEqualTo("Great company");
    }

    @Test
    @DisplayName("Should return null when JobData is null")
    void shouldReturnNullWhenJobDataIsNull() {
        // When
        JobDataResponse response = mapper.toResponse(null);

        // Then
        assertThat(response).isNull();
    }

    @Test
    @DisplayName("Should map JobData with field filtering - only selected fields")
    void shouldMapJobDataWithFieldFiltering() {
        // Given
        JobData jobData = JobData.builder()
                .timestamp("3/21/2016 12:54:49")
                .employer("Tech Corp")
                .location("San Francisco, CA")
                .jobTitle("Software Developer")
                .yearsAtEmployer("5")
                .yearsOfExperience("10")
                .salary(new BigDecimal("120000"))
                .signingBonus("5000")
                .annualBonus("10000")
                .annualStockValueBonus("5000 shares")
                .gender("Male")
                .additionalComments("Great company")
                .build();

        Set<String> fields = Set.of("job_title", "salary", "gender");

        // When
        JobDataResponse response = mapper.toResponse(jobData, fields);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getJobTitle()).isEqualTo("Software Developer");
        assertThat(response.getSalary()).isEqualTo(new BigDecimal("120000"));
        assertThat(response.getGender()).isEqualTo("Male");

        // These fields should be null (not included)
        assertThat(response.getTimestamp()).isNull();
        assertThat(response.getEmployer()).isNull();
        assertThat(response.getLocation()).isNull();
    }

    @Test
    @DisplayName("Should map all fields when field set is empty")
    void shouldMapAllFieldsWhenFieldSetIsEmpty() {
        // Given
        JobData jobData = JobData.builder()
                .timestamp("3/21/2016 12:54:49")
                .employer("Tech Corp")
                .location("San Francisco, CA")
                .jobTitle("Software Developer")
                .yearsAtEmployer("5")
                .yearsOfExperience("10")
                .salary(new BigDecimal("120000"))
                .signingBonus("5000")
                .annualBonus("10000")
                .annualStockValueBonus("5000 shares")
                .gender("Male")
                .additionalComments("")
                .build();

        Set<String> emptyFields = Set.of();

        // When
        JobDataResponse response = mapper.toResponse(jobData, emptyFields);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getJobTitle()).isEqualTo("Software Developer");
        assertThat(response.getSalary()).isEqualTo(new BigDecimal("120000"));
        assertThat(response.getGender()).isEqualTo("Male");
    }

    @Test
    @DisplayName("Should map all fields when field set is null")
    void shouldMapAllFieldsWhenFieldSetIsNull() {
        // Given
        JobData jobData = JobData.builder()
                .timestamp("3/21/2016 12:54:49")
                .employer("Tech Corp")
                .location("San Francisco, CA")
                .jobTitle("Software Developer")
                .yearsAtEmployer("5")
                .yearsOfExperience("10")
                .salary(new BigDecimal("120000"))
                .signingBonus("5000")
                .annualBonus("10000")
                .annualStockValueBonus("5000 shares")
                .gender("Male")
                .additionalComments("")
                .build();

        // When
        JobDataResponse response = mapper.toResponse(jobData, null);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getJobTitle()).isEqualTo("Software Developer");
        assertThat(response.getSalary()).isEqualTo(new BigDecimal("120000"));
        assertThat(response.getGender()).isEqualTo("Male");
    }

    @Test
    @DisplayName("Should handle null values in JobData fields")
    void shouldHandleNullValuesInJobDataFields() {
        // Given
        JobData jobData = JobData.builder()
                .jobTitle("Software Developer")
                .salary(null)
                .gender(null)
                .build();

        // When
        JobDataResponse response = mapper.toResponse(jobData);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getJobTitle()).isEqualTo("Software Developer");
        assertThat(response.getSalary()).isNull();
        assertThat(response.getGender()).isNull();
    }
}